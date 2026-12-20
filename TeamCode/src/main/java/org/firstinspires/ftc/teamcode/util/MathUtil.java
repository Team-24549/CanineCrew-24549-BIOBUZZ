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
 * Small math tools that lots of files use.
 * "static" means you can use them without making an object first: MathUtil.clamp(...)
 */
public final class MathUtil {
    private MathUtil() { }

    /** Keep a number between a low and high value. clamp(5, 0, 3) = 3 */
    public static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    /** Ignore tiny stick wiggles. If the stick is barely moved, pretend it's zero. */
    public static double deadband(double value, double deadband) {
        return Math.abs(value) < deadband ? 0.0 : value;
    }

    /**
     * Angles "wrap around": 370 degrees is the same as 10 degrees.
     * This squeezes any angle into the range -180..+180 (in radians: -PI..+PI),
     * so the robot always turns the SHORT way.
     */
    public static double wrapRadians(double angle) {
        if (Double.isNaN(angle) || Double.isInfinite(angle)) return 0;   // safety: bad number in, 0 out
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle <= -Math.PI) angle += 2 * Math.PI;
        return angle;
    }

    public static double wrapDegrees(double angle) {
        if (Double.isNaN(angle) || Double.isInfinite(angle)) return 0;
        while (angle > 180) angle -= 360;
        while (angle <= -180) angle += 360;
        return angle;
    }

    /**
     * "Linear interpolation" - reading BETWEEN the lines of a table.
     * If 50" needs 3300 RPM and 70" needs 3650 RPM, then 60" (halfway)
     * needs about 3475 RPM (halfway between). Outside the table, we use the end values.
     */
    public static double interpolate(double x, double[] xs, double[] ys) {
        if (xs.length == 0) return 0;
        if (x <= xs[0]) return ys[0];
        int last = xs.length - 1;
        if (x >= xs[last]) return ys[last];
        for (int i = 0; i < last; i++) {
            if (x <= xs[i + 1]) {
                double fraction = (x - xs[i]) / (xs[i + 1] - xs[i]);
                return ys[i] + fraction * (ys[i + 1] - ys[i]);
            }
        }
        return ys[last];
    }
}
