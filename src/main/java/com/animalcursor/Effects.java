package com.animalcursor;

import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import java.util.ArrayDeque;

final class Effects extends Canvas {
    static final int W=640, H=384;
    private record Print(double x, double y, long time, double heading, int foot) {}
    private final ArrayDeque<Print> marks = new ArrayDeque<>();
    private int foot=1;
    private boolean painted;

    Effects() { super(W,H); }

    void draw(Motion m, double left, double top, double cx, double cy, double side, long now, boolean trail) {
        var g = getGraphicsContext2D();
        if (painted) g.clearRect(0,0,W,H);
        painted = false;
        if (!trail) marks.clear();
        while (!marks.isEmpty() && now-marks.peek().time() >= 700) marks.remove();
        if (trail && (m.pose == Motion.Pose.WALK || m.pose == Motion.Pose.RUN)) {
            var last = marks.peekLast();
            double heading = last == null ? (m.direction==1 ? -90 : 90) :
                    Math.toDegrees(Math.atan2(m.y-last.y(),m.x-last.x()))+90;
            if (last == null || Math.hypot(m.x-last.x(),m.y-last.y()) > side*.31)
                marks.add(new Print(m.x,m.y,now,heading,foot=-foot));
        }
        for (var mark : marks) {
            painted = true;
            g.save();
            g.translate(mark.x()-left,mark.y()-top+side*.28);
            g.rotate(mark.heading());
            g.scale(side/96,side/96);
            g.translate(mark.foot()*7,0);
            g.setGlobalAlpha(.72*(1-(now-mark.time())/700.0));
            g.setFill(Color.web("#bb695b"));
            g.fillOval(-5,-1,10,8);
            for (int i=-1;i<=1;i++) g.fillOval(i*5-2,-7+Math.abs(i)*2,4,5);
            g.restore();
        }
        var play = m.play;
        if (play.kind == Play.Kind.YARN) {
            painted = true;
            g.save();
            g.translate(play.x-left,play.y-top+side*.25);
            g.rotate(play.progress*720);
            double scale = side/96;
            g.scale(scale,scale);
            g.setFill(Color.web("#ef7894"));
            g.fillOval(-15,-15,30,30);
            g.setStroke(Color.web("#9b365b"));
            g.setLineWidth(2);
            g.strokeOval(-15,-15,30,30);
            g.strokeOval(-8,-15,16,30);
            g.rotate(60);
            g.strokeOval(-10,-15,20,30);
            g.restore();
        } else if (play.kind == Play.Kind.PET) {
            painted = true;
            g.save();
            g.translate(cx+side*.26,cy-side*(.34+.38*play.progress));
            g.scale(side/96,side/96);
            g.setGlobalAlpha(Math.min(1,(1-play.progress)*4));
            g.setFill(Color.web("#ea4965"));
            g.beginPath();
            g.moveTo(0,10);
            g.bezierCurveTo(-26,-6,-9,-18,0,-8);
            g.bezierCurveTo(9,-18,26,-6,0,10);
            g.fill();
            g.restore();
        }
    }
}
