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

import org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion;
import org.firstinspires.ftc.robotcore.external.ExportToBlocks;

/**
 * ============================================================================
 *  ROBOT BLOCKS - our custom "myBlocks" for the Blocks editor
 * ============================================================================
 *
 * Every method below with @ExportToBlocks shows up in the Blocks editor
 * under the "Java Classes" menu -> "RobotBlocks". Drag them into your
 * TeleOp just like any other block!
 *
 * The heavy math lives in Java. The Blocks program just says WHEN to do
 * things and WHICH buttons to use. That keeps the Blocks program short
 * and easy to read.
 *
 * Every block that ends in "Button" only reacts ONCE per press, even if
 * the button is held down (except the ones that say "HOLD").
 *
 * After you change this file, you must re-build and re-install the app
 * from Android Studio before the Blocks editor will show the changes.
 */
public class RobotBlocks extends BlocksOpModeCompanion {

    private static TeleopController controller = null;

    // =========================================================================
    //  SETUP
    // =========================================================================

    @ExportToBlocks(
            heading = "Robot", color = 210,
            comment = "Put this FIRST, before 'waitForStart'. Sets up every motor, servo and camera.",
            tooltip = "Set up the robot")
    public static void initRobot() {
        controller = new TeleopController(hardwareMap, telemetry);
        controller.setRumbleGamepads(gamepad1, gamepad2);
    }

    @ExportToBlocks(
            heading = "Robot", color = 210,
            comment = "Use in a loop BEFORE start. Press the RED button or BLUE button to pick our alliance.",
            tooltip = "Pick red or blue before the match",
            parameterLabels = {"Red button", "Blue button"})
    public static void chooseAlliance(boolean redButton, boolean blueButton) {
        if (controller == null) return;
        controller.chooseAlliance(redButton, blueButton);
    }

    @ExportToBlocks(
            heading = "Robot", color = 210,
            comment = "Put this right AFTER 'waitForStart'.",
            tooltip = "Get ready to drive")
    public static void startMatch() {
        if (controller == null) return;
        controller.start();
    }

    @ExportToBlocks(
            heading = "Robot", color = 210,
            comment = "Put this at the END of your loop. Nothing moves without it!\nIt runs the motors and updates the Driver Station screen.",
            tooltip = "Make the robot move (call every loop)")
    public static void updateRobot() {
        if (controller == null) return;
        controller.update();
    }

    @ExportToBlocks(
            heading = "Robot", color = 210,
            comment = "Put this AFTER the loop. Stops everything and remembers where we are.",
            tooltip = "Stop the robot")
    public static void stopRobot() {
        if (controller == null) return;
        controller.stop();
        controller = null;
    }

    // =========================================================================
    //  DRIVING
    // =========================================================================

    @ExportToBlocks(
            heading = "Drive", color = 120,
            comment = "Drive with the sticks. Plug in the RAW stick values (don't flip them, we do that for you).",
            tooltip = "Mecanum drive",
            parameterLabels = {"Forward stick (left Y)", "Strafe stick (left X)", "Turn stick (right X)", "Slow button"})
    public static void drive(double forwardStick, double strafeStick, double turnStick, boolean slowButton) {
        if (controller == null) return;
        controller.drive(forwardStick, strafeStick, turnStick, slowButton);
    }

    @ExportToBlocks(
            heading = "Drive", color = 120,
            comment = "Drive with the sticks + SLOW and TURBO buttons (hold).\nNormal 75%, slow 50%, turbo 100%. Flick the turn stick twice = snap turn 90.",
            tooltip = "Mecanum drive with slow + turbo",
            parameterLabels = {"Forward stick (left Y)", "Strafe stick (left X)", "Turn stick (right X)", "Slow button", "Turbo button"})
    public static void driveWithTurbo(double forwardStick, double strafeStick, double turnStick,
                                      boolean slowButton, boolean turboButton) {
        if (controller == null) return;
        controller.drive(forwardStick, strafeStick, turnStick, slowButton, turboButton);
    }

