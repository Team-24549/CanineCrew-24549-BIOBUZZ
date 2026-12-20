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

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

import org.firstinspires.ftc.teamcode.util.FieldPose;

/**
 * ============================================================================
 *  ROBOT CONSTANTS  -  "The Settings Page" for our whole robot
 * ============================================================================
 *
 * Every number you might want to change lives HERE, in one place.
 * That way you never have to hunt through 20 files to change a speed.
 *
 * Anything marked  // TUNE ME  is a starting guess. Test it on the real
 * robot and change it until the robot behaves the way you want.
 *
 * New to these words (encoder, heading, RPM, kP...)? Open GLOSSARY.md in this folder!
 *
 * Units we use everywhere:
 *   - distance       = INCHES
 *   - angles         = DEGREES (unless the name says RADIANS; 360 degrees = 2 x PI radians)
 *   - motor power    = -1.0 (full backward) to +1.0 (full forward)
 *   - servo position = 0.0 to 1.0
 */
public class RobotConstants {

    // =========================================================================
    // 0. WHICH TEAM IS THIS? (shown on the Driver Station during INIT, so you
    //    can tell right away if the wrong team's code is on the robot)
    // =========================================================================
    public static final String TEAM_NAME = "Canine Crew";
    public static final int TEAM_NUMBER = 24549;
    /** "Canine Crew #24549" */
    public static String teamLabel() {
        return TEAM_NAME + " #" + TEAM_NUMBER;
    }

    /**
     * CODE VERSION - shown on the Driver Station during INIT.
     * Change this every time you send new code to the robot! Then one look at the
     * screen tells you whether the robot is REALLY running your newest code.
     */
    public static final String CODE_VERSION = "2026-12-16b (Driver 1 bumper snap turns)";

    /** "Canine Crew #24549 code - version 2026-12-15 (launcher reversed)" */
    public static String codeLabel() {
        return teamLabel() + " code - version " + CODE_VERSION;
    }

    // =========================================================================
    // 1. HARDWARE NAMES
    // These words must EXACTLY match the names in the Robot Configuration
    // on the Driver Station (capital letters matter!).
    // =========================================================================
    public static final String FRONT_LEFT_MOTOR  = "m.left.front";
    public static final String FRONT_RIGHT_MOTOR = "m.right.front";
    public static final String BACK_LEFT_MOTOR   = "m.left.back";
    public static final String BACK_RIGHT_MOTOR  = "m.right.back";
    public static final String LAUNCHER_MOTOR    = "m.launcher";
    public static final String TURRET_MOTOR      = "m.turret";
    public static final String INTAKE_MOTOR      = "m.intake";
    public static final String HANDOFF_MOTOR     = "m.handoff";
    public static final String LEFT_SWEEPER      = "left.intake";      // left sweeper wheel (continuous rotation servo)
    public static final String RIGHT_SWEEPER     = "right.intake";     // right sweeper wheel (continuous rotation servo)
    public static final String WEBCAM            = "PollenVision";     // the INTAKE webcam (Logitech C270, finds POLLEN)
    // The turret camera has the SAME name whether it's the webcam or the Limelight.
    // Just make sure only ONE device in the Robot Configuration uses this name.
    public static final String TURRET_WEBCAM     = "AprilTagVision";   // turret webcam (Logitech C920) until the Limelight arrives
    public static final String LIMELIGHT         = "AprilTagVision";
    public static final String IMU_NAME          = "imu";

    // Which way is the Control Hub mounted on the robot?
    // Look at the REV logo on the hub, and which way the USB ports point.
    public static RevHubOrientationOnRobot.LogoFacingDirection HUB_LOGO_DIRECTION =
            RevHubOrientationOnRobot.LogoFacingDirection.UP;          // TUNE ME
    public static RevHubOrientationOnRobot.UsbFacingDirection HUB_USB_DIRECTION =
            RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;      // TUNE ME

    // =========================================================================
    // 2. DRIVETRAIN  (4 x goBILDA Yellow Jacket 19.2:1 = 312 RPM)
    // =========================================================================
    // Which motors spin backwards? Usually the LEFT side is reversed on goBILDA robots.
    // Test with HardwareTest: every wheel should roll FORWARD on positive power.
    public static boolean FRONT_LEFT_REVERSED  = false;  // flipped after Hardware Test (was running backward)
    public static boolean BACK_LEFT_REVERSED   = true;   // TUNE ME
    public static boolean FRONT_RIGHT_REVERSED = true;   // flipped after Hardware Test (was running backward)
    public static boolean BACK_RIGHT_REVERSED  = false;  // TUNE ME

