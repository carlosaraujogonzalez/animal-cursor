package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;

public class MotionCheck {
    public static void main(String[] args) {
        Motion m = new Motion(0,0,0);
        m.update(4999,0,0,false,32);
        assert m.pose == IDLE;
        m.update(5000,0,0,false,32);
        assert m.pose == SIT;
        m.update(15000,0,0,false,32);
        assert m.pose == LIE;
        m.update(30000,0,0,false,32);
        assert m.pose == SLEEP;
        m.update(30010,500,0,false,32);
        assert m.pose == STRETCH;
        m.update(30460,500,0,false,32);
        assert m.pose == RUN && m.direction == -1;
        boolean walked = false;
        for (long t=30470; t<33000; t+=10) {
            m.update(t,500,0,false,32);
            assert m.frame() >= 0 && m.frame() < 9;
            walked |= m.pose == WALK;
        }
        assert walked && m.pose == IDLE && Math.abs(m.x-468)<.02;
        m.update(33000,500,0,true,32);
        assert m.pose == TAP;
        m.update(33899,500,0,false,32);
        assert m.frame() == 8;
        m.update(33900,500,0,false,32);
        assert m.pose == IDLE;
        m.update(33910,-500,0,false,32);
        assert m.direction == 1;
        System.out.println("Motion OK");
    }
}
