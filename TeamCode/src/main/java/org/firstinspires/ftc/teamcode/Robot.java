/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.routines.DriveToPoseRoutine;
import org.firstinspires.ftc.teamcode.routines.Routine;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Handoff;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.Localizer;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.Html;
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.util.StartSide;
import org.firstinspires.ftc.teamcode.vision.CellTarget;
import org.firstinspires.ftc.teamcode.vision.LimelightVision;
import org.firstinspires.ftc.teamcode.vision.TurretCamera;
import org.firstinspires.ftc.teamcode.vision.TurretWebcamVision;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.teamcode.vision.PollenCamera;

import java.util.List;
import java.util.Locale;

/**
 * ============================================================================
 *  ROBOT - the "brain" that holds every part of the robot together
 * ============================================================================
 *
 * Every OpMode (Autonomous or TeleOp) makes ONE Robot. Then, in its loop,
 * it calls robot.update() over and over (about 50 times a second).
 *
 * update() does these jobs, in this order, every single loop:
 *   1. Read all the sensors at once (fast!)
 *   2. Figure out where we are on the field
 *   3. Look for our CELL (turret camera) and for POLLEN (intake webcam)
 *   4. Aim the turret and pick the launcher speed
 *   5. Run the current automatic routine, if there is one
 *   6. Decide if it's safe to feed a ball into the launcher
 *   7. Send power to every motor and servo
 *
 * IMPORTANT: Nothing moves unless update() keeps getting called!
 */
public class Robot {

    // ----- The parts of the robot -----
    public final Drivetrain drivetrain;
    public final Localizer localizer;
    public final Launcher launcher;
    public final Turret turret;
    public final Intake intake;
    public final Handoff handoff;
    /**
     * The camera on the turret that finds our CELL: a Limelight OR a webcam
     * (pick with RobotConstants.TURRET_CAMERA). May be null ("nothing here") if it
     * isn't plugged in. The robot still works, just no auto-aim.
     */
    public final TurretCamera turretCamera;
    /** The webcam on the intake that finds POLLEN. May be null if it isn't plugged in. */
    public final PollenCamera pollenCamera;

    private final List<LynxModule> hubs;
    private Alliance alliance;

    // ----- Aiming -----
    private boolean autoAim = true;
    /** Where the turret pointed the last time the camera saw our CELL (null = never). */
    private Double lastVisionAimAngle = null;
    private final ElapsedTime targetLostTimer = new ElapsedTime();
    /** Do we trust our field position? (true after an Autonomous, false for practice without one) */
    private boolean poseTrusted = false;
    private String aimSource = "none";
    private double shotDistanceInches = 0;
    private boolean distanceFromVision = false;

    // ----- Feeding (shooting) -----
    private boolean feedRequested = false;
    private boolean reverseRequested = false;
    private boolean intakeRunningForFeed = false;
    private final ElapsedTime feedRequestTimer = new ElapsedTime();

    // ----- Routines -----
    private Routine routine = null;
    private String lastFinishedRoutine = "";
    private int routinesFinished = 0;
    private String lastEndMessage = "";

    /** Tuning mode: the Robot stops choosing launcher speed and feeding by itself (LauncherTuner uses this). */
    private boolean tuningMode = false;

    // ----- Loop timing -----
    private final ElapsedTime loopTimer = new ElapsedTime();
    private double loopMs = 0;

    private String hardwareWarnings = "";