    public static double DRIVE_TICKS_PER_MOTOR_REV = 537.7;      // from goBILDA's website (19.2:1)
    public static double DRIVE_WHEEL_DIAMETER_INCHES = 4.094;    // goBILDA 104 mm mecanum wheel // TUNE ME if different
    public static double DRIVE_WHEEL_TURNS_PER_MOTOR_TURN = 1.0; // 1.0 = wheel mounted right on the motor

    /** Mecanum wheels slip a little when they strafe. This adds extra power when DRIVING sideways. */
    public static double STRAFE_POWER_BOOST = 1.1;        // TUNE ME
    /** Mecanum wheels slip when they strafe. This fixes the MEASURED sideways distance.
     *  How to tune: strafe exactly 48 inches, read "Pose" telemetry, then
     *  new value = old value x (48 / what telemetry said). */
    public static double ODOMETRY_STRAFE_SCALE = 0.87;    // TUNE ME
    /** Same idea for driving forward: drive exactly 48", fix with 48 / measured. */
    public static double ODOMETRY_FORWARD_SCALE = 1.0;    // TUNE ME

    // ----- Driving speeds (TeleOp) -----
    public static double NORMAL_SPEED = 0.75;             // no button held = 75% speed
    public static double SLOW_SPEED = 0.50;               // hold SLOW  = 50% speed (careful lining up)
    public static double TURBO_SPEED = 1.00;              // hold TURBO = 100% speed (crossing the field)

    // ----- Heading lock: hold the robot's heading when the turn stick is let go -----
    public static boolean HEADING_LOCK_ENABLED = true;
    public static double HEADING_LOCK_KP = 1.0;           // turn power per radian off   // TUNE ME (wobbly? lower)
    public static double HEADING_LOCK_MAX_POWER = 0.3;    // gentle - it's only small corrections
    /** After letting go of the turn stick, wait this long before locking (lets the spin stop). */
    public static double HEADING_LOCK_SETTLE_SECONDS = 0.25;

    // ----- Smooth acceleration -----
    /** Fastest drive power can INCREASE, per second. 4.0 = 0 to full speed in 1/4 second. */
    public static double DRIVE_MAX_ACCEL = 4.0;           // TUNE ME (robot tips or wheels spin? lower)
    /** Fastest drive power can DECREASE, per second (stopping is allowed to be quicker). */
    public static double DRIVE_MAX_DECEL = 8.0;

    // ----- Snap turn: flick the TURN stick twice quickly = turn exactly 90 degrees -----
    public static boolean SNAP_TURN_ENABLED = true;
    public static double SNAP_TURN_DEGREES = 90;
    /** A "flick" = stick pushed past this much... */
    public static double FLICK_PUSH = 0.7;
    /** ...and let go (back under this much)... */
    public static double FLICK_RELEASE = 0.3;
    /** ...within this many seconds. Holding longer is normal turning, not a flick. */
    public static double FLICK_MAX_SECONDS = 0.25;
    /** The second flick must come within this many seconds of the first one. */
    public static double DOUBLE_FLICK_SECONDS = 0.4;
    /** Fastest the robot spins during a snap turn. */
    public static double SNAP_TURN_MAX_POWER = 0.6;
    public static double TURN_SCALE = 0.8;                // turning is a little gentler than driving
    public static double STICK_DEADBAND = 0.05;           // ignore tiny stick wiggles
    /** If a driver pushes a drive stick past this much, any automatic routine stops. */
    public static double ROUTINE_CANCEL_STICK = 0.30;

    // "Drive to a spot" controller (used by autos, Park, Drive To Shooting Position)
    public static double DRIVE_KP = 0.045;                // power per inch away from the spot  // TUNE ME
    public static double TURN_KP = 1.2;                   // power per radian (about 57 deg) of wrong heading  // TUNE ME
    public static double AUTO_DRIVE_MAX_POWER = 0.70;
    public static double AUTO_TURN_MAX_POWER = 0.50;
    public static double AUTO_DRIVE_MIN_POWER = 0.08;     // less than this and the robot won't move
    public static double POSITION_TOLERANCE_INCHES = 1.5;
    public static double HEADING_TOLERANCE_DEGREES = 3.0;
    public static double DRIVE_TO_POSE_TIMEOUT_SECONDS = 6.0;

