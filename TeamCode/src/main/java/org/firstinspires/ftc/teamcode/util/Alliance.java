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

import org.firstinspires.ftc.teamcode.RobotConstants;

/**
 * Which team color are we this match? RED or BLUE.
 *
 * We only type field positions for RED in RobotConstants.
 * This class flips them for BLUE automatically, so we never type everything twice.
 */
public enum Alliance {
    RED,
    BLUE;

    /** Give this method a RED field position. It returns the right position for THIS alliance. */
    public FieldPose fix(FieldPose redPose) {
        if (this == RED) return redPose;
        return redPose.mirrored(RobotConstants.BLUE_MIRRORS_ACROSS_X_AXIS);
    }

    /** Is this AprilTag ID on one of OUR alliance's CELLs? */
    public boolean ownsTag(int id) {
        if (this == RED) return id >= 30 && id <= 37;
        return id >= 38 && id <= 45;
    }

    /** Field heading (radians) that is "stick forward" for our drivers in field-centric mode. */
    public double driverForwardRadians() {
        double red = Math.toRadians(RobotConstants.RED_DRIVER_FORWARD_DEGREES);
        if (this == RED) return red;
        // Flip it the same way positions are flipped
        return FieldPose.fromDegrees(0, 0, RobotConstants.RED_DRIVER_FORWARD_DEGREES)
                .mirrored(RobotConstants.BLUE_MIRRORS_ACROSS_X_AXIS).heading;
    }
}
