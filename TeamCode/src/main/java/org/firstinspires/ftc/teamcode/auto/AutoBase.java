/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.RobotConstants;
import org.firstinspires.ftc.teamcode.routines.DriveToPoseRoutine;
import org.firstinspires.ftc.teamcode.routines.IntakeNearestPollen;
import org.firstinspires.ftc.teamcode.routines.ParkRoutine;
import org.firstinspires.ftc.teamcode.routines.Routine;
import org.firstinspires.ftc.teamcode.routines.ShootAllRoutine;
import org.firstinspires.ftc.teamcode.util.Alliance;
import org.firstinspires.ftc.teamcode.util.ButtonEdge;
import org.firstinspires.ftc.teamcode.util.FieldPose;
import org.firstinspires.ftc.teamcode.util.Html;
import org.firstinspires.ftc.teamcode.util.PoseStorage;
import org.firstinspires.ftc.teamcode.util.SavedShootingSpots;
import org.firstinspires.ftc.teamcode.util.StartSide;

import java.util.Locale;

/**
 * ============================================================================
 *  AUTO BASE - the shared "toolbox" for every Autonomous
 * ============================================================================
 *
 * All of our Autonomous programs are built from the same few steps:
 *     driveTo(spot)     shoot(how many)     intakeBalls(how many)     park(spot)
 *
 * This file holds those steps so each Autonomous only has to list WHAT to do,
 * not HOW to do it. Look at RedNearAuto to see how short that makes them!
 *
 * BEFORE THE MATCH (init), drivers can use gamepad 1:
 *     Dpad UP / DOWN ...... add / remove 1 second of start delay
 *                           (wait so we don't crash into our alliance partner)
 *     (Only in "Shoot Preload and Park":)
 *     X = BLUE   B = RED   Dpad LEFT = NEAR start   Dpad RIGHT = FAR start
 *
 * SETUP CHECKLIST before every match:
 *     [ ] Turret pointing STRAIGHT forward (lines on the robot match up)
 *     [ ] Robot placed exactly on the start spot, facing the right way
 *     [ ] Preloaded POLLEN loaded
 *     [ ] Telemetry says both cameras are OK
 *
 * All positions are written for RED. For BLUE they get flipped automatically.
 */
// "abstract" = a template. Each real Autonomous "extends" (builds on) this one.
public abstract class AutoBase extends LinearOpMode {

    protected Robot robot;
    protected Alliance alliance;
    protected StartSide side;
    protected double startDelaySeconds = 0;
    /** Counts seconds since the match started. Autonomous is 30 seconds long. */
    protected final ElapsedTime matchTimer = new ElapsedTime();
    private final ButtonEdge edges = new ButtonEdge();

    // ----- Each Autonomous fills these in -----
    protected abstract Alliance defaultAlliance();
    protected abstract StartSide defaultStartSide();
    /** The list of steps to do. */
    protected abstract void runPlan();
    /** Return true to let drivers pick the alliance and side with the gamepad during init. */
    protected boolean driversPickAllianceAndSide() { return false; }

    @Override
    public final void runOpMode() {
        alliance = defaultAlliance();
        side = defaultStartSide();

        robot = new Robot(hardwareMap, alliance);
        robot.setPoseTrusted(true);   // we place the robot on a known start spot
        Html.enable(telemetry);   // colors on the Driver Station

        // The turret is pointing straight forward right now (checklist!), so call this 0 degrees.
        robot.turret.zeroHere();
        PoseStorage.turretZeroed = true;
        // Load the drivers' saved shooting spots from the Control Hub's file
        SavedShootingSpots.loadIfNeeded();

        // ----- INIT: wait for the match to start, let drivers pick options -----
        while (opModeInInit()) {
            initMenu();
            robot.setAlliance(alliance);
            robot.setPose(alliance.fix(side.redStart()));
            robot.updateSensorsOnly();   // look through the cameras, but DON'T move

            showInitChecklist();
        }
        if (isStopRequested()) {
            robot.shutdown();
            return;
        }

        // ----- THE MATCH STARTED! -----
        matchTimer.reset();
        robot.setPose(alliance.fix(side.redStart()));
        robot.setAutoAim(true);

        waitSeconds(startDelaySeconds);
        if (opModeIsActive()) runPlan();

        // ----- Write the sticky note for TeleOp -----
        PoseStorage.lastPose = robot.getPose();
        PoseStorage.autoJustRan = true;   // the next TeleOp may trust this position (once)
        PoseStorage.lastAlliance = alliance;
        PoseStorage.lastSide = side;
        robot.shutdown();
    }

