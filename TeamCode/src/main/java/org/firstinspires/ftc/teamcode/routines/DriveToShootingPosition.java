/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.routines;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.util.SavedShootingSpots;
import org.firstinspires.ftc.teamcode.util.StartSide;

/**
 * DRIVE TO SHOOTING POSITION
 *
 * Each alliance has TWO HIVEs: one on the audience side (NEAR) and one on
 * the far side (FAR). Each one has its own shooting spot.
 *
 * 1. Pick the side:
 *      - "closest" version: whichever HIVE the robot is closer to right now
 *      - "NEAR" or "FAR" version: the side the driver asked for
 * 2. Pick the spot on that side: the one the drivers SAVED (kept in a file, so it
 *    lasts from match to match), or else the default
 *    from RobotConstants (RED_NEAR_SHOOT / RED_FAR_SHOOT).
 * 3. Start spinning the launcher and turn on auto-aim WHILE we drive
 *    (so we're ready to shoot the moment we arrive - saves time!).
 * 4. Drive there.
 *
 * Note: our position comes from wheel encoders, which drift a little.
 * That's OK here - the turret aims itself, so we only need to be CLOSE.
 */
public class DriveToShootingPosition extends DriveToPoseRoutine {
    /** The side the driver asked for, or null = "whichever is closest". */
    private final StartSide requestedSide;
    private StartSide chosenSide;

    /** Drive to the shooting spot for whichever HIVE is closest. */
    public DriveToShootingPosition(Robot robot) {
        this(robot, null);
    }

    /** Drive to the shooting spot for a specific HIVE (NEAR or FAR). */
    public DriveToShootingPosition(Robot robot, StartSide side) {
        super(robot, null);   // we pick the exact spot in onStart, when we know where we are
        this.requestedSide = side;
    }

    @Override
    public String getName() {
        return "Drive to Shooting Position (" + (chosenSide == null ? "closest" : chosenSide.toString()) + ")"
                + detourText();
    }

    @Override
    public boolean isSameAs(Routine other) {
        // Same only if it's ALSO a DriveToShootingPosition asking for the same side.
        // That way, pressing "FAR" while driving to NEAR switches to FAR.
        return other instanceof DriveToShootingPosition
                && ((DriveToShootingPosition) other).requestedSide == requestedSide;
    }

    /** Keep the launcher spinning on the way, so it's at speed when we arrive. */
    @Override
    public boolean wantsLauncherOn() {
        return true;
    }

    @Override
    protected void onStart() {
        chosenSide = (requestedSide != null) ? requestedSide : robot.closestSide();
        target = robot.shootingSpotFor(chosenSide,
                SavedShootingSpots.get(chosenSide, robot.getAlliance()));
        robot.launcherOn();
        robot.setAutoAim(true);
    }
}
