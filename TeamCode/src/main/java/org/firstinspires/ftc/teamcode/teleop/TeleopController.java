/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.routines.DriveToShootingPosition;
import org.firstinspires.ftc.teamcode.routines.IntakeNearestPollen;
import org.firstinspires.ftc.teamcode.routines.ParkRoutine;
import org.firstinspires.ftc.teamcode.routines.Routine;
import org.firstinspires.ftc.teamcode.routines.ShootAllRoutine;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Turret;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.Html;
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.util.PoseStorage;
import org.firstinspires.ftc.teamcode.util.RumblePatterns;
import org.firstinspires.ftc.teamcode.util.SavedShootingSpots;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * ============================================================================
 *  TELEOP CONTROLLER - turns button presses into robot actions
 * ============================================================================
 *
 * The Blocks TeleOps (and the Java backup TeleOps) call these methods.
 * Each method is ONE job, like "the intake buttons" or "the park button".
 * The TeleOp program decides WHICH gamepad button plugs into each job.
 * That means changing the button layout is easy - and you do it in Blocks!
 *
 * Rules this class follows:
 *   - While an automatic routine is running, buttons for the parts it is
 *     using are ignored (so a driver can't fight the routine by accident).
 *   - Moving the drive sticks hard CANCELS a routine that's driving.
 *     The driver is always the boss!
 */
public class TeleopController {
    private final Robot robot;
    private final Telemetry telemetry;
    private final ButtonEdge edges = new ButtonEdge();

    private boolean fieldCentric = true;
    /** true = Autonomous just ran, so we know exactly where we are on the field. */
    private boolean poseFromAuto = false;
    /** The field heading that "stick forward" points to. Reset Heading changes this. */
    private double driverForwardHeading;
    private int lastRoutinesFinished = 0;
    private boolean wasReady = false;
    private Gamepad rumblePad1 = null, rumblePad2 = null;
    private int lastGlitchCount = 0;
    private final com.qualcomm.robotcore.util.ElapsedTime readyTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private final com.qualcomm.robotcore.util.ElapsedTime readyBuzzTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private final com.qualcomm.robotcore.util.ElapsedTime anyRumbleTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private String noticeMessage = "";
    private final com.qualcomm.robotcore.util.ElapsedTime noticeTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    // ----- Match clock + endgame rumbles -----
    private final com.qualcomm.robotcore.util.ElapsedTime matchTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private final com.qualcomm.robotcore.util.ElapsedTime bigRumbleTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private boolean matchStarted = false;
    private boolean endgameRumbled = false, parkRumbled = false, overRumbled = false;
    private int lastCountdownSecond = Integer.MAX_VALUE;
    /** false = DRIVER page (short + colorful), true = DEBUG page (every number). */
    private boolean showDebugPage = false;

    public TeleopController(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        Html.enable(telemetry);   // turn on colors for the Driver Station screen
        SavedShootingSpots.loadIfNeeded();   // read the drivers' saved spots from the file
        robot = new Robot(hardwareMap, PoseStorage.lastAlliance);

        // Did Autonomous JUST run? (Not "did any OpMode ever save a position" - an old
        // TeleOp's position is stale and would point "forward" the wrong way!)
        poseFromAuto = PoseStorage.autoJustRan && PoseStorage.lastPose != null;
        if (poseFromAuto) {
            robot.setPose(PoseStorage.lastPose);
        } else {
            // No auto ran. Guess that we're sitting on our near start spot.
            robot.setPose(robot.getAlliance().fix(StartSide.NEAR.redStart()));
        }
        // If auto didn't zero the turret, assume it's pointing forward right now.
        if (!PoseStorage.turretZeroed) {
            robot.turret.zeroHere();
            PoseStorage.turretZeroed = true;
        }
        driverForwardHeading = startingForwardHeading();
        fieldCentric = RobotConstants.FIELD_CENTRIC_BY_DEFAULT;
        // Only trust our field position if Autonomous just ran (otherwise it's a guess)
        robot.setPoseTrusted(poseFromAuto);
    }

    /**
     * Which way should "stick forward" point when TeleOp starts?
     *   - After an Autonomous: we know exactly where the robot is on the field,
     *     so use the alliance's driver direction from RobotConstants.
     *   - No Autonomous (practice, testing on a bench): we DON'T really know which way
     *     the robot faces. So "forward" = whichever way the robot faces right now.
     *     That's what drivers expect when they set the robot down and press PLAY.
     */
    private double startingForwardHeading() {
        if (poseFromAuto) return robot.getAlliance().driverForwardRadians();
        return robot.getPose().heading;
    }

    public Robot getRobot() {
        return robot;
    }

    /** Give the controller the gamepads so it can rumble them. */
    public void setRumbleGamepads(Gamepad pad1, Gamepad pad2) {
        rumblePad1 = pad1;
        // "a ? b : c" means "if a is true use b, otherwise use c".
        rumblePad2 = (pad2 == pad1) ? null : pad2;  // don't buzz the same gamepad twice
    }

    // =========================================================================
    //  BEFORE THE MATCH (init)
    // =========================================================================

    /** During init: press one button for RED, another for BLUE. */
    public void chooseAlliance(boolean redButton, boolean blueButton) {
        if (redButton) setAlliance(Alliance.RED);
        if (blueButton) setAlliance(Alliance.BLUE);
        boolean red = robot.getAlliance() == Alliance.RED;
        telemetry.addLine(Html.bold(Html.BLUE, RobotConstants.codeLabel()));
        telemetry.addLine(Html.big(red ? Html.RED : Html.BLUE, robot.getAlliance() + " ALLIANCE"));
        telemetry.addLine("Press X = BLUE, B = RED");
        telemetry.addLine(poseFromAuto
                ? Html.labeled("Position", Html.GREEN, "from Autonomous")
                : Html.labeled("Position", Html.ORANGE, "GUESSED (no auto ran) - assuming near start spot"));
        telemetry.addLine(Html.small("Start pose " + robot.getPose()));
        telemetry.update();
    }

    private void setAlliance(Alliance alliance) {
        if (alliance == robot.getAlliance()) return;
        robot.setAlliance(alliance);
        PoseStorage.lastAlliance = alliance;
        if (!poseFromAuto) robot.setPose(alliance.fix(StartSide.NEAR.redStart()));
        driverForwardHeading = startingForwardHeading();
    }

    /** Call once when PLAY is pressed. */
    public void start() {
        robot.setAutoAim(true);
        // No Autonomous? "Forward" = the way the robot faces right when PLAY is pressed.
        // Read the IMU FRESH right now (it may have changed while we sat in INIT).
        if (!poseFromAuto) {
            robot.updateSensorsOnly();
            driverForwardHeading = robot.getPose().heading;
        }
        PoseStorage.autoJustRan = false;   // used it up - the NEXT TeleOp won't reuse it
        matchTimer.reset();       // TeleOp clock starts NOW
        shotsAtLastCheck = robot.launcher.getShotsCounted();
        launcherAuto = true;
        matchStarted = true;
    }

    // =========================================================================
    //  DRIVING
    // =========================================================================

    /**
     * Drive the robot with the sticks.
     * Pass in the RAW gamepad values (gamepad "y" is upside down: pushing UP gives -1. We fix it here).
     * @param leftStickY  forward/back stick
     * @param leftStickX  strafe stick
     * @param rightStickX turn stick
     * @param slowButton  hold for slow, careful driving
     */
    public void drive(double leftStickY, double leftStickX, double rightStickX, boolean slowButton) {
        drive(leftStickY, leftStickX, rightStickX, slowButton, false);
    }

    /**
     * Drive with SLOW and TURBO buttons.
     *   nothing held = NORMAL_SPEED (75%)   SLOW held = SLOW_SPEED (50%)   TURBO held = TURBO_SPEED (100%)
     * (If both are held, SLOW wins - safer.)
     * Flick the turn stick twice quickly left or right = SNAP TURN 90 degrees that way.
     */
    public void drive(double leftStickY, double leftStickX, double rightStickX,
                      boolean slowButton, boolean turboButton) {
        double forward = -MathUtil.deadband(leftStickY, RobotConstants.STICK_DEADBAND);
        double right   =  MathUtil.deadband(leftStickX, RobotConstants.STICK_DEADBAND);
        double turnRight = MathUtil.deadband(rightStickX, RobotConstants.STICK_DEADBAND);

        // Is a routine driving the robot right now?
        Routine routine = robot.getRoutine();
        if (routine != null && routine.usesDrivetrain()) {
            boolean driverWantsControl = Math.abs(forward) > RobotConstants.ROUTINE_CANCEL_STICK
                    || Math.abs(right) > RobotConstants.ROUTINE_CANCEL_STICK
                    || Math.abs(turnRight) > RobotConstants.ROUTINE_CANCEL_STICK;
            if (driverWantsControl) {
                robot.cancelRoutine();  // driver takes over!
            } else {
                holdHeading = null;     // the routine turned us - pick a fresh heading to hold later
                snapTarget = null;      // and forget any snap turn
                smoothForward = 0;
                smoothRight = 0;
                return;  // let the routine drive
            }
        }

        // ----- Speed mode -----
        double scale = slowButton ? RobotConstants.SLOW_SPEED
                : turboButton ? RobotConstants.TURBO_SPEED
                : RobotConstants.NORMAL_SPEED;
        speedMode = slowButton ? "SLOW" : turboButton ? "TURBO" : "normal";
        forward *= scale;
        right *= scale;
        double turn = -turnRight * scale * RobotConstants.TURN_SCALE;  // our "turn" is + for LEFT

        // ----- Snap turn (double flick on the turn stick, or the snap-turn buttons) -----
        if (RobotConstants.SNAP_TURN_ENABLED) watchForDoubleFlick(rightStickX);
        if (snapTarget != null) {
            // Turn toward the snap angle (a P controller, like everywhere else).
            double error = MathUtil.wrapRadians(snapTarget - robot.getPose().heading);
            if (Math.abs(Math.toDegrees(error)) < RobotConstants.HEADING_TOLERANCE_DEGREES) {
                holdHeading = snapTarget;   // keep facing exactly this way
                snapTarget = null;          // made it!
            } else {
                turn = MathUtil.clamp(error * RobotConstants.TURN_KP,
                        -RobotConstants.SNAP_TURN_MAX_POWER, RobotConstants.SNAP_TURN_MAX_POWER);
            }
        }

        // ----- Heading lock: drive STRAIGHT when the driver isn't turning -----
        turn = applyHeadingLock(turnRight, turn);

        // ----- Smooth acceleration: speed up gradually (less tipping, less wheel slip) -----
        double dt = Math.min(0.1, accelClock.seconds());
        accelClock.reset();
        smoothForward = rampToward(smoothForward, forward, dt);
        smoothRight = rampToward(smoothRight, right, dt);
        forward = smoothForward;
        right = smoothRight;

        if (fieldCentric) {
            // Stick directions are from the DRIVER's point of view, not the robot's.
            // Turn them into field directions, then let the drivetrain do the rest.
            double cos = Math.cos(driverForwardHeading);
            double sin = Math.sin(driverForwardHeading);
            double fieldX = forward * cos + right * sin;
            double fieldY = forward * sin - right * cos;
            robot.drivetrain.driveFieldCentric(fieldX, fieldY, turn, robot.getPose().heading);
        } else {
            robot.drivetrain.driveRobotCentric(forward, -right, turn);
        }
    }

    // =========================================================================
    //  SNAP TURN - flick the turn stick twice quickly = turn exactly 90 degrees
    //
    //  A "flick" is a quick push and let-go (shorter than FLICK_MAX_SECONDS).
    //  Holding the stick longer is normal turning, so it never counts as a flick.
    //  Two flicks the SAME way, close together = snap turn that way.
    //  Double-flick again while turning = another 90 (so two double-flicks = 180!).
    //  Holding the turn stick (normal turning) cancels a snap turn.
    // =========================================================================
    private final com.qualcomm.robotcore.util.ElapsedTime flickClock = new com.qualcomm.robotcore.util.ElapsedTime();
    private boolean stickHeld = false;
    private int pressDirection = 0;          // +1 = right, -1 = left
    private double pressStartTime = 0;
    private int flickCount = 0;
    private int flickDirection = 0;
    private double lastFlickTime = -10;
    private double headingAtFirstFlick = 0;
    /** The heading we're snap-turning to (radians), or null = not snap-turning. */
    private Double snapTarget = null;
    private String speedMode = "normal";

    private void watchForDoubleFlick(double stickX) {
        double now = flickClock.seconds();

        // Stick just got PUSHED hard
        if (!stickHeld && Math.abs(stickX) > RobotConstants.FLICK_PUSH) {
            stickHeld = true;
            pressStartTime = now;
            pressDirection = stickX > 0 ? 1 : -1;
            boolean startingOver = flickCount == 0
                    || now - lastFlickTime > RobotConstants.DOUBLE_FLICK_SECONDS
                    || pressDirection != flickDirection;
            if (startingOver) {
                flickCount = 0;
                // Remember where we were facing BEFORE the flicks nudged us.
                // (If we're already snap-turning, add 90 more to THAT target instead.)
                headingAtFirstFlick = (snapTarget != null) ? snapTarget : robot.getPose().heading;
            }
        }

        // Stick is being HELD (normal turning) - that cancels a snap turn
        if (stickHeld && now - pressStartTime > RobotConstants.FLICK_MAX_SECONDS) {
            snapTarget = null;
            flickCount = 0;
        }

        // Stick just got LET GO
        if (stickHeld && Math.abs(stickX) < RobotConstants.FLICK_RELEASE) {
            stickHeld = false;
            boolean wasQuick = now - pressStartTime <= RobotConstants.FLICK_MAX_SECONDS;
            if (!wasQuick) return;   // that was normal turning, not a flick

            if (flickCount == 1 && pressDirection == flickDirection
                    && now - lastFlickTime <= RobotConstants.DOUBLE_FLICK_SECONDS) {
                // DOUBLE FLICK! Right flicks turn right (clockwise = smaller heading).
                double turnBy = Math.toRadians(RobotConstants.SNAP_TURN_DEGREES) * -pressDirection;
                snapTarget = MathUtil.wrapRadians(headingAtFirstFlick + turnBy);
                flickCount = 0;
            } else {
                flickCount = 1;
                flickDirection = pressDirection;
                lastFlickTime = now;
            }
        }
    }

    // =========================================================================
    //  HEADING LOCK - "drive straight"
    //
    //  When the driver lets go of the turn stick, we remember which way the robot
    //  faces and gently steer to KEEP facing that way. Bumps, wheel slip, and
    //  uneven motors can't slowly twist the robot off course anymore.
    //  Touch the turn stick and you're in full control again.
    // =========================================================================
    private Double holdHeading = null;
    private final com.qualcomm.robotcore.util.ElapsedTime sinceTurning = new com.qualcomm.robotcore.util.ElapsedTime();

    private double applyHeadingLock(double turnStick, double turn) {
        if (!RobotConstants.HEADING_LOCK_ENABLED) return turn;
        if (snapTarget != null) return turn;            // snap turn is in charge right now

        if (turnStick != 0) {                           // driver is turning by hand
            holdHeading = null;
            sinceTurning.reset();
            return turn;
        }
        // Just let go of the turn stick? Wait a moment for the robot to stop spinning,
        // THEN remember the heading (otherwise we'd snap back to where we let go).
        if (holdHeading == null) {
            boolean settled = sinceTurning.seconds() > RobotConstants.HEADING_LOCK_SETTLE_SECONDS
                    || Math.abs(robot.localizer.getTurnRateDegPerSec()) < 10;
            if (settled) holdHeading = robot.getPose().heading;
            return turn;
        }
        double error = MathUtil.wrapRadians(holdHeading - robot.getPose().heading);
        if (Math.abs(Math.toDegrees(error)) < 1.0) return 0;   // close enough - don't buzz
        return MathUtil.clamp(error * RobotConstants.HEADING_LOCK_KP,
                -RobotConstants.HEADING_LOCK_MAX_POWER, RobotConstants.HEADING_LOCK_MAX_POWER);
    }

    // =========================================================================
    //  SMOOTH ACCELERATION
    //  Power can only go UP by DRIVE_MAX_ACCEL per second (gentle start), but it
    //  can come DOWN faster (DRIVE_MAX_DECEL), so stopping still feels quick.
    // =========================================================================
    private double smoothForward = 0, smoothRight = 0;
    private final com.qualcomm.robotcore.util.ElapsedTime accelClock = new com.qualcomm.robotcore.util.ElapsedTime();

    private double rampToward(double current, double wanted, double dt) {
        boolean speedingUp = Math.abs(wanted) > Math.abs(current) && Math.signum(wanted) != -Math.signum(current);
        double maxChange = (speedingUp ? RobotConstants.DRIVE_MAX_ACCEL : RobotConstants.DRIVE_MAX_DECEL) * dt;
        return current + MathUtil.clamp(wanted - current, -maxChange, maxChange);
    }

    /**
     * SNAP TURN BUTTONS: press LEFT = turn exactly 90 degrees left, RIGHT = 90 degrees right.
     * Press again while turning to add another 90 (two presses = 180).
     * We turn from the heading we're HOLDING (if heading lock has one), so the robot
     * stays perfectly square instead of piling up small errors.
     */
    public void snapTurnButtons(boolean leftPressed, boolean rightPressed) {
        if (edges.justPressed("snapLeft", leftPressed)) startSnapTurn(+1);    // + = left (counter-clockwise)
        if (edges.justPressed("snapRight", rightPressed)) startSnapTurn(-1);  // - = right (clockwise)
    }

    private void startSnapTurn(int direction) {
        if (robot.isRoutineRunning() && robot.getRoutine().usesDrivetrain()) return;  // a routine is driving
        double base = (snapTarget != null) ? snapTarget
                : (holdHeading != null) ? holdHeading
                : robot.getPose().heading;
        snapTarget = MathUtil.wrapRadians(base + direction * Math.toRadians(RobotConstants.SNAP_TURN_DEGREES));
    }

    /** Press to make "stick forward" = the way the robot is facing right now. */
    public void resetHeadingButton(boolean pressed) {
        if (edges.justPressed("resetHeading", pressed)) {
            driverForwardHeading = robot.getPose().heading;
            rumble(200);
        }
    }

    /**
     * Press while the robot is pushed FLAT against a field wall.
     * Fixes the heading (and one position number) - see Localizer.squareToWall().
     */
    public void squareToWallButton(boolean pressed) {
        if (edges.justPressed("squareToWall", pressed)) {
            showNotice(robot.localizer.squareToWall());
            holdHeading = null;   // heading was just corrected - re-lock on the new value
            // Heading is correct again. If we know where we are on the field (Autonomous ran),
            // go back to the normal "stick forward" direction for our alliance.
            if (poseFromAuto) driverForwardHeading = robot.getAlliance().driverForwardRadians();
            rumble(300);
        }
    }

    /** Show a short message on the driver page for 4 seconds. */
    private void showNotice(String message) {
        noticeMessage = message;
        noticeTimer.reset();
    }

    /** Press to flip between the DRIVER page and the DEBUG page on the Driver Station. */
    public void debugPageButton(boolean pressed) {
        if (edges.justPressed("debugPage", pressed)) showDebugPage = !showDebugPage;
    }

    /** Press to switch between field-centric and robot-centric driving. */
    public void toggleFieldCentricButton(boolean pressed) {
        if (edges.justPressed("fieldCentric", pressed)) {
            fieldCentric = !fieldCentric;
        }
    }

    // =========================================================================
    //  INTAKE
    // =========================================================================

    /** Hold IN to grab balls, hold OUT to spit them out. Let go = stop. */
    public void intakeButtons(boolean inHeld, boolean outHeld) {
        if (routineUses(Part.INTAKE)) return;
        if (inHeld) robot.intake.in();
        else if (outHeld) robot.intake.out();
        else robot.intake.stop();
    }

    /**
     * HOLD to spin just the sweeper wheels inward (roller stays off).
     * Handy for nudging a ball off the wall. (The sweepers ALSO spin by themselves
     * whenever the intake runs.)
     */
    public void sweepButton(boolean held) {
        robot.intake.setSweepersOnly(held);
    }

    // =========================================================================
    //  SHOOTING
    // =========================================================================

    /** Press to turn the launcher wheel on or off. */
    public void launcherToggleButton(boolean pressed) {
        if (!edges.justPressed("launcherToggle", pressed)) return;
        if (routineUses(Part.SHOOTER)) return;
        if (RobotConstants.LAUNCHER_AUTO_SPIN_UP) {
            // With auto spin-up, this button switches between AUTO and OFF.
            launcherAuto = !launcherAuto;
            if (!launcherAuto) robot.launcherOff();
            showNotice(launcherAuto ? "Launcher: AUTO" : "Launcher: OFF (press again for AUTO)");
        } else {
            if (robot.launcher.isEnabled()) robot.launcherOff();
            else robot.launcherOn();
        }
    }

    // =========================================================================
    //  LAUNCHER AUTO SPIN-UP
    //  The flywheel takes about a second to get up to speed. Instead of making the
    //  driver remember to turn it on, it turns on BY ITSELF when we probably have
    //  balls (we just intook) or we can see our CELL - so it's already at speed
    //  when the driver wants to shoot. It turns off again when neither is true,
    //  to save battery.
    // =========================================================================
    private boolean launcherAuto = true;
    private final com.qualcomm.robotcore.util.ElapsedTime sinceIntake = new com.qualcomm.robotcore.util.ElapsedTime();
    private final com.qualcomm.robotcore.util.ElapsedTime sinceTargetSeen = new com.qualcomm.robotcore.util.ElapsedTime();
    private boolean everIntook = false, everSawTarget = false;

    private void updateLauncherAuto() {
        if (!RobotConstants.LAUNCHER_AUTO_SPIN_UP || !launcherAuto) return;
        if (routineUses(Part.SHOOTER)) return;   // a routine (Shoot All, Park...) is in charge
        Routine r = robot.getRoutine();
        if (r != null && r.wantsLauncherOn()) {  // e.g. Drive to Shooting Position
            if (!robot.launcher.isEnabled()) robot.launcherOn();
            return;
        }

        if (robot.intake.getState() == Intake.State.IN) { sinceIntake.reset(); everIntook = true; }
        if (robot.turretCamera != null && robot.turretCamera.hasTarget()) { sinceTargetSeen.reset(); everSawTarget = true; }

        boolean probablyHaveBalls = everIntook
                && sinceIntake.seconds() < RobotConstants.AUTO_SPIN_AFTER_INTAKE_SECONDS;
        boolean nearCell = everSawTarget
                && sinceTargetSeen.seconds() < RobotConstants.AUTO_SPIN_AFTER_TARGET_SECONDS;
        boolean wantOn = probablyHaveBalls || nearCell;

        if (wantOn && !robot.launcher.isEnabled()) robot.launcherOn();
        if (!wantOn && robot.launcher.isEnabled() && !shootHeld) robot.launcherOff();
    }

    private boolean shootHeld = false;

    /** HOLD to shoot. Balls only go when the launcher is at speed and aimed. */
    public void shootButton(boolean held) {
        shootHeld = held;
        if (routineUses(Part.SHOOTER)) return;
        robot.setFeeding(held);
    }

    /** HOLD to run the handoff backward (clears a jammed ball). */
    public void unjamButton(boolean held) {
        if (routineUses(Part.SHOOTER)) return;
        robot.setUnjam(held);
    }

    // =========================================================================
    //  TURRET
    // =========================================================================

    /** Turn the turret by hand with a stick. Touching it turns OFF auto-aim. (+ stick = right) */
    public void turretStick(double stickX) {
        double power = MathUtil.deadband(stickX, 0.15);
        if (power != 0) {
            robot.setAutoAim(false);
            robot.turret.setManualPower(-power * RobotConstants.TURRET_MANUAL_POWER); // turret + is LEFT
        } else if (!robot.isAutoAim() && robot.turret.getMode() == Turret.Mode.MANUAL) {
            robot.turret.setTargetAngle(robot.turret.getAngleDegrees());  // hold still where we stopped
        }
    }

    /** Turn the turret by hand with two buttons (good for a 1-driver setup). */
    public void turretButtons(boolean leftHeld, boolean rightHeld) {
        if (leftHeld) turretStick(-1);
        else if (rightHeld) turretStick(1);
        else turretStick(0);
    }

    /** Press to turn auto-aim back ON. */
    public void autoAimButton(boolean pressed) {
        if (edges.justPressed("autoAim", pressed)) {
            robot.setAutoAim(true);
        }
    }

    // =========================================================================
    //  AUTOMATIC ROUTINES (press once to start)
    // =========================================================================
    public void driveToShootingPositionButton(boolean pressed) {
        if (edges.justPressed("driveToShoot", pressed)) robot.startRoutine(new DriveToShootingPosition(robot));
    }

    public void intakeNearestPollenButton(boolean pressed) {
        if (edges.justPressed("intakeNearest", pressed)) robot.startRoutine(new IntakeNearestPollen(robot));
    }

    public void shootAllButton(boolean pressed) {
        if (edges.justPressed("shootAll", pressed)) robot.startRoutine(new ShootAllRoutine(robot));
    }

    public void parkButton(boolean pressed) {
        if (edges.justPressed("park", pressed)) robot.startRoutine(new ParkRoutine(robot));
    }

    /** Press to STOP any routine right now. */
    public void cancelButton(boolean pressed) {
        if (edges.justPressed("cancel", pressed)) {
            robot.cancelRoutine();
            robot.setFeeding(false);
        }
    }

    /**
     * Press to save the robot's current spot as the shooting spot for the
     * HIVE it's closest to. (Save once near each HIVE to set both spots!)
     * The spot is written to a file, so it's remembered match after match.
     */
    public void saveShootingSpotButton(boolean pressed) {
        if (edges.justPressed("saveSpot", pressed)) {
            StartSide side = robot.closestSide();
            SavedShootingSpots.save(side, robot.getPose(), robot.getAlliance());
            showNotice("Saved " + side + " shooting spot: " + robot.getPose());
            rumble(400);
        }
    }

    /** Press to drive to the shooting spot for the HIVE on the DRIVERS' LEFT. */
    public void driveToLeftHiveButton(boolean pressed) {
        if (edges.justPressed("driveLeftHive", pressed)) {
            robot.startRoutine(new DriveToShootingPosition(robot, sideOnDriversLeft()));
        }
    }

    /** Press to drive to the shooting spot for the HIVE on the DRIVERS' RIGHT. */
    public void driveToRightHiveButton(boolean pressed) {
        if (edges.justPressed("driveRightHive", pressed)) {
            StartSide left = sideOnDriversLeft();
            robot.startRoutine(new DriveToShootingPosition(robot,
                    left == StartSide.NEAR ? StartSide.FAR : StartSide.NEAR));
        }
    }

    /**
     * Red and blue drivers stand on OPPOSITE sides of the field, so the
     * audience-side HIVE is on the left for one alliance and on the right for the other.
     */
    private StartSide sideOnDriversLeft() {
        boolean audienceOnLeft = RobotConstants.RED_DRIVERS_HAVE_AUDIENCE_ON_LEFT;
        if (robot.getAlliance() == Alliance.BLUE) audienceOnLeft = !audienceOnLeft;
        return audienceOnLeft ? StartSide.NEAR : StartSide.FAR;
    }

    /** Press if the robot is lost: tells it "you are at the NEAR start spot right now". */
    public void resetPoseToStartButton(boolean pressed) {
        if (edges.justPressed("resetPose", pressed)) {
            robot.setPose(robot.getAlliance().fix(StartSide.NEAR.redStart()));
            rumble(400);
        }
    }

    // =========================================================================
    //  EVERY LOOP
    // =========================================================================

    /** Call this at the END of every loop. It makes the robot actually move, and updates the screen. */
    public void update() {
        updateLauncherAuto();
        robot.update();
        updateCycleTimer();

        // Rumble when a routine finishes, so drivers know without looking at the screen
        if (robot.getRoutinesFinished() != lastRoutinesFinished) {
            lastRoutinesFinished = robot.getRoutinesFinished();
            if (!robot.getLastEndMessage().isEmpty()) showNotice(robot.getLastEndMessage());
            rumble(250);
        }
        // Little buzz when we become ready to shoot - but only once it's been ready for a
        // moment (the "ready" signal can flicker on and off right at the edge), and never
        // more than once every 2 seconds.
        boolean ready = robot.isReadyToShoot();
        if (!ready) readyTimer.reset();
        boolean steadyReady = ready && readyTimer.seconds() > 0.25;
        if (steadyReady && !wasReady && readyBuzzTimer.seconds() > 2.0) {
            rumble(100);
            readyBuzzTimer.reset();
        }
        wasReady = steadyReady;
        // Long buzz if the IMU glitch guard caught something (a hard hit)
        if (robot.localizer.getImuGlitchCount() != lastGlitchCount) {
            lastGlitchCount = robot.localizer.getImuGlitchCount();
            rumble(800);
        }
        updateEndgameAlerts();

        if (matchStarted) {
            telemetry.addLine(timeLine());
            telemetry.addLine(Html.small(cycleLine()));
        }
        if (showDebugPage) {
            robot.addDebugPage(telemetry);
            telemetry.addLine(Html.escape("Drive mode: " + (fieldCentric ? "FIELD-centric" : "robot-centric")));
            for (StartSide side : StartSide.values()) {
                FieldPose spot = SavedShootingSpots.get(side, robot.getAlliance());
                telemetry.addLine(Html.escape("Saved " + side + " shooting spot: "
                        + (spot == null ? "none (using default)" : spot.toString())));
            }
            if (!noticeMessage.isEmpty()) telemetry.addLine(Html.escape("Last notice: " + noticeMessage));
        } else {
            robot.addDriverPage(telemetry);
            // Show a notice (Square to Wall result, saved spot...) for 4 seconds
            if (!noticeMessage.isEmpty() && noticeTimer.seconds() < 4) {
                boolean failed = noticeMessage.startsWith("NOT") || noticeMessage.contains("stopped")
                        || noticeMessage.startsWith("Gave up");
                telemetry.addLine(Html.bold(failed ? Html.ORANGE : Html.GREEN, noticeMessage));
            }
            if (!fieldCentric) telemetry.addLine(Html.labeled("Drive", Html.ORANGE, "ROBOT-centric"));
            if (RobotConstants.LAUNCHER_AUTO_SPIN_UP && !launcherAuto) {
                telemetry.addLine(Html.labeled("Launcher", Html.ORANGE, "OFF (auto spin-up paused)"));
            }
            if (!speedMode.equals("normal")) {
                telemetry.addLine(Html.labeled("Speed", speedMode.equals("TURBO") ? Html.ORANGE : Html.BLUE, speedMode));
            }
            if (snapTarget != null) telemetry.addLine(Html.labeled("Snap turn", Html.BLUE, "turning 90..."));
        }
        telemetry.update();
    }

    /** Call when the OpMode ends. */
    public void stop() {
        // NOTE: we do NOT save TeleOp's position for next time. Only Autonomous does that,
        // because only Autonomous starts from a spot we KNOW.
        robot.shutdown();
    }

    // ----- helpers -----
    private enum Part { INTAKE, SHOOTER }

    private boolean routineUses(Part part) {
        Routine r = robot.getRoutine();
        if (r == null) return false;
        return part == Part.INTAKE ? r.usesIntake() : r.usesShooter();
    }

    private void rumble(int milliseconds) {
        // Don't interrupt an endgame pattern that's still playing - those matter more!
        if (bigRumbleTimer.seconds() < 2.0 && endgameRumbled) return;
        // SAFETY: never send rumble commands faster than 4 per second. Flooding the
        // Driver Station with commands can make it freeze or restart.
        if (anyRumbleTimer.milliseconds() < 250) return;
        anyRumbleTimer.reset();
        if (rumblePad1 != null) rumblePad1.rumble(milliseconds);
        if (rumblePad2 != null) rumblePad2.rumble(milliseconds);
    }

    /** Play a custom rumble pattern on both drivers' gamepads. */
    private void rumblePattern(Gamepad.RumbleEffect effect) {
        if (!RobotConstants.ENDGAME_RUMBLE_ENABLED) return;
        if (rumblePad1 != null) rumblePad1.runRumbleEffect(effect);
        if (rumblePad2 != null) rumblePad2.runRumbleEffect(effect);
        bigRumbleTimer.reset();
    }

    /** Light up PS4/PS5-style gamepads in a color (other gamepads just ignore this). */
    private void setGamepadLights(double r, double g, double b) {
        if (rumblePad1 != null) rumblePad1.setLedColor(r, g, b, Gamepad.LED_DURATION_CONTINUOUS);
        if (rumblePad2 != null) rumblePad2.setLedColor(r, g, b, Gamepad.LED_DURATION_CONTINUOUS);
    }

    // =========================================================================
    //  CYCLE TIMER - how fast are our cycles? (Top teams track this like a sport stat!)
    //
    //  A "volley" = a group of shots close together. When no shot has happened for
    //  VOLLEY_GAP_SECONDS, the volley is over and one CYCLE is counted.
    //  Cycle time = from the end of the last volley (or the start of TeleOp)
    //  to the end of this one = collect + drive + aim + shoot.
    // =========================================================================
    private int cyclesDone = 0, ballsShot = 0, shotsAtLastCheck = 0;
    private boolean inVolley = false;
    private double lastShotTime = 0, lastVolleyEnd = 0;
    private double lastCycleSeconds = 0, bestCycleSeconds = 0, totalCycleSeconds = 0;

    private void updateCycleTimer() {
        if (!matchStarted) return;
        double now = matchTimer.seconds();
        int shots = robot.launcher.getShotsCounted();
        if (shots > shotsAtLastCheck) {
            ballsShot += shots - shotsAtLastCheck;
            lastShotTime = now;
            inVolley = true;
        }
        shotsAtLastCheck = shots;

        if (inVolley && now - lastShotTime > RobotConstants.VOLLEY_GAP_SECONDS) {
            inVolley = false;
            cyclesDone++;
            lastCycleSeconds = lastShotTime - lastVolleyEnd;
            totalCycleSeconds += lastCycleSeconds;
            if (cyclesDone == 1 || lastCycleSeconds < bestCycleSeconds) bestCycleSeconds = lastCycleSeconds;
            lastVolleyEnd = lastShotTime;
        }
    }

    /** "Cycles 3 | last 18.2 s | avg 19.5 s | best 16.1 s | balls 9" */
    private String cycleLine() {
        if (cyclesDone == 0) return "Cycles 0 | balls " + ballsShot;
        return String.format(java.util.Locale.US, "Cycles %d | last %.1f s | avg %.1f s | best %.1f s | balls %d",
                cyclesDone, lastCycleSeconds, totalCycleSeconds / cyclesDone, bestCycleSeconds, ballsShot);
    }

    /** Seconds left in TeleOp (2:00 match period). */
    public double timeLeft() {
        return RobotConstants.TELEOP_LENGTH_SECONDS - matchTimer.seconds();
    }

    /**
     * ENDGAME ALERTS - checked every loop. Each one fires only ONCE.
     *   ENDGAME_SECONDS left    -> "heartbeat" pattern + gamepad lights turn amber
     *   PARK_WARNING_SECONDS    -> long fading buzz + lights turn red ("go park!")
     *   last COUNTDOWN_SECONDS  -> one quick tap every second: 5, 4, 3, 2, 1
     *   0 seconds               -> two big thumps (match over)
     */
    private void updateEndgameAlerts() {
        if (!matchStarted) return;
        double left = timeLeft();

        if (!endgameRumbled && left <= RobotConstants.ENDGAME_SECONDS) {
            endgameRumbled = true;
            rumblePattern(RumblePatterns.endgameStart());
            setGamepadLights(1.0, 0.6, 0.0);   // amber
        }
        if (!parkRumbled && left <= RobotConstants.PARK_WARNING_SECONDS) {
            parkRumbled = true;
            rumblePattern(RumblePatterns.parkNow());
            setGamepadLights(1.0, 0.0, 0.0);   // red
        }
        // Countdown: Math.ceil turns 4.3 seconds left into "5", 3.9 into "4", etc.
        int secondsLeft = (int) Math.ceil(left);
        if (secondsLeft <= RobotConstants.COUNTDOWN_SECONDS && secondsLeft > 0
                && secondsLeft < lastCountdownSecond) {
            lastCountdownSecond = secondsLeft;
            rumblePattern(RumblePatterns.countdownTick());
        }
        if (!overRumbled && left <= 0) {
            overRumbled = true;
            rumblePattern(RumblePatterns.matchOver());
        }
    }

    /** "1:42 left" line for the driver page, colored by how much time is left. */
    private String timeLine() {
        double left = Math.max(0, timeLeft());
        int min = (int) left / 60;
        int sec = (int) left % 60;
        String clock = String.format(java.util.Locale.US, "%d:%02d", min, sec);
        if (left <= RobotConstants.PARK_WARNING_SECONDS) return Html.big(Html.RED, clock + "  PARK NOW!");
        if (left <= RobotConstants.ENDGAME_SECONDS) return Html.bold(Html.AMBER, clock + "  ENDGAME");
        return Html.labeled("Time", Html.GREEN, clock);
    }

    /** Field position where the robot is right now (for Blocks telemetry). */
    public FieldPose getPose() {
        return robot.getPose();
    }
}
