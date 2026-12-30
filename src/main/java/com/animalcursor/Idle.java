package com.animalcursor;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

final class Idle {
    private static final int STEPS = 12;
    private final Image[][] frames = new Image[2][STEPS+1];

    // The pivot and eyelids are in the 128 px coordinate system of the first sprite.
    Idle(Image sprites, Coat coat) {
        fur = Color.rgb(coat.base >> 16, coat.base >> 8 & 255, coat.base & 255);
        var parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        var canvas = new Canvas(128,128);
        var g = canvas.getGraphicsContext2D();
        double[] xs = {87,120,120,101,92,87};
        double[] ys = {20,20,81,78,68,61};
        for (int i=0; i<=STEPS; i++) {
            g.clearRect(0,0,128,128);
            g.save();
            g.translate(99,75);
            g.rotate(-4 + i);
            g.translate(-99,-75);
            g.beginPath();
            g.moveTo(xs[0],ys[0]);
            for (int n=1; n<xs.length; n++) g.lineTo(xs[n],ys[n]);
            g.closePath();
            g.clip();
            g.drawImage(sprites,0,0,128,128,0,0,128,128);
            g.restore();
            g.save();
            g.beginPath();
            g.moveTo(0,0);
            g.lineTo(87,0);
            for (int n=xs.length-1; n>=3; n--) g.lineTo(xs[n],ys[n]);
            g.lineTo(128,81);
            g.lineTo(128,128);
            g.lineTo(0,128);
            g.closePath();
            g.clip();
            g.drawImage(sprites,0,0,128,128,0,0,128,128);
            g.restore();
            frames[0][i] = canvas.snapshot(parameters,null);
            eyelid(g,32.5,50.7);
            eyelid(g,56.8,56.3);
            frames[1][i] = canvas.snapshot(parameters,null);
        }
    }

    private final Color fur;

    private void eyelid(GraphicsContext g, double x, double y) {
        g.setFill(fur);
        g.fillOval(x-5.8,y-5.8,11.6,11.6);
        g.setStroke(Color.web("#552617"));
        g.setLineWidth(2.2);
        g.setLineCap(StrokeLineCap.ROUND);
        g.beginPath();
        g.moveTo(x-4,y-1);
        g.quadraticCurveTo(x,y+3,x+4,y);
        g.stroke();
    }

    Image frame(boolean blink, long nanos, Personality profile) {
        double angle = (nanos % 24000000000L) * Math.PI / 1e9;
        double phase = angle * (profile == Personality.CALM ? .75 : profile == Personality.PLAYFUL ? 1.5 : 1);
        int index = (int)Math.round(STEPS * (.5 + .5*Math.sin(phase)));
        return frames[blink ? 1 : 0][index];
    }
}
