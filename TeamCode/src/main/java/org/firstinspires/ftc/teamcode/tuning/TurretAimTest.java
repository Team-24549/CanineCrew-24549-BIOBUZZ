/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.tuning;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;
import org.firstinspires.ftc.teamcode.vision.CellTarget;

import java.util.Locale;

/**
 * TURRET AIM TEST - find out WHY the turret isn't aiming right.
 *
 * Auto-aim depends on 4 things being right. This test checks each one, in order:
 *
 *   CHECK 1 - TURRET DIRECTION: push the stick LEFT. The turret should turn LEFT
 *             and "Turret angle" should go UP.
 *             Wrong? Flip TURRET_REVERSED.
 *
 *   CHECK 2 - CAMERA DIRECTION: hold a tag in front of the camera, then move it to
 *             the RIGHT side of the picture. "Tag angle" should go POSITIVE (+).
 *             Wrong? The camera is upside down - flip TURRET_CAMERA_UPSIDE_DOWN.
 *
 *   CHECK 3 - ALLIANCE: auto-aim ONLY aims at OUR alliance's tags.
 *             RED = tags 30-37, BLUE = tags 38-45. Pick the alliance that matches
 *             the tags you're holding (X = BLUE, B = RED).
 *
 *   CHECK 4 - AIM: hold A. The turret should turn TOWARD the tags and stop when
 *             they're centered. (This test uses the CAMERA ONLY - no position guessing.)
 *
 * The turret starts at 0 = wherever it's pointing when you press INIT, so point it
 * straight forward first. Soft stops (90 degrees each side) are ON.
 */
@TeleOp(name = "Turret Aim Test", group = "Tuning")
public class TurretAimTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        robot.turret.zeroHere();
        robot.setPoseTrusted(false);   // camera only - never guess from field position
        ButtonEdge edges = new ButtonEdge();

        telemetry.addLine("Point the turret STRAIGHT forward, then press PLAY.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.x) robot.setAlliance(Alliance.BLUE);
            if (gamepad1.b) robot.setAlliance(Alliance.RED);

            // Hold A = auto-aim (camera only). Otherwise: stick turns the turret by hand.
            if (gamepad1.a) {
                robot.setAutoAim(true);
            } else {
                robot.setAutoAim(false);
                double stick = Math.abs(gamepad1.left_stick_x) > 0.1 ? gamepad1.left_stick_x : 0;
                robot.turret.setManualPower(-stick * RobotConstants.TURRET_MANUAL_POWER);  // stick LEFT = turret LEFT
            }
            if (edges.justPressed("zero", gamepad1.y)) robot.turret.zeroHere();

            robot.update();

            // ----- Screen -----
            telemetry.addLine("HOLD A = auto-aim | stick = turn by hand | X = BLUE, B = RED | Y = re-zero");
            telemetry.addData("Alliance", robot.getAlliance()
                    + (robot.getAlliance() == Alliance.RED ? "  (aims at tags 30-37)" : "  (aims at tags 38-45)"));

            telemetry.addLine("--- CHECK 1: stick LEFT -> turret LEFT, angle goes UP ---");
            telemetry.addData("Turret angle", String.format(Locale.US, "%.1f deg (target %.1f)",
                    robot.turret.getAngleDegrees(), robot.turret.getTargetAngle()));

            telemetry.addLine("--- CHECK 2: tag on RIGHT side of picture -> angle is + ---");
            if (robot.turretCamera == null) {
                telemetry.addLine("TURRET CAMERA MISSING - check the configuration name");
            } else {
                telemetry.addData("Turret camera", robot.turretCamera.getName());
                if (!robot.turretCamera.getSetupWarning().isEmpty()) {
                    telemetry.addLine("!! " + robot.turretCamera.getSetupWarning());
                }
                double any = robot.turretCamera.getAnyTagAngleDegrees();
                double roll = robot.turretCamera.getAnyTagRollDegrees();
                telemetry.addData("Tags in view", robot.turretCamera.getVisibleTagIds().isEmpty()
                        ? "none" : robot.turretCamera.getVisibleTagIds());
                telemetry.addData("Tag angle", Double.isNaN(any) ? "-" : String.format(Locale.US, "%+.1f deg (%s)",
                        any, any > 0 ? "RIGHT" : "LEFT"));
                // Upright tag should be near 0. If an UPRIGHT tag shows near 180, the "upside-down
                // CELL" check would skip every CELL -> set SKIP_UPSIDE_DOWN_CELLS = false.
                telemetry.addData("Tag roll (upright = near 0)", Double.isNaN(roll) ? "-"
                        : String.format(Locale.US, "%.0f deg%s", roll,
                          Math.abs(roll) > RobotConstants.UPSIDE_DOWN_ROLL_DEGREES ? "  <- counts as UPSIDE DOWN" : ""));

                telemetry.addLine("--- CHECK 3 + 4: our CELL, and aiming ---");
                CellTarget t = robot.turretCamera.getBestTarget();
                if (t != null) {
                    telemetry.addData("Our CELL", t.toString());
                } else if (!robot.turretCamera.getVisibleTagIds().isEmpty()) {
                    telemetry.addLine("Seeing tags, but NOT our alliance's (or the CELL looks upside down).");
                    telemetry.addLine("Switch alliance with X / B, or check UPSIDE_DOWN settings.");
                } else {
                    telemetry.addData("Our CELL", "not seen");
                }
            }
            telemetry.addData("Aiming by", robot.getAimSource());
            telemetry.update();
        }
        robot.shutdown();
    }
}
