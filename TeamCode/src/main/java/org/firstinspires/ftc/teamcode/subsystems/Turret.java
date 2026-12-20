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
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * ============================================================================
 *  TURRET - spins the launcher (and turret camera) left and right to aim
 * ============================================================================
 *
 * Angle 0 = pointing straight out the front of the robot.
 * Positive angles = turned LEFT. Negative angles = turned RIGHT.
 *
 * IMPORTANT: The turret has NO limit switch. It figures out its angle by
 * counting encoder ticks from where it was when the encoder was reset.
 * So the turret MUST be pointing straight forward when Autonomous starts
 * (that is when we reset it). Put a mark on the robot to line it up!
 *
 * "Soft stops" keep the turret within 90 degrees each side of forward (set in
 * RobotConstants), so it can't twist its wires. It slows down as it gets near a stop.
 */
public class Turret {

    /** What is the turret trying to do? */
    public enum Mode {
        OFF,        // no power
        MANUAL,     // a driver is turning it with a stick/buttons
        HOLD_ANGLE, // go to an angle and stay there
    }

    private final DcMotorEx motor;
    private Mode mode = Mode.OFF;
    private double targetDegrees = 0;
    private double manualPower = 0;
    private double robotSpinDegPerSec = 0;

    // ----- Angle history ("where was the turret pointing a moment ago?") -----
    // The camera's pictures are a little OLD by the time we use them. To aim correctly,
    // we need to know where the turret pointed WHEN THE PICTURE WAS TAKEN.
    // So we remember the last 50 angles and the time of each one.
    private static final int HISTORY_SIZE = 50;
    private final double[] historyTimeMs = new double[HISTORY_SIZE];
    private final double[] historyAngle = new double[HISTORY_SIZE];
    private int historyNext = 0, historyCount = 0;
    private final com.qualcomm.robotcore.util.ElapsedTime clock = new com.qualcomm.robotcore.util.ElapsedTime();

