package com.animalcursor;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class Main extends Application {
    private double x = 340, y = 200, tx = x, ty = y;
    private long previous, start;
    private String state = "idle";
    private boolean click;

    @Override public void start(Stage window) {
        var cat = new ImageView(new Image(getClass().getResource("/cat/sprites.png").toExternalForm()));
        cat.setFitWidth(96);
        cat.setFitHeight(96);
        var label = new Label("Mueve el ratón y haz clic");
        label.relocate(16, 16);
        var pane = new Pane(label, cat);
        pane.setStyle("-fx-background-color: #fff3e4");
        pane.setOnMouseMoved(e -> {
            tx = Math.clamp(e.getX(), 48, pane.getWidth() - 48);
            ty = Math.clamp(e.getY(), 48, pane.getHeight() - 48);
        });
        pane.setOnMouseClicked(e -> click = true);
        window.setScene(new Scene(pane, 680, 400));
        window.setTitle("Animal Mouse Cursor");
        window.setMinWidth(300);
        window.setMinHeight(240);
        window.show();
        new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = Math.min(.05, (now - previous) / 1e9);
                previous = now;
                double dx = tx-x, dy = ty-y, d = Math.hypot(dx, dy);
                boolean tapping = click || (state.equals("click") && now-start < 900_000_000L);
                boolean running = d > (state.equals("run") ? 100 : 175);
                String next = tapping ? "click" : d <= 32.01 ? "idle" : running ? "run" : "walk";
                if (click || !state.equals(next)) start = now;
                state = next;
                click = false;
                if (!tapping && d > 32) {
                    double step = Math.min(d-32, dt * (running ? 440 : 155));
                    x += dx * step/d;
                    y += dy * step/d;
                    if (Math.abs(dx) > 3) cat.setScaleX(dx > 0 ? -1 : 1);
                }
                int row = state.equals("walk") ? 1 : state.equals("run") ? 2 : 0;
                int ms = row == 1 ? 110 : row == 2 ? 65 : 100;
                int frame = state.equals("idle") ? 0 : (int)((now-start)/1_000_000/ms % 9);
                cat.setViewport(new Rectangle2D(frame*128, row*128, 128, 128));
                cat.relocate(x-48, y-48);
            }
        }.start();
    }
    public static void main(String[] args) { launch(args); }
}
