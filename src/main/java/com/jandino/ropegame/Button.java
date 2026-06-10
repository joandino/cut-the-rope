package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

/**
 * A canvas-drawn button: a rounded "candy paper" pill with a text label or an icon.
 * Hit-testing via contains(); hover lift animates when setHovered() is fed each frame.
 */
public class Button {

    public enum Icon { NONE, HOME }

    public double x, y, w, h;
    public String label;
    public boolean primary;
    public double fontSize = 18;
    public Icon icon = Icon.NONE;

    private boolean hovered = false;
    private double lift = 0;   // eased hover lift

    public Button(String label, double x, double y, double w, double h, boolean primary) {
        this.label = label;
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.primary = primary;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    public double cx() { return x + w / 2; }

    public void setHovered(boolean h) { this.hovered = h; }

    /** Ease the lift toward its target so hover grows/shrinks smoothly. */
    public void update(double dt) {
        double target = hovered ? 4.0 : 0.0;
        lift += (target - lift) * Math.min(1, dt * 14);
    }

    public void render(GraphicsContext g) {
        double r = h / 2;
        double fy = y - lift;                 // face moves up when hovered
        double shadowGap = 4 + lift;          // shadow grows when lifted

        // drop shadow / 3D base
        g.setFill(primary ? Color.web("#2f7d4a") : Color.web("#9a7860"));
        g.fillRoundRect(x, fy + shadowGap, w, h, r, r);

        // face gradient
        LinearGradient face = primary
                ? new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5fce86")), new Stop(1, Color.web("#3fae66")))
                : new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f3e7cf")), new Stop(1, Color.web("#ddc6ab")));
        g.setFill(face);
        g.fillRoundRect(x, fy, w, h, r, r);

        // top highlight
        g.setStroke(Color.web("#ffffff", 0.5));
        g.setLineWidth(1.5);
        g.strokeRoundRect(x + 1, fy + 1, w - 2, h - 2, r, r);

        Color fg = primary ? Color.web("#ffffff") : Color.web("#52473a");

        if (icon == Icon.HOME) {
            drawHomeIcon(g, x + w / 2, fy + h / 2, h * 0.32, fg);
        } else {
            g.setFill(fg);
            g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, fontSize));
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText(label, x + w / 2, fy + h / 2 + 1);
            g.setTextBaseline(VPos.BASELINE);
        }
    }

    /** A simple house icon centered at (cx, cy), sized by s. */
    private void drawHomeIcon(GraphicsContext g, double cx, double cy, double s, Color color) {
        g.setStroke(color);
        g.setLineWidth(Math.max(2.2, s * 0.18));
        g.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        double roofY = cy - s;          // apex of the roof
        double eaveY = cy - s * 0.25;   // where roof meets walls
        double baseY = cy + s;          // bottom of walls
        double half = s;                // half width

        // roof (triangle top)
        g.beginPath();
        g.moveTo(cx - half, eaveY);
        g.lineTo(cx, roofY);
        g.lineTo(cx + half, eaveY);
        g.stroke();

        // walls (open-top box)
        double wallHalf = s * 0.72;
        g.beginPath();
        g.moveTo(cx - wallHalf, eaveY);
        g.lineTo(cx - wallHalf, baseY);
        g.lineTo(cx + wallHalf, baseY);
        g.lineTo(cx + wallHalf, eaveY);
        g.stroke();
    }
}