    // ----- HIVE keep-out zones (see PathPlanner) -----
    // Each HIVE stand is treated as a circle the robot must not drive into.
    // Only RED's two HIVEs are typed here; BLUE's are flipped automatically.
    // ALL FOUR HIVEs are avoided (the other alliance's stands are in the way too!).
    public static boolean AVOID_HIVES = true;
    /** Center of each red HIVE stand's base on the floor. MEASURE! */
    public static FieldPose RED_HIVE_AUDIENCE_CENTER = FieldPose.fromDegrees(-62, -56, 0); // TUNE ME (placeholder)
    public static FieldPose RED_HIVE_FAR_CENTER      = FieldPose.fromDegrees( 62, -56, 0); // TUNE ME (placeholder)
    /** Half the width of a HIVE stand's base (center to edge), in inches. MEASURE! */
    public static double HIVE_BASE_RADIUS_INCHES = 10.0;     // TUNE ME (placeholder)
    /** Extra space between the robot and a HIVE, because our position drifts a little. */
    public static double HIVE_SAFETY_MARGIN_INCHES = 4.0;    // TUNE ME (bigger = safer, but longer detours)
    /** How close we must get to a detour point before heading to the next point. */
    public static double DETOUR_POINT_TOLERANCE_INCHES = 5.0;
    public static int MAX_DETOURS = 3;

    // ----- Stall detection (see DriveToPoseRoutine) -----
    /** STALL DETECTION: if we're pushing but got less than STALL_PROGRESS_INCHES closer
     *  in STALL_SECONDS, something is blocking us (in ANY direction). Stop! */
    public static double STALL_SECONDS = 0.75;
    public static double STALL_PROGRESS_INCHES = 1.5;

    // ----- IMU glitch guard (see Localizer) -----
    /** If the heading jumps MORE than this in one loop... */
    public static double IMU_GLITCH_JUMP_DEGREES = 30;
    /** ...while the wheels turned LESS than this (inches), it's a glitch, not a real turn. */
    public static double IMU_GLITCH_WHEEL_TURN_INCHES = 1.0;

    // ----- Square to Wall (see Localizer) -----
    /** Robot size from its CENTER to its front/back bumper, and to its left/right side. MEASURE! */
    public static double ROBOT_HALF_LENGTH_INCHES = 9.0;   // TUNE ME
    public static double ROBOT_HALF_WIDTH_INCHES = 9.0;    // TUNE ME
    /** Distance from the center of the field to the INSIDE of a wall (about half of 141 in). */
    public static double FIELD_WALL_DISTANCE_INCHES = 70.5; // TUNE ME (measure your field)
    /** Only snap the heading if the robot is within this many degrees of square. */
    public static double WALL_SNAP_MAX_HEADING_ERROR_DEGREES = 25;
    /** Only fix position if the robot thinks it's within this many inches of touching the wall. */
    public static double WALL_SNAP_MAX_POSITION_ERROR_INCHES = 18;

    /** How many encoder ticks happen when a drive wheel rolls 1 inch. (Math, don't change.) */
    public static double driveTicksPerInch() {
        double wheelCircumference = Math.PI * DRIVE_WHEEL_DIAMETER_INCHES;
        return DRIVE_TICKS_PER_MOTOR_REV / (wheelCircumference * DRIVE_WHEEL_TURNS_PER_MOTOR_TURN);
    }

    // =========================================================================
    // 3. LAUNCHER  (Yellow Jacket 1:1 = 6000 RPM, 28 encoder ticks per turn)
    // =========================================================================
    public static boolean LAUNCHER_REVERSED = true;       // flipped after testing (was spinning backward). Must spin the way that throws OUT
    public static double LAUNCHER_TICKS_PER_REV = 28.0;
    public static double LAUNCHER_MAX_RPM = 6000.0;

    // PIDF = the 4 "knobs" the Control Hub uses to hold the wheel at an exact speed:
    //   P (Proportional) - push harder the farther we are from the target speed
    //   I (Integral)     - if we stay a little too slow for a while, slowly add more push
    //   D (Derivative)   - if the speed is changing fast, ease off so we don't overshoot
    //   F (Feedforward)  - our best starting guess of the power needed. Formula: 32767 / (max ticks per second)
    // Think of driving a car at exactly 30 mph: F is where you usually hold the pedal,
    // P is pressing harder when you notice you're slow, I fixes a hill that keeps slowing you.
    public static double LAUNCHER_P = 10.0;               // TUNE ME (bigger = recovers faster after a shot)
    public static double LAUNCHER_I = 3.0;                // TUNE ME
    public static double LAUNCHER_D = 0.0;
    public static double LAUNCHER_F = 32767.0 / (LAUNCHER_MAX_RPM / 60.0 * LAUNCHER_TICKS_PER_REV);