    @ExportToBlocks(heading = "Drive", color = 120,
            comment = "Press LEFT = turn exactly 90 degrees left. Press RIGHT = 90 degrees right.\nPress again while turning for 180.",
            tooltip = "Snap turn 90", parameterLabels = {"Left button", "Right button"})
    public static void snapTurnButtons(boolean leftButton, boolean rightButton) {
        if (controller != null) controller.snapTurnButtons(leftButton, rightButton);
    }

    @ExportToBlocks(heading = "Drive", color = 120,
            comment = "Press: 'forward' on the stick becomes the way the robot faces right now.",
            tooltip = "Reset field-centric heading", parameterLabels = {"Button"})
    public static void resetHeadingButton(boolean button) {
        if (controller != null) controller.resetHeadingButton(button);
    }

    @ExportToBlocks(heading = "Drive", color = 120,
            comment = "Push the robot FLAT against a field wall, then press.\nFixes the heading and one position number after a hit.",
            tooltip = "Square to Wall", parameterLabels = {"Button"})
    public static void squareToWallButton(boolean button) {
        if (controller != null) controller.squareToWallButton(button);
    }

    @ExportToBlocks(heading = "Robot", color = 210,
            comment = "Press: flip the Driver Station screen between the DRIVER page and the DEBUG page.",
            tooltip = "Driver / Debug page", parameterLabels = {"Button"})
    public static void debugPageButton(boolean button) {
        if (controller != null) controller.debugPageButton(button);
    }

    @ExportToBlocks(heading = "Drive", color = 120,
            comment = "Press: switch between field-centric and robot-centric driving.",
            tooltip = "Toggle field-centric", parameterLabels = {"Button"})
    public static void toggleFieldCentricButton(boolean button) {
        if (controller != null) controller.toggleFieldCentricButton(button);
    }

    // =========================================================================
    //  INTAKE
    // =========================================================================

    @ExportToBlocks(heading = "Intake", color = 45,
            comment = "HOLD 'In' to grab POLLEN. HOLD 'Out' to spit it out.",
            tooltip = "Intake in / out", parameterLabels = {"In (hold)", "Out (hold)"})
    public static void intakeButtons(boolean inHeld, boolean outHeld) {
        if (controller != null) controller.intakeButtons(inHeld, outHeld);
    }

    @ExportToBlocks(heading = "Intake", color = 45,
            comment = "HOLD to spin just the sweeper wheels inward (they also spin by themselves when the intake runs).",
            tooltip = "Sweepers", parameterLabels = {"Sweep (hold)"})
    public static void sweepButton(boolean held) {
        if (controller != null) controller.sweepButton(held);
    }

    // =========================================================================
    //  SHOOTING
    // =========================================================================

    @ExportToBlocks(heading = "Shooting", color = 0,
            comment = "Press: launcher wheel on/off.",
            tooltip = "Launcher on/off", parameterLabels = {"Button"})
    public static void launcherToggleButton(boolean button) {
        if (controller != null) controller.launcherToggleButton(button);
    }

    @ExportToBlocks(heading = "Shooting", color = 0,
            comment = "HOLD to shoot. Balls only fly when the launcher is at speed and aimed.",
            tooltip = "Shoot (hold)", parameterLabels = {"Shoot (hold)"})
    public static void shootButton(boolean held) {
        if (controller != null) controller.shootButton(held);
    }

    @ExportToBlocks(heading = "Shooting", color = 0,
            comment = "HOLD to run the handoff backward and clear a jam.",
            tooltip = "Unjam (hold)", parameterLabels = {"Unjam (hold)"})
    public static void unjamButton(boolean held) {
        if (controller != null) controller.unjamButton(held);
    }

    // =========================================================================
    //  TURRET
    // =========================================================================

    @ExportToBlocks(heading = "Turret", color = 300,
            comment = "Turn the turret with a stick. Touching it turns OFF auto-aim.",
            tooltip = "Turret by stick", parameterLabels = {"Stick X"})
    public static void turretStick(double stickX) {
        if (controller != null) controller.turretStick(stickX);
    }

