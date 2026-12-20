/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.Locale;

/**
 * ============================================================================
 *  LOCALIZER - "Where am I on the field?"
 * ============================================================================
 *
 * Our robot has NO odometry pods (special unpowered tracking wheels), so we
 * use two things instead:
 *
 *   1. The IMU (a gyro inside the Control Hub) tells us which way we FACE.
 *      It is very accurate.
 *
 *   2. The encoders on the 4 drive motors tell us how far the wheels rolled.
 *      From that we figure out how far we MOVED. This is called "dead reckoning",
 *      the same way sailors navigated before GPS.
 *
 * WARNING: Mecanum wheels slip, and robots bump into each other.
 * So our position slowly gets less accurate during a match ("drift").
 * Adding odometry pods (like a goBILDA Pinpoint) would fix this a lot!
 *
 * TWO SAFETY FEATURES (see the bottom of this file):
 *   - IMU GLITCH GUARD: if a hard hit makes the IMU restart, we notice and ignore the jump.
 *   - SQUARE TO WALL: push the robot flat on a wall, press a button, and the
 *     heading (and one position number) snap back to the right values.
 *
 * We do NOT use the turret camera for position this season, because the
 * AprilTags are on the HIVE, which tips over and moves during the match.
 */
public class Localizer {
    private final Drivetrain drivetrain;
    private final IMU imu;

    private double x = 0, y = 0;      // inches
    private double headingOffset = 0; // radians we add to the IMU reading
    private double heading = 0;       // radians, after adding the offset
    private double turnRateDegPerSec = 0;

    private int lastFL, lastFR, lastBL, lastBR;
    private boolean firstUpdate = true;
    private int imuGlitchCount = 0;