    public Robot(HardwareMap hardwareMap, Alliance alliance) {
        this.alliance = alliance;

        // A "LynxModule" is the computer inside a Control Hub / Expansion Hub.
        // BULK READS: read every sensor on a hub in ONE message, instead of one message
        // per sensor. This makes our loop much faster. We clear the old readings each loop.
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        drivetrain = new Drivetrain(hardwareMap);
        localizer = new Localizer(hardwareMap, drivetrain);
        launcher = new Launcher(hardwareMap);
        turret = new Turret(hardwareMap);
        intake = new Intake(hardwareMap);
        handoff = new Handoff(hardwareMap);

        // Cameras: if one is missing or broken, keep going without it (better than crashing!)
        // Two webcams? Split the Robot Controller preview screen in half so both fit.
        boolean twoWebcams = RobotConstants.TURRET_CAMERA == RobotConstants.TurretCameraType.WEBCAM;
        int[] viewIds = {0, 0};
        if (twoWebcams) {
            try {
                viewIds = VisionPortal.makeMultiPortalView(2, VisionPortal.MultiPortalLayout.HORIZONTAL);
            } catch (Exception e) {
                viewIds = new int[]{0, 0};
            }
        }

        // Turret camera: Limelight or webcam. If it's missing, keep going without it.
        TurretCamera turretCam = null;
        try {
            if (twoWebcams) turretCam = new TurretWebcamVision(hardwareMap, viewIds[1]);
            else turretCam = new LimelightVision(hardwareMap);
        } catch (Exception e) {
            hardwareWarnings += (twoWebcams ? "Turret webcam" : "Limelight") + " NOT found (no auto-aim). ";
        }
        turretCamera = turretCam;

        PollenCamera cam = null;
        try {
            cam = new PollenCamera(hardwareMap, viewIds[0]);
        } catch (Exception e) {
            hardwareWarnings += "Intake webcam NOT found (no auto-intake). ";
        }
        pollenCamera = cam;
    }

    // =========================================================================
    //  THE MAIN UPDATE - call this every loop!
    // =========================================================================
    public void update() {
        loopMs = loopTimer.milliseconds();
        loopTimer.reset();

        // 1. Throw away last loop's sensor readings so we get fresh ones
        for (LynxModule hub : hubs) hub.clearBulkCache();

        // 2. Where are we?
        localizer.update();

        // 3. What do the cameras see?
        if (turretCamera != null) turretCamera.update(alliance);
        if (pollenCamera != null) pollenCamera.update();

        // 4. Aim + pick launcher speed
        updateAiming();

        // 5. Run the current routine
        if (routine != null) {
            routine.update();
            if (routine.isFinished()) {
                routine.end(false);
                lastFinishedRoutine = routine.getName();
                lastEndMessage = routine.getEndMessage();
                routinesFinished++;
                routine = null;
            }
        }

        // 6. Shooting safety check
        if (!tuningMode) updateFeeding();

        // 7. Send power to everything
        launcher.update();
        turret.update();
        intake.update();
        handoff.update();
    }

    /**
     * Read sensors and cameras ONLY - no motors move.
     * Use this BEFORE the match starts (during init), because motors are not
     * allowed to move until the referees start the match.
     */
    public void updateSensorsOnly() {
        for (LynxModule hub : hubs) hub.clearBulkCache();
        localizer.update();
        if (turretCamera != null) turretCamera.update(alliance);
        if (pollenCamera != null) pollenCamera.update();
    }

