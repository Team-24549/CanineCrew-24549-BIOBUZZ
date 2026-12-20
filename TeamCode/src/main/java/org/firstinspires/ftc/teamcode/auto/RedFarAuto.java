/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * Red Far Auto
 *
 * Start: RED alliance, far side of the field (RED_FAR_START)
 *
 * Plan (see AutoBase.standardPlan):
 *   1. Spin up the launcher while driving to the shooting spot
 *   2. Shoot the preloaded POLLEN
 *   3. Drive to the pickup area and grab more POLLEN with the webcam
 *   4. Come back and shoot them
 *   5. Park
 *
 * Want this auto to do something different? Delete "standardPlan();" and
 * write your own steps with driveTo(...), shoot(...), intakeBalls(...), park(...).
 * Example:
 *     robot.launcherOn();
 *     driveTo(RobotConstants.RED_FAR_SHOOT);
 *     shoot(3);
 *     park(RobotConstants.RED_FAR_PARK);
 */
@Autonomous(name = "Red Far Auto", group = "Auto", preselectTeleOp = "1 Driver TeleOp")
public class RedFarAuto extends AutoBase {
    @Override protected Alliance defaultAlliance()   { return Alliance.RED; }
    @Override protected StartSide defaultStartSide() { return StartSide.FAR; }

    @Override
    protected void runPlan() {
        standardPlan();
    }
}
