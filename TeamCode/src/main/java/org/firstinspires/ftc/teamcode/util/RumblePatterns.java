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

import com.qualcomm.robotcore.hardware.Gamepad;

/**
 * ============================================================================
 *  RUMBLE PATTERNS - custom "buzz codes" for the gamepads
 * ============================================================================
 *
 * A gamepad has TWO rumble motors: a big heavy one on the LEFT side and a
 * small fast one on the RIGHT side. A rumble "effect" is a list of steps:
 *
 *     addStep(leftStrength, rightStrength, howLongInMilliseconds)
 *
 * Strength goes from 0.0 (off) to 1.0 (full power). 1000 ms = 1 second.
 * A step with 0.0, 0.0 is a pause. Mixing buzzes and pauses makes a pattern
 * drivers can FEEL and recognize without looking at the screen.
 *
 * NOTE: Rumble only works on gamepads that have rumble motors
 * (PS4/PS5-style and Etpark/REV gamepads). The Logitech F310 does NOT rumble.
 *
 * Want your own pattern? Copy one of these and change the numbers!
 */
public final class RumblePatterns {
    private RumblePatterns() { }

    /** ENDGAME START: "ba-dum ... ba-dum" like a heartbeat. Hard to miss! */
    public static Gamepad.RumbleEffect endgameStart() {
        return new Gamepad.RumbleEffect.Builder()
                .addStep(1.0, 0.0, 200)   // left motor: BA
                .addStep(0.0, 0.0, 100)   // pause
                .addStep(0.0, 1.0, 200)   // right motor: DUM
                .addStep(0.0, 0.0, 400)   // longer pause
                .addStep(1.0, 0.0, 200)   // BA
                .addStep(0.0, 0.0, 100)
                .addStep(0.0, 1.0, 200)   // DUM
                .build();
    }

    /** TIME TO PARK: one long, strong buzz that fades out. */
    public static Gamepad.RumbleEffect parkNow() {
        return new Gamepad.RumbleEffect.Builder()
                .addStep(1.0, 1.0, 700)   // full power on both sides
                .addStep(0.6, 0.6, 300)   // getting softer...
                .addStep(0.3, 0.3, 300)   // ...softer...
                .build();
    }

    /** COUNTDOWN TICK: one short, sharp tap (used each second at the very end). */
    public static Gamepad.RumbleEffect countdownTick() {
        return new Gamepad.RumbleEffect.Builder()
                .addStep(0.0, 1.0, 120)   // quick tap on the small fast motor
                .build();
    }

    /** MATCH OVER: two big thumps. */
    public static Gamepad.RumbleEffect matchOver() {
        return new Gamepad.RumbleEffect.Builder()
                .addStep(1.0, 1.0, 300)
                .addStep(0.0, 0.0, 150)
                .addStep(1.0, 1.0, 300)
                .build();
    }
}
