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

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.subsystems.Handoff;

/**
 * SHOOT ALL - aim, spin up, and shoot every ball we're holding.
 *
 * The Robot class only feeds a ball when the launcher is at speed AND the
 * turret is aimed. After each shot the wheel slows down for a moment, so
 * feeding pauses by itself until the wheel speeds back up. Then the next
 * ball goes. Bang... bang... bang!
 *
 * We know we're done when:
 *   - we counted enough shots (from the launcher "speed dips"), OR
 *   - we've been feeding long enough that every ball must be gone, OR
 *   - we hit the time limit (safety).
 *
 * The drivers can still drive while this runs.
 */
public class ShootAllRoutine extends Routine {
    private final int ballCount;
    private final double timeoutSeconds;
    private final boolean stopLauncherWhenDone;

    private int shotsAtStart;
    private double secondsFeeding = 0;
    private final ElapsedTime loopTimer = new ElapsedTime();

    /** Shoot `ballCount` balls. In TeleOp we use 3 (or however many the robot can hold). */
    public ShootAllRoutine(Robot robot, int ballCount, double timeoutSeconds, boolean stopLauncherWhenDone) {
        super(robot);
        this.ballCount = ballCount;
        this.timeoutSeconds = timeoutSeconds;
        this.stopLauncherWhenDone = stopLauncherWhenDone;
    }

    public ShootAllRoutine(Robot robot) {
        this(robot, RobotConstants.PRELOAD_COUNT, 5.0, false);
    }

    private int shotsTaken() {
        return robot.launcher.getShotsCounted() - shotsAtStart;
    }

    @Override
    public String getName() {
        return "Shoot All (" + shotsTaken() + "/" + ballCount + ")";
    }

    @Override
    protected void onStart() {
        shotsAtStart = robot.launcher.getShotsCounted();
        secondsFeeding = 0;
        loopTimer.reset();
        robot.setAutoAim(true);
        robot.launcherOn();
    }

    @Override
    protected boolean onUpdate() {
        double dt = loopTimer.seconds();
        loopTimer.reset();

        robot.setFeeding(true);
        if (robot.handoff.getState() == Handoff.State.FEED) {
            secondsFeeding += dt;  // add up how long balls have actually been pushed
        }

        boolean countedAll = shotsTaken() >= ballCount;
        // Backup in case the speed-dip detector misses a shot:
        boolean fedLongEnough = secondsFeeding >= ballCount * RobotConstants.FEED_SECONDS_PER_BALL + 0.3;
        boolean outOfTime = timer.seconds() > timeoutSeconds;

        if (countedAll || fedLongEnough) succeeded = true;
        return countedAll || fedLongEnough || outOfTime;
    }

    @Override
    protected void onEnd(boolean interrupted) {
        robot.setFeeding(false);
        if (stopLauncherWhenDone) robot.launcherOff();
    }

    @Override public boolean usesShooter() { return true; }
    @Override public boolean usesIntake()  { return RobotConstants.INTAKE_HELPS_FEED; }
}
