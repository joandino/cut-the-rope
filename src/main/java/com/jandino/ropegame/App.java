package com.jandino.ropegame;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 540;

    private enum Screen { MENU, SELECT, GAME, PLACEHOLDER }
    private Screen screen = Screen.MENU;

    private MenuScreen menu;
    private LevelSelectScreen select;
    private GameScreen game;
    private PlaceholderScreen placeholder;

    private long prevNanos = 0;

    @Override
    public void start(Stage stage) {
        Fonts.load();

        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext g = canvas.getGraphicsContext2D();

        menu = new MenuScreen(WIDTH, HEIGHT);
        select = new LevelSelectScreen(WIDTH, HEIGHT);
        game = new GameScreen(WIDTH, HEIGHT);
        placeholder = new PlaceholderScreen(WIDTH, HEIGHT);

        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (prevNanos == 0) prevNanos = now;
                double dt = (now - prevNanos) / 1_000_000_000.0;
                prevNanos = now;
                if (dt > 0.05) dt = 0.05;
                update(dt);
                render(g);
            }
        };
        loop.start();

        Pane root = new Pane(canvas);
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        scene.setOnMousePressed(e -> handlePress(e.getX(), e.getY()));
        scene.setOnMouseMoved(e -> {
            boolean hand = false;
            if (screen == Screen.MENU) hand = menu.onMouseMoved(e.getX(), e.getY());
            else if (screen == Screen.SELECT) hand = select.onMouseMoved(e.getX(), e.getY());
            else if (screen == Screen.PLACEHOLDER) hand = placeholder.onMouseMoved(e.getX(), e.getY());
            else if (screen == Screen.GAME) hand = game.onMouseMoved(e.getX(), e.getY());
            scene.setCursor(hand ? javafx.scene.Cursor.HAND : javafx.scene.Cursor.DEFAULT);
        });
        scene.setOnMouseDragged(e -> {
            if (screen == Screen.GAME) game.onMouseDragged(e.getX(), e.getY());
        });
        scene.setOnMouseReleased(e -> {
            if (screen == Screen.GAME) game.onMouseReleased();
        });
        scene.setOnKeyPressed(e -> {
            if (screen == Screen.GAME) game.onKey(e.getCode().toString());
        });

        stage.setTitle("Baby Jaguar — Cut the Rope");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        canvas.requestFocus();
    }

    private void update(double dt) {
        switch (screen) {
            case MENU -> menu.update(dt);
            case SELECT -> select.update(dt);
            case GAME -> game.update(dt);
            case PLACEHOLDER -> placeholder.update(dt);
        }
    }

    private void render(GraphicsContext g) {
        switch (screen) {
            case MENU -> menu.render(g);
            case SELECT -> select.render(g);
            case GAME -> game.render(g);
            case PLACEHOLDER -> placeholder.render(g);
        }
    }

    private void handlePress(double x, double y) {
        String action = switch (screen) {
            case MENU -> menu.onMousePressed(x, y);
            case SELECT -> select.onMousePressed(x, y);
            case GAME -> game.onMousePressed(x, y);
            case PLACEHOLDER -> placeholder.onMousePressed(x, y);
        };
        route(action);
    }

    private void route(String action) {
        if (action == null) return;
        switch (action) {
            case "select" -> screen = Screen.SELECT;
            case "home" -> screen = Screen.MENU;
            case "level1" -> { game.reset(); screen = Screen.GAME; }
            default -> {
                if (action.startsWith("placeholder")) {
                    int lv = Integer.parseInt(action.substring("placeholder".length()));
                    placeholder.setLevel(lv);
                    screen = Screen.PLACEHOLDER;
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}