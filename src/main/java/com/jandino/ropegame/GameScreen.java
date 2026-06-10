package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** The actual playable level (level 1). Self-contained: updates, renders, handles input. */
public class GameScreen {

    private final int W, H;

    private static final double PIN_X = 480, PIN_Y = 72;
    private static final double ROPE_LEN = 120;
    private static final double CANDY_R = 24;
    private static final double MOUTH_X = 480, MOUTH_Y = 461;

    private enum State { PLAYING, WON, LOST }
    private State state;

    private Rope rope;
    private Star[] stars;
    private final Jaguar jaguar = new Jaguar();
    private double jawMouth = 0;
    private Jaguar.Expr jawExpr = Jaguar.Expr.IDLE;

    private double elapsed = 0;
    private boolean showHint = false;

    private double lastMouseX, lastMouseY;
    private boolean dragging = false;

    // UI buttons
    private final Button homeBtn;
    private final Button retryBtn;   // shown on the overlay

    public GameScreen(int width, int height) {
        this.W = width; this.H = height;
        homeBtn = new Button("", 16, 12, 52, 52, false);
        homeBtn.icon = Button.Icon.HOME;
        homeBtn.fontSize = 22;
        retryBtn = new Button("Retry", W / 2.0 - 70, H / 2.0 + 58, 140, 50, true);
        reset();
    }

    public void reset() {
        rope = new Rope(PIN_X, PIN_Y, ROPE_LEN, CANDY_R, 0.24);
        stars = new Star[] {
                new Star(480, 252, 22),
                new Star(480, 306, 22),
                new Star(480, 360, 22),
        };
        state = State.PLAYING;
        jawMouth = 0;
        jawExpr = Jaguar.Expr.IDLE;
        elapsed = 0;
        showHint = false;
    }

    public void update(double dt) {
        elapsed += dt;
        homeBtn.update(dt);
        retryBtn.update(dt);
        if (state != State.PLAYING) return;

        showHint = rope.getPhase() == Rope.Phase.HANGING && elapsed > 0.3;

        rope.update(dt);
        double cx = rope.getCandyX(), cy = rope.getCandyY();

        for (Star s : stars) s.checkCollect(cx, cy, rope.getCandyRadius());

        if (rope.getPhase() == Rope.Phase.FALLING) {
            double d = Math.max(0, Math.min(1, (cy - 300) / 150));
            jawMouth = 0.25 + d * 0.7;
        }

        if (cy >= MOUTH_Y - 9 && Math.abs(cx - MOUTH_X) < 52) {
            state = State.WON;
            jawExpr = Jaguar.Expr.HAPPY;
            jawMouth = 0.15;
        } else if (cy > H + 60) {
            state = State.LOST;
            jawExpr = Jaguar.Expr.SAD;
            jawMouth = 0;
        }
    }

    public void render(GraphicsContext g) {
        Backdrop.draw(g, W, H);
        Backdrop.panel(g, 70, 120, 150, 150, -3);
        Backdrop.panel(g, 150, 250, 120, 120, 4);
        Backdrop.panel(g, 300, 70, 130, 120, 2);
        Backdrop.panel(g, 520, 170, 180, 150, -2);
        Backdrop.panel(g, 700, 110, 150, 140, 3);
        Backdrop.panel(g, 620, 330, 150, 120, -4);

        for (Star s : stars) s.render(g);

        drawLedge(g, MOUTH_X, H - 8);
        jaguar.drawAt(g, MOUTH_X, H - 6, 0.95, jawMouth, jawExpr);

        if (showHint && state == State.PLAYING) drawHint(g);

        rope.render(g);

        Backdrop.frame(g, W, H);

        // star counter top-left (shifted right to clear the home button)
        drawStarCounter(g);
        homeBtn.render(g);

        if (state != State.PLAYING) drawOverlay(g);
    }

    // returns "home" if the home button was clicked, else null
    public String onMousePressed(double x, double y) {
        if (homeBtn.contains(x, y)) return "home";
        if (state != State.PLAYING) {
            if (retryBtn.contains(x, y)) reset();
            return null;
        }
        lastMouseX = x; lastMouseY = y; dragging = true;
        return null;
    }

    public void onMouseDragged(double x, double y) {
        if (state == State.PLAYING && dragging) {
            rope.tryCut(lastMouseX, lastMouseY, x, y);
        }
        lastMouseX = x; lastMouseY = y;
    }

    public void onMouseReleased() { dragging = false; }

