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
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.opencv.Circle;
import org.firstinspires.ftc.vision.opencv.ColorBlobLocatorProcessor;
import org.firstinspires.ftc.vision.opencv.ColorRange;
import org.firstinspires.ftc.vision.opencv.ColorSpace;
import org.firstinspires.ftc.vision.opencv.ImageRegion;

import org.opencv.core.Scalar;

import java.util.List;
import java.util.Locale;

/**
 * ============================================================================
 *  POLLEN CAMERA - the webcam on the intake that finds yellow balls
 * ============================================================================
 *
 * The camera looks for "blobs" of YELLOW in the picture. A blob is a group
 * of yellow pixels touching each other. Then we:
 *   1. Throw away tiny blobs (probably not a ball - just a yellow speck)
 *   2. Throw away blobs that aren't round (a yellow sticker or shirt)
 *   3. Pick the BIGGEST round blob. Bigger in the picture = closer to us!
 *
 * Picture coordinates: (0,0) is the TOP-LEFT corner.
 * x gets bigger going RIGHT, y gets bigger going DOWN.
 */
public class PollenCamera {

    /** One ball we found in the picture. */
    public static class Pollen {
        public final double x, y;     // center of the ball in the picture (pixels)
        public final double radius;   // how big it looks (pixels) - bigger = closer

        Pollen(double x, double y, double radius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
        }

