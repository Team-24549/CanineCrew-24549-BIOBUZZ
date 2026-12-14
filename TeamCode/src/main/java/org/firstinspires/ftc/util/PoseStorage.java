package org.firstinspires.ftc.teamcode.util;

/**
 * PoseStorage is the robot's "sticky note" between OpModes.
 *
 * When Autonomous ends, it writes down:
 *   - where the robot ended up on the field
 *   - which alliance we were
 *   - that the turret encoder was zeroed correctly
 *
 * When TeleOp starts, it reads the sticky note so the robot already knows
 * where it is. "static" variables stay alive until the Robot Controller app
 * restarts, which is why this works.
 */
public final class PoseStorage {
    private PoseStorage() { }

    // "null" is Java's word for "nothing here yet" - like an empty box.

    /** Where the robot was at the end of the last Autonomous (null = no auto has run). */
    public static FieldPose lastPose = null;

    /** Which alliance the last Autonomous was. TeleOp starts with this choice. */
    public static Alliance lastAlliance = Alliance.RED;

    /** Which side the last Autonomous started on. */
    public static StartSide lastSide = StartSide.NEAR;

    /** True if Autonomous zeroed the turret encoder (so TeleOp should NOT zero it again). */
    public static boolean turretZeroed = false;

    // (The drivers' saved shooting spots live in SavedShootingSpots, which keeps them in a file.)

    /** Forget everything (used if the field is reset). */
    public static void clear() {
        lastPose = null;
        turretZeroed = false;
    }
}
