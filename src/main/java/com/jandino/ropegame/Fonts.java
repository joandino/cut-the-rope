package com.jandino.ropegame;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Loads the bundled Baloo 2 font (rounded, playful) once at startup.
 * If the font files aren't found, falls back to the system font so the
 * game still runs — it just won't have the custom look.
 *
 * Place the .ttf files under: src/main/resources/fonts/
 */
public final class Fonts {
    private Fonts() {}

    private static String family = null;   // resolved Baloo 2 family name, or null if missing
    private static boolean loaded = false;

    /** Call once before the first render (e.g. at the top of App.start). */
    public static void load() {
        if (loaded) return;
        loaded = true;
        // Loading at a size returns a Font and registers the family for later lookup by name.
        tryLoad("/fonts/Baloo2-Medium.ttf");
        tryLoad("/fonts/Baloo2-SemiBold.ttf");
        tryLoad("/fonts/Baloo2-Bold.ttf");
        Font f = tryLoad("/fonts/Baloo2-ExtraBold.ttf");
        if (f != null) family = f.getFamily();
    }

    private static Font tryLoad(String path) {
        try {
            var in = Fonts.class.getResourceAsStream(path);
            if (in == null) return null;
            return Font.loadFont(in, 12);
        } catch (Exception e) {
            return null;
        }
    }

    /** A Baloo 2 font at the given weight/size, or the system font if Baloo 2 is missing. */
    public static Font of(FontWeight weight, double size) {
        if (family != null) {
            return Font.font(family, weight, size);
        }
        return Font.font("System", weight, size);
    }
}