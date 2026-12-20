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
 * LAUNCHER TUNER - fill in the distance-to-speed table (SHOT_DISTANCES_INCHES / SHOT_RPMS).
 *
 * This is a science experiment! For each distance:
 *   1. Park the robot facing our CELL at some distance. The turret auto-aims.
 *   2. Read "Distance" on the screen (from the turret camera).
 *   3. Change the RPM with the dpad until shots go in EVERY time.
 *      Try a little higher and a little lower - pick the MIDDLE of the speeds that work.
 *   4. Write down: distance -> RPM. Do this for 5 distances, close to far.
 *   5. Type them into RobotConstants.
 *
 *   Dpad UP / DOWN ....... RPM +/- 100        Dpad RIGHT / LEFT ... RPM +/- 25
 *   Right bumper (hold) .. feed a ball (shoot)
 *   Left bumper (hold) ... run intake
 *   B .................... launcher on/off
 *   X / Y ................ pick alliance: X = BLUE, Y = RED (so we aim at the right CELL)
 *
 * Also watch "Lowest RPM in last shot". The drop from the target speed is the "dip".
 * Set LAUNCHER_SHOT_DIP_RPM to about HALF of a normal dip.
 */
@TeleOp(name = "Launcher Tuner", group = "Tuning")
public class LauncherTuner extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        robot.turret.zeroHere();
        ButtonEdge edges = new ButtonEdge();
        double rpm = 3500;
        boolean on = false;
        double lowestRpm = 99999;

        waitForStart();
        robot.setAutoAim(true);
        robot.setTuningMode(true);   // WE control the speed and feeding, not the Robot's table

        while (opModeIsActive()) {
            if (edges.justPressed("up", gamepad1.dpad_up)) rpm += 100;
            if (edges.justPressed("down", gamepad1.dpad_down)) rpm -= 100;
            if (edges.justPressed("right", gamepad1.dpad_right)) rpm += 25;
            if (edges.justPressed("left", gamepad1.dpad_left)) rpm -= 25;
            if (edges.justPressed("onoff", gamepad1.b)) on = !on;
            if (gamepad1.x) robot.setAlliance(Alliance.BLUE);
            if (gamepad1.y) robot.setAlliance(Alliance.RED);

            // WE pick the RPM by hand (tuning mode turned off the table)
            if (on) robot.launcher.spinUp(rpm);
            else robot.launcher.stop();

            // Feed by hand (skips the "is it ready" safety so we can experiment)
            if (gamepad1.right_bumper) robot.handoff.feed();
            else robot.handoff.stop();
            if (gamepad1.left_bumper) robot.intake.in();
            else robot.intake.stop();

            robot.update();   // aims the turret and sends power to everything

            // Remember the lowest speed while feeding (that's the dip). New press = start over.
            if (edges.justPressed("resetLow", gamepad1.right_bumper)) lowestRpm = robot.launcher.getRpm();
            if (gamepad1.right_bumper) lowestRpm = Math.min(lowestRpm, robot.launcher.getRpm());

            telemetry.addLine(RobotConstants.codeLabel());
            telemetry.addData("Launcher direction", robot.launcher.getDirectionSetting()
                    + "  (LAUNCHER_REVERSED = " + RobotConstants.LAUNCHER_REVERSED + ")");
            telemetry.addData("Target RPM", String.format(Locale.US, "%.0f  (%s)", rpm, on ? "ON" : "off - press B"));
            telemetry.addData("Actual RPM", String.format(Locale.US, "%.0f", robot.launcher.getRpm()));
            telemetry.addData("Lowest RPM in last shot", String.format(Locale.US, "%.0f (dip = %.0f)",
                    lowestRpm, rpm - lowestRpm));
            telemetry.addData("Shots counted", robot.launcher.getShotsCounted());
            telemetry.addData("Table says for this distance", String.format(Locale.US, "%.0f RPM",
                    robot.turretCamera != null && robot.turretCamera.hasTarget()
                            ? Robot.rpmForDistance(robot.turretCamera.getBestTarget().distanceInches) : 0));
            telemetry.addData("DISTANCE", robot.turretCamera != null && robot.turretCamera.hasTarget()
                    ? String.format(Locale.US, "%.1f in", robot.turretCamera.getBestTarget().distanceInches)
                    : "can't see our CELL");
            telemetry.addData("Alliance", robot.getAlliance());
            telemetry.update();
        }
        robot.shutdown();
    }
}
