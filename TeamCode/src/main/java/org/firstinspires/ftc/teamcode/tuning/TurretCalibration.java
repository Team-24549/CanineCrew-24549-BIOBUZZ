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
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;

import java.util.Locale;

/**
 * TURRET CALIBRATION - figure out TURRET_TICKS_PER_DEGREE (the turret's gear ratio).
 *
 * WARNING: this OpMode has NO soft stops. Turn the turret slowly and watch the wires!
 *
 * We don't know the turret's gear ratio, so we MEASURE it instead:
 *
 *   1. Point the turret STRAIGHT forward. Press PLAY. (That's 0.)
 *   2. Use the left stick to SLOWLY turn the turret exactly 90 degrees LEFT.
 *      (Use a square or protractor! Don't go farther than 90 - that's as far as the wires allow.)
 *   3. Read "ticks" on the screen.
 *   4. TURRET_TICKS_PER_DEGREE = ticks / 90   (the screen does this math for you)
 *
 *   5. After you set TURRET_TICKS_PER_DEGREE, the soft stops (90 degrees each side)
 *      will be in the right place. Check: does the turret REALLY have room to go 90
 *      degrees each way without the wires getting tight? If not, make
 *      TURRET_MAX_DEGREES / TURRET_MIN_DEGREES smaller.
 *
 * Check: if turning LEFT makes the ticks go DOWN, flip TURRET_REVERSED.
 *
 *   Left stick X ..... turn turret (slowly!)
 *   A ................ reset to 0 here
 */
@TeleOp(name = "Turret Calibration", group = "Tuning")
public class TurretCalibration extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, Alliance.RED);
        ButtonEdge edges = new ButtonEdge();

        telemetry.addLine("Point the turret STRAIGHT forward, then press PLAY.");
        telemetry.update();
        waitForStart();
        robot.turret.zeroHere();

        while (opModeIsActive()) {
            robot.updateSensorsOnly();
            if (edges.justPressed("zero", gamepad1.a)) robot.turret.zeroHere();

            // Stick LEFT = turret LEFT (positive). NO soft stops here (we don't know the
            // gear ratio yet, so the stops would be in the wrong place) - go SLOWLY and watch the wires!
            robot.turret.calibrationPower(-gamepad1.left_stick_x * 0.25);

            int ticks = robot.turret.getTicks();
            telemetry.addData("Ticks", ticks);
            telemetry.addData("If this is 90 deg", String.format(Locale.US, "TICKS_PER_DEGREE = %.3f", ticks / 90.0));
            telemetry.addData("Degrees (with current setting)", String.format(Locale.US, "%.1f", robot.turret.getAngleDegrees()));
            telemetry.addLine("Turning LEFT should make ticks go UP. If not, flip TURRET_REVERSED.");
            telemetry.update();
        }
        robot.shutdown();
    }
}
