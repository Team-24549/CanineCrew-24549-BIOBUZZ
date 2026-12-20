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
import org.firstinspires.ftc.teamcode.routines.DriveToPoseRoutine;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * POSITION FINDER - find the field positions for RobotConstants, and test the odometry.
 *
 * HOW TO FIND A SPOT (like RED_NEAR_SHOOT):
 *   1. Put the robot on RED_NEAR_START, facing the right way. Press PLAY.
 *   2. Drive (gently!) to the spot you want.
 *   3. Read "Pose" and type the x, y, and heading into RobotConstants.
 *
 * HOW TO TUNE ODOMETRY (do this first!):
 *   - Drive exactly 48" forward with a tape measure. If Pose says 45", then
 *     ODOMETRY_FORWARD_SCALE = old value x 48 / 45.
 *   - Strafe exactly 48" sideways, and fix ODOMETRY_STRAFE_SCALE the same way.
 *
 * HOW TO TEST "DRIVE TO A SPOT":
 *   - Press A: the robot drives back to where it started. Is it close?
 *     If it wobbles back and forth, lower DRIVE_KP. If it stops short, raise it.
 *
 *   Left stick ..... drive (robot-centric, half speed)    Right stick X ... turn
 *   A .............. drive back to the start spot          B ............... stop
 */
@TeleOp(name = "Position Finder", group = "Tuning")
public class PositionFinder extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        ButtonEdge edges = new ButtonEdge();
        FieldPose start = RobotConstants.RED_NEAR_START;
        robot.setPose(start);

        telemetry.addLine("Put the robot on RED_NEAR_START: " + start);
        telemetry.update();
        waitForStart();
        robot.setPose(start);
        robot.setAutoAim(false);

        while (opModeIsActive()) {
            if (edges.justPressed("a", gamepad1.a)) robot.startRoutine(new DriveToPoseRoutine(robot, start));
            if (edges.justPressed("b", gamepad1.b)) robot.cancelRoutine();

            if (!robot.isRoutineRunning()) {
                robot.drivetrain.driveRobotCentric(
                        -MathUtil.deadband(gamepad1.left_stick_y, 0.05) * 0.5,
                        -MathUtil.deadband(gamepad1.left_stick_x, 0.05) * 0.5,
                        -MathUtil.deadband(gamepad1.right_stick_x, 0.05) * 0.4);
            }
            robot.update();

            telemetry.addData("Pose", robot.getPose().toString());
            telemetry.addData("Copy this", String.format(java.util.Locale.US,
                    "FieldPose.fromDegrees(%.0f, %.0f, %.0f)",
                    robot.getPose().x, robot.getPose().y, robot.getPose().headingDegrees()));
            telemetry.addData("Routine", robot.isRoutineRunning() ? "driving to start..." : "none");
            telemetry.update();
        }
        robot.shutdown();
    }
}