    // =========================================================================
    //  AIMING
    // =========================================================================
    private void updateAiming() {
        turret.setRobotSpinRate(localizer.getTurnRateDegPerSec());

        double aimAngle;
        CellTarget target = (turretCamera != null) ? turretCamera.getBestTarget() : null;

        if (target != null) {
            // 1. BEST: we can SEE the CELL. Turn by however far off-center it is.
            //    (target to the RIGHT = positive angle, and turret RIGHT = negative, so we subtract)
            //    IMPORTANT: the picture is a little OLD. "10 degrees right" means 10 degrees right
            //    of where the turret pointed WHEN THE PICTURE WAS TAKEN - not where it points now.
            //    Using the old angle stops the turret from overshooting and bouncing.
            double angleWhenPictureTaken = turret.getAngleMillisecondsAgo(turretCamera.getLatencyMs());
            aimAngle = angleWhenPictureTaken - target.angleDegrees + RobotConstants.TURRET_AIM_OFFSET_DEGREES;
            shotDistanceInches = target.distanceInches;
            distanceFromVision = true;
            lastVisionAimAngle = aimAngle;
            targetLostTimer.reset();
            aimSource = "camera";
        } else if (lastVisionAimAngle != null
                && targetLostTimer.seconds() < RobotConstants.TURRET_HOLD_AFTER_LOST_SECONDS) {
            // 2. Just lost sight of it (a robot drove past, or the camera missed one picture).
            //    STAY where we last saw it for a moment - it's probably still there!
            aimAngle = lastVisionAimAngle;
            distanceFromVision = false;
            aimSource = "holding last sighting";
        } else if (poseTrusted && RobotConstants.TURRET_USE_POSITION_GUESS) {
            // 3. BACKUP: point where we THINK the CELL is, using our field position.
            //    ONLY when we trust our position (Autonomous ran, so we know where we started).
            //    This gets the turret close, so the camera can find the tags quickly.
            FieldPose pose = getPose();
            FieldPose cell = nearestCellGuess();
            double fieldAngle = pose.angleTo(cell);
            aimAngle = Math.toDegrees(MathUtil.wrapRadians(fieldAngle - pose.heading))
                    + RobotConstants.TURRET_AIM_OFFSET_DEGREES;
            shotDistanceInches = pose.distanceTo(cell);
            distanceFromVision = false;
            aimSource = "position guess";
        } else {
            // 4. We don't know where the CELL is, and we don't trust our position.
            //    Don't guess - just stay still and wait for the camera to find it.
            aimAngle = turret.getTargetAngle();
            distanceFromVision = false;
            aimSource = "waiting (no target)";
        }

        if (autoAim) {
            turret.setTargetAngle(aimAngle);
        }

        // Launcher speed: look up the right RPM for this distance in our table
        if (launcher.isEnabled() && !tuningMode) {
            launcher.spinUp(rpmForDistance(shotDistanceInches));
        }
    }

    /** Look up the launcher speed for a distance (reads between the lines of the table). */
    public static double rpmForDistance(double inches) {
        if (inches <= 0) return RobotConstants.LAUNCHER_DEFAULT_RPM;
        return MathUtil.interpolate(inches, RobotConstants.SHOT_DISTANCES_INCHES, RobotConstants.SHOT_RPMS);
    }

    /** Are we pointed at the CELL? (If a driver is aiming by hand, we trust them.) */
    public boolean isAimed() {
        if (!autoAim) return true;
        return distanceFromVision && turret.isOnTarget();
    }

    /** Ready = launcher at speed AND aimed. This is when it's safe to shoot. */
    public boolean isReadyToShoot() {
        return launcher.isAtSpeed() && isAimed();
    }

    /** true = we know our field position well enough to aim by it (Autonomous sets this). */
    public void setPoseTrusted(boolean trusted) {
        poseTrusted = trusted;
    }

    /** How the turret is aiming right now: "camera", "holding last sighting", "position guess"... */
    public String getAimSource() {
        return aimSource;
    }

    public void setAutoAim(boolean on) {
        autoAim = on;
    }

    /** true = the tuning OpMode controls launcher speed, handoff, and intake by hand. */
    public void setTuningMode(boolean on) {
        tuningMode = on;
    }

    public boolean isAutoAim() {
        return autoAim;
    }

    /** Point the turret straight forward and stop auto-aiming. */
    public void centerTurret() {
        autoAim = false;
        turret.setTargetAngle(0);
    }

    public void launcherOn() {
        launcher.spinUp(rpmForDistance(shotDistanceInches));
    }

    public void launcherOff() {
        launcher.stop();
    }

    // =========================================================================
    //  FEEDING - only push balls into the launcher when it's safe
    // =========================================================================

    /** true = "I want to shoot". The robot only actually feeds when it's ready. */
    public void setFeeding(boolean wantToShoot) {
        if (wantToShoot && !feedRequested) {
            feedRequestTimer.reset();  // start the "give up waiting for aim" timer
        }
        feedRequested = wantToShoot;
    }

    /** true = run the handoff BACKWARD to clear a jam. */
    public void setUnjam(boolean reverse) {
        reverseRequested = reverse;
    }

