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
 * Where do we START the match?
 *   NEAR = the audience side of the field
 *   FAR  = the side away from the audience
 *
 * Each side has its own start, shoot, pickup, and park spots (for RED).
 *
 * We ALSO use NEAR/FAR to mean "which HIVE": each alliance has a HIVE on the
 * audience side (NEAR) and one on the far side (FAR), with a shooting spot for each.
 */
public enum StartSide {
    NEAR,
    FAR;

    public FieldPose redStart()  { return this == NEAR ? RobotConstants.RED_NEAR_START  : RobotConstants.RED_FAR_START; }
    public FieldPose redShoot()  { return this == NEAR ? RobotConstants.RED_NEAR_SHOOT  : RobotConstants.RED_FAR_SHOOT; }
    public FieldPose redPickup() { return this == NEAR ? RobotConstants.RED_NEAR_PICKUP : RobotConstants.RED_FAR_PICKUP; }
    public FieldPose redPark()   { return this == NEAR ? RobotConstants.RED_NEAR_PARK   : RobotConstants.RED_FAR_PARK; }
}