    public Localizer(HardwareMap hardwareMap, Drivetrain drivetrain) {
        this.drivetrain = drivetrain;
        imu = hardwareMap.get(IMU.class, RobotConstants.IMU_NAME);
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RobotConstants.HUB_LOGO_DIRECTION, RobotConstants.HUB_USB_DIRECTION)));
    }

    /** Tell the robot exactly where it is (used at the start of Autonomous and TeleOp). */
    public void setPose(FieldPose pose) {
        x = pose.x;
        y = pose.y;
        // The IMU keeps its own count. We save the DIFFERENCE so that
        // IMU reading + offset = the heading we want.
        headingOffset = pose.heading - readImuRadians();
        heading = pose.heading;
        firstUpdate = true;
    }

    public FieldPose getPose() {
        return new FieldPose(x, y, heading);
    }

    public double getHeadingRadians() {
        return heading;
    }

    /** How fast the robot is spinning (degrees per second, + = counter-clockwise). */
    public double getTurnRateDegPerSec() {
        return turnRateDegPerSec;
    }

    private double readImuRadians() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    /** How many times the glitch guard caught a bad IMU jump this OpMode. */
    public int getImuGlitchCount() {
        return imuGlitchCount;
    }

    /** Call this EVERY loop. It adds up how far we moved since last time. */
    public void update() {
        int fl = drivetrain.frontLeftTicks();
        int fr = drivetrain.frontRightTicks();
        int bl = drivetrain.backLeftTicks();
        int br = drivetrain.backRightTicks();

        double oldHeading = heading;
        double imuReading = readImuRadians();
        // SAFETY: a glitching IMU can send "NaN" (Not a Number). Math with NaN turns every
        // number it touches into NaN - including motor powers! So we ignore bad readings.
        if (Double.isNaN(imuReading) || Double.isInfinite(imuReading)) {
            imuReading = heading - headingOffset;   // pretend we didn't turn this loop
            imuGlitchCount++;
        }
        double newHeading = MathUtil.wrapRadians(imuReading + headingOffset);
        double rate = imu.getRobotAngularVelocity(AngleUnit.DEGREES).zRotationRate;
        turnRateDegPerSec = (Double.isNaN(rate) || Double.isInfinite(rate)) ? 0 : rate;

        if (firstUpdate) {
            // First time: just remember the encoder counts, nothing to add yet.
            lastFL = fl; lastFR = fr; lastBL = bl; lastBR = br;
            heading = newHeading;
            firstUpdate = false;
            return;
        }

        // How many inches did each wheel roll since the last loop?
        double ticksPerInch = RobotConstants.driveTicksPerInch();
        double dFL = (fl - lastFL) / ticksPerInch;
        double dFR = (fr - lastFR) / ticksPerInch;
        double dBL = (bl - lastBL) / ticksPerInch;
        double dBR = (br - lastBR) / ticksPerInch;
        lastFL = fl; lastFR = fr; lastBL = bl; lastBR = br;

        // ---------------- IMU GLITCH GUARD ----------------
        // A hard hit can make the Control Hub "brown out" (lose power for a split second).
        // When that happens the IMU restarts and suddenly says "heading = 0"!
        // A real robot can't spin 30+ degrees in 1/50th of a second... especially if
        // the wheels didn't turn. So if the IMU jumps but the wheels say "we didn't turn",
        // we ignore the jump and keep our old heading.
        double jumpDegrees = Math.toDegrees(MathUtil.wrapRadians(newHeading - oldHeading));
        // Right wheels forward + left wheels backward = turning. This measures that (inches).
        double wheelTurnInches = (-dFL + dFR - dBL + dBR) / 4.0;
        if (Math.abs(jumpDegrees) > RobotConstants.IMU_GLITCH_JUMP_DEGREES
                && Math.abs(wheelTurnInches) < RobotConstants.IMU_GLITCH_WHEEL_TURN_INCHES) {
            // Shift our offset by the same jump, so heading stays where it was.
            headingOffset -= Math.toRadians(jumpDegrees);
            newHeading = oldHeading;
            turnRateDegPerSec = 0;
            imuGlitchCount++;
        }
        heading = newHeading;

        // Mecanum math, backwards: from wheel movement -> robot movement.
        // (Turning cancels out here because left and right wheels go opposite ways.)
        double forward = (dFL + dFR + dBL + dBR) / 4.0 * RobotConstants.ODOMETRY_FORWARD_SCALE;
        double left = (-dFL + dFR + dBL - dBR) / 4.0 * RobotConstants.ODOMETRY_STRAFE_SCALE;

        // Turn "robot forward/left" into "field X/Y" using the average heading during this loop.
        double avgHeading = oldHeading + MathUtil.wrapRadians(heading - oldHeading) / 2.0;
        double cos = Math.cos(avgHeading);
        double sin = Math.sin(avgHeading);
        x += forward * cos - left * sin;
        y += forward * sin + left * cos;
    }

    /**
     * ================ SQUARE TO WALL ================
     * The driver pushes the robot FLAT against a field wall, then presses the button.
     *
     * 1. HEADING: if the robot is flat on a wall, it must be facing exactly
     *    0, 90, 180, or -90 degrees. So we round our heading to the closest one.
     * 2. POSITION: we know exactly where the walls are! So we fix the ONE
     *    coordinate that points at the wall (x for the far/audience walls,
     *    y for the side walls). The other coordinate can't be fixed this way.
     *
     * @return a short message for the Driver Station saying what got fixed
     */
    public String squareToWall() {
        // ----- 1. Heading -----
        double headingDeg = Math.toDegrees(heading);
        double squareDeg = Math.round(headingDeg / 90.0) * 90.0;  // closest multiple of 90
        double offBy = MathUtil.wrapDegrees(headingDeg - squareDeg);
        if (Math.abs(offBy) > RobotConstants.WALL_SNAP_MAX_HEADING_ERROR_DEGREES) {
            return String.format(Locale.US, "NOT fixed: heading is %.0f deg off square. Push flatter on the wall.", offBy);
        }
        double newHeading = Math.toRadians(squareDeg);
        headingOffset += MathUtil.wrapRadians(newHeading - heading);
        heading = MathUtil.wrapRadians(newHeading);

        // ----- 2. Position: which wall are we closest to? -----
        double wall = RobotConstants.FIELD_WALL_DISTANCE_INCHES;
        double toPlusX = wall - x, toMinusX = x + wall, toPlusY = wall - y, toMinusY = y + wall;
        double closest = Math.min(Math.min(toPlusX, toMinusX), Math.min(toPlusY, toMinusY));

        double biggestHalf = Math.max(RobotConstants.ROBOT_HALF_LENGTH_INCHES, RobotConstants.ROBOT_HALF_WIDTH_INCHES);
        if (closest > biggestHalf + RobotConstants.WALL_SNAP_MAX_POSITION_ERROR_INCHES) {
            return String.format(Locale.US, "Heading fixed (%.0f deg). Robot thinks it's %.0f in from a wall, too far to fix position.",
                    squareDeg, closest);
        }

        // Which way is that wall (field direction), and which side of the robot is touching it?
        double wallDirectionDeg;
        if (closest == toPlusX) wallDirectionDeg = 0;
        else if (closest == toMinusX) wallDirectionDeg = 180;
        else if (closest == toPlusY) wallDirectionDeg = 90;
        else wallDirectionDeg = -90;

        // Wall in front of or behind the robot -> half its LENGTH from center to wall.
        // Wall to the left or right side      -> half its WIDTH.
        double sideFacingWall = Math.abs(MathUtil.wrapDegrees(wallDirectionDeg - squareDeg));
        double centerToWall = (sideFacingWall < 45 || sideFacingWall > 135)
                ? RobotConstants.ROBOT_HALF_LENGTH_INCHES : RobotConstants.ROBOT_HALF_WIDTH_INCHES;

        String wallName;
        if (wallDirectionDeg == 0)        { x = wall - centerToWall;  wallName = "far wall (x)"; }
        else if (wallDirectionDeg == 180) { x = -wall + centerToWall; wallName = "audience wall (x)"; }
        else if (wallDirectionDeg == 90)  { y = wall - centerToWall;  wallName = "left wall (y)"; }
        else                              { y = -wall + centerToWall; wallName = "right wall (y)"; }

        return String.format(Locale.US, "Squared to %s: heading %.0f deg, now at %s",
                wallName, squareDeg, getPose());
    }
}
