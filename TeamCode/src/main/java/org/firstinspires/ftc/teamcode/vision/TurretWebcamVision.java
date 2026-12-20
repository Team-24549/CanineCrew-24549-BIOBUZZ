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

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 *  TURRET WEBCAM VISION - a regular USB webcam on the turret finds our CELLs
 * ============================================================================
 *
 * This does the SAME job as the Limelight, using a normal webcam and the
 * FTC SDK's AprilTag finder (it runs on the Control Hub instead of inside
 * the camera, so it's a bit slower than a Limelight).
 *
 * We give the AprilTag finder our OWN list of tags (IDs 30-45) and how big
 * they are. Knowing the real size lets it work out how FAR away each tag is
 * (a tag that looks half as big is twice as far away!).
 *
 * The SDK's directions for each tag ("ftcPose"):
 *   x = to the RIGHT of the camera,  y = straight OUT (forward),  z = UP
 *
 * To use this camera: RobotConstants.TURRET_CAMERA = TurretCameraType.WEBCAM
 */
public class TurretWebcamVision implements TurretCamera {

    private final AprilTagProcessor aprilTag;
    private final VisionPortal portal;
    private CellTarget bestTarget = null;
    private int tagsVisible = 0;
    private String visibleIds = "";
    private double anyTagAngle = Double.NaN;
    private double anyTagRoll = Double.NaN;

    /**
     * @param liveViewId which part of the Robot Controller screen shows this camera
     *                   (0 = no preview). Robot.java picks this so both webcams fit.
     */
    public TurretWebcamVision(HardwareMap hardwareMap, int liveViewId) {
        // Our list of tags: 16 tags (30 to 45), all the same size.
        AprilTagLibrary.Builder library = new AprilTagLibrary.Builder();
        for (int id = 30; id <= 45; id++) {
            library.addTag(id, "CELL tag " + id, RobotConstants.TAG_SIZE_INCHES, DistanceUnit.INCH);
        }

        AprilTagProcessor.Builder tagBuilder = new AprilTagProcessor.Builder()
                .setTagLibrary(library.build())
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .setDrawTagOutline(true);        // draws boxes around tags on the camera preview

        // CAMERA CALIBRATION - tells the SDK about the webcam's lens. Three choices, best first:
        if (RobotConstants.TURRET_WEBCAM_FX > 0 && RobotConstants.TURRET_WEBCAM_FY > 0
                && RobotConstants.TURRET_WEBCAM_CX > 0 && RobotConstants.TURRET_WEBCAM_CY > 0) {
            // 1. BEST: we measured our own calibration (all 4 numbers filled in).
            tagBuilder.setLensIntrinsics(RobotConstants.TURRET_WEBCAM_FX, RobotConstants.TURRET_WEBCAM_FY,
                    RobotConstants.TURRET_WEBCAM_CX, RobotConstants.TURRET_WEBCAM_CY);
        } else if (RobotConstants.TURRET_WEBCAM_ESTIMATE_FROM_FOV) {
            // 2. GOOD ENOUGH: ESTIMATE it from the camera's field of view (from its spec sheet).
            //    Picture a triangle from the lens to the edges of the picture:
            //    focal length = (half the picture width) / tan(half the field of view).
            //    The center of the picture is just half the width and half the height.
            double halfWidth = RobotConstants.TURRET_WEBCAM_WIDTH / 2.0;
            double halfHeight = RobotConstants.TURRET_WEBCAM_HEIGHT / 2.0;
            double focal = halfWidth / Math.tan(Math.toRadians(RobotConstants.TURRET_WEBCAM_HFOV_DEGREES / 2.0));
            tagBuilder.setLensIntrinsics(focal, focal, halfWidth, halfHeight);
        }
        // 3. Otherwise the SDK uses its built-in calibration (only for well-known webcams),
        //    or shows "User did not provide a camera calibration".
        aprilTag = tagBuilder.build();
        // Decimation = shrink the picture before searching. Bigger = faster, but can't see as far.
        aprilTag.setDecimation((float) RobotConstants.TURRET_WEBCAM_DECIMATION);

        VisionPortal.Builder builder = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, RobotConstants.TURRET_WEBCAM))
                .setCameraResolution(new Size(RobotConstants.TURRET_WEBCAM_WIDTH, RobotConstants.TURRET_WEBCAM_HEIGHT))
                // MJPEG = compressed pictures. Two webcams share the USB wires, so this helps a lot.
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(aprilTag);
        if (liveViewId != 0) builder.setLiveViewContainerId(liveViewId);
        else builder.enableLiveView(false);
        portal = builder.build();
    }

    @Override public CellTarget getBestTarget() { return bestTarget; }
    @Override public boolean hasTarget()        { return bestTarget != null; }
    @Override public int getTagsVisible()       { return tagsVisible; }
    @Override public String getVisibleTagIds()  { return visibleIds; }
    @Override public double getAnyTagAngleDegrees() { return anyTagAngle; }
    @Override public double getAnyTagRollDegrees() { return anyTagRoll; }
    @Override public String getSetupWarning()   { return ""; }
    @Override public String getName()           { return "Turret webcam"; }
    /** A webcam can't tell us exactly, so we use a measured guess from RobotConstants. */
    @Override public double getLatencyMs()      { return RobotConstants.TURRET_WEBCAM_LATENCY_MS; }
    @Override public void stop()                { portal.close(); }

    @Override
    public void update(Alliance alliance) {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        tagsVisible = detections.size();

        // Turn each tag into a Sighting. Only tags from OUR list have a size,
        // so only they get a distance ("ftcPose"). Skip any others.
        List<CellFinder.Sighting> sightings = new ArrayList<>();
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) continue;
            AprilTagSingleDetection tag = (AprilTagSingleDetection) detection;
            if (tag.metadata == null || tag.ftcPose == null) continue;
            sightings.add(new CellFinder.Sighting(
                    tag.id,
                    tag.ftcPose.x,      // right
                    tag.ftcPose.y,      // forward
                    tag.ftcPose.roll));
        }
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
