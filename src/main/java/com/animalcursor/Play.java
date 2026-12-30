package com.animalcursor;

final class Play {
    enum Kind { NONE, PET, FISH, YARN }
    Kind kind = Kind.NONE;
    double x, y, progress;
    private double originX, originY, travel, last;
    private long started, lastStroke, cooldown;
    private int strokes, direction;

    void start(Kind action, long now, double cx, double cy, double dx) {
        kind = action;
        started = now;
        originX = x = cx;
        originY = y = cy;
        travel = dx;
        progress = 0;
        strokes = 0;
        cooldown = now + 2500;
    }

    boolean stroke(long now, double px, double py, double cx, double cy, double size) {
        if (kind != Kind.NONE || now < cooldown || Math.abs(px-cx) > size*.42
                || py < cy-size*.45 || py > cy+size*.12 || now-lastStroke > 700) {
            last = px;
            lastStroke = now;
            direction = strokes = 0;
            return false;
        }
        double delta = px-last;
        if (Math.abs(delta) < size*.14) return false;
        int sign = delta > 0 ? 1 : -1;
        if (direction != sign) strokes++;
        direction = sign;
        last = px;
        lastStroke = now;
        return strokes >= 4;
    }

    void advance(long now) {
        if (kind == Kind.NONE) return;
        progress = Math.clamp((now-started)/(kind == Kind.YARN ? 2400.0 : 1600.0),0,1);
        if (progress >= 1) { kind = Kind.NONE; return; }
        if (kind == Kind.YARN) {
            double t = Math.min(1,progress*1.6);
            x = originX + travel*t*(2-t);
            y = originY - 55*Math.abs(Math.sin(t*3*Math.PI))*(1-t);
        }
    }
}
