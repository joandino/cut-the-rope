package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.StrokeLineCap;

/**
 * The rope + candy, using angular pendulum physics (ported from Game.jsx).
 *
 * While "hanging": a rigid rope of length L swings from the pin by angle theta.
 * On cut: the candy detaches and free-falls, keeping the velocity it had at the
 * moment of the cut (tangential to the swing).
 */
public class Rope {

    public enum Phase { HANGING, FALLING }

    private final double pinX, pinY;
    private final double length;

    private Phase phase = Phase.HANGING;
    private boolean cut = false;

    // pendulum state
    private double theta;     // angle from vertical (radians)
    private double omega = 0; // angular velocity

    // candy position + linear velocity (used once falling)
    private double cx, cy;
    private double vx = 0, vy = 0;

    private final double candyR;

    private static final double GRAVITY = 1500;  // px/s^2 (matches React G)
    private static final double DAMPING = 1.1;    // swing energy loss

    public Rope(double pinX, double pinY, double length, double candyR, double startAngle) {
        this.pinX = pinX;
        this.pinY = pinY;
        this.length = length;
        this.candyR = candyR;
        this.theta = startAngle;   // initial swing offset
        recomputeFromAngle();
    }

    private void recomputeFromAngle() {
        cx = pinX + length * Math.sin(theta);
        cy = pinY + length * Math.cos(theta);
    }

    /** Advance physics by dt seconds. */
    public void update(double dt) {
        if (phase == Phase.HANGING) {
            // pendulum: angular acceleration = -(g/L) sin(theta) - damping*omega
            double a = -(GRAVITY / length) * Math.sin(theta) - DAMPING * omega;
            omega += a * dt;
            theta += omega * dt;
            recomputeFromAngle();
        } else { // FALLING
            vy += GRAVITY * dt;
            cx += vx * dt;
            cy += vy * dt;
        }
    }

    /** Try to cut: test swipe segment against the rope segment. */
    public boolean tryCut(double x1, double y1, double x2, double y2) {
        if (phase != Phase.HANGING) return false;
        if (segmentsIntersect(x1, y1, x2, y2, pinX, pinY, cx, cy)) {
            doCut();
            return true;
        }
        return false;
    }

    private void doCut() {
        phase = Phase.FALLING;
        cut = true;
        // convert angular velocity to linear (tangential) velocity at the candy
        vx = length * omega * Math.cos(theta);
        vy = -length * omega * Math.sin(theta);
    }

    public void render(GraphicsContext g) {
        // rope (only while hanging)
        if (phase == Phase.HANGING) {
            g.setStroke(Palette.TWINE);
            g.setLineWidth(4.5);
            g.setLineCap(StrokeLineCap.ROUND);
            g.strokeLine(pinX, pinY, cx, cy);
        }

        // pin
        g.setFill(Palette.PIN);
        g.fillOval(pinX - 11, pinY - 11, 22, 22);
        g.setStroke(Palette.PIN.darker());
        g.setLineWidth(2);
        g.strokeOval(pinX - 11, pinY - 11, 22, 22);
        g.setFill(Palette.PIN_LT);
        g.fillOval(pinX - 3 - 3.5, pinY - 3 - 3.5, 7, 7);

        // candy
        drawCandy(g, cx, cy);
    }

    private void drawCandy(GraphicsContext g, double x, double y) {
        double r = candyR;
        // wrapper twists left/right
        g.setFill(Palette.CANDY);
        g.fillPolygon(new double[]{x - r, x - r - 8, x - r - 8},
                new double[]{y, y - 8, y + 8}, 3);
        g.fillPolygon(new double[]{x + r, x + r + 8, x + r + 8},
                new double[]{y, y - 8, y + 8}, 3);
        // candy body with radial gradient
        javafx.scene.paint.RadialGradient cg = new javafx.scene.paint.RadialGradient(
                0, 0, x - r * 0.25, y - r * 0.35, r * 1.5, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Palette.CANDY_LT),
                new javafx.scene.paint.Stop(0.62, Palette.CANDY),
                new javafx.scene.paint.Stop(1, Palette.CANDY_DK));
        g.setFill(cg);
        g.fillOval(x - r, y - r, r * 2, r * 2);
        // highlight
        g.setFill(javafx.scene.paint.Color.web("#fdeede", 0.85));
        g.fillOval(x - r * 0.55, y - r * 0.55, r * 0.35, r * 0.35);
    }

    public double getCandyX() { return cx; }
    public double getCandyY() { return cy; }
    public double getCandyRadius() { return candyR; }
    public Phase getPhase() { return phase; }

    // ---- segment intersection (unchanged math) ----
    private boolean segmentsIntersect(double p1x, double p1y, double p2x, double p2y,
                                      double p3x, double p3y, double p4x, double p4y) {
        double d1 = orient(p3x, p3y, p4x, p4y, p1x, p1y);
        double d2 = orient(p3x, p3y, p4x, p4y, p2x, p2y);
        double d3 = orient(p1x, p1y, p2x, p2y, p3x, p3y);
        double d4 = orient(p1x, p1y, p2x, p2y, p4x, p4y);
        return d1 * d2 < 0 && d3 * d4 < 0;
    }

    private double orient(double ax, double ay, double bx, double by, double cx, double cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }
}