    private void initMenu() {
        if (edges.justPressed("delayUp", gamepad1.dpad_up)) {
            startDelaySeconds = Math.min(RobotConstants.MAX_START_DELAY_SECONDS, startDelaySeconds + 1);
        }
        if (edges.justPressed("delayDown", gamepad1.dpad_down)) {
            startDelaySeconds = Math.max(0, startDelaySeconds - 1);
        }
        if (driversPickAllianceAndSide()) {
            if (gamepad1.x) alliance = Alliance.BLUE;
            if (gamepad1.b) alliance = Alliance.RED;
            if (gamepad1.dpad_left) side = StartSide.NEAR;
            if (gamepad1.dpad_right) side = StartSide.FAR;
        }
    }

    // =========================================================================
    //  THE TOOLBOX - building blocks for Autonomous plans
    // =========================================================================

    /** How many seconds are left in Autonomous? */
    protected double timeLeft() {
        return RobotConstants.AUTO_LENGTH_SECONDS - matchTimer.seconds();
    }

    /** Is there enough time for something that takes `seconds`, and still park? */
    protected boolean haveTimeFor(double seconds) {
        return timeLeft() > seconds + RobotConstants.PARK_TIME_RESERVE_SECONDS;
    }

    /**
     * Run a routine until it finishes (or we run out of time).
     * @param isParking true for the park step (it is allowed to use the saved-up park time)
     * @return true if the routine did its job
     */
    protected boolean run(Routine routine, boolean isParking) {
        robot.startRoutine(routine);
        while (opModeIsActive() && robot.isRoutineRunning()) {
            boolean outOfTime = isParking ? timeLeft() <= 0 : !haveTimeFor(0);
            if (outOfTime) {
                robot.cancelRoutine();
                break;
            }
            robot.update();
            showStatus();
        }
        return routine.succeeded();
    }

    /** Drive to a spot. Give it the RED spot; it flips it for BLUE. */
    protected boolean driveTo(FieldPose redSpot) {
        return run(new DriveToPoseRoutine(robot, alliance.fix(redSpot)), false);
    }

    /** Aim and shoot `count` balls. The launcher keeps spinning afterward (saves time). */
    protected void shoot(int count) {
        run(new ShootAllRoutine(robot, count, 2.0 + count * 1.5, false), false);
    }

    /** Try to pick up `count` balls with the webcam. Returns how many we think we got. */
    protected int intakeBalls(int count) {
        int got = 0;
        for (int i = 0; i < count && haveTimeFor(2.0); i++) {
            if (run(new IntakeNearestPollen(robot), false)) got++;
            else break;  // couldn't find one - no point looking again right away
        }
        return got;
    }

    /** Drive to the park spot with everything turned off. */
    protected void park(FieldPose redSpot) {
        run(new ParkRoutine(robot, alliance.fix(redSpot)), true);
    }

    /** Wait, but keep the robot updating (the launcher keeps its speed, the turret keeps aiming). */
    protected void waitSeconds(double seconds) {
        ElapsedTime t = new ElapsedTime();
        while (opModeIsActive() && t.seconds() < seconds) {
            robot.update();
            showStatus();
        }
    }

    private boolean showDebugPage = false;

