package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/** The shared paper/cardboard backdrop drawn behind every screen. */
public final class Backdrop {
    private Backdrop() {}

    public static void draw(GraphicsContext g, int width, int height) {
        // dark room
        g.setFill(Palette.BG_MID);
        g.fillRect(0, 0, width, height);

        // warm paper gradient
        RadialGradient paper = new RadialGradient(
                0, 0, width * 0.5, height * 0.4, width * 0.75, false, CycleMethod.NO_CYCLE,
                new Stop(0, Palette.PAPER),
                new Stop(0.78, Palette.PAPER_DARK),
                new Stop(1, Color.web("#a07b58")));
        g.setFill(paper);
        g.fillRect(0, 0, width, height);
    }

    /** A single decorative cardboard panel, rotated. */
    public static void panel(GraphicsContext g, double x, double y, double w, double h, double deg) {
        g.save();
        g.translate(x + w / 2, y + h / 2);
        g.rotate(deg);
        g.translate(-w / 2, -h / 2);
        g.setFill(Palette.PANEL);
        g.fillRoundRect(0, 0, w, h, 10, 10);
        g.setStroke(Palette.PANEL_LINE);
        g.setLineWidth(2);
        g.setLineDashes(6, 5);
        g.strokeRoundRect(5, 5, w - 10, h - 10, 7, 7);
        g.setLineDashes(null);
        g.restore();
    }

    /** Vignette + stitched dashed frame drawn on top of content. */
    public static void frame(GraphicsContext g, int width, int height) {
        RadialGradient vig = new RadialGradient(
                0, 0, width * 0.5, height * 0.5, width * 0.62, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#000000", 0.0)),
                new Stop(1, Color.web("#3a2a1a", 0.45)));
        g.setFill(vig);
        g.fillRect(0, 0, width, height);

        g.setStroke(Color.web("#865f44", 0.55));
        g.setLineWidth(3);
        g.setLineDashes(10, 8);
        g.strokeRect(12, 12, width - 24, height - 24);
        g.setLineDashes(null);
    }

    /** Draw a 5-pointed star centered at (cx,cy). */
    public static void star(GraphicsContext g, double cx, double cy, double radius,
                            Color fill, Color stroke) {
        double[] xs = new double[10], ys = new double[10];
        for (int k = 0; k < 10; k++) {
            double r = (k % 2 == 0) ? radius : radius * 0.46;
            double a = Math.PI / 5 * k - Math.PI / 2;
            xs[k] = cx + Math.cos(a) * r;
            ys[k] = cy + Math.sin(a) * r;
        }
        g.setFill(fill);
        g.fillPolygon(xs, ys, 10);
        if (stroke != null) {
            g.setStroke(stroke);
            g.setLineWidth(2);
            g.strokePolygon(xs, ys, 10);
        }
    }
}