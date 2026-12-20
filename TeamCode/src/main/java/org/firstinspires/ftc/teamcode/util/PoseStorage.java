/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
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

    /**
     * true ONLY right after an Autonomous finishes. The next TeleOp uses the
     * auto's position, then sets this back to false. That way, running TeleOp
     * a SECOND time (practice!) doesn't use an old, wrong position.
     */
    public static boolean autoJustRan = false;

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
        autoJustRan = false;
        turretZeroed = false;
    }
}
