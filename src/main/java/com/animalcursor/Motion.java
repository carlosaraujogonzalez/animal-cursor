package com.animalcursor;

final class Motion {
    enum Pose { IDLE, WALK, RUN, TAP, SIT, LIE, SLEEP, STRETCH }
    Pose pose = Pose.IDLE;
    Personality profile = Personality.NORMAL;
    double x, y;
    int direction = 1;
    private double lastX, lastY;
    private long previous, active, entered;

    Motion(double x, double y, long now) {
        this.x = lastX = x;
        this.y = lastY = y;
        previous = active = entered = now;
    }

    void update(long now, double tx, double ty, boolean click, double gap) {
        double seconds = Math.min(50, now - previous) / 1000.0;
        previous = now;
        boolean moved = tx != lastX || ty != lastY;
        lastX = tx;
        lastY = ty;
        if (moved || click) active = now;
        double dx = tx-x, dy = ty-y, distance = Math.hypot(dx, dy);
        long age = now-entered, quiet = now-active;
        Pose next;
        if (click || (pose == Pose.TAP && age < 900 && !moved)) next = Pose.TAP;
        else if ((pose == Pose.SLEEP && moved) || (pose == Pose.STRETCH && age < 450))
            next = Pose.STRETCH;
        else if (distance > gap + .01) {
            boolean run = distance > (pose == Pose.RUN ? 100 : 175);
            next = run ? Pose.RUN : Pose.WALK;
            double speed = run ? Math.max(440, distance * 2.5) : 155;
            double step = Math.min(distance-gap, seconds*speed*profile.speed);
            x += dx*step/distance;
            y += dy*step/distance;
            if (Math.abs(dx) > 3) direction = dx > 0 ? -1 : 1;
        } else if (quiet >= profile.sleepMs) next = Pose.SLEEP;
        else if (quiet >= 15000) next = Pose.LIE;
        else if (quiet >= 5000) next = Pose.SIT;
        else next = Pose.IDLE;
        if (next != pose || click) entered = now;
        pose = next;
    }

    int frame() {
        int duration = switch (pose) {
            case WALK -> 110;
            case RUN -> 65;
            case TAP -> 100;
            default -> 0;
        };
        return duration == 0 ? 0 : (int)((previous-entered)/duration % 9);
    }
}