    public static double LAUNCHER_DEFAULT_RPM = 3600;     // used when we don't know the distance  // TUNE ME
    public static double LAUNCHER_READY_TOLERANCE_RPM = 100; // "close enough" to the target speed
    /** When a ball leaves, the wheel slows down. A drop this big means "a shot happened". */
    public static double LAUNCHER_SHOT_DIP_RPM = 250;     // TUNE ME with the LauncherTuner OpMode

    // Distance-to-speed table. Use the LauncherTuner OpMode to fill this in!
    // Slot 0 of each list goes together, slot 1 goes together, and so on.
    // Distance = from the turret camera to the CELL opening, in inches.
    // (Re-check this table after switching from the webcam to the Limelight!)
    public static double[] SHOT_DISTANCES_INCHES = {  30,   50,   70,   90,  110 }; // TUNE ME
    public static double[] SHOT_RPMS             = {3000, 3300, 3650, 4000, 4400 }; // TUNE ME

    // =========================================================================
    // 4. TURRET  (Yellow Jacket, gear ratio unknown -> run TurretCalibration!)
    // =========================================================================
    /** Positive power must turn the turret LEFT (counter-clockwise when you look down on the robot). */
    public static boolean TURRET_REVERSED = true;         // set from Turret Calibration (was turning the wrong way)
    /** Encoder ticks for 1 degree of turret turn. Find this with the TurretCalibration OpMode. */
    public static double TURRET_TICKS_PER_DEGREE = 3.9;   // measured with Turret Calibration
    // SOFT STOPS: the turret is never allowed past these angles (protects the wires).
    // IMPORTANT: these are only correct AFTER TURRET_TICKS_PER_DEGREE is calibrated,
    // and only if the turret points straight forward when the code starts.
    public static double TURRET_MIN_DEGREES = -90;        // furthest RIGHT it may turn
    public static double TURRET_MAX_DEGREES = 90;         // furthest LEFT it may turn
    /** Start slowing down this many degrees before a soft stop, so the turret doesn't coast past it. */
    public static double TURRET_SLOW_ZONE_DEGREES = 15;   // TUNE ME
    /** Fastest the turret may move inside the slow zone, right at the stop. */
    public static double TURRET_SLOW_ZONE_MIN_POWER = 0.1;
    // "K" just means "a tuning number". KP = the P number, KS = the "Static friction" number.
    public static double TURRET_KP = 0.02;                // power per degree we're off target  // TUNE ME
    public static double TURRET_KS = 0.04;                // tiny push to beat friction // TUNE ME
    /** KD = DAMPING. Power taken away for each degree/second the turret is already moving.
     *  Turret still overshoots and bounces? Raise this a little. Turret too slow/sluggish? Lower it. */
    public static double TURRET_KD = 0.0015;              // TUNE ME
    /** Helps the turret stay on target while the robot spins. Power per (degree/second) of robot spin. */
    public static double TURRET_ROBOT_SPIN_FF = 0.0;      // TUNE ME (try 0.002)
    public static double TURRET_MAX_POWER = 0.6;
    public static double TURRET_MANUAL_POWER = 0.4;
    public static double TURRET_AIM_TOLERANCE_DEGREES = 1.5;
    /** Lost sight of the CELL? Keep pointing where we last saw it for this long before giving up. */
    public static double TURRET_HOLD_AFTER_LOST_SECONDS = 1.0;
    /** When the camera can't see the CELL, point the turret where our field position SAYS it is?
     *  (Only used after an Autonomous, when we trust our position.) */
    public static boolean TURRET_USE_POSITION_GUESS = true;
    /** Is the turret camera mounted UPSIDE DOWN (or rotated 180 degrees)? Then left and right are swapped. */
    public static boolean TURRET_CAMERA_UPSIDE_DOWN = false;   // TUNE ME (check with Turret Aim Test)
    /** If shots always land a little left or right, nudge this. (+ = aim more LEFT) */
    public static double TURRET_AIM_OFFSET_DEGREES = 0.0; // TUNE ME

