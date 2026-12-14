package org.firstinspires.ftc.teamcode.vision;

import org.firstinspires.ftc.teamcode.util.Alliance;

/**
 * ============================================================================
 *  TURRET CAMERA - "any camera that can find our CELL"
 * ============================================================================
 *
 * We have TWO kinds of camera that can go on the turret:
 *   - a Limelight 3A        (LimelightVision)
 *   - a regular USB webcam  (TurretWebcamVision)
 *
 * This is an "interface": a list of things EVERY turret camera must be able
 * to do. Because both cameras follow the same list, the rest of the robot
 * (aiming, launcher speed, telemetry) doesn't care which one is plugged in!
 * You switch cameras with ONE setting: RobotConstants.TURRET_CAMERA.
 */
public interface TurretCamera {
    /** Look at the newest picture and find our best CELL. Call every loop. */
    void update(Alliance alliance);

    /** The best CELL to aim at right now, or null if we can't see one of ours. */
    CellTarget getBestTarget();

    /** Can we see one of our CELLs right now? */
    boolean hasTarget();

    /** How many AprilTags (any IDs) are in view. */
    int getTagsVisible();

    /** The ID numbers of every AprilTag in view (any alliance), like "34 35 36". */
    String getVisibleTagIds();

    /** The angle (+ = right) to the FIRST tag in view, any alliance. NaN = none. (For testing.) */
    double getAnyTagAngleDegrees();

    /** How OLD the current picture is (milliseconds) - from when it was taken until now. */
    double getLatencyMs();

    /** A short name for the Driver Station screen, like "Limelight" or "Turret webcam". */
    String getName();

    /** Turn the camera off at the end of the OpMode. */
    void stop();
}
