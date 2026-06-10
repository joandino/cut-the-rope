package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Particle {

    // Verlet stores current and previous position — velocity is implied by the gap between them.
    private double x, y;
    private double oldX, oldY;
    private final double radius;
    private boolean pinned = false;

    public Particle(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.oldX = x;   // start at rest: no gap means no initial velocity
        this.oldY = y;
        this.radius = radius;
    }

    /**
     * One verlet step.
     * @param gravity downward pull per frame (already scaled for dt)
     * @param floorY  y-coordinate the bottom of the candy rests on
     */
    public void update(double gravity, double floorY) {
        if (pinned) return;   // pinned particles don't move under physics

        double vx = x - oldX;
        double vy = y - oldY;

        oldX = x;
        oldY = y;

        x += vx;
        y += vy + gravity;

        if (y + radius > floorY) {
            y = floorY - radius;
            oldY = y;
        }
    }

    public void render(GraphicsContext g) {
        // soft glow halo around the candy
        javafx.scene.paint.RadialGradient glow = new javafx.scene.paint.RadialGradient(
                0, 0, x, y, radius * 2.2, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#ff5a5f", 0.45)),
                new javafx.scene.paint.Stop(1, Color.web("#ff5a5f", 0.0)));
        g.setFill(glow);
        g.fillOval(x - radius * 2.2, y - radius * 2.2, radius * 4.4, radius * 4.4);

        // candy body with a little depth (lighter top-left, deeper bottom-right)
        javafx.scene.paint.RadialGradient body = new javafx.scene.paint.RadialGradient(
                0, 0, x - radius * 0.3, y - radius * 0.3, radius * 1.4, false,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#ff7a7f")),
                new javafx.scene.paint.Stop(1, Color.web("#e8383d")));
        g.setFill(body);
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);

        // glossy highlight
        g.setFill(Color.web("#ffd0d2", 0.85));
        g.fillOval(x - radius * 0.45, y - radius * 0.55, radius * 0.45, radius * 0.4);
    }

    /** Inject velocity by offsetting the previous position (verlet trick). */
    public void nudge(double vx, double vy) {
        oldX = x - vx;
        oldY = y - vy;
    }

    // getters/setters — the rope will need these later
    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public void setPosition(double x, double y) { this.x = x; this.y = y; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
    public boolean isPinned() { return pinned; }
}