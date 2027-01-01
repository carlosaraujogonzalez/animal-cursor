package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;

public class ActionCheck {
    public static void main(String[] args) {
        for (var profile : Personality.values()) {
            var m = new Motion(0,0,0);
            m.profile = profile;
            boolean blink = false, groom = false;
            for (int t=0; t<=profile.sleepMs; t+=10) {
                m.update(t,0,0,false,32);
                blink |= m.eyelids() > .5;
                groom |= m.pose == GROOM;
                assert m.eyelids() >= 0 && m.eyelids() <= 1;
                if (t == 5000) assert m.pose == SIT;
                if (t == 15000) assert m.pose == LIE;
            }
            assert blink && groom && m.pose == SLEEP;
            m.preview(JUMP);
            m.update(50000,0,0,false,32);
            assert m.pose == JUMP && m.lift() == 0;
            m.update(50465,0,0,false,32);
            assert m.lift() == 1;
            m.update(50470,400,0,false,32);
            assert m.pose == RUN && m.lift() == 0;
            m.preview(GROOM);
            m.update(51000,400,0,false,32);
            assert m.pose == GROOM;
            m.update(51020,400,0,true,32);
            assert m.pose == TAP;
        }
        System.out.println("Actions OK");
    }
}
