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
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;

import java.util.Locale;

/**
 * HARDWARE TEST - run this FIRST on a new robot (put it up on blocks so the wheels are off the ground!)
 *
 * Tests ONE part at a time, so you can check that every motor spins the
 * right way and every servo moves to the right spot.
 *
 *   Dpad UP / DOWN ...... pick which part to test
 *   Left stick Y ........ run that motor (push UP = should be "forward")
 *
 *   SWEEPERS (two spinning wheels):
 *   Left stick Y ........ spin the LEFT sweeper wheel
 *   Right stick Y ....... spin the RIGHT sweeper wheel
 *   Push UP = each wheel should spin TOWARD THE CENTER of the robot.
 *   Wrong way? Flip LEFT_SWEEPER_REVERSED or RIGHT_SWEEPER_REVERSED.
 *
 * If a motor spins the WRONG way, flip its "_REVERSED" setting in RobotConstants.
 */
@TeleOp(name = "Hardware Test", group = "Tuning")
public class HardwareTest extends LinearOpMode {

    private static final String[] PARTS = {
            "Front Left wheel", "Front Right wheel", "Back Left wheel", "Back Right wheel",
            "Intake", "Handoff", "Launcher", "Turret", "Sweepers"
    };

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        robot.turret.zeroHere();
        ButtonEdge edges = new ButtonEdge();
        int selected = 0;

        telemetry.addLine(RobotConstants.codeLabel() + " - is this the right robot?");
        telemetry.addLine("Put the robot on blocks (wheels off the ground), then press PLAY.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (edges.justPressed("up", gamepad1.dpad_up))   selected = (selected + PARTS.length - 1) % PARTS.length;
            if (edges.justPressed("down", gamepad1.dpad_down)) selected = (selected + 1) % PARTS.length;

            double power = -gamepad1.left_stick_y;   // push stick UP = positive
            robot.updateSensorsOnly();

            // Turn everything off, then turn on just the selected part
            robot.drivetrain.testSingleMotor(selected < 4 ? selected : -1, power);
            robot.intake.testPower(selected == 4 ? power : 0);
            robot.handoff.testPower(selected == 5 ? power : 0);
            if (selected == 6 && Math.abs(power) > 0.1) robot.launcher.spinUp(Math.abs(power) * RobotConstants.LAUNCHER_MAX_RPM);
            else robot.launcher.stop();
            robot.launcher.update();
            if (selected == 7) robot.turret.setManualPower(power * 0.3);
            else robot.turret.off();
            robot.turret.update();

            // Sweeper wheels: each stick spins one wheel (UP = toward the center)
            double leftSweep = (selected == 8) ? -gamepad1.left_stick_y : 0;
            double rightSweep = (selected == 8) ? -gamepad1.right_stick_y : 0;
            robot.intake.testSweepers(leftSweep, rightSweep);

            telemetry.addData("TESTING", "%s  (dpad up/down to change)", PARTS[selected]);
            if (selected == 8) {
                telemetry.addLine("LEFT stick = left wheel, RIGHT stick = right wheel");
                telemetry.addLine("Push UP: BOTH wheels should spin TOWARD THE CENTER");
                telemetry.addData("Left / right power", String.format(Locale.US, "%.2f / %.2f", leftSweep, rightSweep));
                telemetry.addLine("Not spinning at all? See the README: 'Sweepers don't move'.");
            } else {
                telemetry.addData("Power", "%.2f", power);
            }
            telemetry.addLine();
            telemetry.addData("Wheel encoders FL FR BL BR", "%d  %d  %d  %d",
                    robot.drivetrain.frontLeftTicks(), robot.drivetrain.frontRightTicks(),
                    robot.drivetrain.backLeftTicks(), robot.drivetrain.backRightTicks());
            telemetry.addData("Launcher RPM", String.format(Locale.US, "%.0f  (direction %s)",
                    robot.launcher.getRpm(), robot.launcher.getDirectionSetting()));
            telemetry.addData("Turret", String.format(Locale.US, "%d ticks = %.1f deg (+ should be LEFT)",
                    robot.turret.getTicks(), robot.turret.getAngleDegrees()));
            telemetry.addData("Heading (IMU)", String.format(Locale.US, "%.1f deg (turn robot LEFT = goes UP)",
                    robot.getPose().headingDegrees()));
            telemetry.addData("Turret camera", robot.turretCamera == null ? "MISSING"
                    : robot.turretCamera.getTagsVisible() + " tags, best: " + robot.turretCamera.getBestTarget());
            telemetry.addData("Intake webcam", robot.pollenCamera == null ? "MISSING"
                    : robot.pollenCamera.getBallCount() + " POLLEN, nearest: " + robot.pollenCamera.getNearest());
            telemetry.addLine();
            telemetry.addLine("Each wheel: stick UP should roll it FORWARD and its encoder should go UP.");
            telemetry.update();
        }
        robot.shutdown();
    }
}
