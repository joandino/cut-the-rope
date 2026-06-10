package com.jandino.ropegame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Title / main menu screen. */
public class MenuScreen {

    private final int W, H;
    private final Jaguar jaguar = new Jaguar();
    private final Button playBtn;
    private double elapsed = 0;

    public MenuScreen(int width, int height) {
        this.W = width; this.H = height;
        playBtn = new Button("\u25B6  PLAY", W / 2.0 - 95, H - 84, 190, 56, true);
        playBtn.fontSize = 22;
    }

    public void update(double dt) {
        elapsed += dt;
        playBtn.update(dt);
    }

    public void render(GraphicsContext g) {
        Backdrop.draw(g, W, H);
        Backdrop.panel(g, 60, 110, 150, 150, -4);
        Backdrop.panel(g, 760, 90, 140, 150, 4);
        Backdrop.panel(g, 700, 330, 170, 130, -3);
        Backdrop.panel(g, 70, 330, 150, 120, 3);

        // decorative swinging candies
        drawHangingCandy(g, 215, 70, 0);
        drawHangingCandy(g, 745, 104, 0.6);

        // title card
        drawTitleCard(g);

        // bobbing happy jaguar at the bottom
        double bob = Math.sin(elapsed * (2 * Math.PI / 3.2)) * 7;
        jaguar.drawAt(g, W / 2.0, H - 90 + bob, 0.82, 0, Jaguar.Expr.HAPPY);

        Backdrop.frame(g, W, H);
        playBtn.render(g);
    }

    public String onMousePressed(double x, double y) {
        if (playBtn.contains(x, y)) return "select";
        return null;
    }

    public boolean onMouseMoved(double x, double y) {
        boolean over = playBtn.contains(x, y);
        playBtn.setHovered(over);
        return over;
    }

    private void drawTitleCard(GraphicsContext g) {
        g.save();
        g.translate(W / 2.0, 118);
        g.rotate(-1.2);

        double cw = 470, ch = 178;
        RadialGradient card = new RadialGradient(0, 0, 0, -ch / 2, cw, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ece0c8")), new Stop(1, Palette.PAPER));
        g.setFill(card);
        g.fillRoundRect(-cw / 2, -ch / 2, cw, ch, 22, 22);
        g.setStroke(Color.web("#ffffff", 0.4));
        g.setLineWidth(2);
        g.strokeRoundRect(-cw / 2 + 5, -ch / 2 + 5, cw - 10, ch - 10, 17, 17);

        g.setTextAlign(TextAlignment.CENTER);

        // kicker
        g.setFill(Color.web("#c06a2c"));
        g.setFont(Fonts.of(FontWeight.BOLD, 22));
        g.fillText("B A B Y   J A G U A R", 0, -42);

        // title: candy-red, smaller, words spaced apart (canvas has no letter-spacing)
        drawSpacedTitle(g, 0, 14, 44);

        // subtitle with gold stars flanking it
        g.setFill(Color.web("#7a6450"));
        g.setFont(Fonts.of(FontWeight.BOLD, 17));
        g.fillText("JUNGLE EDITION", 0, 58);
        // measure-free star placement: fixed offset from center
        Backdrop.star(g, -118, 53, 11, Palette.STAR, Palette.STAR_DK);
        Backdrop.star(g, 118, 53, 11, Palette.STAR, Palette.STAR_DK);

        g.restore();
    }

    /** Draws "CUT  THE  ROPE" in candy-red with a stacked shadow and word gaps. */
    private void drawSpacedTitle(GraphicsContext g, double cx, double cy, double size) {
        g.setFont(Fonts.of(FontWeight.EXTRA_BOLD, size));
        // three words positioned by hand so they read spaced-out like the design
        String[] words = {"CUT", "THE", "ROPE"};
        double[] offs = {-150, -10, 130};   // x-centers of each word relative to cx

        for (int pass = 0; pass < 3; pass++) {
            // pass 0,1 = shadow layers; pass 2 = face
            if (pass == 2) g.setFill(Palette.CANDY);
            else g.setFill(Color.web("#b7987b"));
            double dy = (pass == 0) ? 4 : (pass == 1) ? 2 : 0;
            for (int i = 0; i < words.length; i++) {
                g.fillText(words[i], cx + offs[i], cy + dy);
            }
        }
    }

    private void drawHangingCandy(GraphicsContext g, double topX, double drop, double phase) {
        // swing angle, like the CSS swing keyframe (+-5deg, 3.5s)
        double angle = Math.sin(elapsed * (2 * Math.PI / 3.5) + phase * Math.PI) * 5;
        double topY = 10;

        g.save();
        g.translate(topX, topY);
        g.rotate(angle);

        // twine
        g.setStroke(Palette.TWINE);
        g.setLineWidth(4);
        g.strokeLine(0, 0, 0, drop);

        // candy at the end
        double cy = drop + 14;
        double r = 16;
        g.setFill(Palette.CANDY);
        g.fillPolygon(new double[]{-r, -r - 7, -r - 7}, new double[]{cy, cy - 6, cy + 6}, 3);
        g.fillPolygon(new double[]{r, r + 7, r + 7}, new double[]{cy, cy - 6, cy + 6}, 3);
        RadialGradient cg = new RadialGradient(0, 0, -r * 0.25, cy - r * 0.35, r * 1.5, false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Palette.CANDY_LT), new Stop(0.62, Palette.CANDY), new Stop(1, Palette.CANDY_DK));
        g.setFill(cg);
        g.fillOval(-r, cy - r, r * 2, r * 2);
        g.setFill(Color.web("#fdeede", 0.85));
        g.fillOval(-r * 0.5, cy - r * 0.5, r * 0.35, r * 0.35);

        g.restore();
    }
}