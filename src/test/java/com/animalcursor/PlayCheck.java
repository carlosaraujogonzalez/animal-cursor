package com.animalcursor;

public class PlayCheck {
    public static void main(String[] args) {
        Play gesture = new Play();
        boolean pet = false;
        for (int i=0; i<6; i++)
            pet |= gesture.stroke(1000+i*90,300+(i%2==0 ? -18 : 18),190,300,200,96);
        assert pet;
        for (int sign : new int[]{1,-1}) {
            Motion m = new Motion(400,200,0);
            m.play.start(Play.Kind.YARN,0,400,200,245*sign);
            boolean tapped = false;
            for (int t=0;t<2400;t+=16) {
                m.update(t,400,200,false,52);
                tapped |= m.pose == Motion.Pose.TAP;
            }
            assert tapped && (m.x-400)*sign>175;
            m.update(2500,400,200,false,52);
            assert m.play.kind == Play.Kind.NONE;
            m.play.start(Play.Kind.FISH,2600,m.x,m.y,0);
            m.update(2600,400,200,false,52);
            assert m.pose == Motion.Pose.EAT;
            m.update(2700,400,200,true,52);
            assert m.play.kind == Play.Kind.NONE && m.pose == Motion.Pose.TAP;
            m.play.start(Play.Kind.PET,3000,m.x,m.y,0);
            m.update(3000,400,200,false,52);
            assert m.pose == Motion.Pose.SIT;
            m.bedX = -250;
            m.bedY = 500;
            for(int t=3016;t<=36000;t+=16) m.update(t,400,200,false,52);
            assert m.pose == Motion.Pose.SLEEP;
            assert Math.hypot(m.x-m.bedX,m.y-m.bedY)<.02;
            m.update(36100,401,200,false,52);
            assert m.pose == Motion.Pose.STRETCH;
        }
        System.out.println("Play OK");
    }
}
