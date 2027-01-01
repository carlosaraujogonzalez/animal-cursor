package com.animalcursor;

import static com.animalcursor.Motion.Pose.*;
import java.util.HashSet;

public final class RigCheck {
    public static void main(String[] args) {
        var rig = new Rig();
        var motion = new Motion(0,0,0);
        var kitten = new Kitten();
        kitten.coat(Coat.GINGER);
        var phases = new HashSet<Integer>();
        rig.update(motion,0,96);
        boolean turned = false;
        for (int t=10;t<=1000;t+=10) {
            motion.update(t,motion.x+120,0,false,52);
            rig.update(motion,t,96);
            if (Math.abs(rig.facing)<.2) turned=true;
            phases.add((int)(24*rig.phase));
            assert motion.pose == WALK;
            assert rig.footPhase(0)!=rig.footPhase(1);
            kitten.draw(rig);
        }
        assert turned && rig.facing == -1;
        assert phases.size() == 24;
        motion.play.start(Play.Kind.PET,1000,motion.x,0,0);
        for(int t=1010;t<=1700;t+=10) {
            motion.update(t,0,0,false,52);
            rig.update(motion,t,96);
        }
        assert rig.blink>.99 && rig.pet>.99;
        for (Coat coat : Coat.values()) {
            kitten.coat(coat);
            for (var pose : Motion.Pose.values()) {
                motion.pose = pose;
                for(int n=0;n<12;n++) {
                    rig.update(motion,1800L+pose.ordinal()*600L+n*50,96);
                    kitten.draw(rig);
                    assert (kitten.frame.getRGB(96,102) >>> 24)>0 : pose;
                }
            }
        }
        System.out.println("Rig OK");
    }
}
