package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;
import static java.lang.Math.*;

// Distances are expressed in the 128-unit drawing space. One full phase is a stride.
final class Rig {
    Motion.Pose pose = Motion.Pose.IDLE;
    long elapsed;
    double facing=1, phase, stride, gallop, sit, down, sleep, stretch, pet, groom, tap, eat;
    double blink, breath, swish, twitch, yawn, tuck, crouch, rise, lick;
    private double lastX,lastY;
    private long last = Long.MIN_VALUE;

    private static double approach(double a, double b, double amount) {
        return a + clamp(b-a,-amount,amount);
    }

    private static double pulse(double t, double start, double end) {
        return t<=start || t>=end ? 0 : pow(sin(PI*(t-start)/(end-start)),2);
    }

    void update(Motion m, long now, double size) {
        if (last == Long.MIN_VALUE) { lastX=m.x; lastY=m.y; last=now; }
        double dt=clamp((now-last)/1000.,0,.075);
        last=now;
        double distance=hypot(m.x-lastX,m.y-lastY)*128/size;
        lastX=m.x;
        lastY=m.y;
        pose=m.pose;
        elapsed=m.age();
        boolean moving=pose==WALK || pose==RUN;
        double blend=1-exp(-dt*17);
        facing=approach(facing,m.direction,dt*12);
        stride=approach(stride,moving ? 1:0,dt*10);
        gallop+=((pose==RUN ? 1:0)-gallop)*blend;
        if (moving) phase=(phase+min(distance/(46+gallop*40),dt*5.2))%1;
        down+=((pose==LIE || pose==SLEEP ? 1:0)-down)*blend;
        sleep+=((pose==SLEEP ? 1:0)-sleep)*blend;
        sit+=((pose==SIT || pose==GROOM || pose==EAT ? 1:0)-sit)*blend;
        pet+=((m.play.kind==Play.Kind.PET ? 1:0)-pet)*blend;
        double age=m.age();
        stretch+=((pose==STRETCH ? sin(PI*age/520):0)-stretch)*blend;
        groom+=((pose==GROOM ? 1:0)-groom)*blend;
        tap+=((pose==TAP ? pulse(age,0,660):0)-tap)*blend;
        eat+=((pose==EAT ? 1:0)-eat)*blend;
        lick=pose==EAT ? pulse(age,40,770)+pulse(age,770,1570) :
                pose==GROOM ? pulse(age,80,720)+pulse(age,720,1470) : 0;
        yawn=pose==STRETCH ? pulse(age,0,440) : 0;
        blink=max(m.eyelids(),max(sleep,max(groom,max(pet,max(yawn,eat*lick)))));
        double time=now/1000.;
        breath=sin(time*2.15)*(1-sleep)+sin(time*1.52)*sleep;
        swish=(sin(time*2.85*m.profile.speed)+.24*sin(time*5.1))*(1-down);
        twitch=pulse((now%5800+5800)%5800,0,230)*sleep;
        double target=m.lift();
        rise=pose==JUMP ? target : approach(rise,0,dt*8);
        tuck=approach(tuck,sqrt(rise),dt*9);
        crouch=pose==JUMP ? pulse(age,0,215)+.7*pulse(age,665,810) : approach(crouch,0,dt*10);
    }

    // Stagger the fore and hind pairs at a walk. At speed the two forefeet land close together.
    double footPhase(int leg) {
        double offset=switch(leg) {
            case 0 -> 0;
            case 1 -> .5-.38*gallop;
            case 2 -> .25+.25*gallop;
            default -> .75-.13*gallop;
        };
        return (phase+offset)%1;
    }
}
