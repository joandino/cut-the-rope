package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Baby Jaguar mascot, ported from Jaguar.jsx.
 * Built entirely from primitive shapes so it draws straight onto a Canvas.
 *
 * Drawn in its own local coordinate space (the original 232x210 viewBox),
 * then translated/scaled into place by the caller via drawAt().
 */
public class Jaguar {

    public enum Expr { IDLE, HAPPY, SAD }

    /**
     * Draw the jaguar centered horizontally at screen x = cx, with its feet
     * near screen y = bottomY. scale lets the caller size it.
     *
     * @param mouth 0..1 how open the mouth is
     * @param expr  facial expression
     */
    public void drawAt(GraphicsContext g, double cx, double bottomY, double scale,
                       double mouth, Expr expr) {
        g.save();
        // The art's natural width is 232, feet sit near y=204 in local space.
        g.translate(cx, bottomY);
        g.scale(scale, scale);
        g.translate(-116, -204);   // 116 = half width, 204 = foot line
        draw(g, mouth, expr);
        g.restore();
    }

    private void draw(GraphicsContext g, double mouth, Expr expr) {
        boolean happy = expr == Expr.HAPPY;
        boolean sad   = expr == Expr.SAD;
        double mouthRy = 2 + mouth * 15;

        // ---- tail ----
        g.setFill(Palette.FUR_DK);
        g.beginPath();
        g.moveTo(168, 150);
        g.bezierCurveTo(210, 150, 214, 108, 196, 96);
        g.bezierCurveTo(190, 92, 182, 96, 184, 104);
        g.bezierCurveTo(193, 103, 196, 128, 168, 132);
        g.closePath();
        g.fill();
        rosette(g, 193, 108, 0.7);
        rosette(g, 186, 123, 0.65);

        // ---- body ----
        ellipse(g, 116, 158, 60, 42, Palette.FUR_DK);
        ellipse(g, 116, 168, 36, 28, Palette.CREAM);
        // front paws
        ellipse(g, 90, 192, 18, 12, Palette.FUR);
        ellipse(g, 142, 192, 18, 12, Palette.FUR);
        ellipse(g, 90, 194, 11, 7, Palette.CREAM);
        ellipse(g, 142, 194, 11, 7, Palette.CREAM);
        // body spots
        rosette(g, 150, 150, 0.85);
        rosette(g, 84, 148, 0.8);
        rosette(g, 120, 134, 0.7);

        // ---- ears ----
        circle(g, 74, 58, 22, Palette.FUR_HI);
        circle(g, 158, 58, 22, Palette.FUR_HI);
        circle(g, 74, 60, 11, Palette.EAR_INNER);
        circle(g, 158, 60, 11, Palette.EAR_INNER);

        // ---- head ----
        circle(g, 116, 92, 60, Palette.FUR_HI);
        rosette(g, 78, 66, 0.85);
        rosette(g, 156, 66, 0.85);
        rosette(g, 70, 104, 0.7);
        rosette(g, 164, 104, 0.7);
        rosette(g, 116, 54, 0.7);

        // ---- muzzle ----
        ellipse(g, 116, 116, 40, 30, Palette.CREAM);

        // ---- eyes ----
        if (happy) {
            g.setStroke(Palette.INK);
            g.setLineWidth(5);
            g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
            g.beginPath();
            g.moveTo(78, 90); g.quadraticCurveTo(92, 78, 106, 90);
            g.stroke();
            g.beginPath();
            g.moveTo(126, 90); g.quadraticCurveTo(140, 78, 154, 90);
            g.stroke();
        } else {
            ellipse(g, 92, 88, 16, 18, Color.WHITE);
            ellipse(g, 140, 88, 16, 18, Color.WHITE);
            circle(g, 93, 90, 8.5, Palette.INK);
            circle(g, 141, 90, 8.5, Palette.INK);
            circle(g, 96, 86, 3, Color.WHITE);
            circle(g, 144, 86, 3, Color.WHITE);
            if (sad) {
                g.setStroke(Palette.SPOT);
                g.setLineWidth(4);
                g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
                g.strokeLine(76, 72, 102, 80);
                g.strokeLine(156, 72, 130, 80);
            }
        }

        // ---- nose ----
        // small rounded nose
        g.setFill(Palette.NOSE);
        g.fillOval(116 - 9, 110 - 6, 18, 12);
        g.setStroke(Palette.SPOT);
        g.setLineWidth(3);
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        g.strokeLine(116, 115, 116, 121);

        // ---- mouth ----
        if (sad) {
            g.setStroke(Palette.SPOT);
            g.setLineWidth(4);
            g.beginPath();
            g.moveTo(100, 138); g.quadraticCurveTo(116, 128, 132, 138);
            g.stroke();
        } else if (mouth > 0.04) {
            g.setFill(Color.web("#5a2410"));
            g.fillOval(116 - (14 + mouth * 6), (124 + mouthRy) - mouthRy,
                    (14 + mouth * 6) * 2, mouthRy * 2);
            g.setFill(Color.web("#c0402a"));
            double r2 = mouthRy * 0.6;
            g.fillOval(116 - (9 + mouth * 4), (128 + mouthRy) - r2,
                    (9 + mouth * 4) * 2, r2 * 2);
        } else {
            g.setStroke(Palette.SPOT);
            g.setLineWidth(3.5);
            g.beginPath();
            g.moveTo(104, 124); g.quadraticCurveTo(116, 134, 128, 124);
            g.stroke();
        }

        // ---- whiskers ----
        g.setStroke(Palette.WHISKER);
        g.setLineWidth(1.6);
        g.strokeLine(84, 116, 52, 110);
        g.strokeLine(84, 122, 54, 124);
        g.strokeLine(148, 116, 180, 110);
        g.strokeLine(148, 122, 178, 124);
    }

    // ---- small drawing helpers ----

    private void ellipse(GraphicsContext g, double cx, double cy, double rx, double ry, Color c) {
        g.setFill(c);
        g.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);
    }

    private void circle(GraphicsContext g, double cx, double cy, double r, Color c) {
        g.setFill(c);
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    /** Jaguar spot: an open ring with a center dot. */
    private void rosette(GraphicsContext g, double x, double y, double s) {
        double r = 6 * s;
        g.setStroke(Palette.SPOT);
        g.setLineWidth(2.4 * s);
        g.strokeOval(x - r, y - r, r * 2, r * 2);
        g.setFill(Palette.SPOT);
        double dot = 1.7 * s;
        g.fillOval(x - dot, y - dot, dot * 2, dot * 2);
    }
}