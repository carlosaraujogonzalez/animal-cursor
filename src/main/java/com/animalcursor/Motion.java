package com.animalcursor;

final class Motion {
    enum Pose { IDLE, WALK, RUN, TAP, SIT, LIE, SLEEP, STRETCH, GROOM, JUMP, EAT }
    Pose pose = Pose.IDLE;
    Personality profile = Personality.NORMAL;
    double x, y;
    int direction = 1;
    private double lastX, lastY;
    private long previous, active, entered;

    private long blinkAt, jumpAt, groomAt;
    private double jumpRoll;
    private Pose request;

    private void schedule(long now) {
        var random = java.util.concurrent.ThreadLocalRandom.current();
        jumpAt = now + random.nextInt(2100, 3400);
        jumpRoll = random.nextDouble();
        groomAt = now + random.nextInt(7300, 11500);
        blinkAt = now + random.nextInt(950, 1850);
    }

    void preview(Pose action) {
        if (action == Pose.GROOM || action == Pose.JUMP) request = action;
    }

    boolean blinking() {
        return pose == Pose.IDLE && previous >= blinkAt && previous < blinkAt + 145;
    }

    double lift() {
        if (pose != Pose.JUMP) return 0;
        double t = Math.clamp((previous-entered-215)/500.0, 0, 1);
        return 4*t*(1-t);
    }

    Motion(double x, double y, long now) {
        this.x = lastX = x;
        this.y = lastY = y;
        previous = active = entered = now;
        schedule(now);
    }

    double bedX = Double.NaN, bedY;
    final Play play = new Play();

    void update(long now, double tx, double ty, boolean click, double gap) {
        double seconds = Math.min(50, now - previous) / 1000.0;
        previous = now;
        boolean moved = tx != lastX || ty != lastY;
        lastX = tx;
        lastY = ty;
        if (click || request != null) play.kind = Play.Kind.NONE;
        play.advance(now);
        boolean playing = play.kind != Play.Kind.NONE;
        if (playing) {
            tx = play.x;
            ty = play.y;
        }
        if (playing || moved || click || request != null) {
            active = now;
            schedule(now);
        }
        if (now >= blinkAt + 145) blinkAt = now + 2250;
        if (!Double.isNaN(bedX) && now-active >= 15000) {
            tx = bedX;
            ty = bedY;
            gap = 0;
        }
        double dx = tx-x, dy = ty-y, distance = Math.hypot(dx, dy);
        long age = now-entered, quiet = now-active;
        Pose next;
        if (play.kind == Play.Kind.PET) next = Pose.SIT;
        else if (play.kind == Play.Kind.FISH) next = Pose.EAT;
        else if (play.kind == Play.Kind.YARN && play.progress > .65 && distance <= gap+.1) next = Pose.TAP;
        else if (request != null) {
            next = request;
            request = null;
        } else if (click || (pose == Pose.TAP && age < 900 && !moved)) next = Pose.TAP;
        else if ((pose == Pose.SLEEP && moved) || (pose == Pose.STRETCH && age < 450))
            next = Pose.STRETCH;
        else if (!moved && ((pose == Pose.JUMP && age < 810)
                || (pose == Pose.GROOM && age < 1530))) next = pose;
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
        else if (quiet >= 5000) {
            if (now >= groomAt && quiet < 13300) {
                next = Pose.GROOM;
                groomAt = Long.MAX_VALUE;
            } else next = Pose.SIT;
        } else if (now >= jumpAt && quiet < 4100 && jumpRoll < profile.jumpChance) {
            next = Pose.JUMP;
            jumpAt = Long.MAX_VALUE;
        }
        else next = Pose.IDLE;
        if (next != pose || click || (playing && play.progress == 0)) entered = now;
        pose = next;
    }

    int frame() {
        int duration = switch (pose) {
            case WALK -> 110;
            case RUN -> 65;
            case TAP -> 100;
            case GROOM -> 170;
            case EAT -> 180;
            case JUMP -> 90;
            default -> 0;
        };
        return duration == 0 ? 0 : (int)((previous-entered)/duration % 9);
    }
}