        /** How far the ball is from where it SHOULD be (lined up with the intake). + = ball is to the RIGHT. */
        public double pixelsRightOfCenter() {
            return x - RobotConstants.POLLEN_TARGET_X_PIXELS;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "x %.0f, y %.0f, r %.0f", x, y, radius);
        }
    }

    private final ColorBlobLocatorProcessor locator;
    private final VisionPortal portal;
    private Pollen nearest = null;
    private int ballCount = 0;

    // "Locking on": remember the ball we were chasing, so we don't jump between balls
    private Pollen locked = null;
    private final com.qualcomm.robotcore.util.ElapsedTime sinceLocked = new com.qualcomm.robotcore.util.ElapsedTime();

    // For tuning: the biggest yellow blob we REJECTED, and why
    private String biggestRejected = "none";

    /**
     * @param liveViewId which part of the Robot Controller screen shows this camera
     *                   (0 = the whole screen). Robot.java picks this so both webcams fit.
     */
    public PollenCamera(HardwareMap hardwareMap, int liveViewId) {
        // Only look at the lower part of the picture (balls on the floor in front of us).
        // "Unity" coordinates: left = -1, right = +1, top = +1, bottom = -1.
        double skip = 2.0 * RobotConstants.POLLEN_IGNORE_TOP_FRACTION;
        // Upside-down camera: the real "top" (far away) is at the BOTTOM of the picture.
        ImageRegion lookHere = RobotConstants.POLLEN_CAMERA_UPSIDE_DOWN
                ? ImageRegion.asUnityCenterCoordinates(-1.0, 1.0, 1.0, -1.0 + skip)
                : ImageRegion.asUnityCenterCoordinates(-1.0, 1.0 - skip, 1.0, -1.0);

        // The "blob locator" is the part that finds groups of yellow pixels.
        // Each line below is one setting (this style is called a "Builder").
        // Which yellow? The SDK's built-in YELLOW, or our own tuned numbers.
        ColorRange yellow = ColorRange.YELLOW;
        if (RobotConstants.POLLEN_USE_CUSTOM_COLOR) {
            double[] lo = RobotConstants.POLLEN_YCRCB_MIN, hi = RobotConstants.POLLEN_YCRCB_MAX;
            yellow = new ColorRange(ColorSpace.YCrCb, new Scalar(lo[0], lo[1], lo[2]), new Scalar(hi[0], hi[1], hi[2]));
        }

        locator = new ColorBlobLocatorProcessor.Builder()
                .setTargetColorRange(yellow)                   // POLLEN is yellow
                .setContourMode(ColorBlobLocatorProcessor.ContourMode.EXTERNAL_ONLY) // only the OUTLINE of each blob
                .setRoi(lookHere)
                .setDrawContours(true)                         // draws outlines on the camera stream
                .setBlurSize(5)                                // smooths the picture first
                // Fill in small dents on the edges, then shrink back to normal size.
                // (Too big a number glues two nearby balls into one big blob!)
                .setDilateSize(4)
                .setErodeSize(4)
                .setMorphOperationType(ColorBlobLocatorProcessor.MorphOperationType.CLOSING)
                .build();

        // The "Vision Portal" connects the webcam to the blob locator and runs it on every picture.
        VisionPortal.Builder builder = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, RobotConstants.WEBCAM))
                .setCameraResolution(new Size(RobotConstants.CAMERA_WIDTH, RobotConstants.CAMERA_HEIGHT))
                // MJPEG = compressed pictures. Uses less of the USB wire (important with 2 webcams).
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(locator);
        if (liveViewId != 0) builder.setLiveViewContainerId(liveViewId);
        portal = builder.build();
    }


    /** Call every loop. */
    public void update() {
        nearest = null;
        ballCount = 0;
        biggestRejected = "none";
        double biggestRejectedArea = 0;
        Pollen biggest = null;      // the biggest (closest-looking) ball
        Pollen nearLocked = null;   // the ball closest to the one we were already chasing
        double nearLockedDistance = Double.MAX_VALUE;
        boolean lockStillFresh = locked != null && sinceLocked.seconds() < 0.5;

        List<ColorBlobLocatorProcessor.Blob> blobs = locator.getBlobs();
        for (ColorBlobLocatorProcessor.Blob blob : blobs) {
            boolean tooSmall = blob.getContourArea() < RobotConstants.POLLEN_MIN_AREA;
            boolean notRound = blob.getCircularity() < RobotConstants.POLLEN_MIN_CIRCULARITY;
            if (tooSmall || notRound) {
                // Remember the biggest one we skipped, so the Pollen Camera Test can show WHY.
                if (blob.getContourArea() > biggestRejectedArea) {
                    biggestRejectedArea = blob.getContourArea();
                    biggestRejected = String.format(Locale.US, "area %d (%s), roundness %.2f (%s)",
                            blob.getContourArea(), tooSmall ? "TOO SMALL" : "ok",
                            blob.getCircularity(), notRound ? "NOT ROUND ENOUGH" : "ok");
                }
                continue;  // "continue" = skip to the next blob
            }

            Circle circle = blob.getCircle();
            double x = circle.getX();
            // Camera upside down? Then the picture is flipped left-to-right. Flip x back.
            if (RobotConstants.POLLEN_CAMERA_UPSIDE_DOWN) x = RobotConstants.CAMERA_WIDTH - x;
            Pollen ball = new Pollen(x, circle.getY(), circle.getRadius());
            ballCount++;

            if (biggest == null || ball.radius > biggest.radius) biggest = ball;
            if (lockStillFresh) {
                double d = Math.hypot(ball.x - locked.x, ball.y - locked.y);
                if (d < nearLockedDistance) {
                    nearLockedDistance = d;
                    nearLocked = ball;
                }
            }
        }

        // LOCK ON: keep chasing the same ball (the one closest to where it was a moment ago),
        // unless another ball is MUCH bigger (much closer). This stops the robot from
        // switching back and forth between two balls - which made it veer!
        if (nearLocked != null && nearLockedDistance < 60
                && (biggest == null || biggest.radius < nearLocked.radius * 1.5)) {
            nearest = nearLocked;
        } else {
            nearest = biggest;
        }
        if (nearest != null) {
            locked = nearest;
            sinceLocked.reset();
        }
    }

    /** Forget the ball we were chasing (call when starting a new search). */
    public void clearLock() {
        locked = null;
    }

    /** For tuning: the biggest yellow blob we skipped, and why. */
    public String getBiggestRejected() {
        return biggestRejected;
    }

    /** The closest ball, or null if we don't see one. */
    public Pollen getNearest() {
        return nearest;
    }

    public int getBallCount() {
        return ballCount;
    }

    /** Is the camera actually running? */
    public boolean isStreaming() {
        return portal.getCameraState() == VisionPortal.CameraState.STREAMING;
    }

    public void close() {
        portal.close();
    }
}
