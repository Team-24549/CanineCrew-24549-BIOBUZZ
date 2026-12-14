package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * Blue Near Auto
 *
 * Start: BLUE alliance, audience side (RED_NEAR_START flipped for blue)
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
 *     driveTo(RobotConstants.RED_NEAR_SHOOT);
 *     shoot(3);
 *     park(RobotConstants.RED_NEAR_PARK);
 */
@Autonomous(name = "Blue Near Auto", group = "Auto", preselectTeleOp = "1 Driver TeleOp")
public class BlueNearAuto extends AutoBase {
    @Override protected Alliance defaultAlliance()   { return Alliance.BLUE; }
    @Override protected StartSide defaultStartSide() { return StartSide.NEAR; }

    @Override
    protected void runPlan() {
        standardPlan();
    }
}
