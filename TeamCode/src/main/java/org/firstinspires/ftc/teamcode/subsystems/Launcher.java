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
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * ============================================================================
 *  LAUNCHER - the overhand flywheel that throws POLLEN
 * ============================================================================
 *
 * The secret to accurate shooting is SAME SPEED EVERY SHOT.
 * If we just set "power = 0.8", the wheel spins slower when the battery
 * gets tired, and our shots fall short.
 *
 * Instead we ask for a SPEED (RPM = rotations per minute). The Control Hub
 * checks the encoder about 20 times a second and adds or removes power to
 * hold that exact speed. This is called "velocity control" with PIDF
 * (see RobotConstants for what P, I, D, and F mean).
 *
 * We can also tell when a shot happens: throwing a ball makes the wheel
 * slow down for a moment (a "dip"). We count those dips!
 */
public class Launcher {
    private final DcMotorEx motor;

    private boolean enabled = false;
    private double targetRpm = 0;

    // Shot counting
    private int shotsCounted = 0;
    /** "Armed" = the wheel reached full speed, so the NEXT big slow-down must be a shot. */
    private boolean armed = false;

    public Launcher(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.LAUNCHER_MOTOR);
        motor.setDirection(RobotConstants.LAUNCHER_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        // FLOAT = let the wheel coast to a stop (a heavy flywheel slamming to a stop is bad for gears)
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        applyPidf();
    }

    /** Send our PIDF numbers to the Control Hub (also used by LauncherTuner after changes). */
    public void applyPidf() {
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(
                RobotConstants.LAUNCHER_P, RobotConstants.LAUNCHER_I,
                RobotConstants.LAUNCHER_D, RobotConstants.LAUNCHER_F));
    }

    /** Start spinning (or change speed). */
    public void spinUp(double rpm) {
        double newTarget = MathUtil.clamp(rpm, 0, RobotConstants.LAUNCHER_MAX_RPM);
        // A BIG change in target speed is not a shot! Wait until we reach the new speed first.
        if (Math.abs(newTarget - targetRpm) > RobotConstants.LAUNCHER_READY_TOLERANCE_RPM) {
            armed = false;
        }
        enabled = true;
        targetRpm = newTarget;
    }

    public void stop() {
        enabled = false;
        targetRpm = 0;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public double getTargetRpm() {
        return targetRpm;
    }

    /** How fast the wheel is ACTUALLY spinning right now. */
    public double getRpm() {
        // getVelocity() gives "ticks per second". Turn that into rotations per minute.
        return motor.getVelocity() / RobotConstants.LAUNCHER_TICKS_PER_REV * 60.0;
    }

    /** True when the wheel is spinning close enough to the speed we asked for. */
    public boolean isAtSpeed() {
        return enabled && targetRpm > 0
                && Math.abs(getRpm() - targetRpm) < RobotConstants.LAUNCHER_READY_TOLERANCE_RPM;
    }

    /** Total number of shots we have noticed. Routines compare before/after to count. */
    public int getShotsCounted() {
        return shotsCounted;
    }

    /** Which way the motor was told to spin (for checking on the Driver Station). */
    public String getDirectionSetting() {
        return motor.getDirection() == DcMotorSimple.Direction.REVERSE ? "REVERSE" : "FORWARD";
    }

    /** Call every loop. */
    public void update() {
        if (enabled) {
            double ticksPerSecond = targetRpm / 60.0 * RobotConstants.LAUNCHER_TICKS_PER_REV;
            motor.setVelocity(ticksPerSecond);
        } else {
            motor.setPower(0);
        }

        // --- Shot detection ---
        // Step 1: when the wheel reaches full speed, we are "armed".
        // Step 2: if an armed wheel suddenly slows down a lot, a ball just left. Count it!
        // Then we wait to be armed again (back at full speed) before counting another one.
        if (enabled && targetRpm > 0) {
            double rpm = getRpm();
            if (Math.abs(rpm - targetRpm) < RobotConstants.LAUNCHER_READY_TOLERANCE_RPM) {
                armed = true;
            } else if (armed && rpm < targetRpm - RobotConstants.LAUNCHER_SHOT_DIP_RPM) {
                shotsCounted++;
                armed = false;
            }
        } else {
            armed = false;
        }
    }
}
