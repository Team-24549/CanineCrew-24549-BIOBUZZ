package org.firstinspires.ftc.teamcode.routines;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.util.FieldPose;

/**
 * PARK
 *
 * 1. Turn off the launcher, intake, and handoff (no more scoring).
 * 2. Point the turret straight forward (so it's tucked in and safe).
 * 3. Drive to the closest park spot.
 *
 * Check the game manual to see where and how parking scores this season,
 * then put the right spots in RobotConstants (RED_NEAR_PARK / RED_FAR_PARK).
 */
public class ParkRoutine extends DriveToPoseRoutine {

    /** Park at the closest park spot. */
    public ParkRoutine(Robot robot) {
        super(robot, null);
    }

    /** Park at a specific spot (Autonomous uses this). */
    public ParkRoutine(Robot robot, FieldPose spot) {
        super(robot, spot);
    }

    @Override
    public String getName() {
        return "Park" + detourText();
    }

    @Override
    protected void onStart() {
        if (target == null) target = robot.nearestParkSpot();
        robot.setFeeding(false);
        robot.launcherOff();
        robot.intake.stop();
        robot.handoff.stop();
        robot.centerTurret();
    }

    @Override
    public boolean usesIntake() { return true; }

    @Override
    public boolean usesShooter() { return true; }
}
