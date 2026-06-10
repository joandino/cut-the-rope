package com.jandino.ropegame;

import javafx.scene.paint.Color;

/**
 * Named colors ported from the Baby Jaguar design (styles.css).
 * Original values were in oklch; converted to sRGB hex for JavaFX.
 */
public final class Palette {
    private Palette() {}

    // paper / background
    public static final Color PAPER       = Color.web("#ddc6ab");
    public static final Color PAPER_DARK  = Color.web("#b7987b");
    public static final Color PAPER_EDGE  = Color.web("#865f44");
    public static final Color PANEL       = Color.web("#e3d1b9");
    public static final Color PANEL_LINE  = Color.web("#9a7860");
    public static final Color BG_TOP      = Color.web("#3d2919");
    public static final Color BG_MID      = Color.web("#1b0e05");
    public static final Color BG_BOT      = Color.web("#0b0401");

    // rope / pin
    public static final Color TWINE       = Color.web("#7d5b40");
    public static final Color TWINE_LT    = Color.web("#a78467");
    public static final Color PIN         = Color.web("#3585c9");
    public static final Color PIN_LT      = Color.web("#6aaae6");

    // candy
    public static final Color CANDY       = Color.web("#df502c");
    public static final Color CANDY_LT    = Color.web("#fb864d");
    public static final Color CANDY_DK    = Color.web("#a1321f");

    // star
    public static final Color STAR        = Color.web("#fbcb2f");
    public static final Color STAR_DK     = Color.web("#d79700");

    // jaguar
    public static final Color FUR         = Color.web("#f1af57");
    public static final Color FUR_DK      = Color.web("#d88a36");
    public static final Color FUR_HI      = Color.web("#fbc36f");
    public static final Color CREAM       = Color.web("#f6ead1");
    public static final Color SPOT        = Color.web("#5a3117");
    public static final Color NOSE        = Color.web("#d27271");
    public static final Color INK         = Color.web("#382415");
    public static final Color EAR_INNER   = Color.web("#b6734d");
    public static final Color WHISKER     = Color.web("#7d6b50");
}