    @ExportToBlocks(heading = "Turret", color = 300,
            comment = "Turn the turret with two buttons. Pressing one turns OFF auto-aim.",
            tooltip = "Turret by buttons", parameterLabels = {"Left (hold)", "Right (hold)"})
    public static void turretButtons(boolean leftHeld, boolean rightHeld) {
        if (controller != null) controller.turretButtons(leftHeld, rightHeld);
    }

    @ExportToBlocks(heading = "Turret", color = 300,
            comment = "Press: turn auto-aim back ON (the turret camera aims for us).",
            tooltip = "Auto-aim on", parameterLabels = {"Button"})
    public static void autoAimButton(boolean button) {
        if (controller != null) controller.autoAimButton(button);
    }

    // =========================================================================
    //  AUTOMATIC ROUTINES
    // =========================================================================

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: drive to the shooting spot of the CLOSEST HIVE, spinning up and aiming on the way.",
            tooltip = "Drive to Shooting Position", parameterLabels = {"Button"})
    public static void driveToShootingPositionButton(boolean button) {
        if (controller != null) controller.driveToShootingPositionButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: drive to the shooting spot of the HIVE on the drivers' LEFT (spinning up and aiming on the way).",
            tooltip = "Drive to LEFT HIVE shooting spot", parameterLabels = {"Button"})
    public static void driveToLeftHiveButton(boolean button) {
        if (controller != null) controller.driveToLeftHiveButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: drive to the shooting spot of the HIVE on the drivers' RIGHT.",
            tooltip = "Drive to RIGHT HIVE shooting spot", parameterLabels = {"Button"})
    public static void driveToRightHiveButton(boolean button) {
        if (controller != null) controller.driveToRightHiveButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: use the webcam to chase down and grab the closest POLLEN.",
            tooltip = "Intake Nearest Pollen", parameterLabels = {"Button"})
    public static void intakeNearestPollenButton(boolean button) {
        if (controller != null) controller.intakeNearestPollenButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: aim, spin up, and shoot every ball we're holding. You can still drive.",
            tooltip = "Shoot All", parameterLabels = {"Button"})
    public static void shootAllButton(boolean button) {
        if (controller != null) controller.shootAllButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: turn off scoring parts and drive to the closest park spot.",
            tooltip = "Park", parameterLabels = {"Button"})
    public static void parkButton(boolean button) {
        if (controller != null) controller.parkButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: STOP any automatic routine. (Pushing a drive stick hard also stops it.)",
            tooltip = "Cancel routine", parameterLabels = {"Button"})
    public static void cancelButton(boolean button) {
        if (controller != null) controller.cancelButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press: save where the robot is right now as the shooting spot for the CLOSEST HIVE.\nSave once near each HIVE to set both!",
            tooltip = "Save shooting spot", parameterLabels = {"Button"})
    public static void saveShootingSpotButton(boolean button) {
        if (controller != null) controller.saveShootingSpotButton(button);
    }

    @ExportToBlocks(heading = "Auto Routines", color = 260,
            comment = "Press ONLY when the robot is sitting on its NEAR start spot. Fixes a lost robot.",
            tooltip = "Reset position to start spot", parameterLabels = {"Button"})
    public static void resetPoseToStartButton(boolean button) {
        if (controller != null) controller.resetPoseToStartButton(button);
    }

    // =========================================================================
    //  INFO (blocks that give back an answer)
    // =========================================================================

    @ExportToBlocks(heading = "Info", color = 160,
            comment = "true when the launcher is at speed AND the turret is aimed.",
            tooltip = "Ready to shoot?")
    public static boolean isReadyToShoot() {
        return controller != null && controller.getRobot().isReadyToShoot();
    }

    @ExportToBlocks(heading = "Info", color = 160,
            comment = "true while an automatic routine is running.",
            tooltip = "Routine running?")
    public static boolean isRoutineRunning() {
        return controller != null && controller.getRobot().isRoutineRunning();
    }

    @ExportToBlocks(heading = "Info", color = 160,
            comment = "true when the turret camera can see one of OUR CELLs.",
            tooltip = "Can see target?")
    public static boolean canSeeTarget() {
        return controller != null && controller.getRobot().turretCamera != null
                && controller.getRobot().turretCamera.hasTarget();
    }
}
