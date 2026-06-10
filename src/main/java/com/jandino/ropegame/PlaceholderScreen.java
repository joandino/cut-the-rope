package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Shown for levels 2-6: a sleeping cub and a "coming soon" message. */
public class PlaceholderScreen {

    private final int W, H;
    private final Jaguar jaguar = new Jaguar();
    private final Button homeBtn;
    private final Button backBtn;
    private int level = 2;
    private double elapsed = 0;

    public PlaceholderScreen(int width, int height) {
        this.W = width; this.H = height;
        homeBtn = new Button("", 16, 12, 52, 52, false);
        homeBtn.icon = Button.Icon.HOME;
        homeBtn.fontSize = 22;
        backBtn = new Button("Back to Levels", W / 2.0 - 100, H - 96, 200, 52, true);
        backBtn.fontSize = 18;
    }

    public void setLevel(int level) { this.level = level; elapsed = 0; }

    public void update(double dt) {
        elapsed += dt;
        homeBtn.update(dt);
        backBtn.update(dt);
    }

    public void render(GraphicsContext g) {
        Backdrop.draw(g, W, H);
        Backdrop.panel(g, 120, 150, 160, 150, -3);
        Backdrop.panel(g, 680, 180, 150, 140, 3);
        Backdrop.frame(g, W, H);

        // level badge
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(Color.web("#6a3f1c"));
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, 18));
        g.fillText("LEVEL " + level, W / 2.0, 40);

        // sleeping cub (idle) bobbing slowly
        double bob = Math.sin(elapsed * (2 * Math.PI / 3.2)) * 7;
        jaguar.drawAt(g, W / 2.0, H / 2.0 + 40 + bob, 0.66, 0, Jaguar.Expr.IDLE);

        // zzz
        g.setFill(Color.web("#8a7458", 0.7));
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, 24));
        g.fillText("z z Z", W / 2.0 + 70, H / 2.0 - 60 + bob);

        g.setFill(Color.web("#6a3f1c"));
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, 36));
        g.fillText("Level " + level, W / 2.0, H / 2.0 - 90);

        g.setFill(Color.web("#7a5436"));
        g.setFont(Fonts.of(FontWeight.SEMI_BOLD, 17));
        g.fillText("This den is still being built.", W / 2.0, H / 2.0 - 62);
        g.fillText("Check back soon for a new puzzle!", W / 2.0, H / 2.0 - 40);

        homeBtn.render(g);
        backBtn.render(g);
    }

    /** returns "home", "select", or null */
    public String onMousePressed(double x, double y) {
        if (homeBtn.contains(x, y)) return "home";
        if (backBtn.contains(x, y)) return "select";
        return null;
    }

    public boolean onMouseMoved(double x, double y) {
        boolean oh = homeBtn.contains(x, y);
        boolean ob = backBtn.contains(x, y);
        homeBtn.setHovered(oh);
        backBtn.setHovered(ob);
        return oh || ob;
    }
}