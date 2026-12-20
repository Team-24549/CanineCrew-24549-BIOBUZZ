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

import java.util.Locale;

/**
 * A FieldPose is "where the robot is" on the field:
 *   x       = inches forward/back on the field (+X = away from the audience)
 *   y       = inches left/right on the field   (+Y = left, looking from the audience)
 *   heading = which way the robot is facing, stored in RADIANS
 *             (0 = facing away from the audience, counter-clockwise is positive)
 *
 * RADIANS are just another way to measure angles, like inches vs. centimeters.
 * Java's math functions (sin, cos, atan2) use radians, so we store them that way.
 *     360 degrees = a full circle = 2 x PI radians (about 6.28)
 *      90 degrees = PI / 2 radians (about 1.57)
 * Math.toRadians() and Math.toDegrees() switch between the two.
 *
 * A FieldPose never changes after it is made ("immutable"). To get a new
 * spot, you make a new FieldPose. This keeps bugs away!
 */
public class FieldPose {
    public final double x;
    public final double y;
    public final double heading; // radians

    public FieldPose(double x, double y, double headingRadians) {
        this.x = x;
        this.y = y;
        this.heading = MathUtil.wrapRadians(headingRadians);
    }

    /** Make a pose using DEGREES for the heading (easier for humans to type). */
    public static FieldPose fromDegrees(double x, double y, double headingDegrees) {
        return new FieldPose(x, y, Math.toRadians(headingDegrees));
    }

    public double headingDegrees() {
        return Math.toDegrees(heading);
    }

    /** Straight-line distance (inches) from this pose to another one. Uses the Pythagorean theorem! */
    public double distanceTo(FieldPose other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    /** The field angle (radians) you would need to face to look straight at another pose. */
    public double angleTo(FieldPose other) {
        return Math.atan2(other.y - y, other.x - x);
    }

    /**
     * Flip this pose to the other alliance's side of the field.
     * Example: a red spot at y = -24 becomes a blue spot at y = +24.
     */
    public FieldPose mirrored(boolean acrossXAxis) {
        if (acrossXAxis) {
            // Flip left/right: y becomes -y, and the heading flips too.
            return new FieldPose(x, -y, -heading);
        } else {
            // Flip front/back: x becomes -x, and the heading turns the other way.
            return new FieldPose(-x, y, Math.PI - heading);
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "(x %.1f, y %.1f, %.0f deg)", x, y, headingDegrees());
    }
}
