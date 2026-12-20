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

/**
 * ============================================================================
 *  HANDOFF - carries POLLEN from the intake up into the launcher wheel
 * ============================================================================
 *
 * This is the "trigger" of our robot. When the handoff runs forward,
 * a ball gets pushed into the spinning launcher and flies out.
 *
 * Rule we follow: ONLY feed when the launcher is at speed! A ball pushed
 * into a slow wheel makes a weak, short shot. The Robot class checks this
 * for us before it calls feed().
 */
public class Handoff {

    public enum State { STOPPED, FEED, REVERSE }

    private final DcMotorEx motor;
    private State state = State.STOPPED;

    public Handoff(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, RobotConstants.HANDOFF_MOTOR);
        motor.setDirection(RobotConstants.HANDOFF_REVERSED
                ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD);
        // BRAKE = stop the ball right away when we stop feeding
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void feed()    { state = State.FEED; }
    public void reverse() { state = State.REVERSE; }   // un-jam: push the ball back down
    public void stop()    { state = State.STOPPED; }
    public State getState() { return state; }

    /** Call every loop. */
    public void update() {
        switch (state) {
            case FEED:    motor.setPower(RobotConstants.HANDOFF_FEED_POWER);    break;
            case REVERSE: motor.setPower(RobotConstants.HANDOFF_REVERSE_POWER); break;
            default:      motor.setPower(0);                                    break;
        }
    }

    /** Used by HardwareTest. */
    public void testPower(double power) {
        state = State.STOPPED;
        motor.setPower(power);
    }
}