    private void showStatus() {
        if (edges.justPressed("debugPage", gamepad1.back)) showDebugPage = !showDebugPage;
        double left = timeLeft();
        telemetry.addLine(Html.bold(left > 10 ? Html.GREEN : left > RobotConstants.PARK_TIME_RESERVE_SECONDS
                ? Html.AMBER : Html.RED, String.format(Locale.US, "AUTO  %.1f s left", left)));
        if (showDebugPage) robot.addDebugPage(telemetry);
        else robot.addDriverPage(telemetry);
        telemetry.update();
    }

    /** Pre-match checklist: GREEN = good to go, RED = fix this before the match! */
    private void showInitChecklist() {
        if (edges.justPressed("debugPage", gamepad1.back)) showDebugPage = !showDebugPage;
        boolean red = alliance == Alliance.RED;

        telemetry.addLine(Html.bold(Html.BLUE, RobotConstants.codeLabel()));
        telemetry.addLine(Html.big(red ? Html.RED : Html.BLUE, alliance + " " + side));
        telemetry.addLine(Html.small(getClass().getSimpleName()));
        if (driversPickAllianceAndSide()) {
            telemetry.addLine("X = BLUE, B = RED, Dpad LEFT = NEAR, Dpad RIGHT = FAR");
        }
        telemetry.addLine(Html.labeled("Start delay", startDelaySeconds > 0 ? Html.AMBER : Html.GRAY,
                String.format(Locale.US, "%.0f s", startDelaySeconds)) + Html.small("  (dpad up/down)"));

        telemetry.addLine(Html.bold(Html.BLUE, "CHECKLIST"));
        telemetry.addLine(robot.turretCamera != null
                ? Html.color(Html.GREEN, "[OK] " + robot.turretCamera.getName() + " connected")
                : Html.bold(Html.RED, "[!!] Turret camera MISSING - no auto-aim"));
        telemetry.addLine(robot.pollenCamera == null
                ? Html.bold(Html.RED, "[!!] Intake webcam MISSING - no auto-intake")
                : robot.pollenCamera.isStreaming()
                    ? Html.color(Html.GREEN, "[OK] Intake webcam streaming")
                    : Html.color(Html.AMBER, "[..] Intake webcam starting..."));
        telemetry.addLine(robot.turretCamera != null && robot.turretCamera.hasTarget()
                ? Html.color(Html.GREEN, "[OK] Can see our CELL")
                : Html.color(Html.GRAY, "[--] Can't see our CELL yet (OK if not in view)"));
        telemetry.addLine(Html.small("Saved shooting spots: NEAR " + (SavedShootingSpots.has(StartSide.NEAR) ? "yes" : "default")
                + ", FAR " + (SavedShootingSpots.has(StartSide.FAR) ? "yes" : "default")));
        telemetry.addLine(Html.color(Html.AMBER, "[??] Turret pointing STRAIGHT forward?"));
        telemetry.addLine(Html.color(Html.AMBER, "[??] Robot exactly on the start spot? Preload loaded?"));

        if (showDebugPage) robot.addDebugPage(telemetry);
        else telemetry.addLine(Html.small("Gamepad 1 Back = debug page"));
        telemetry.update();
    }

    // =========================================================================
    //  THE STANDARD PLAN - used by all 4 main autos
    // =========================================================================
    /**
     * 1. Spin up while driving to the shooting spot
     * 2. Shoot the preloaded POLLEN
     * 3. Cycles: go to the pickup area, grab POLLEN with the webcam, come back, shoot
     * 4. Park (we always save time for this!)
     */
    protected void standardPlan() {
        robot.launcherOn();
        driveTo(side.redShoot());
        shoot(RobotConstants.PRELOAD_COUNT);

        for (int cycle = 0; cycle < RobotConstants.AUTO_CYCLES; cycle++) {
            if (!haveTimeFor(RobotConstants.CYCLE_TIME_NEEDED_SECONDS)) break;

            driveTo(side.redPickup());
            int got = intakeBalls(RobotConstants.BALLS_PER_CYCLE);

            driveTo(side.redShoot());
            if (got > 0) shoot(got);
        }

        park(side.redPark());
    }
}