    private void updateFeeding() {
        if (reverseRequested) {
            handoff.reverse();
            return;
        }
        if (feedRequested) {
            if (!launcher.isEnabled()) launcherOn();

            // If we waited a long time and still can't aim, shoot anyway (as long as the speed is right).
            boolean gaveUpOnAim = feedRequestTimer.seconds() > RobotConstants.AIM_GIVE_UP_SECONDS;
            boolean go = isReadyToShoot() || (gaveUpOnAim && launcher.isAtSpeed());

            if (go) {
                handoff.feed();
                if (RobotConstants.INTAKE_HELPS_FEED) {
                    intake.in();
                    intakeRunningForFeed = true;
                }
            } else {
                handoff.stop();
            }
        } else {
            handoff.stop();
            if (intakeRunningForFeed) {
                intake.stop();
                intakeRunningForFeed = false;
            }
        }
    }

    // =========================================================================
    //  ROUTINES - automatic actions like "Intake Nearest Pollen"
    // =========================================================================

    /** Start a routine. If the SAME kind of routine is already running, do nothing.
     *  (So holding or double-tapping a button doesn't restart it.) */
    public void startRoutine(Routine newRoutine) {
        if (routine != null && routine.isSameAs(newRoutine)) return;
        cancelRoutine();
        routine = newRoutine;
        routine.start();
    }

    /** Stop whatever routine is running. */
    public void cancelRoutine() {
        if (routine != null) {
            routine.end(true);
            routine = null;
            drivetrain.stop();
        }
    }

    public boolean isRoutineRunning() {
        return routine != null;
    }

    public Routine getRoutine() {
        return routine;
    }

    /** Goes up by 1 every time a routine finishes by itself. (TeleOp uses this to rumble the gamepad.) */
    /** What the last routine said when it finished by itself ("" = nothing special). */
    public String getLastEndMessage() {
        return lastEndMessage;
    }

    public int getRoutinesFinished() {
        return routinesFinished;
    }

    // =========================================================================
    //  FIELD POSITION HELPERS
    // =========================================================================
    public FieldPose getPose() {
        return localizer.getPose();
    }

    public void setPose(FieldPose pose) {
        localizer.setPose(pose);
    }

    public Alliance getAlliance() {
        return alliance;
    }

    public void setAlliance(Alliance alliance) {
        this.alliance = alliance;
    }

    /** Pick whichever of two spots is closer to the robot right now. */
    private FieldPose closer(FieldPose a, FieldPose b) {
        FieldPose here = getPose();
        return here.distanceTo(a) <= here.distanceTo(b) ? a : b;
    }

    /**
     * Which HIVE side is the robot closer to right now: NEAR (audience) or FAR?
     * We check which of our two CELLs is closer.
     */
    public StartSide closestSide() {
        FieldPose here = getPose();
        double toNear = here.distanceTo(alliance.fix(RobotConstants.RED_CELL_AUDIENCE));
        double toFar = here.distanceTo(alliance.fix(RobotConstants.RED_CELL_FAR));
        return toNear <= toFar ? StartSide.NEAR : StartSide.FAR;
    }

    /** The shooting spot for one HIVE side: the one the drivers saved, or else the default. */
    public FieldPose shootingSpotFor(StartSide side, FieldPose savedSpot) {
        if (savedSpot != null) return savedSpot;
        return alliance.fix(side.redShoot());
    }

    public FieldPose nearestParkSpot() {
        return closer(alliance.fix(RobotConstants.RED_NEAR_PARK), alliance.fix(RobotConstants.RED_FAR_PARK));
    }

    public FieldPose nearestCellGuess() {
        return closer(alliance.fix(RobotConstants.RED_CELL_AUDIENCE), alliance.fix(RobotConstants.RED_CELL_FAR));
    }

    // =========================================================================
    //  STOP EVERYTHING
    // =========================================================================
    public void stopAll() {
        cancelRoutine();
        setFeeding(false);
        setUnjam(false);
        drivetrain.stop();
        launcher.stop();
        intake.stop();
        handoff.stop();
        turret.off();
        launcher.update();
        turret.update();
        intake.update();
        handoff.update();
    }

