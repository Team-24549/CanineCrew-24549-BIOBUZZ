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

import com.qualcomm.robotcore.util.ReadWriteFile;

import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.RobotConstants;

import java.io.File;
import java.util.Locale;

/**
 * ============================================================================
 *  SAVED SHOOTING SPOTS - the drivers' favorite spots, remembered FOREVER
 * ============================================================================
 *
 * When drivers press "Save Shooting Spot", we write the spot into a small
 * text FILE on the Control Hub. Files stay there even when the robot is
 * turned off, so the spots are still there next match, next day, next event!
 *
 * There is one spot for each HIVE side: NEAR (audience side) and FAR.
 *
 * Trick: we always store spots in RED field numbers. If we're BLUE when we
 * save, we flip the spot to red first. Then a spot saved as RED in match 1
 * still works when we're BLUE in match 2 - it gets flipped back automatically.
 *
 * To erase the saved spots, run the "Clear Saved Shooting Spots" OpMode.
 *
 * The file looks like this (x, y, heading in radians):
 *     NEAR -36.0 -24.0 0.0
 *     FAR 36.0 -24.0 3.14159
 */
public final class SavedShootingSpots {
    private SavedShootingSpots() { }

    private static final String FILE_NAME = "saved_shooting_spots.txt";

    private static FieldPose redNear = null;  // null = nothing saved (use the default)
    private static FieldPose redFar = null;
    private static boolean loaded = false;

    /** Where the file lives on the Control Hub (the FIRST "settings" folder). */
    private static File file() {
        return AppUtil.getInstance().getSettingsFile(FILE_NAME);
    }

    /** Read the file (only the first time - after that we remember it). */
    public static void loadIfNeeded() {
        if (loaded) return;
        loaded = true;
        if (!RobotConstants.REMEMBER_SHOOTING_SPOTS_BETWEEN_MATCHES) return;
        try {
            File f = file();
            if (!f.exists()) return;
            // Each line is: SIDE x y heading
            for (String line : ReadWriteFile.readFile(f).split("\n")) {
                String[] parts = line.trim().split(" ");
                if (parts.length != 4) continue;   // skip blank or broken lines
                FieldPose pose = new FieldPose(Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2]), Double.parseDouble(parts[3]));
                if (parts[0].equals("NEAR")) redNear = pose;
                if (parts[0].equals("FAR")) redFar = pose;
            }
        } catch (Exception e) {
            // If the file is broken, just start fresh with the default spots.
            redNear = null;
            redFar = null;
        }
    }

    /** Write both spots into the file. */
    private static void writeFile() {
        if (!RobotConstants.REMEMBER_SHOOTING_SPOTS_BETWEEN_MATCHES) return;
        StringBuilder text = new StringBuilder();
        if (redNear != null) text.append(line("NEAR", redNear));
        if (redFar != null) text.append(line("FAR", redFar));
        try {
            ReadWriteFile.writeFile(file(), text.toString());
        } catch (Exception e) {
            // Couldn't save the file. The spot still works until the robot restarts.
        }
    }

    private static String line(String side, FieldPose p) {
        return String.format(Locale.US, "%s %.2f %.2f %.5f\n", side, p.x, p.y, p.heading);
    }

    /**
     * Save a spot for one HIVE side.
     * @param spot     where the robot is right now (in OUR alliance's field numbers)
     * @param alliance which alliance we are right now
     */
    public static void save(StartSide side, FieldPose spot, Alliance alliance) {
        loadIfNeeded();
        FieldPose red = alliance.fix(spot);   // flipping twice = back to normal, so this turns BLUE into RED
        if (side == StartSide.NEAR) redNear = red;
        else redFar = red;
        writeFile();
    }

    /** The saved spot for one side, in OUR alliance's field numbers. null = nothing saved. */
    public static FieldPose get(StartSide side, Alliance alliance) {
        loadIfNeeded();
        FieldPose red = (side == StartSide.NEAR) ? redNear : redFar;
        return red == null ? null : alliance.fix(red);
    }

    public static boolean has(StartSide side) {
        loadIfNeeded();
        return (side == StartSide.NEAR ? redNear : redFar) != null;
    }

    /** Forget both spots AND delete the file. */
    public static void clearAll() {
        loaded = true;
        redNear = null;
        redFar = null;
        try {
            File f = file();
            if (f.exists()) f.delete();
        } catch (Exception e) {
            // nothing else we can do
        }
    }
}
