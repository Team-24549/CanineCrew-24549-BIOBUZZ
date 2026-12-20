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

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * ============================================================================
 *  HTML - colors and big text for the Driver Station screen
 * ============================================================================
 *
 * The Driver Station can show telemetry written in simple HTML (the language
 * of web pages). That lets us use COLORS so drivers can understand the
 * robot with a quick glance instead of reading every word.
 *
 *   GREEN  = good / ready             AMBER  = working on it, wait
 *   ORANGE = needs attention          RED    = problem!
 *   BLUE   = a routine is running     GRAY   = off / not seen
 *
 * Step 1: turn on HTML mode once:   Html.enable(telemetry);
 * Step 2: build colored text:       telemetry.addLine(Html.color(Html.GREEN, "READY"));
 *
 * These colors were picked to be readable on a LIGHT or DARK background.
 * If your Driver Station shows raw tags like <font ...>, HTML mode is not on.
 */
public final class Html {
    private Html() { }

    public static final String GREEN  = "#2E9D3A";
    public static final String AMBER  = "#D99A00";
    public static final String ORANGE = "#E65100";
    public static final String RED    = "#D50000";
    public static final String BLUE   = "#1E5BD8";
    public static final String GRAY   = "#888888";

    /** Switch the Driver Station into HTML mode (do this once, at the start of an OpMode). */
    public static void enable(Telemetry telemetry) {
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.HTML);
    }

    /** Colored text. */
    public static String color(String color, String text) {
        return "<font color='" + color + "'>" + escape(text) + "</font>";
    }

    /** Colored + bold. */
    public static String bold(String color, String text) {
        return "<b>" + color(color, text) + "</b>";
    }

    /** Colored + bold + BIG (for the most important line). */
    public static String big(String color, String text) {
        return "<big><big><b>" + color(color, text) + "</b></big></big>";
    }

    /** Small gray text (for less important details). */
    public static String small(String text) {
        return "<small>" + color(GRAY, text) + "</small>";
    }

    /** A "Label: value" line where only the value is colored. */
    public static String labeled(String label, String color, String value) {
        return escape(label) + ": " + bold(color, value);
    }

    /**
     * Some characters (like "<" and "&") have special meanings in HTML.
     * This swaps them for safe versions so they show up as normal text.
     */
    public static String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
