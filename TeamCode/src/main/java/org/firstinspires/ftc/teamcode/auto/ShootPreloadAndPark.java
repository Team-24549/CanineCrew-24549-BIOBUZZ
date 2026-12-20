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

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * SHOOT PRELOAD AND PARK - the "safe" Autonomous
 *
 * Use this when:
 *   - our alliance partner has a big auto and we need to stay out of the way
 *   - something on the robot is acting up (webcam not working, etc.)
 *   - it's our first match and we want guaranteed points
 *
 * ONE program for every starting spot! During init, drivers press:
 *   X = BLUE    B = RED    Dpad LEFT = NEAR    Dpad RIGHT = FAR
 *   Dpad UP / DOWN = start delay
 *
 * Plan:
 *   1. Spin up and drive to the shooting spot
 *   2. Shoot the preloaded POLLEN
 *   3. Park
 */
@Autonomous(name = "Shoot Preload and Park", group = "Auto", preselectTeleOp = "1 Driver TeleOp")
public class ShootPreloadAndPark extends AutoBase {
    @Override protected Alliance defaultAlliance()   { return Alliance.RED; }
    @Override protected StartSide defaultStartSide() { return StartSide.NEAR; }
    @Override protected boolean driversPickAllianceAndSide() { return true; }

    @Override
    protected void runPlan() {
        robot.launcherOn();
        driveTo(side.redShoot());
        shoot(RobotConstants.PRELOAD_COUNT);
        park(side.redPark());
    }
}