    /** Turn off the cameras (call at the very end of an OpMode). */
    public void shutdown() {
        stopAll();
        // Webcams: we DON'T close them ourselves. Closing a webcam can take a few seconds,
        // and if an OpMode takes too long to stop, the SDK restarts the whole Robot
        // Controller app. The SDK closes webcams for us automatically when the OpMode ends.
        // (The Limelight is different - stopping it is instant.)
        if (turretCamera instanceof LimelightVision) turretCamera.stop();
    }

    // =========================================================================
    //  TELEMETRY - what the drivers see on the Driver Station screen
    //
    //  Two "pages":
    //    DRIVER page - short and colorful. Glance at it during a match.
    //    DEBUG page  - every number. For programmers while tuning.
    //  (Call Html.enable(telemetry) once in the OpMode so the colors work.)
    // =========================================================================

    /** The ONE most important thing for drivers: can we shoot right now? */
    public String shootingStatusLine() {
        if (!launcher.isEnabled()) {
            return Html.big(Html.GRAY, "LAUNCHER OFF");
        }
        if (!launcher.isAtSpeed()) {
            return Html.big(Html.AMBER, String.format(Locale.US, "SPINNING UP  %.0f / %.0f",
                    launcher.getRpm(), launcher.getTargetRpm()));
        }
        if (!isAimed()) {
            boolean seesTarget = turretCamera != null && turretCamera.hasTarget();
            return seesTarget ? Html.big(Html.AMBER, "AIMING...")
                              : Html.big(Html.ORANGE, "NO TARGET - aiming at guess");
        }
        return Html.big(Html.GREEN, "READY - SHOOT!");
    }

    /** Red warning lines. Empty if everything is fine. */
    private void addWarnings(Telemetry telemetry) {
        if (!hardwareWarnings.isEmpty()) {
            telemetry.addLine(Html.bold(Html.RED, "WARNING: " + hardwareWarnings));
        }
        if (turretCamera != null && !turretCamera.getSetupWarning().isEmpty()) {
            telemetry.addLine(Html.bold(Html.RED, "WARNING: " + turretCamera.getSetupWarning()));
        }
        if (localizer.getImuGlitchCount() > 0) {
            telemetry.addLine(Html.bold(Html.RED, "IMU glitch caught " + localizer.getImuGlitchCount()
                    + "x - square to a wall"));
        }
    }

    /** DRIVER page: big status line, warnings, then a few short colored lines. */
    public void addDriverPage(Telemetry telemetry) {
        telemetry.addLine(shootingStatusLine());
        addWarnings(telemetry);

        // Routine: blue while one is running
        if (routine != null) {
            telemetry.addLine(Html.labeled("Routine", Html.BLUE, routine.getName()));
        } else {
            telemetry.addLine(Html.labeled("Routine", Html.GRAY, "none"));
        }

        // Target: green when the turret camera sees our CELL
        if (turretCamera == null) {
            telemetry.addLine(Html.labeled("Target", Html.RED, "NO TURRET CAMERA"));
        } else if (turretCamera.getBestTarget() != null) {
            CellTarget t = turretCamera.getBestTarget();
            telemetry.addLine(Html.labeled("Target", Html.GREEN, String.format(Locale.US,
                    "%s, %.0f in, %d tags", t.cellName(), t.distanceInches, t.tagsSeen)));
        } else {
            telemetry.addLine(Html.labeled("Target", Html.GRAY, "not seen"));
        }

        // Launcher: green at speed, amber spinning up, gray off
        String launcherColor = !launcher.isEnabled() ? Html.GRAY
                : launcher.isAtSpeed() ? Html.GREEN : Html.AMBER;
        telemetry.addLine(Html.labeled("Launcher", launcherColor, launcher.isEnabled()
                ? String.format(Locale.US, "%.0f / %.0f RPM", launcher.getRpm(), launcher.getTargetRpm())
                : "off"));

        // Turret: green locked on, amber searching, orange manual
        String turretText, turretColor;
        if (!autoAim) {
            turretText = "MANUAL";
            turretColor = Html.ORANGE;
        } else if (isAimed()) {
            turretText = "AUTO-AIM locked";
            turretColor = Html.GREEN;
        } else {
            turretText = "AUTO-AIM searching";
            turretColor = Html.AMBER;
        }
        telemetry.addLine(Html.labeled("Turret", turretColor, turretText));

        // Webcam POLLEN count (handy before pressing Intake Nearest Pollen)
        if (pollenCamera == null) {
            telemetry.addLine(Html.labeled("Pollen cam", Html.RED, "NO WEBCAM"));
        } else {
            int n = pollenCamera.getBallCount();
            telemetry.addLine(Html.labeled("Pollen seen", n > 0 ? Html.GREEN : Html.GRAY, String.valueOf(n)));
        }

        // Alliance in its own color
        telemetry.addLine(Html.labeled("Alliance", alliance == Alliance.RED ? Html.RED : Html.BLUE,
                alliance.toString()));
    }

