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

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 *  PATH PLANNER - drive AROUND the HIVE stands instead of into them
 * ============================================================================
 *
 * We pretend each HIVE stand is a CIRCLE on the floor (a "keep-out zone").
 * The circle is a bit bigger than the real stand, because:
 *    - the robot has a width (its CENTER can't get closer than half its width)
 *    - our position drifts a little, so we add a safety margin
 *
 * HOW IT PLANS (like walking around a table instead of through it):
 *   1. Draw a straight line from where we are to where we want to go.
 *   2. Does the line pass through a keep-out circle?
 *        NO  -> great, drive straight there.
 *        YES -> pick a "detour point" just beside the circle, on whichever
 *               side the line was already closer to. Drive there first.
 *   3. From the detour point, do it again (in case another HIVE is in the way).
 *
 * GEOMETRY USED: the closest point on a line to a circle's center.
 * If that closest point is INSIDE the circle, the line hits the circle!
 */
public final class PathPlanner {
    private PathPlanner() { }

    /**
     * A keep-out circle: center (x, y) and two sizes, in inches.
     *   radius     = the NORMAL keep-out size (includes the drift safety margin)
     *   hardRadius = the "never, ever" size: the stand + half the robot. We use this
     *                smaller one when a spot we're driving to/from is close to the HIVE.
     */
    public static class Circle {
        public final double x, y, radius, hardRadius;
        public Circle(double x, double y, double radius, double hardRadius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.hardRadius = hardRadius;
        }
        boolean contains(double px, double py) {
            return Math.hypot(px - x, py - y) < radius;
        }
        boolean hardContains(double px, double py) {
            return Math.hypot(px - x, py - y) < hardRadius;
        }
        boolean sameSpot(Circle other) {
            return other.x == x && other.y == y;
        }
    }

    /** The 4 HIVE keep-out circles (both alliances' HIVEs - they're all in the way!). */
    public static List<Circle> hiveZones() {
        List<Circle> zones = new ArrayList<>();
        if (!RobotConstants.AVOID_HIVES) return zones;

        // Robot center must stay at least (HIVE radius + robot half-width + margin) away.
        // We use the robot's DIAGONAL half-size, so even a corner can't clip the stand.
        double robotHalfDiagonal = Math.hypot(RobotConstants.ROBOT_HALF_LENGTH_INCHES,
                RobotConstants.ROBOT_HALF_WIDTH_INCHES);
        double radius = RobotConstants.HIVE_BASE_RADIUS_INCHES + robotHalfDiagonal
                + RobotConstants.HIVE_SAFETY_MARGIN_INCHES;
        // The "never, ever" size: just the stand plus half the robot's width. No extra margin.
        double hardRadius = RobotConstants.HIVE_BASE_RADIUS_INCHES
                + Math.min(RobotConstants.ROBOT_HALF_LENGTH_INCHES, RobotConstants.ROBOT_HALF_WIDTH_INCHES);

        for (FieldPose red : new FieldPose[]{RobotConstants.RED_HIVE_AUDIENCE_CENTER, RobotConstants.RED_HIVE_FAR_CENTER}) {
            FieldPose blue = Alliance.BLUE.fix(red);
            zones.add(new Circle(red.x, red.y, radius, hardRadius));
            zones.add(new Circle(blue.x, blue.y, radius, hardRadius));
        }
        return zones;
    }

    /**
     * Plan a path from start to goal that goes around the keep-out circles.
     * @return the list of points to drive to, IN ORDER. The LAST one is always the goal.
     */
    public static List<FieldPose> plan(FieldPose start, FieldPose goal, List<Circle> zones) {
        List<FieldPose> path = new ArrayList<>();
        FieldPose from = start;

        for (int i = 0; i < RobotConstants.MAX_DETOURS; i++) {
            Circle blocker = firstBlocker(from, goal, zones);
            if (blocker == null) break;               // clear shot to the goal!

            FieldPose detour = detourPoint(from, goal, blocker, zones);
            if (detour == null) break;                // couldn't find a good detour - just go straight
            // Face the final direction while we drive, so we arrive ready.
            detour = new FieldPose(detour.x, detour.y, goal.heading);
            path.add(detour);
            from = detour;
        }
        path.add(goal);
        return path;
    }

    /**
     * Which circle does the line from A to B hit FIRST? (null = none)
     *
     * If A or B is inside a circle's NORMAL size (for example, a shooting spot
     * saved close to a HIVE), we switch to that circle's smaller HARD size,
     * so we can still get there without driving through the stand.
     * If A or B is inside even the HARD size, we skip that circle (we can't avoid it).
     */
    static Circle firstBlocker(FieldPose a, FieldPose b, List<Circle> zones) {
        Circle first = null;
        double firstAlong = Double.MAX_VALUE;
        for (Circle zone : zones) {
            Circle c = zone;
            if (zone.contains(a.x, a.y) || zone.contains(b.x, b.y)) {
                if (zone.hardContains(a.x, a.y) || zone.hardContains(b.x, b.y)) continue;
                c = new Circle(zone.x, zone.y, zone.hardRadius, zone.hardRadius);  // use the smaller size
            }
            double along = hitDistance(a, b, c);
            if (along >= 0 && along < firstAlong) {
                firstAlong = along;
                first = c;
            }
        }
        return first;
    }

    /**
     * Does the line segment from A to B pass through circle C?
     * @return how far along the line (0 to 1) the closest point is, or -1 if it doesn't hit.
     */
    static double hitDistance(FieldPose a, FieldPose b, Circle c) {
        double dx = b.x - a.x, dy = b.y - a.y;
        double lengthSquared = dx * dx + dy * dy;
        if (lengthSquared < 1e-6) return -1;

        // "t" = how far along the line (0 = at A, 1 = at B) the point closest to the circle's center is.
        double t = ((c.x - a.x) * dx + (c.y - a.y) * dy) / lengthSquared;
        t = MathUtil.clamp(t, 0, 1);
        double closestX = a.x + t * dx;
        double closestY = a.y + t * dy;

        return c.contains(closestX, closestY) ? t : -1;
    }

    /**
     * Find a point beside circle C so we can go A -> point -> B without hitting it.
     * We try the side the line already leans toward first (shorter), then the other side.
     */
    static FieldPose detourPoint(FieldPose a, FieldPose b, Circle c, List<Circle> zones) {
        double dx = b.x - a.x, dy = b.y - a.y;
        double length = Math.hypot(dx, dy);
        // "Perpendicular" = a direction at a right angle to our line (turn (dx, dy) by 90 degrees).
        double perpX = -dy / length, perpY = dx / length;

        // Which side of the circle's center does the line pass on? (+1 or -1)
        double side = Math.signum((a.x - c.x) * perpX + (a.y - c.y) * perpY);
        if (side == 0) side = 1;

        // Try: preferred side, then the other side. Start just outside the circle,
        // and push farther out if the new legs would still clip it.
        for (double trySide : new double[]{side, -side}) {
            for (double push = 1.25; push <= 2.0; push += 0.25) {
                double px = c.x + trySide * perpX * c.radius * push;
                double py = c.y + trySide * perpY * c.radius * push;
                if (!insideField(px, py)) continue;
                FieldPose p = new FieldPose(px, py, b.heading);
                boolean leg1Clear = hitDistance(a, p, c) < 0;
                boolean leg2Clear = hitDistance(p, b, c) < 0;
                boolean notInOtherZone = true;
                for (Circle other : zones) {
                    if (!other.sameSpot(c) && other.contains(px, py)) notInOtherZone = false;
                }
                if (leg1Clear && leg2Clear && notInOtherZone) return p;
            }
        }
        return null;
    }

    /** Can the robot's CENTER be here without the robot hitting a wall? */
    static boolean insideField(double x, double y) {
        double limit = RobotConstants.FIELD_WALL_DISTANCE_INCHES
                - Math.max(RobotConstants.ROBOT_HALF_LENGTH_INCHES, RobotConstants.ROBOT_HALF_WIDTH_INCHES) - 1;
        return Math.abs(x) <= limit && Math.abs(y) <= limit;
    }
}
