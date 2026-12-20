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
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.PathPlanner;

import java.util.List;

/**
 * DRIVE TO POSE - drive to a spot on the field and face a direction.
 * (Park, Drive to Shooting Position, and every Autonomous "driveTo" use this.)
 *
 * The steps:
 *   1. PLAN: ask the PathPlanner for a path that goes AROUND the HIVE stands.
 *      The path is a list of points: maybe some detour points, then the goal.
 *   2. DRIVE to each point in order. At detour points we don't slow down.
 *      At the goal we slow down and stop exactly. (Far away = push hard,
 *      close = push gently, there = stop.)
 *   3. STALL CHECK: if the wheels are pushing but we're not getting closer,
 *      something is blocking us (a robot, a game element...). Stop right away!
 *      Pushing robots can get us penalties and wears out motors.
 */
public class DriveToPoseRoutine extends Routine {
    protected FieldPose target;
    protected double maxPower;
    protected double timeoutSeconds;

    private List<FieldPose> path = null;   // planned in the first update (when we know where we are)
    private int pointIndex = 0;

    // Stall check
    private final ElapsedTime progressTimer = new ElapsedTime();
    private double bestDistance = Double.MAX_VALUE;
    private boolean blocked = false;

    public DriveToPoseRoutine(Robot robot, FieldPose target) {
        this(robot, target, RobotConstants.AUTO_DRIVE_MAX_POWER, RobotConstants.DRIVE_TO_POSE_TIMEOUT_SECONDS);
    }

    public DriveToPoseRoutine(Robot robot, FieldPose target, double maxPower, double timeoutSeconds) {
        super(robot);
        this.target = target;
        this.maxPower = maxPower;
        this.timeoutSeconds = timeoutSeconds;
    }

    @Override
    public String getName() {
        return "Drive to " + target + detourText();
    }

    /** " (1 detour)" etc. - so the drivers can see the planner working. */
    protected String detourText() {
        if (path == null || path.size() <= 1) return "";
        int detours = path.size() - 1;
        return " (" + detours + (detours == 1 ? " detour)" : " detours)");
    }

    /** true if something blocked us and we gave up. */
    public boolean wasBlocked() {
        return blocked;
    }

    /** The planned points (for the debug page). null = not planned yet. */
    public List<FieldPose> getPath() {
        return path;
    }

    @Override
    protected void onStart() { }

    private void resetProgress(double distance) {
        bestDistance = distance;
        progressTimer.reset();
    }

    @Override
    protected boolean onUpdate() {
        if (target == null) return true;

        // Safety: give up if it's taking too long
        if (timer.seconds() > timeoutSeconds) {
            endMessage = "Gave up - took too long";
            return true;
        }

        FieldPose here = robot.getPose();

        // ----- 1. PLAN (only once) -----
        if (path == null) {
            path = PathPlanner.plan(here, target, PathPlanner.hiveZones());
            pointIndex = 0;
            resetProgress(here.distanceTo(path.get(0)));
        }

        FieldPose point = path.get(pointIndex);
        boolean isGoal = (pointIndex == path.size() - 1);
        double distance = here.distanceTo(point);

        // ----- 2. DRIVE toward the current point -----
        boolean reached = robot.drivetrain.driveToward(here, point, maxPower, !isGoal);
        if (reached) {
            if (isGoal) {
                succeeded = true;
                return true;
            }
            pointIndex++;   // on to the next point!
            resetProgress(here.distanceTo(path.get(pointIndex)));
            return false;
        }

        // ----- 3. STALL CHECK -----
        // Only when we're still far away (up close we move slowly on purpose).
        if (distance > 6) {
            if (distance < bestDistance - RobotConstants.STALL_PROGRESS_INCHES) {
                resetProgress(distance);   // good, we're making progress
            } else if (progressTimer.seconds() > RobotConstants.STALL_SECONDS) {
                blocked = true;
                endMessage = "Blocked (pushing but not moving) - stopped";
                return true;
            }
        } else {
            resetProgress(distance);
        }
        return false;
    }

    @Override
    protected void onEnd(boolean interrupted) {
        robot.drivetrain.stop();
    }

    @Override
    public boolean usesDrivetrain() {
        return true;
    }
}
