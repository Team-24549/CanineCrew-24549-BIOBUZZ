/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.tuning;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.routines.IntakeNearestPollen;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.vision.PollenCamera;

import java.util.Locale;

/**
 * POLLEN CAMERA TEST - tune "Intake Nearest Pollen" with real numbers.
 *
 * TIP: watch what the camera sees! On the Driver Station, tap the 3-dot menu
 * and choose "Camera Stream". Green outlines = yellow blobs it found.
 *
 *   CHECK 1 - CAN IT SEE THE BALL? Put a ball 1-3 feet in front of the intake.
 *             "Balls seen" should be 1. If it's 0, look at "Skipped" to see why:
 *               TOO SMALL -> lower POLLEN_MIN_AREA
 *               NOT ROUND ENOUGH -> lower POLLEN_MIN_CIRCULARITY
 *               "none" -> the camera doesn't think it's yellow: try POLLEN_USE_CUSTOM_COLOR
 *
 *   CHECK 2 - LEFT/RIGHT: move the ball to the robot's RIGHT. The screen should say RIGHT.
 *             Says LEFT? The camera is upside down: flip POLLEN_CAMERA_UPSIDE_DOWN.
 *
 *   CHECK 3 - CENTER: put a ball EXACTLY in front of the middle of the intake.
 *             Copy "Ball x" into POLLEN_TARGET_X_PIXELS.
 *
 *   CHECK 4 - CLOSE: push a ball right up to the intake opening (just before it gets
 *             grabbed). Copy "Ball radius" (minus a few) into POLLEN_CLOSE_RADIUS_PIXELS.
 *
 *   CHECK 5 - CHASE: HOLD A to run Intake Nearest Pollen. Let go to stop.
 *             Wobbles side to side? Lower POLLEN_STEER_KP. Too slow to turn? Raise it.
 *
 *   Sticks = drive by hand (half speed)    B = intake on/off
 */
@TeleOp(name = "Pollen Camera Test", group = "Tuning")
public class PollenCameraTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        robot.setAutoAim(false);
        boolean intakeOn = false, lastB = false, lastA = false;

        telemetry.addLine("Tip: open 'Camera Stream' on the Driver Station to see what the camera sees.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            // Hold A = run the routine. Let go = stop it.
            if (gamepad1.a && !lastA) robot.startRoutine(new IntakeNearestPollen(robot));
            if (!gamepad1.a && lastA) robot.cancelRoutine();
            lastA = gamepad1.a;

            if (!robot.isRoutineRunning()) {
                if (gamepad1.b && !lastB) intakeOn = !intakeOn;
                if (intakeOn) robot.intake.in(); else robot.intake.stop();
                robot.drivetrain.driveRobotCentric(
                        -MathUtil.deadband(gamepad1.left_stick_y, 0.05) * 0.5,
                        -MathUtil.deadband(gamepad1.left_stick_x, 0.05) * 0.5,
                        -MathUtil.deadband(gamepad1.right_stick_x, 0.05) * 0.4);
            }
            lastB = gamepad1.b;

            robot.update();

            // ----- Screen -----
            telemetry.addLine("HOLD A = chase ball | B = intake on/off | sticks = drive");
            if (robot.pollenCamera == null) {
                telemetry.addLine("INTAKE WEBCAM MISSING - check the configuration name (PollenVision)");
            } else {
                PollenCamera.Pollen ball = robot.pollenCamera.getNearest();
                telemetry.addData("Camera", robot.pollenCamera.isStreaming() ? "streaming" : "NOT streaming yet");
                telemetry.addData("Balls seen", robot.pollenCamera.getBallCount());
                if (ball != null) {
                    double err = ball.pixelsRightOfCenter();
                    telemetry.addData("Ball x", String.format(Locale.US, "%.0f  (target %.0f)", ball.x, RobotConstants.POLLEN_TARGET_X_PIXELS));
                    telemetry.addData("Ball is", String.format(Locale.US, "%s by %.0f pixels",
                            Math.abs(err) < RobotConstants.POLLEN_STEER_DEADBAND_PIXELS ? "CENTERED" : (err > 0 ? "RIGHT" : "LEFT"),
                            Math.abs(err)));
                    telemetry.addData("Ball radius", String.format(Locale.US, "%.0f  (close = %.0f)",
                            ball.radius, RobotConstants.POLLEN_CLOSE_RADIUS_PIXELS));
                } else {
                    telemetry.addData("Ball", "none");
                }
                telemetry.addData("Skipped (biggest)", robot.pollenCamera.getBiggestRejected());
            }
            telemetry.addData("Routine", robot.isRoutineRunning() ? robot.getRoutine().getName() : "none (hold A)");
            telemetry.update();
        }
        robot.shutdown();
    }
}