    // =========================================================================
    // 5. INTAKE  (Yellow Jacket 50.9:1 = 117 RPM) + 2 sweeper wheels
    // =========================================================================
    public static boolean INTAKE_REVERSED = true;         // flipped after Hardware Test. +power must pull balls IN
    public static double INTAKE_IN_POWER = 1.0;
    public static double INTAKE_OUT_POWER = -0.7;
    /** Is the intake (and webcam) on the FRONT of the robot? Set false if they are on the back. */
    public static boolean INTAKE_ON_FRONT = true;         // TUNE ME

    // Sweeper WHEELS (continuous rotation servos, one on each side of the intake).
    // +power must spin each wheel TOWARD THE CENTER of the robot. Check with Hardware Test!
    // They're mirror images, so usually ONE of them needs to be reversed.
    public static boolean LEFT_SWEEPER_REVERSED  = false;  // TUNE ME
    public static boolean RIGHT_SWEEPER_REVERSED = true;   // TUNE ME
    public static double SWEEPER_IN_POWER  = 1.0;          // spin toward the center while intaking
    public static double SWEEPER_OUT_POWER = -0.7;         // spin outward while spitting balls out

    // =========================================================================
    // 6. HANDOFF  (moves balls from the intake up into the launcher)
    // =========================================================================
    public static boolean HANDOFF_REVERSED = false;       // TUNE ME: +power must push balls toward launcher
    public static double HANDOFF_FEED_POWER = 1.0;
    public static double HANDOFF_REVERSE_POWER = -0.5;
    /** Also run the intake while shooting, to push the next ball along. */
    public static boolean INTAKE_HELPS_FEED = true;
    // ----- Launcher auto spin-up (TeleOp) -----
    /** Spin the launcher up BY ITSELF when we probably have balls or can see our CELL? */
    public static boolean LAUNCHER_AUTO_SPIN_UP = true;
    /** Keep spinning this long after the intake last ran (we probably picked up balls). */
    public static double AUTO_SPIN_AFTER_INTAKE_SECONDS = 8.0;   // TUNE ME
    /** Keep spinning this long after we last saw our CELL. */
    public static double AUTO_SPIN_AFTER_TARGET_SECONDS = 3.0;
    /** Cycle timer: shots this far apart count as separate volleys. */
    public static double VOLLEY_GAP_SECONDS = 2.0;

    /** Backup plan if the shot detector misses shots: assume each ball takes this long. */
    public static double FEED_SECONDS_PER_BALL = 0.6;     // TUNE ME
    /** If the turret can't find the target, shoot anyway after this long. */
    public static double AIM_GIVE_UP_SECONDS = 1.5;

    // =========================================================================
    // 6b. WHICH CAMERA IS ON THE TURRET?
    //     WEBCAM    = a regular USB webcam (use this until the Limelight arrives)
    //     LIMELIGHT = the Limelight 3A
    //     Change this ONE line to switch. Everything else works the same.
    // =========================================================================
    public enum TurretCameraType { WEBCAM, LIMELIGHT }
    public static TurretCameraType TURRET_CAMERA = TurretCameraType.LIMELIGHT;  // switched 2026-12-16: Limelight installed

