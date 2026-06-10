package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Level select: 3x2 grid. Level 1 plays; 2-6 are "coming soon" placeholders. */
public class LevelSelectScreen {

    private final int W, H;
    private final Button homeBtn;

    private static final int COLS = 3, ROWS = 2;
    private static final double CARD_W = 150, CARD_H = 130, GAP = 22;

    private int hoveredCard = -1;        // 0-5, or -1 if none
    // animated lift per card (eases toward target so it grows smoothly)
    private final double[] lift = new double[COLS * ROWS];

    public LevelSelectScreen(int width, int height) {
        this.W = width; this.H = height;
        homeBtn = new Button("", 16, 12, 52, 52, false);
        homeBtn.icon = Button.Icon.HOME;
        homeBtn.fontSize = 22;
    }

    private double gridStartX() { return W / 2.0 - (COLS * CARD_W + (COLS - 1) * GAP) / 2; }
    private double gridStartY() { return H / 2.0 - (ROWS * CARD_H + (ROWS - 1) * GAP) / 2 + 20; }

    private double cardX(int i) { return gridStartX() + (i % COLS) * (CARD_W + GAP); }
    private double cardY(int i) { return gridStartY() + (i / COLS) * (CARD_H + GAP); }

    public void update(double dt) {
        // ease each card's lift toward its target (8px up if hovered, else 0)
        for (int i = 0; i < lift.length; i++) {
            double target = (i == hoveredCard) ? 8.0 : 0.0;
            lift[i] += (target - lift[i]) * Math.min(1, dt * 14);
        }
        homeBtn.update(dt);
    }

    public void render(GraphicsContext g) {
        Backdrop.draw(g, W, H);
        Backdrop.frame(g, W, H);

        g.setTextAlign(TextAlignment.CENTER);
        // shadowed title
        drawShadowText(g, "Select a Level", W / 2.0, 90, 40,
                Color.web("#6a3f1c"), Color.web("#caa877"));

        for (int i = 0; i < COLS * ROWS; i++) {
            drawCard(g, i);
        }

        homeBtn.render(g);
    }

    /** returns true if hovering something clickable (for cursor) */
    public boolean onMouseMoved(double mx, double my) {
        hoveredCard = cardAt(mx, my);
        boolean overHome = homeBtn.contains(mx, my);
        homeBtn.setHovered(overHome);
        return hoveredCard >= 0 || overHome;
    }

    /** returns "home", "level1", or "placeholderN" or null */
    public String onMousePressed(double mx, double my) {
        if (homeBtn.contains(mx, my)) return "home";
        int i = cardAt(mx, my);
        if (i >= 0) {
            int lv = i + 1;
            return lv == 1 ? "level1" : "placeholder" + lv;
        }
        return null;
    }

    private int cardAt(double mx, double my) {
        for (int i = 0; i < COLS * ROWS; i++) {
            double x = cardX(i), y = cardY(i);
            if (mx >= x && mx <= x + CARD_W && my >= y && my <= y + CARD_H) return i;
        }
        return -1;
    }

    private void drawCard(GraphicsContext g, int i) {
        int lv = i + 1;
        boolean playable = (lv == 1);
        double x = cardX(i);
        double y = cardY(i) - lift[i];          // lift moves the face up
        double shadowGap = 6 + lift[i];          // bigger shadow when lifted

        // 3D base / shadow
        g.setFill(Palette.PANEL_LINE);
        g.fillRoundRect(x, y + shadowGap, CARD_W, CARD_H, 16, 16);
        // face
        g.setFill(playable ? Palette.PANEL : Color.web("#cdb79e"));
        g.fillRoundRect(x, y, CARD_W, CARD_H, 16, 16);
        // dashed inner border
        g.setStroke(Palette.PANEL_LINE);
        g.setLineWidth(2);
        g.setLineDashes(6, 5);
        g.strokeRoundRect(x + 6, y + 6, CARD_W - 12, CARD_H - 12, 11, 11);
        g.setLineDashes(null);

        // level number with a stacked shadow
        g.setTextAlign(TextAlignment.CENTER);
        drawShadowText(g, String.valueOf(lv), x + CARD_W / 2, y + CARD_H / 2 + 6, 50,
                playable ? Color.web("#6a3f1c") : Color.web("#8a7a64"),
                playable ? Color.web("#cfb288") : Color.web("#bcaa90"));

        // tag / stars
        if (playable) {
            double sz = 16, gap = 4, total = 3 * sz + 2 * gap;
            double sx = x + CARD_W / 2 - total / 2 + sz / 2;
            for (int k = 0; k < 3; k++) {
                Backdrop.star(g, sx + k * (sz + gap), y + CARD_H - 24, sz / 2,
                        Color.web("#c9b08c"), Color.web("#a8855c"));
            }
        } else {
            g.setFill(Color.web("#b07a3c"));
            g.setFont(Fonts.of(FontWeight.BOLD, 12));
            g.fillText("COMING SOON", x + CARD_W / 2, y + CARD_H - 22);
        }
    }

    /** Draw text with a stacked drop shadow underneath (the chunky title look). */
    private void drawShadowText(GraphicsContext g, String text, double cx, double cy,
                                double size, Color fill, Color shadow) {
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, size));
        g.setFill(shadow);
        g.fillText(text, cx, cy + 3);
        g.fillText(text, cx, cy + 2);
        g.setFill(fill);
        g.fillText(text, cx, cy);
    }
}