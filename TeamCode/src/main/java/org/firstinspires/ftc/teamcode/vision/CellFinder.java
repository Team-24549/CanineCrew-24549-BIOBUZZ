/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.vision;

import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.List;

/**
 * ============================================================================
 *  CELL FINDER - turns a list of AprilTags into "aim HERE"
 * ============================================================================
 *
 * Each CELL has a ROW of 4 AprilTags under it. We want to aim at the MIDDLE
 * of the row (that's where the CELL opening is). Sometimes we only see 1, 2,
 * or 3 of the tags (a robot might be in the way), so we do some geometry to
 * find the middle anyway.
 *
 * Both turret cameras (Limelight and webcam) turn what they see into a list
 * of Sightings, then hand them to this class. Same math for both cameras!
 */
public final class CellFinder {
    private CellFinder() { }

    /** One AprilTag the camera saw. */
    public static class Sighting {
        public final int id;
        public final double rightInches;    // how far to the RIGHT of the camera
        public final double forwardInches;  // how far straight OUT from the camera
        public final double rollDegrees;    // how tilted the tag is (about 180 = upside down)

        public Sighting(int id, double rightInches, double forwardInches, double rollDegrees) {
            this.id = id;
            this.rightInches = rightInches;
            this.forwardInches = forwardInches;
            this.rollDegrees = rollDegrees;
        }
    }

    /**
     * Check each of the 4 CELLs. Return the one of OURS that is closest to
     * where the turret is already pointing (so the turret doesn't flip-flop
     * between two CELLs). null = can't see any of ours.
     */
    public static CellTarget findBest(Alliance alliance, List<Sighting> sightings) {
        // Camera mounted upside down? Then everything it sees is flipped: right looks like
        // left, and every tag looks upside down. Flip it back before doing any math.
        if (RobotConstants.TURRET_CAMERA_UPSIDE_DOWN) {
            List<Sighting> flipped = new java.util.ArrayList<>();
            for (Sighting s : sightings) {
                double roll = s.rollDegrees + 180;
                if (roll > 180) roll -= 360;
                flipped.add(new Sighting(s.id, -s.rightInches, s.forwardInches, roll));
            }
            sightings = flipped;
        }

        CellTarget best = null;
        for (int cell = 0; cell < 4; cell++) {
            int firstId = RobotConstants.FIRST_CELL_TAG_ID_FOR(cell);
            if (!alliance.ownsTag(firstId)) continue;

            CellTarget target = findCell(cell, firstId, sightings);
            if (target == null) continue;
            if (RobotConstants.SKIP_UPSIDE_DOWN_CELLS
                    && Math.abs(target.rollDegrees) > RobotConstants.UPSIDE_DOWN_ROLL_DEGREES) {
                continue; // upside-down CELL can't be scored
            }
            if (best == null || Math.abs(target.angleDegrees) < Math.abs(best.angleDegrees)) {
                best = target;
            }
        }
        return best;
    }

    /** Use the tags we can see in one row to find the middle of that row. */
    static CellTarget findCell(int cellIndex, int firstId, List<Sighting> sightings) {
        // Remember the first and last tag we see in this row (by position in the row 0..3)
        double firstX = 0, firstZ = 0, lastX = 0, lastZ = 0, rollSum = 0;
        int firstSlot = -1, lastSlot = -1, count = 0;

        for (Sighting tag : sightings) {
            int slot = tag.id - firstId;   // 0, 1, 2, or 3 if it's in this row
            if (slot < 0 || slot > 3) continue;

            double x = tag.rightInches;
            double z = tag.forwardInches;
            rollSum += tag.rollDegrees;
            count++;

            if (firstSlot < 0 || slot < firstSlot) { firstSlot = slot; firstX = x; firstZ = z; }
            if (lastSlot < 0 || slot > lastSlot)   { lastSlot = slot;  lastX = x;  lastZ = z; }
        }
        if (count == 0) return null;

        // "step" = how far (right and forward) it is from one tag to the next one in the row.
        double stepX, stepZ;
        if (lastSlot > firstSlot) {
            // We see 2+ tags: measure the step directly. This works even if we see the row at an angle!
            stepX = (lastX - firstX) / (lastSlot - firstSlot);
            stepZ = (lastZ - firstZ) / (lastSlot - firstSlot);
        } else {
            // Only 1 tag: guess the row is straight across in front of us.
            stepX = RobotConstants.TAG_IDS_INCREASE_LEFT_TO_RIGHT
                    ? RobotConstants.TAG_SPACING_INCHES : -RobotConstants.TAG_SPACING_INCHES;
            stepZ = 0;
        }

        // The middle of a row of 4 is at slot 1.5 (between tag 1 and tag 2).
        double centerX = firstX + (1.5 - firstSlot) * stepX;
        double centerZ = firstZ + (1.5 - firstSlot) * stepZ;

        double angle = Math.toDegrees(Math.atan2(centerX, centerZ));
        double distance = Math.hypot(centerX, centerZ);
        return new CellTarget(cellIndex, angle, distance, count, rollSum / count);
    }
}
