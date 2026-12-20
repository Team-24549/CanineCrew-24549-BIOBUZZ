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

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 *  LIMELIGHT VISION - the Limelight 3A on the turret finds our CELLs
 * ============================================================================
 *
 * An AprilTag is like a QR code made for robots. Each one has an ID number.
 * The Limelight camera finds them by itself and tells us EXACTLY where each
 * tag is compared to the camera (left/right, up/down, and how far away).
 *
 * We turn each tag into a "Sighting" and let CellFinder figure out where
 * the middle of each CELL's row of tags is.
 *
 * Limelight's own directions ("camera space"):
 *   x = to the RIGHT of the camera,  y = DOWN,  z = straight OUT of the lens
 * The Limelight measures in METERS, so we change to inches.
 *
 * To use this camera: RobotConstants.TURRET_CAMERA = TurretCameraType.LIMELIGHT
 */
public class LimelightVision implements TurretCamera {

    private static final double METERS_TO_INCHES = 39.3701;

    private final Limelight3A limelight;
    private CellTarget bestTarget = null;
    private int tagsVisible = 0;
    private String visibleIds = "";
    private double anyTagAngle = Double.NaN;
    private double anyTagRoll = Double.NaN;
    private double latencyMs = 0;
    private String setupWarning = "";

    public LimelightVision(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, RobotConstants.LIMELIGHT);
        limelight.setPollRateHz(100);  // ask the Limelight for new data 100 times a second
        limelight.pipelineSwitch(RobotConstants.LIMELIGHT_APRILTAG_PIPELINE);
        limelight.start();
    }

    @Override public CellTarget getBestTarget() { return bestTarget; }
    @Override public boolean hasTarget()        { return bestTarget != null; }
    @Override public int getTagsVisible()       { return tagsVisible; }
    @Override public String getVisibleTagIds()  { return visibleIds; }
    @Override public double getAnyTagAngleDegrees() { return anyTagAngle; }
    @Override public double getAnyTagRollDegrees() { return anyTagRoll; }
    @Override public String getSetupWarning()   { return setupWarning; }
    @Override public String getName()           { return "Limelight"; }
    @Override public double getLatencyMs()      { return latencyMs; }
    @Override public void stop()                { limelight.stop(); }

    @Override
    public void update(Alliance alliance) {
        bestTarget = null;
        tagsVisible = 0;
        visibleIds = "";
        anyTagAngle = Double.NaN;
        anyTagRoll = Double.NaN;

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) return;
        if (result.getStaleness() > RobotConstants.LIMELIGHT_MAX_AGE_MS) return; // picture too old

        // The Limelight tells us exactly how old its picture is:
        // time to take the picture + time to find the tags + time since it sent the answer.
        latencyMs = result.getCaptureLatency() + result.getTargetingLatency() + result.getStaleness();

        List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
        if (tags == null) return;
        tagsVisible = tags.size();

        // Turn each Limelight tag into a Sighting (in inches)
        List<CellFinder.Sighting> sightings = new ArrayList<>();
        boolean no3D = false;
        for (LLResultTypes.FiducialResult tag : tags) {
            Pose3D pose = tag.getTargetPoseCameraSpace();
            double right = pose == null ? 0 : pose.getPosition().x * METERS_TO_INCHES;
            double forward = pose == null ? 0 : pose.getPosition().z * METERS_TO_INCHES;
            double roll = pose == null ? 0 : pose.getOrientation().getRoll(AngleUnit.DEGREES);

            if (forward <= 0.1) {
                // No 3D position! This happens when "Full 3D" is OFF in the Limelight's settings.
                // Backup plan: we still know the tag's LEFT/RIGHT angle (tx), so we can still AIM.
                // We pretend it's 60 inches away (so launcher speeds won't be right until 3D is on).
                no3D = true;
                double assumed = 60;
                right = Math.tan(Math.toRadians(tag.getTargetXDegrees())) * assumed;
                forward = assumed;
                roll = 0;   // can't tell if it's upside down without 3D
            }
            sightings.add(new CellFinder.Sighting(tag.getFiducialId(), right, forward, roll));
        }
        setupWarning = no3D ? "Limelight has no 3D data: turn ON 'Full 3D' in its AprilTag pipeline" : "";
        // Remember every ID we saw, and the angle to the first one (for the Turret Aim Test)
        StringBuilder ids = new StringBuilder();
        for (CellFinder.Sighting sighting : sightings) ids.append(sighting.id).append(' ');
        visibleIds = ids.toString().trim();
        anyTagAngle = sightings.isEmpty() ? Double.NaN
                : Math.toDegrees(Math.atan2(sightings.get(0).rightInches, sightings.get(0).forwardInches))
                  * (RobotConstants.TURRET_CAMERA_UPSIDE_DOWN ? -1 : 1);

        anyTagRoll = sightings.isEmpty() ? Double.NaN : sightings.get(0).rollDegrees;

        bestTarget = CellFinder.findBest(alliance, sightings);
    }
}
