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

import java.util.HashMap;
import java.util.Map;

/**
 * "Was the button JUST pressed?"
 *
 * Our main loop runs about 50 times every second. If you hold a button
 * for half a second, the code sees it "pressed" 25 times in a row!
 * For things like "turn the launcher on/off", we only want to react ONCE,
 * at the moment the button goes from NOT pressed to pressed.
 * That moment is called the "rising edge".
 *
 * Each button gets a name so we can remember what it was doing last loop.
 */
public class ButtonEdge {
    private final Map<String, Boolean> lastState = new HashMap<>();

    /** Returns true only on the ONE loop where the button changes from up to down. */
    public boolean justPressed(String name, boolean isPressedNow) {
        Boolean wasPressed = lastState.get(name);
        lastState.put(name, isPressedNow);
        return isPressedNow && (wasPressed == null || !wasPressed);
    }
}
