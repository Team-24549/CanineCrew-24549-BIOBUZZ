/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ============================================================================
 *  2-DRIVER TELEOP  (Java backup copy)
 * ============================================================================
 *
 * Our REAL TeleOp is built in Blocks (see README, "2-Driver TeleOp").
 * This Java file does EXACTLY the same thing, line for line.
 *
 *  DRIVER 1 (gamepad 1) = the DRIVER: moves the robot around the field
 *  ---------------------------------------------------------------
 *  Left stick ............ drive / strafe        Right stick X ... turn
 *  Left trigger (hold) ... SLOW (50%)     Right trigger (hold) ... TURBO (100%)
 *  Left / right bumper ... SNAP TURN 90 degrees left / right
 *  Back .................. SQUARE TO WALL
 *  A ..................... Intake Nearest Pollen  Y ............... Drive to Shooting Position (closest HIVE)
 *  Dpad down ............. Park                  B ............... CANCEL routine
 *  Dpad LEFT / RIGHT ..... Drive to Shooting Position for the HIVE on our left / right
 *  Left stick button ..... save shooting spot (for the closest HIVE)
 *  (normal driving = 75%)
 *  Right stick: flick twice quickly LEFT or RIGHT = SNAP TURN 90 degrees that way
 *  Start ................. reset field-centric heading (don't press with A or B!)
 *
 *  GAMEPAD 2 Back ........ flip Driver Station between DRIVER page and DEBUG page
 *
 *  DRIVER 2 (gamepad 2) = the OPERATOR: runs the scoring parts
 *  ---------------------------------------------------------------
 *  Right trigger (hold) .. intake IN             Left trigger .... intake OUT
 *  Right bumper (hold) ... SHOOT                 X ............... Shoot All
 *  Dpad up ............... launcher on/off       Dpad down (hold)  unjam handoff
 *  Right stick X ......... turret by hand        Right stick btn . auto-aim back on
 *  Left bumper (hold) .... sweepers only         B ............... CANCEL routine
 */
@TeleOp(name = "2 Driver TeleOp (Java backup)", group = "Backup")
public class TwoDriverTeleOpJava extends LinearOpMode {

    @Override
    public void runOpMode() {
        TeleopController robot = new TeleopController(hardwareMap, telemetry);
        robot.setRumbleGamepads(gamepad1, gamepad2);

        while (opModeInInit()) {
            robot.chooseAlliance(gamepad1.b, gamepad1.x);
        }
        if (isStopRequested()) { robot.stop(); return; }
        robot.start();

        while (opModeIsActive()) {
            // ================= DRIVER 1 =================
            // Left trigger = SLOW, right trigger = TURBO.
            robot.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x,
                    gamepad1.left_trigger > 0.5, gamepad1.right_trigger > 0.5);
            // Left / right bumper = snap turn 90 degrees left / right.
            robot.snapTurnButtons(gamepad1.left_bumper, gamepad1.right_bumper);
            robot.squareToWallButton(gamepad1.back);
            robot.resetHeadingButton(gamepad1.start);   // careful: don't press Start together with A or B
            robot.intakeNearestPollenButton(gamepad1.a);
            robot.driveToShootingPositionButton(gamepad1.y);     // closest HIVE
            robot.driveToLeftHiveButton(gamepad1.dpad_left);      // HIVE on our left
            robot.driveToRightHiveButton(gamepad1.dpad_right);    // HIVE on our right
            robot.parkButton(gamepad1.dpad_down);
            robot.saveShootingSpotButton(gamepad1.left_stick_button);

            // ================= DRIVER 2 =================
            robot.intakeButtons(gamepad2.right_trigger > 0.5, gamepad2.left_trigger > 0.5);
            robot.sweepButton(gamepad2.left_bumper);
            robot.launcherToggleButton(gamepad2.dpad_up);
            robot.shootButton(gamepad2.right_bumper);
            robot.unjamButton(gamepad2.dpad_down);
            robot.shootAllButton(gamepad2.x);
            robot.turretStick(gamepad2.right_stick_x);
            robot.autoAimButton(gamepad2.right_stick_button);

            // ================= BOTH =================
            robot.cancelButton(gamepad1.b || gamepad2.b);

            robot.debugPageButton(gamepad2.back);   // a programmer can flip pages from gamepad 2

            robot.update();
        }
        robot.stop();
    }
}