    // Turret WEBCAM settings (ignored when using the Limelight)
    /** Size of the BLACK square of each AprilTag (edge to edge), in inches. MEASURE the field tags! */
    public static double TAG_SIZE_INCHES = 4.0;              // TUNE ME (check the game manual / measure)
    /** 640 x 480 works well: the SDK knows the lens details ("calibration") for common webcams at this size. */
    public static int TURRET_WEBCAM_WIDTH = 640;
    public static int TURRET_WEBCAM_HEIGHT = 480;
    /**
     * CAMERA CALIBRATION ("lens intrinsics") for the turret webcam. These 4 numbers describe the
     * camera's lens, so the SDK can measure distances accurately.
     *   - Webcams the SDK already knows (Logitech C270/C310/C920, Microsoft LifeCam HD-3000,
     *     goBILDA USB camera) at 640 x 480: leave these at 0 - the SDK fills them in.
     *   - Any other webcam: you'll see "User did not provide a camera calibration".
     *     Calibrate it (see README), then type the 4 numbers here.
     * All 0 = "not provided".
     */
    // Our turret webcam is a LOGITECH C920. These numbers come from FIRST's own C920 calibration
    // (made by Robert Atkinson with 3DF Zephyr). The SDK only recognizes OLDER C920s by itself;
    // newer C920s report a different USB ID, so we type the numbers in here instead.
    // (ONLY correct at 640 x 480! Change the resolution and these must change too.)
    public static double TURRET_WEBCAM_FX = 622.001;  // focal length, x (pixels) - Logitech C920 at 640 x 480
    public static double TURRET_WEBCAM_FY = 622.001;  // focal length, y (pixels) - Logitech C920 at 640 x 480
    public static double TURRET_WEBCAM_CX = 319.803;  // center of the picture, x (pixels) - Logitech C920
    public static double TURRET_WEBCAM_CY = 241.251;  // center of the picture, y (pixels) - Logitech C920
    /**
     * No measured calibration yet? ESTIMATE one from the webcam's horizontal field of view
     * (how wide it sees, in degrees - look up your webcam's spec sheet). This also makes the
     * "User did not provide a camera calibration" warning go away.
     * Note: spec sheets often list the DIAGONAL view. Horizontal is a bit smaller
     * (for a normal 4:3 picture, horizontal is about 0.8 x diagonal).
     */
    // (Only used if the 4 numbers above are 0. We have real C920 numbers, so this is just a backup.)
    public static boolean TURRET_WEBCAM_ESTIMATE_FROM_FOV = true;
    public static double TURRET_WEBCAM_HFOV_DEGREES = 60;  // TUNE ME (set to YOUR webcam's horizontal view)

    /** Shrinks the picture before looking for tags. 1 = sees farthest but slowest, 3 = fastest but shorter range. */
    /** How old the turret webcam's pictures are when we use them (milliseconds). Webcams are usually
     *  60-150. Turret overshoots then swings back? Raise this. Turret stops SHORT of the target? Lower it. */
    public static double TURRET_WEBCAM_LATENCY_MS = 100;    // TUNE ME
    public static double TURRET_WEBCAM_DECIMATION = 2;       // TUNE ME (raise if aiming is laggy, lower if far tags are missed)

    // =========================================================================
    // 7. TURRET CAMERA + APRILTAGS  (Limelight OR webcam, looks at the CELL AprilTags)
    //
    //   Each CELL has a row of 4 AprilTags under it:
    //     30-33 = red  CELL, far side (away from audience)
    //     34-37 = red  CELL, audience side
    //     38-41 = blue CELL, audience side
    //     42-45 = blue CELL, far side
    //
    //   IMPORTANT: The HIVE tips over during the match, so the tags MOVE.
    //   That means we use the turret camera to AIM and MEASURE DISTANCE only,
    //   never to figure out where the robot is on the field.
    // =========================================================================
    public static int LIMELIGHT_APRILTAG_PIPELINE = 0;    // (Limelight only)
    public static double LIMELIGHT_MAX_AGE_MS = 100;      // (Limelight only) ignore pictures older than this
    public static final int FIRST_CELL_TAG_ID = 30;       // the lowest tag number this season
    public static final int TAGS_PER_CELL = 4;
    /** The first tag ID of a CELL. cell 0 -> 30, cell 1 -> 34, cell 2 -> 38, cell 3 -> 42 */
    public static int FIRST_CELL_TAG_ID_FOR(int cellIndex) {
        return FIRST_CELL_TAG_ID + cellIndex * TAGS_PER_CELL;
    }
    /** Distance between the CENTERS of two neighbor tags in a row (inches). Measure the field! */
    public static double TAG_SPACING_INCHES = 6.0;        // TUNE ME
    /** Looking at a CELL, do the tag numbers go UP from left to right? (30,31,32,33 left->right) */
    public static boolean TAG_IDS_INCREASE_LEFT_TO_RIGHT = true; // TUNE ME
    /** Skip CELLs that are upside down (they can't be scored). Uses the tag's tilt (roll). */
    public static boolean SKIP_UPSIDE_DOWN_CELLS = true;
    /** A tag tilted more than this is "upside down". */
    public static double UPSIDE_DOWN_ROLL_DEGREES = 90;
    /** The CELL opening is above the tags. The launcher table handles height, so this is just for display. */
    public static double CAMERA_HEIGHT_INCHES = 14.0;     // TUNE ME (only used for telemetry)

