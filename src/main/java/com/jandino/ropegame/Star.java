package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** A collectible star, styled to match the Baby Jaguar design. */
public class Star {

    private final double x, y;
    private final double radius;
    private boolean collected = false;

    public Star(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    /** Collect if the candy (cx,cy,cr) overlaps. */
    public void checkCollect(double cx, double cy, double cr) {
        if (collected) return;
        double dx = cx - x, dy = cy - y;
        if (Math.sqrt(dx * dx + dy * dy) < radius + cr) {
            collected = true;
        }
    }

    public boolean isCollected() { return collected; }

    public void render(GraphicsContext g) {
        if (collected) return;

        // soft glow
        javafx.scene.paint.RadialGradient glow = new javafx.scene.paint.RadialGradient(
                0, 0, x, y, radius * 2.2, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#fbcb2f", 0.5)),
                new javafx.scene.paint.Stop(1, Color.web("#fbcb2f", 0.0)));
        g.setFill(glow);
        g.fillOval(x - radius * 2.2, y - radius * 2.2, radius * 4.4, radius * 4.4);

        // outer star
        double[] xs = new double[10];
        double[] ys = new double[10];
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? radius : radius * 0.46;
            double a = Math.PI / 5 * i - Math.PI / 2;
            xs[i] = x + Math.cos(a) * r;
            ys[i] = y + Math.sin(a) * r;
        }
        g.setFill(Palette.STAR);
        g.fillPolygon(xs, ys, 10);
        g.setStroke(Palette.STAR_DK);
        g.setLineWidth(2.5);
        g.strokePolygon(xs, ys, 10);

        // inner sparkle
        double[] ix = new double[10];
        double[] iy = new double[10];
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? radius * 0.5 : radius * 0.22;
            double a = Math.PI / 5 * i - Math.PI / 2;
            ix[i] = x + Math.cos(a) * r;
            iy[i] = y + Math.sin(a) * r;
        }
        g.setFill(Color.web("#fff3c0", 0.85));
        g.fillPolygon(ix, iy, 10);
    }
}