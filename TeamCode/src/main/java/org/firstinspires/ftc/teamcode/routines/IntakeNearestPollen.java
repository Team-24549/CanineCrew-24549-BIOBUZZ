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
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.vision.PollenCamera;

/**
 * INTAKE NEAREST POLLEN
 *
 * Uses the webcam on the intake to chase down the closest yellow ball.
 *
 * The steps (states):
 *   SEARCH   - No ball in sight? Spin slowly and look around.
 *   APPROACH - See a ball! Steer so it lines up with the intake,
 *              and drive toward it with the intake running.
 *   SWALLOW  - The ball is so close the camera is about to lose it.
 *              Keep driving straight for a moment to gulp it in.
 *
 * Steering trick: if the ball is to the RIGHT of where it should be, turn
 * RIGHT. The farther right it is, the harder we turn (up to a limit). When it's
 * lined up, we drive straight. (That's another P controller!)
 *
 * THREE tricks keep the driving smooth instead of jittery:
 *   1. SMOOTHING: the camera's ball position wiggles a little in every picture.
 *      We blend each new position with the old one, so tiny wiggles cancel out.
 *   2. DEADBAND: if the ball is ALMOST centered, don't steer at all.
 *   3. RAMPING: drive power can only change a little each loop, so the robot
 *      speeds up and slows down smoothly instead of jerking.
 */
public class IntakeNearestPollen extends Routine {

    private enum State { SEARCH, APPROACH, SWALLOW }

    private State state = State.SEARCH;
    private final ElapsedTime stateTimer = new ElapsedTime();
    private final ElapsedTime lostTimer = new ElapsedTime();
    private double lastRadius = 0;

    // Smoothing + ramping
    private double smoothError = 0;       // smoothed "how far off-center" (pixels)
    private boolean haveSmoothError = false;
    private double currentForward = 0, currentTurn = 0;   // the powers we're actually sending

    public IntakeNearestPollen(Robot robot) {
        super(robot);
    }

    @Override
    public String getName() {
        return "Intake Nearest Pollen (" + state + ")";
    }

    @Override
    protected void onStart() {
        goTo(State.SEARCH);
        currentForward = 0;
        currentTurn = 0;
        if (robot.pollenCamera != null) robot.pollenCamera.clearLock();
        robot.intake.in();
    }

    private void goTo(State newState) {
        state = newState;
        stateTimer.reset();
        lostTimer.reset();          // fresh start for the "did we lose the ball?" timer
        haveSmoothError = false;    // start smoothing over with the next ball we see
    }

    /** Send drive power, but only let it change a little bit each loop (smooth ramping). */
    private void smoothDrive(double forward, double turn) {
        double step = RobotConstants.POLLEN_MAX_POWER_CHANGE;
        currentForward += MathUtil.clamp(forward - currentForward, -step, step);
        currentTurn += MathUtil.clamp(turn - currentTurn, -step, step);
        robot.drivetrain.driveRobotCentric(currentForward, 0, currentTurn);
    }

    @Override
    protected boolean onUpdate() {
        if (robot.pollenCamera == null) return true;                          // no camera = can't do this
        if (timer.seconds() > RobotConstants.POLLEN_ROUTINE_TIMEOUT) return true; // took too long

        robot.intake.in();  // keep the intake running the whole time
        PollenCamera.Pollen ball = robot.pollenCamera.getNearest();

        // If the intake is on the BACK of the robot, "toward the ball" means driving backward.
        double towardIntake = RobotConstants.INTAKE_ON_FRONT ? 1.0 : -1.0;

        switch (state) {
            case SEARCH:
                if (ball != null) {
                    goTo(State.APPROACH);
                } else if (stateTimer.seconds() > RobotConstants.POLLEN_SEARCH_SECONDS) {
                    return true;  // looked everywhere, no balls. Give up.
                } else {
                    smoothDrive(0, RobotConstants.POLLEN_SEARCH_TURN_POWER);
                }
                break;

            case APPROACH:
                if (ball == null) {
                    // No ball in THIS picture. Keep going straight (gently) for a moment -
                    // the camera often misses a ball for one picture, that's normal.
                    if (lostTimer.seconds() > RobotConstants.POLLEN_LOST_SECONDS) {
                        // Really lost. If it was big (close), it's probably under the intake now!
                        goTo(lastRadius > RobotConstants.POLLEN_CLOSE_RADIUS_PIXELS * 0.7
                                ? State.SWALLOW : State.SEARCH);
                    }
                    smoothDrive(towardIntake * RobotConstants.POLLEN_APPROACH_POWER * 0.5, 0);
                    break;
                }
                lostTimer.reset();
                lastRadius = ball.radius;

                if (ball.radius >= RobotConstants.POLLEN_CLOSE_RADIUS_PIXELS) {
                    goTo(State.SWALLOW);
                    break;
                }

                // 1. SMOOTHING: blend the new position with the old one.
                double error = ball.pixelsRightOfCenter();
                if (!haveSmoothError) {
                    smoothError = error;
                    haveSmoothError = true;
                } else {
                    double a = RobotConstants.POLLEN_SMOOTHING;
                    smoothError = a * error + (1 - a) * smoothError;
                }

                // 2. DEADBAND: almost centered = don't steer.
                double steerError = Math.abs(smoothError) < RobotConstants.POLLEN_STEER_DEADBAND_PIXELS ? 0 : smoothError;

                // Ball right of center -> turn right (negative turn = clockwise). Limit how hard.
                double turn = MathUtil.clamp(-steerError * RobotConstants.POLLEN_STEER_KP,
                        -RobotConstants.POLLEN_MAX_TURN, RobotConstants.POLLEN_MAX_TURN);
                // Drive slower when the ball is far off to the side (so we turn toward it first).
                double offCenter = Math.min(1.0, Math.abs(smoothError) / (RobotConstants.CAMERA_WIDTH / 2.0));
                double forward = RobotConstants.POLLEN_APPROACH_POWER * (1.0 - 0.6 * offCenter);

                // 3. RAMPING happens inside smoothDrive
                smoothDrive(towardIntake * forward, turn);
                break;

            case SWALLOW:
                smoothDrive(towardIntake * RobotConstants.POLLEN_APPROACH_POWER, 0);
                if (stateTimer.seconds() > RobotConstants.POLLEN_SWALLOW_SECONDS) {
                    succeeded = true;
                    return true;
                }
                break;
        }
        return false;
    }

    @Override
    protected void onEnd(boolean interrupted) {
        robot.drivetrain.stop();
        robot.intake.stop();
    }

    @Override public boolean usesDrivetrain() { return true; }
    @Override public boolean usesIntake()     { return true; }
}
