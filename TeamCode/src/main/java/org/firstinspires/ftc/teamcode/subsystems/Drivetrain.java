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

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * ============================================================================
 *  DRIVETRAIN - the 4 mecanum wheels
 * ============================================================================
 *
 * Mecanum wheels have little angled rollers. By spinning the 4 wheels in
 * different directions, the robot can drive forward, slide sideways
 * ("strafe"), turn, or do all three at once!
 *
 *    Drive FORWARD:  all 4 wheels spin forward
 *    STRAFE LEFT:    front-left & back-right go BACKWARD, the other two go FORWARD
 *    TURN LEFT:      left wheels go BACKWARD, right wheels go FORWARD
 *
 * We just ADD those three patterns together. That's the whole trick!
 */
public class Drivetrain {
    private final DcMotorEx frontLeft, frontRight, backLeft, backRight;

    public Drivetrain(HardwareMap hardwareMap) {
        frontLeft  = hardwareMap.get(DcMotorEx.class, RobotConstants.FRONT_LEFT_MOTOR);
        frontRight = hardwareMap.get(DcMotorEx.class, RobotConstants.FRONT_RIGHT_MOTOR);
        backLeft   = hardwareMap.get(DcMotorEx.class, RobotConstants.BACK_LEFT_MOTOR);
        backRight  = hardwareMap.get(DcMotorEx.class, RobotConstants.BACK_RIGHT_MOTOR);

        setUp(frontLeft,  RobotConstants.FRONT_LEFT_REVERSED);
        setUp(frontRight, RobotConstants.FRONT_RIGHT_REVERSED);
        setUp(backLeft,   RobotConstants.BACK_LEFT_REVERSED);
        setUp(backRight,  RobotConstants.BACK_RIGHT_REVERSED);
    }

    private void setUp(DcMotorEx motor, boolean reversed) {
        motor.setDirection(reversed ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        // BRAKE = when power is 0, the wheels resist turning (robot stops quickly instead of coasting)
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // We control power directly. The encoders still count, so we can measure distance.
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    /**
     * Drive from the ROBOT's point of view.
     * (Lines that start with @param describe each INPUT you give the method.
     *  A line with @return describes the ANSWER it gives back.)
     * @param forward +1 = full speed forward
     * @param left    +1 = full speed sliding LEFT
     * @param turn    +1 = full speed turning LEFT (counter-clockwise)
     */
    public void driveRobotCentric(double forward, double left, double turn) {
        // SAFETY: if any number went bad (NaN), stop instead of sending garbage to the motors.
        if (Double.isNaN(forward) || Double.isNaN(left) || Double.isNaN(turn)) {
            forward = 0; left = 0; turn = 0;
        }
        left *= RobotConstants.STRAFE_POWER_BOOST;   // strafing slips a little, so push harder

        double fl = forward - left - turn;
        double fr = forward + left + turn;
        double bl = forward + left - turn;
        double br = forward - left + turn;

        // If any wheel would get more than 100% power, shrink ALL of them by the same amount.
        // That keeps the robot moving in the right direction, just a little slower.
        double biggest = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                                                Math.max(Math.abs(bl), Math.abs(br))));
        frontLeft.setPower(fl / biggest);
        frontRight.setPower(fr / biggest);
        backLeft.setPower(bl / biggest);
        backRight.setPower(br / biggest);
    }

    /**
     * Drive from the FIELD's point of view. "Go toward +X" always means the same
     * direction on the field, no matter which way the robot is facing.
     * @param fieldX  power toward +X on the field
     * @param fieldY  power toward +Y on the field
     * @param turn    +1 = turn left (counter-clockwise)
     * @param robotHeadingRadians which way the robot faces right now
     */
    public void driveFieldCentric(double fieldX, double fieldY, double turn, double robotHeadingRadians) {
        // "Rotate" the field direction into the robot's own direction.
        // (This is trigonometry - the same math that spins a point around a circle.)
        double cos = Math.cos(robotHeadingRadians);
        double sin = Math.sin(robotHeadingRadians);
        double forward =  fieldX * cos + fieldY * sin;
        double left    = -fieldX * sin + fieldY * cos;
        driveRobotCentric(forward, left, turn);
    }

    /**
     * Give power toward a target pose. Returns true when we are close enough.
     * This is a "P controller": the farther away we are, the harder we push.
     */
    public boolean driveToward(FieldPose current, FieldPose target, double maxPower) {
        return driveToward(current, target, maxPower, false);
    }

    /**
     * @param passThrough true = this is a DETOUR point we just drive PAST on the way
     *                    somewhere else. We don't slow down, we don't stop, and we
     *                    count it as "reached" from a little farther away.
     */
    public boolean driveToward(FieldPose current, FieldPose target, double maxPower, boolean passThrough) {
        double dx = target.x - current.x;
        double dy = target.y - current.y;
        double distance = Math.hypot(dx, dy);
        double headingError = MathUtil.wrapRadians(target.heading - current.heading);

        boolean closeEnough;
        if (passThrough) {
            closeEnough = distance < RobotConstants.DETOUR_POINT_TOLERANCE_INCHES;  // heading doesn't matter yet
        } else {
            closeEnough = distance < RobotConstants.POSITION_TOLERANCE_INCHES
                    && Math.abs(Math.toDegrees(headingError)) < RobotConstants.HEADING_TOLERANCE_DEGREES;
        }
        if (closeEnough) {
            if (!passThrough) stop();
            return true;
        }

        // How hard to drive: proportional to distance, but not too much or too little.
        // (At a detour point we keep full speed, because we're not stopping there.)
        double speed = 0;
        if (passThrough) {
            speed = maxPower;
        } else if (distance > RobotConstants.POSITION_TOLERANCE_INCHES) {
            speed = MathUtil.clamp(distance * RobotConstants.DRIVE_KP,
                    RobotConstants.AUTO_DRIVE_MIN_POWER, maxPower);
        }
        double fieldX = distance > 0 ? dx / distance * speed : 0;
        double fieldY = distance > 0 ? dy / distance * speed : 0;

        double turn = MathUtil.clamp(headingError * RobotConstants.TURN_KP,
                -RobotConstants.AUTO_TURN_MAX_POWER, RobotConstants.AUTO_TURN_MAX_POWER);

        driveFieldCentric(fieldX, fieldY, turn, current.heading);
        return false;
    }

    public void stop() {
        driveRobotCentric(0, 0, 0);
    }

    // ---- Encoder readings (used by the Localizer to measure how far we went) ----
    public int frontLeftTicks()  { return frontLeft.getCurrentPosition(); }
    public int frontRightTicks() { return frontRight.getCurrentPosition(); }
    public int backLeftTicks()   { return backLeft.getCurrentPosition(); }
    public int backRightTicks()  { return backRight.getCurrentPosition(); }

    /** Used by HardwareTest to spin one wheel at a time. */
    public void testSingleMotor(int index, double power) {
        DcMotorEx[] motors = {frontLeft, frontRight, backLeft, backRight};
        for (int i = 0; i < motors.length; i++) {
            motors[i].setPower(i == index ? power : 0);
        }
    }
}
