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

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * ============================================================================
 *  INTAKE - the roller motor that grabs POLLEN + two sweeper WHEELS
 * ============================================================================
 *
 * The two sweepers are spinning wheels, one on each side of the intake.
 * Each one is driven by a CONTINUOUS ROTATION servo. A normal servo moves
 * to a position and stops, but a continuous rotation servo SPINS like a
 * small motor. We give it a power from -1.0 to +1.0, just like a motor.
 *
 * The sweeper wheels spin TOWARD THE CENTER of the robot, so balls near the
 * walls get pulled into the middle where the intake roller can grab them.
 *
 *   Intake IN   -> roller pulls in,  sweepers spin toward the center
 *   Intake OUT  -> roller pushes out, sweepers spin outward (spit balls out)
 *   STOPPED     -> everything stops
 *
 * In RobotConstants, +power must spin EACH sweeper toward the center.
 * (Use Hardware Test to check. If one spins the wrong way, flip its _REVERSED setting.)
 */
public class Intake {

    public enum State { STOPPED, IN, OUT }

    private final DcMotorEx motor;
    private final CRServo leftSweeper, rightSweeper;

    private State state = State.STOPPED;
    /** true = a driver is holding the "sweepers only" button. */
    private boolean sweepersOnly = false;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.INTAKE_MOTOR);
        motor.setDirection(RobotConstants.INTAKE_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // CRServo = "Continuous Rotation Servo"
        leftSweeper = hardwareMap.get(CRServo.class, RobotConstants.LEFT_SWEEPER);
        rightSweeper = hardwareMap.get(CRServo.class, RobotConstants.RIGHT_SWEEPER);
        leftSweeper.setDirection(RobotConstants.LEFT_SWEEPER_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        rightSweeper.setDirection(RobotConstants.RIGHT_SWEEPER_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
    }

    public void in()   { state = State.IN; }
    public void out()  { state = State.OUT; }
    public void stop() { state = State.STOPPED; }
    public State getState() { return state; }

    /** Hold a button to spin ONLY the sweepers inward (the roller stays off). */
    public void setSweepersOnly(boolean on) {
        sweepersOnly = on;
    }

    /** Call every loop. */
    public void update() {
        double rollerPower, sweeperPower;
        switch (state) {
            case IN:
                rollerPower = RobotConstants.INTAKE_IN_POWER;
                sweeperPower = RobotConstants.SWEEPER_IN_POWER;
                break;
            case OUT:
                rollerPower = RobotConstants.INTAKE_OUT_POWER;
                sweeperPower = RobotConstants.SWEEPER_OUT_POWER;
                break;
            default:
                rollerPower = 0;
                sweeperPower = sweepersOnly ? RobotConstants.SWEEPER_IN_POWER : 0;
                break;
        }
        motor.setPower(rollerPower);
        leftSweeper.setPower(sweeperPower);
        rightSweeper.setPower(sweeperPower);
    }

    /** Used by HardwareTest: run the roller by itself. */
    public void testPower(double power) {
        state = State.STOPPED;
        motor.setPower(power);
    }

    /** Used by HardwareTest: spin each sweeper by itself. + should be toward the center. */
    public void testSweepers(double leftPower, double rightPower) {
        leftSweeper.setPower(leftPower);
        rightSweeper.setPower(rightPower);
    }
}
