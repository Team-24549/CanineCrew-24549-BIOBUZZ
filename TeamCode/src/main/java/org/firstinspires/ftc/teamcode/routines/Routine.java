/*
 * ==========================================================================
 *  CANINE CREW - FTC Team #24549
 *  Career Academy Middle School, South Bend, IN  |  BIOBUZZ season (2026-27)
 *
 *  This code is for the CANINE CREW robot ONLY.
 *  (Den Defenders #24202 has its own, separate code - don't mix them up!)
 * ==========================================================================
 */
package org.firstinspires.ftc.teamcode.routines;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Robot;

/**
 * ============================================================================
 *  ROUTINE - the "recipe card" for an automatic action
 * ============================================================================
 *
 * A routine is something the robot does BY ITSELF, step by step, like
 * "drive to the shooting spot" or "go grab the closest ball".
 *
 * Every routine has 3 parts:
 *   onStart()  - runs ONE time when the routine begins
 *   onUpdate() - runs EVERY loop. Return true when the job is done.
 *   onEnd()    - runs ONE time at the end (clean up: stop motors, etc.)
 *
 * Why not just use a "while" loop? Because the robot has to keep doing
 * OTHER things at the same time (aiming the turret, checking buttons,
 * holding the launcher speed). So each routine does a LITTLE bit of work
 * every loop, then lets everything else have a turn.
 *
 * Routines are made of "states". A state is one step of the recipe,
 * like SEARCHING, then DRIVING, then GRABBING. This is called a "state machine".
 */
// "abstract" means this is a TEMPLATE. You can't use it by itself - each real routine
// "extends" it (builds on top of it) and fills in the blank methods below.
public abstract class Routine {
    protected final Robot robot;
    /** Counts seconds since the routine started. */
    protected final ElapsedTime timer = new ElapsedTime();
    private boolean finished = false;
    protected boolean succeeded = false;
    /** A short message for the drivers when the routine ends (like "Blocked - stopped"). "" = nothing to say. */
    protected String endMessage = "";

    protected Routine(Robot robot) {
        this.robot = robot;
    }

    public final void start() {
        timer.reset();
        finished = false;
        succeeded = false;
        endMessage = "";
        onStart();
    }

    public final void update() {
        if (!finished) finished = onUpdate();
    }

    /** @param interrupted true if it was cancelled before it finished. */
    public final void end(boolean interrupted) {
        finished = true;
        onEnd(interrupted);
    }

    public final boolean isFinished() {
        return finished;
    }

    public String getEndMessage() {
        return endMessage;
    }

    /** Did it actually do its job? (Example: did we really find a ball?) */
    public boolean succeeded() {
        return succeeded;
    }

    /**
     * Is this the "same" routine as another one? Usually: same kind = same.
     * (DriveToShootingPosition changes this, because driving to the NEAR spot
     * and driving to the FAR spot are different jobs.)
     */
    public boolean isSameAs(Routine other) {
        return other != null && other.getClass() == getClass();
    }

    // ----- Each routine fills these in -----
    public abstract String getName();
    protected abstract void onStart();
    /** Return true when the routine is done. */
    protected abstract boolean onUpdate();
    protected abstract void onEnd(boolean interrupted);

    // ----- Which parts of the robot does this routine control? -----
    // TeleOp uses these to know which driver buttons to ignore while the routine runs.
    public boolean usesDrivetrain() { return false; }
    public boolean usesIntake()     { return false; }
    public boolean usesShooter()    { return false; }
    /** true = keep the launcher spinning while this routine runs (so we're ready to shoot). */
    public boolean wantsLauncherOn() { return false; }
}