    public boolean onMouseMoved(double x, double y) {
        boolean oh = homeBtn.contains(x, y);
        boolean orr = state != State.PLAYING && retryBtn.contains(x, y);
        homeBtn.setHovered(oh);
        retryBtn.setHovered(orr);
        return oh || orr;
    }

    public void onKey(String code) {
        if (code.equals("R")) reset();
    }

    // ---- drawing helpers ----

    private void drawHint(GraphicsContext g) {
        double bob = Math.sin(elapsed * Math.PI) * 5;
        double alpha = Math.min(1.0, elapsed / 0.4);

        String text = "\u2702  Swipe across the rope to cut!";
        g.setFont(Fonts.of(FontWeight.BOLD, 18));
        g.setTextAlign(TextAlignment.CENTER);

        double padX = 18;
        double textW = text.length() * 8.6;
        double w = textW + padX * 2, h = 43;
        double cx = MOUTH_X, cy = H - 150 + bob;
        double x = cx - w / 2, y = cy - h / 2;

        g.setFill(Color.web("#f0e6d2", 0.92 * alpha));
        g.fillRoundRect(x, y, w, h, h, h);
        g.setStroke(Color.web("#ffffff", 0.5 * alpha));
        g.setLineWidth(1.5);
        g.strokeRoundRect(x, y, w, h, h, h);
        g.setFill(Color.web("#6a3f1c", alpha));
        g.fillText(text, cx, cy + 6);
    }

    private void drawLedge(GraphicsContext g, double cx, double bottomY) {
        double w = 170, h = 26;
        double x = cx - w / 2, y = bottomY - h;
        g.setFill(Palette.PANEL);
        g.fillRoundRect(x, y, w, h, 6, 6);
        g.setStroke(Palette.PANEL_LINE);
        g.setLineWidth(2);
        g.setLineDashes(6, 5);
        g.strokeRoundRect(x + 4, y + 4, w - 8, h - 8, 4, 4);
        g.setLineDashes(null);
    }

    private void drawStarCounter(GraphicsContext g) {
        double sz = 30, gap = 8, x0 = 74, y0 = 26;
        for (int i = 0; i < stars.length; i++) {
            double cx = x0 + i * (sz + gap) + sz / 2;
            double cy = y0 + sz / 2;
            boolean on = stars[i].isCollected();
            Backdrop.star(g, cx, cy, sz / 2,
                    on ? Palette.STAR : Color.web("#a8855c", 0.4),
                    on ? Palette.STAR_DK : Color.web("#8a6a4c", 0.6));
        }
    }

    private void drawOverlay(GraphicsContext g) {
        g.setFill(Color.web("#2a1a0e", 0.55));
        g.fillRect(0, 0, W, H);

        double cw = 420, ch = 260;
        double cx = W / 2.0 - cw / 2, cy = H / 2.0 - ch / 2;
        g.setFill(Palette.PAPER);
        g.fillRoundRect(cx, cy, cw, ch, 20, 20);
        g.setStroke(Palette.PAPER_EDGE);
        g.setLineWidth(4);
        g.strokeRoundRect(cx + 6, cy + 6, cw - 12, ch - 12, 16, 16);

        int earned = 0;
        for (Star s : stars) if (s.isCollected()) earned++;

        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.web("#6a3f1c"));
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, 34));
        g.fillText(state == State.WON ? "Level Complete!" : "Try Again!", W / 2.0, cy + 52);

        g.setFont(Fonts.of(FontWeight.SEMI_BOLD, 17));
        g.setFill(Color.web("#7a5436"));
        String sub = state == State.WON
                ? (earned == 3 ? "Purr-fect! Every star collected."
                : "You fed the cub & grabbed " + earned + " star" + (earned == 1 ? "" : "s") + ".")
                : "The treat got away — give it another go.";
        g.fillText(sub, W / 2.0, cy + 80);

        double sz = 40, gap = 14, total = 3 * sz + 2 * gap;
        double sx = W / 2.0 - total / 2 + sz / 2;
        for (int i = 0; i < 3; i++) {
            boolean on = state == State.WON && stars[i].isCollected();
            Backdrop.star(g, sx + i * (sz + gap), cy + 128, sz / 2,
                    on ? Palette.STAR : Color.web("#c9b08c"),
                    on ? Palette.STAR_DK : Color.web("#a8855c"));
        }

        retryBtn.label = state == State.WON ? "Play Again" : "Retry";
        retryBtn.render(g);
    }
}