    // =========================================================================
    // 8. WEBCAM  (on the intake, finds yellow POLLEN)
    // =========================================================================
    public static int CAMERA_WIDTH = 320;                 // smaller picture = faster
    public static int CAMERA_HEIGHT = 240;
    // ----- Seeing POLLEN -----
    public static double POLLEN_MIN_AREA = 120;           // ignore tiny yellow specks (pixels)   // TUNE ME
    public static double POLLEN_MIN_CIRCULARITY = 0.45;   // 1.0 = perfect circle. Lower = accepts half-hidden balls. // TUNE ME
    /** Only look at the bottom part of the picture? 0.0 = whole picture, 0.2 = skip the top 20%. */
    public static double POLLEN_IGNORE_TOP_FRACTION = 0.2; // skips balls outside the field     // TUNE ME
    /** Is the intake webcam mounted UPSIDE DOWN? Then left and right are swapped. */
    public static boolean POLLEN_CAMERA_UPSIDE_DOWN = false; // TUNE ME (check with Pollen Camera Test)
    /** Where in the picture (x, pixels) a ball is when it's lined up with the MIDDLE of the intake.
     *  The picture is 320 wide, so 160 = center. If the camera is off to one side, change this. */
    public static double POLLEN_TARGET_X_PIXELS = 160;    // TUNE ME (Pollen Camera Test shows it)

    // The yellow color the camera looks for. false = use the SDK's built-in YELLOW.
    // true = use OUR numbers below (in "YCrCb" color - Y = brightness, Cr = redness, Cb = blueness).
    // Use this if the camera misses POLLEN under your lights, or sees yellow where there isn't any.
    public static boolean POLLEN_USE_CUSTOM_COLOR = false;
    public static double[] POLLEN_YCRCB_MIN = { 32, 128,   0};   // TUNE ME (starting values)
    public static double[] POLLEN_YCRCB_MAX = {255, 170, 120};   // TUNE ME

    // ----- Driving to POLLEN -----
    public static double POLLEN_STEER_KP = 0.0025;        // turn power per pixel off-center (was too twitchy at 0.006) // TUNE ME
    public static double POLLEN_MAX_TURN = 0.30;          // never turn harder than this while chasing a ball
    public static double POLLEN_STEER_DEADBAND_PIXELS = 8; // "close enough to centered" - stops tiny wiggles
    /** Smoothing: 0.0-1.0. Lower = smoother but slower to react. Removes jitter from a shaky camera picture. */
    public static double POLLEN_SMOOTHING = 0.35;
    /** Biggest change in drive power allowed per loop (stops jerky starts and stops). */
    public static double POLLEN_MAX_POWER_CHANGE = 0.06;
    public static double POLLEN_APPROACH_POWER = 0.55;    // drive speed toward a ball (was 0.35)  // TUNE ME
    public static double POLLEN_SEARCH_TURN_POWER = 0.20;
    public static double POLLEN_SEARCH_SECONDS = 2.0;     // spin and look this long before giving up
    /** How long a ball can disappear from the picture before we count it as "lost". */
    public static double POLLEN_LOST_SECONDS = 0.3;
    /** When a ball looks this big (circle radius in pixels), it's almost inside the intake. */
    public static double POLLEN_CLOSE_RADIUS_PIXELS = 55; // TUNE ME
    public static double POLLEN_SWALLOW_SECONDS = 0.6;    // keep driving a little to gulp it in
    public static double POLLEN_ROUTINE_TIMEOUT = 5.0;

    // =========================================================================
    // 9. FIELD POSITIONS  (type in the RED ones. BLUE is copied & flipped for you.)
    //
    //   Our map (looking down at the field, audience at the bottom):
    //
    //                 FAR WALL (away from audience)
    //            +---------------------------------+
    //            |              +X                 |
    //            |               ^                 |
    //            |               |                 |
    //            |     +Y <---(0,0)                |
    //            |                                 |
    //            +---------------------------------+
    //                        AUDIENCE
    //
    //   (0,0) = center of the field.  +X = away from audience.  +Y = to the LEFT.
    //   Heading: 0 deg = facing away from the audience, 90 deg = facing left.
    //
    //   HOW TO FIND REAL NUMBERS: run the PositionFinder OpMode, push the robot
    //   to the spot by hand, read "Pose" on the Driver Station, type it here.
    // =========================================================================
    // "NEAR" = we start on the AUDIENCE side.  "FAR" = we start on the far side.
    public static FieldPose RED_NEAR_START  = FieldPose.fromDegrees(-62, -14,   0);  // TUNE ME
    public static FieldPose RED_NEAR_SHOOT  = FieldPose.fromDegrees(-36, -24,   0);  // TUNE ME
    public static FieldPose RED_NEAR_PICKUP = FieldPose.fromDegrees(-12, -46, -90);  // TUNE ME (look for POLLEN here)
    public static FieldPose RED_NEAR_PARK   = FieldPose.fromDegrees(-24, -60,   0);  // TUNE ME

