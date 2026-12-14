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
    /** The field heading that "stick forward" points to. Reset Heading changes this. */
    private double driverForwardHeading;
    private int lastRoutinesFinished = 0;
    private boolean wasReady = false;
    private Gamepad rumblePad1 = null, rumblePad2 = null;
    private int lastGlitchCount = 0;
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

        // Did Autonomous just run? Then we already know where we are!
        if (PoseStorage.lastPose != null) {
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
        robot.setPoseTrusted(PoseStorage.lastPose != null);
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
        if (PoseStorage.lastPose != null) return robot.getAlliance().driverForwardRadians();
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
        telemetry.addLine(Html.big(red ? Html.RED : Html.BLUE, robot.getAlliance() + " ALLIANCE"));
        telemetry.addLine("Press X = BLUE, B = RED");
        telemetry.addLine(PoseStorage.lastPose != null
                ? Html.labeled("Position", Html.GREEN, "from Autonomous")
                : Html.labeled("Position", Html.ORANGE, "GUESSED (no auto ran) - assuming near start spot"));
        telemetry.addLine(Html.small("Start pose " + robot.getPose()));
        telemetry.update();
    }

    private void setAlliance(Alliance alliance) {
        if (alliance == robot.getAlliance()) return;
        robot.setAlliance(alliance);
        PoseStorage.lastAlliance = alliance;
        if (PoseStorage.lastPose == null) robot.setPose(alliance.fix(StartSide.NEAR.redStart()));
        driverForwardHeading = startingForwardHeading();
    }

    /** Call once when PLAY is pressed. */
    public void start() {
        robot.setAutoAim(true);
        // No Autonomous? "Forward" = the way the robot faces right when PLAY is pressed.
        if (PoseStorage.lastPose == null) driverForwardHeading = robot.getPose().heading;
        matchTimer.reset();       // TeleOp clock starts NOW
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
                return;  // let the routine drive
            }
        }

        double scale = slowButton ? RobotConstants.SLOW_MODE_SCALE : 1.0;
        forward *= scale;
        right *= scale;
        double turn = -turnRight * scale * RobotConstants.TURN_SCALE;  // our "turn" is + for LEFT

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
            // Heading is correct again. If we know where we are on the field (Autonomous ran),
            // go back to the normal "stick forward" direction for our alliance.
            if (PoseStorage.lastPose != null) driverForwardHeading = robot.getAlliance().driverForwardRadians();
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
        if (robot.launcher.isEnabled()) robot.launcherOff();
        else robot.launcherOn();
    }

    /** HOLD to shoot. Balls only go when the launcher is at speed and aimed. */
    public void shootButton(boolean held) {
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
        robot.update();

        // Rumble when a routine finishes, so drivers know without looking at the screen
        if (robot.getRoutinesFinished() != lastRoutinesFinished) {
            lastRoutinesFinished = robot.getRoutinesFinished();
            if (!robot.getLastEndMessage().isEmpty()) showNotice(robot.getLastEndMessage());
            rumble(250);
        }
        // Little buzz when we become ready to shoot
        boolean ready = robot.isReadyToShoot();
        if (ready && !wasReady) rumble(100);
        wasReady = ready;
        // Long buzz if the IMU glitch guard caught something (a hard hit)
        if (robot.localizer.getImuGlitchCount() != lastGlitchCount) {
            lastGlitchCount = robot.localizer.getImuGlitchCount();
            rumble(800);
        }
        updateEndgameAlerts();

        if (matchStarted) telemetry.addLine(timeLine());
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
        }
        telemetry.update();
    }

    /** Call when the OpMode ends. Saves our position for next time. */
    public void stop() {
        PoseStorage.lastPose = robot.getPose();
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
