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
 *  1-DRIVER TELEOP  (Java backup copy)
 * ============================================================================
 *
 * Our REAL TeleOp is built in Blocks (see README, "1-Driver TeleOp").
 * This Java file does EXACTLY the same thing, line for line, so you can:
 *   - test the robot before the Blocks version is built
 *   - compare against it if the Blocks version acts strange
 *
 *  GAMEPAD 1 BUTTON MAP
 *  ---------------------------------------------------------------
 *  Left stick ............ drive / strafe        Right stick X ... turn
 *  Left bumper (hold) .... SLOW (50%)            Back ............ SQUARE TO WALL
 *  Right trigger (hold) .. intake IN             Left trigger .... intake OUT
 *  Right bumper (hold) ... SHOOT                 Dpad up ......... launcher on/off
 *  A ..................... Intake Nearest Pollen  Y ............... Drive to Shooting Position (closest HIVE)
 *  X ..................... Shoot All              B ............... CANCEL routine
 *  Dpad down ............. Park                  Dpad left/right . turret by hand
 *  Right stick button .... auto-aim back on      Left stick click  TURBO (100%, hold)
 *  Start ................. reset field-centric heading (don't press with A or B!)
 *  Right stick: flick twice quickly LEFT or RIGHT = SNAP TURN 90 degrees that way
 *  (Normal driving = 75% speed. Save Shooting Spot is only in the 2-driver TeleOp.)
 *
 *  GAMEPAD 2 Back ........ flip Driver Station between DRIVER page and DEBUG page
 */
@TeleOp(name = "1 Driver TeleOp (Java backup)", group = "Backup")
public class OneDriverTeleOpJava extends LinearOpMode {

    @Override
    public void runOpMode() {
        TeleopController robot = new TeleopController(hardwareMap, telemetry);
        robot.setRumbleGamepads(gamepad1, gamepad1);

        // Before PLAY: pick an alliance (X = blue, B = red)
        while (opModeInInit()) {
            robot.chooseAlliance(gamepad1.b, gamepad1.x);
        }
        if (isStopRequested()) { robot.stop(); return; }
        robot.start();

        while (opModeIsActive()) {
            // ----- Driving -----
            // Left bumper = SLOW, click the left stick in = TURBO. Flick right stick twice = snap turn 90.
            robot.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x,
                    gamepad1.left_bumper, gamepad1.left_stick_button);
            robot.squareToWallButton(gamepad1.back);
            robot.resetHeadingButton(gamepad1.start);   // careful: don't press Start together with A or B

            // ----- Intake -----
            robot.intakeButtons(gamepad1.right_trigger > 0.5, gamepad1.left_trigger > 0.5);

            // ----- Shooting -----
            robot.launcherToggleButton(gamepad1.dpad_up);
            robot.shootButton(gamepad1.right_bumper);

            // ----- Turret -----
            robot.turretButtons(gamepad1.dpad_left, gamepad1.dpad_right);
            robot.autoAimButton(gamepad1.right_stick_button);

            // ----- Automatic routines -----
            robot.intakeNearestPollenButton(gamepad1.a);
            robot.driveToShootingPositionButton(gamepad1.y);
            robot.shootAllButton(gamepad1.x);
            robot.parkButton(gamepad1.dpad_down);
            robot.cancelButton(gamepad1.b);

            // ----- Make it all happen (ALWAYS last) -----
            robot.debugPageButton(gamepad2.back);   // a programmer can flip pages from gamepad 2

            robot.update();
        }
        robot.stop();
    }
}