    public static FieldPose RED_FAR_START   = FieldPose.fromDegrees( 62, -14, 180);  // TUNE ME
    public static FieldPose RED_FAR_SHOOT   = FieldPose.fromDegrees( 36, -24, 180);  // TUNE ME
    public static FieldPose RED_FAR_PICKUP  = FieldPose.fromDegrees( 12, -46, -90);  // TUNE ME
    public static FieldPose RED_FAR_PARK    = FieldPose.fromDegrees( 24, -60, 180);  // TUNE ME

    /** Rough spots of the red CELL openings. Only used to point the turret BEFORE the turret camera sees tags. */
    public static FieldPose RED_CELL_AUDIENCE = FieldPose.fromDegrees(-70, -48, 0);  // TUNE ME
    public static FieldPose RED_CELL_FAR      = FieldPose.fromDegrees( 70, -48, 0);  // TUNE ME

    /** Is the BLUE half a mirror of the RED half across the X axis? (y flips to -y)
     *  If the field is mirrored the other way, set this false (then x flips to -x). */
    public static boolean BLUE_MIRRORS_ACROSS_X_AXIS = true; // TUNE ME

    /** Keep the drivers' saved shooting spots in a file, so they last from match to match
     *  (even after turning the robot off)? false = forget them when the robot restarts. */
    public static boolean REMEMBER_SHOOTING_SPOTS_BETWEEN_MATCHES = true;

    /** Standing in the RED drivers' spot, is the audience on your LEFT?
     *  (Used by the "drive to LEFT HIVE / RIGHT HIVE" buttons. Blue is flipped automatically.) */
    public static boolean RED_DRIVERS_HAVE_AUDIENCE_ON_LEFT = true; // TUNE ME (stand there and check!)

    /**
     * FIELD-centric: stick forward = away from the drivers, no matter which way the robot faces.
     * ROBOT-centric: stick forward = the way the ROBOT faces (like driving an RC car from behind).
     * Drivers can switch during TeleOp with the toggleFieldCentricButton block.
     */
    public static boolean FIELD_CENTRIC_BY_DEFAULT = true;

    /** For field-centric driving AFTER an Autonomous: which way (field heading) is "stick forward" for RED drivers?
     *  (Without an Autonomous, "forward" is simply the way the robot faces when PLAY is pressed.)
     *  Red drivers stand on the red side, so "forward" usually points toward +Y (90). */
    public static double RED_DRIVER_FORWARD_DEGREES = 90;  // TUNE ME

    // =========================================================================
    // 10. TELEOP CLOCK + ENDGAME RUMBLE
    //     The clock starts when drivers press PLAY on TeleOp.
    //     Check the game manual for how long ENDGAME is this season!
    // =========================================================================
    public static boolean ENDGAME_RUMBLE_ENABLED = true;
    public static double TELEOP_LENGTH_SECONDS = 120;  // 2:00
    public static double ENDGAME_SECONDS = 30;         // TUNE ME (check the manual)
    public static double PARK_WARNING_SECONDS = 15;    // TUNE ME (how long does Park take us + a little extra?)
    public static int COUNTDOWN_SECONDS = 5;           // tap every second for the last 5 seconds

    // =========================================================================
    // 11. AUTONOMOUS PLAN
    // =========================================================================
    public static int PRELOAD_COUNT = 3;                  // balls the robot starts holding  // TUNE ME (check the manual!)
    public static int AUTO_CYCLES = 1;                    // trips to collect more POLLEN     // TUNE ME
    public static int BALLS_PER_CYCLE = 3;
    public static double AUTO_LENGTH_SECONDS = 30.0;
    public static double PARK_TIME_RESERVE_SECONDS = 4.0; // always save this much time to park
    public static double CYCLE_TIME_NEEDED_SECONDS = 9.0; // don't start a new cycle with less than this left
    public static double MAX_START_DELAY_SECONDS = 10.0;  // drivers can pick a wait (to stay out of a partner's way)
}
