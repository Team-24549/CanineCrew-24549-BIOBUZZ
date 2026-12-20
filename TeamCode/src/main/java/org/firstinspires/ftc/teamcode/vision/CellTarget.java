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

import java.util.Locale;

/**
 * What a turret camera found: where one CELL is compared to the camera.
 * (Both the Limelight and the turret webcam give us one of these.)
 */
public class CellTarget {
    public final int cellIndex;          // 0 = red far, 1 = red audience, 2 = blue audience, 3 = blue far
    public final double angleDegrees;    // + = the CELL is to the RIGHT of where the camera points
    public final double distanceInches;  // flat distance from the camera to the CELL
    public final int tagsSeen;           // how many of the 4 tags we could see
    public final double rollDegrees;     // tilt of the tags (used to spot upside-down CELLs)

    public CellTarget(int cellIndex, double angleDegrees, double distanceInches, int tagsSeen, double rollDegrees) {
        this.cellIndex = cellIndex;
        this.angleDegrees = angleDegrees;
        this.distanceInches = distanceInches;
        this.tagsSeen = tagsSeen;
        this.rollDegrees = rollDegrees;
    }

    public String cellName() {
        switch (cellIndex) {
            case 0: return "Red far";
            case 1: return "Red audience";
            case 2: return "Blue audience";
            default: return "Blue far";
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s: %.1f deg, %.0f in, %d tags, roll %.0f",
                cellName(), angleDegrees, distanceInches, tagsSeen, rollDegrees);
    }
}