    /** DEBUG page: every number we have, for tuning and fixing problems. */
    public void addDebugPage(Telemetry telemetry) {
        telemetry.addLine(Html.bold(Html.BLUE, "DEBUG PAGE - " + RobotConstants.codeLabel()));
        addWarnings(telemetry);
        telemetry.addLine("Status: " + shootingStatusLine());
        telemetry.addLine("Routine: " + Html.escape(routine != null ? routine.getName()
                : "none (last: " + (lastFinishedRoutine.isEmpty() ? "-" : lastFinishedRoutine) + ")"));
        telemetry.addLine(Html.escape(String.format(Locale.US, "Launcher: %s %.0f / %.0f RPM, shots counted %d",
                launcher.isEnabled() ? "ON" : "off", launcher.getRpm(), launcher.getTargetRpm(),
                launcher.getShotsCounted())));
        telemetry.addLine(Html.escape(String.format(Locale.US, "Turret: %.1f deg (target %.1f), %d ticks, %s, mode %s",
                turret.getAngleDegrees(), turret.getTargetAngle(), turret.getTicks(),
                autoAim ? "auto-aim" : "manual", turret.getMode())));
        if (turretCamera == null) {
            telemetry.addLine("Turret camera: MISSING");
        } else {
            CellTarget t = turretCamera.getBestTarget();
            telemetry.addLine(Html.escape(String.format(Locale.US, "%s: %d tags visible, best = %s",
                    turretCamera.getName(), turretCamera.getTagsVisible(), t == null ? "none" : t.toString())));
        }
        telemetry.addLine(Html.escape("Aiming by: " + aimSource));
        telemetry.addLine(Html.escape(String.format(Locale.US, "Shot distance: %.1f in (%s) -> table %.0f RPM",
                shotDistanceInches, distanceFromVision ? "turret camera" : "pose guess",
                rpmForDistance(shotDistanceInches))));
        if (pollenCamera == null) {
            telemetry.addLine("Webcam: MISSING");
        } else {
            PollenCamera.Pollen p = pollenCamera.getNearest();
            telemetry.addLine(Html.escape("Webcam: " + (pollenCamera.isStreaming() ? "streaming" : "NOT streaming")
                    + ", " + pollenCamera.getBallCount() + " POLLEN, nearest " + (p == null ? "none" : p.toString())));
        }
        telemetry.addLine(Html.escape("Pose: " + getPose()));
        if (routine instanceof DriveToPoseRoutine && ((DriveToPoseRoutine) routine).getPath() != null) {
            StringBuilder sb = new StringBuilder("Path: ");
            for (FieldPose p : ((DriveToPoseRoutine) routine).getPath()) sb.append(p).append(" -> ");
            telemetry.addLine(Html.escape(sb.substring(0, sb.length() - 4)));
        }
        telemetry.addLine(Html.escape(String.format(Locale.US, "Turn rate: %.0f deg/s, IMU glitches: %d",
                localizer.getTurnRateDegPerSec(), localizer.getImuGlitchCount())));
        telemetry.addLine(Html.escape("Intake: " + intake.getState() + ", handoff " + handoff.getState()));
        telemetry.addLine(Html.escape(String.format(Locale.US, "Loop: %.0f ms", loopMs)));
    }
}