    public Turret(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.TURRET_MOTOR);
        motor.setDirection(RobotConstants.TURRET_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    /** Call this ONLY when the turret is pointing straight forward. Sets "here = 0 degrees". */
    public void zeroHere() {
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        targetDegrees = 0;
    }

    /** Current turret angle in degrees (0 = forward, + = left). */
    public double getAngleDegrees() {
        return motor.getCurrentPosition() / RobotConstants.TURRET_TICKS_PER_DEGREE;
    }

    public int getTicks() {
        return motor.getCurrentPosition();
    }

    /** How fast the turret is turning right now (degrees per second, + = left). */
    public double getSpeedDegPerSec() {
        return motor.getVelocity() / RobotConstants.TURRET_TICKS_PER_DEGREE;
    }

    private void rememberAngle(double angle) {
        historyTimeMs[historyNext] = clock.milliseconds();
        historyAngle[historyNext] = angle;
        historyNext = (historyNext + 1) % HISTORY_SIZE;   // "%" wraps back to 0 at the end (a ring)
        if (historyCount < HISTORY_SIZE) historyCount++;
    }

    /**
     * Where was the turret pointing `millisecondsAgo`?
     * We look through our saved angles for the one closest to that moment.
     */
    public double getAngleMillisecondsAgo(double millisecondsAgo) {
        if (historyCount == 0 || millisecondsAgo <= 0) return getAngleDegrees();
        double wantedTime = clock.milliseconds() - millisecondsAgo;
        double bestAngle = getAngleDegrees();
        double bestGap = Double.MAX_VALUE;
        for (int i = 0; i < historyCount; i++) {
            double gap = Math.abs(historyTimeMs[i] - wantedTime);
            if (gap < bestGap) {
                bestGap = gap;
                bestAngle = historyAngle[i];
            }
        }
        return bestAngle;
    }

    /** Point the turret at an angle. If the angle is past a limit, we go as far as we're allowed. */
    public void setTargetAngle(double degrees) {
        mode = Mode.HOLD_ANGLE;
        targetDegrees = MathUtil.clamp(degrees,
                RobotConstants.TURRET_MIN_DEGREES, RobotConstants.TURRET_MAX_DEGREES);
    }

    public double getTargetAngle() {
        return targetDegrees;
    }

    /** Can the turret reach this angle without hitting a limit? */
    public static boolean canReach(double degrees) {
        return degrees >= RobotConstants.TURRET_MIN_DEGREES && degrees <= RobotConstants.TURRET_MAX_DEGREES;
    }

    /** Drive the turret with a stick. + = left. */
    public void setManualPower(double power) {
        mode = Mode.MANUAL;
        manualPower = power;
    }

    public void off() {
        mode = Mode.OFF;
    }

    public Mode getMode() {
        return mode;
    }

    /** Tell the turret how fast the robot is spinning, so it can spin the other way to keep aim. */
    public void setRobotSpinRate(double degPerSec) {
        robotSpinDegPerSec = degPerSec;
    }

    /** Are we pointing where we want to? ("Tolerance" = how close counts as close enough.) */
    public boolean isOnTarget() {
        return mode == Mode.HOLD_ANGLE
                && Math.abs(targetDegrees - getAngleDegrees()) < RobotConstants.TURRET_AIM_TOLERANCE_DEGREES;
    }

    /** Call every loop. */
    public void update() {
        double angle = getAngleDegrees();
        rememberAngle(angle);
        double power = 0;

        if (mode == Mode.MANUAL) {
            power = manualPower;
        } else if (mode == Mode.HOLD_ANGLE) {
            double error = targetDegrees - angle;
            if (Math.abs(error) <= RobotConstants.TURRET_AIM_TOLERANCE_DEGREES) {
                // ON TARGET: stop pushing. (Pushing tiny amounts back and forth is what makes
                // a turret "buzz" around the target.) BRAKE mode holds it still.
                power = 0;
            } else {
                // P: push harder the farther we are from the target
                power = error * RobotConstants.TURRET_KP;
                // S: a tiny extra push in the right direction to beat friction
                power += Math.signum(error) * RobotConstants.TURRET_KS;
                // D: DAMPING - the faster the turret is already spinning, the more we ease off.
                //    Like braking BEFORE a stop sign instead of at it. This stops overshooting!
                power -= getSpeedDegPerSec() * RobotConstants.TURRET_KD;
            }
            // If the robot spins left, the turret must spin right to keep aiming at the same spot
            power -= robotSpinDegPerSec * RobotConstants.TURRET_ROBOT_SPIN_FF;
            power = MathUtil.clamp(power, -RobotConstants.TURRET_MAX_POWER, RobotConstants.TURRET_MAX_POWER);
        }

        motor.setPower(applySoftStops(angle, power));
    }

    /**
     * SOFT STOPS (protect the wires and gears) - used in EVERY mode, even manual.
     *   1. Near a stop and still heading toward it? Slow down, more and more as we get closer.
     *      (A spinning turret keeps coasting after the power stops - like a bike.)
     *   2. AT or PAST a stop? No power toward it at all. (Power AWAY from it is always allowed,
     *      so the turret can always come back.)
     */
    public static double applySoftStops(double angle, double power) {
        double max = RobotConstants.TURRET_MAX_DEGREES;
        double min = RobotConstants.TURRET_MIN_DEGREES;
        double zone = RobotConstants.TURRET_SLOW_ZONE_DEGREES;

        if (power > 0) {   // heading LEFT, toward the MAX stop
            if (angle >= max) return 0;
            double room = max - angle;   // degrees left before the stop
            if (room < zone) {
                double limit = Math.max(RobotConstants.TURRET_SLOW_ZONE_MIN_POWER, power * room / zone);
                power = Math.min(power, limit);
            }
        } else if (power < 0) {   // heading RIGHT, toward the MIN stop
            if (angle <= min) return 0;
            double room = angle - min;
            if (room < zone) {
                double limit = Math.max(RobotConstants.TURRET_SLOW_ZONE_MIN_POWER, -power * room / zone);
                power = -Math.min(-power, limit);
            }
        }
        return power;
    }

    /**
     * NO soft stops! Only for TurretCalibration, where we don't know the
     * gear ratio yet (so the stops would be in the wrong place). Be careful!
     */
    public void calibrationPower(double power) {
        mode = Mode.OFF;
        motor.setPower(power);
    }
}
