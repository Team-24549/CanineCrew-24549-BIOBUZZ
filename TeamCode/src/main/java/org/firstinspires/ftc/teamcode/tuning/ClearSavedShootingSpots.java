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

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.SavedShootingSpots;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * CLEAR SAVED SHOOTING SPOTS
 *
 * Shows the shooting spots the drivers saved, and lets you erase them.
 * Use this at a new event, after changing the robot, or if a spot was saved
 * by accident. After erasing, Drive to Shooting Position uses the default
 * spots from RobotConstants again.
 *
 *   Press PLAY, then hold A + B together for 1 second to erase.
 *   (Two buttons, so nobody erases them by accident!)
 *
 * This OpMode never moves the robot.
 */
@TeleOp(name = "Clear Saved Shooting Spots", group = "Tuning")
public class ClearSavedShootingSpots extends LinearOpMode {
    @Override
    public void runOpMode() {
        SavedShootingSpots.loadIfNeeded();
        waitForStart();

        long holdStart = 0;
        boolean erased = false;
        while (opModeIsActive()) {
            if (gamepad1.a && gamepad1.b) {
                if (holdStart == 0) holdStart = System.currentTimeMillis();
                if (!erased && System.currentTimeMillis() - holdStart > 1000) {
                    SavedShootingSpots.clearAll();
                    erased = true;
                }
            } else {
                holdStart = 0;
            }

            for (StartSide side : StartSide.values()) {
                FieldPose spot = SavedShootingSpots.get(side, Alliance.RED);
                telemetry.addData(side + " spot (red numbers)", spot == null ? "none - using default" : spot.toString());
            }
            telemetry.addLine(erased ? "ERASED! The default spots will be used."
                                     : "Hold A + B for 1 second to erase both spots.");
            telemetry.update();
        }
    }
}
