package com.animalcursor;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static java.lang.Math.*;

/** Original painted poses and an articulated gait with the same face and tail. */
final class Kitten {
    static final int SIZE=192;
    final BufferedImage frame = new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_ARGB_PRE);
    private static final Color INK=new Color(0x592c19), WHITE=new Color(0xfffaf1),
            PINK=new Color(0xff9689), ROSE=new Color(0xe4666b);
    private Color fur, stripe, shade;
    private final java.util.EnumMap<Coat,Artwork> cache = new java.util.EnumMap<>(Coat.class);
    private Artwork art;
    private Graphics2D g;
    private Rig r;
    private double f, hip, shoulder, back, chest, hx, hy;

    void coat(Coat c) {
        art=cache.computeIfAbsent(c,Artwork::new);
        fur=new Color(c.base);
        stripe=new Color(c.stripe);
        shade=new Color((int)(fur.getRed()*.86),(int)(fur.getGreen()*.81),(int)(fur.getBlue()*.8));
    }

    private void stroke(Shape shape, Color color, double width) {
        g.setColor(color);
        g.setStroke(new BasicStroke((float)width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private void fill(Shape shape, Color color) {
        g.setColor(color);
        g.fill(shape);
    }

    private void oval(double x,double y,double w,double h,Color color) {
        fill(new Ellipse2D.Double(x-w/2,y-h/2,w,h),color);
    }

    private void line(double x,double y,double u,double v,Color color,double width) {
        stroke(new Line2D.Double(x,y,u,v),color,width);
    }

    private void arc(double x,double y,double a,double b,double u,double v,Color color,double width) {
        stroke(new QuadCurve2D.Double(x,y,a,b,u,v),color,width);
    }

    void draw(Rig rig) {
        r=rig;
        g=frame.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0,0,SIZE,SIZE);
        g.setComposite(AlphaComposite.SrcOver);
        g.scale(SIZE/128.,SIZE/128.);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        f=r.facing;
        if (r.pose!=Motion.Pose.IDLE && r.pose!=Motion.Pose.WALK && r.pose!=Motion.Pose.RUN) {
            if (f<0) { g.translate(128,0); g.scale(-1,1); }
            art.pose(g,r);
            g.dispose();
            return;
        }
        if (abs(f)>.999 && r.stride<.02 && r.pose==Motion.Pose.IDLE) {
            if (f<0) { g.translate(128,0); g.scale(-1,1); }
            var base=g.getTransform();
            g.rotate(.105*r.swish,99,75);
            g.drawImage(art.tail,0,0,null);
            g.setTransform(base);
            g.translate(0,-r.breath);
            g.scale(1,1+r.breath/111);
            g.drawImage(art.body,0,0,null);
            art.face(g,r.blink);
            g.dispose();
            return;
        }
        double wave=cos(2*PI*r.phase);
        double bob=r.stride*(1.55*cos(4*PI*r.phase)+3*r.gallop*wave);
        hip=64+f*(18-6*r.sit+4*r.stretch+3*r.gallop*wave);
        shoulder=64-f*(12-5*r.sit+5*r.stretch);
        back=77+13*r.sit+14*r.down+9*r.crouch-5*r.stretch+bob-1.6*r.breath;
        chest=76-4*r.sit+16*r.down+13*r.stretch+10*r.crouch+bob-2*r.gallop*wave-r.breath;
        hx=64-f*(20-7*r.sit+1*r.down+2*r.stretch+5*r.eat*r.lick);
        hy=51-5*r.sit+27*r.down+6*r.sleep+21*r.stretch+10*r.crouch+
                .65*bob+2*r.gallop+3*r.pet+3*r.groom*r.lick+27*r.eat*r.lick-.6*r.breath;
        tail();
        leg(1);
        leg(3);
        torso();
        if (r.down < .97) leg(2);
        leg(0);
        oval(shoulder-3*f,chest+3,20,20,WHITE);
        head();


        g.dispose();
    }

    private void tail() {
        var old=g.getTransform();
        g.translate(hip+f*10,back-1);
        g.scale(f<0 ? -1:1,1);
        g.rotate(.105*r.swish+.19*r.gallop,0,0);
        g.drawImage(art.tail,-99,-75,null);
        g.setTransform(old);
    }

    private void torso() {
        var body=new Path2D.Double();
        body.moveTo(shoulder,chest-17);
        body.curveTo(hip,back-25,hip+f*19,back-18,hip+f*17,back+3);
        body.curveTo(hip+f*16,back+22,shoulder,chest+25,shoulder-f*9,chest+12);
        body.quadTo(shoulder-f*21,chest-12,shoulder,chest-17);
        body.closePath();
        fill(body,fur);
        stroke(body,INK,3.2);
        if (abs(f)<.86) {
            double width=44-9*abs(f);
            var front=new Ellipse2D.Double(64-width/2,chest-18,width,37);
            fill(front,fur);
            stroke(front,INK,3);
        }
        Shape oldClip=g.getClip();
        g.clip(body);
        for(int i=0;i<2;i++) {
            double x=hip-f*(i*9);
            arc(x,back-15,x+5*f,back-9,x+5*f,back-5,stripe,5);
        }
        g.setClip(oldClip);
        oval(shoulder,chest,21,26,WHITE);
    }

    private void leg(int index) {
        boolean fore=index<2, far=index%2==1;
        double phase=r.footPhase(index);
        double duty=.57-.23*r.gallop;
        double swing=max(0,(phase-duty)/(1-duty));
        double travel=phase<duty ? 2*phase/duty-1 : cos(PI*swing);
        double step=r.stride*(12+5*r.gallop)*travel;
        double lift=r.stride*(9+6*r.gallop)*sin(PI*swing);
        double x=fore ? shoulder:hip, y=fore ? chest:back;
        if (!fore) x+=(far ? -1:1)*12*(1-abs(f));
        double offset=(far ? -1:1)*(7+4*(1-abs(f)))*(fore ? 1 : abs(f));
        double px=x+offset+f*(step-(fore ? 6+15*r.stretch+8*r.down : 9*r.sit));
        double py=105-(far ? 4:0)-lift-12*r.tuck;
        px+=f*r.tuck*(fore ? 10:-7);

        double jointX=(x+px)*.5+f*(fore ? 4:-5)+f*(fore ? 1:-1)*lift*.5;
        double jointY=(y+py)*.5-2;
        if (!fore && !far) {
            g.setComposite(AlphaComposite.SrcOver.derive((float)(1-r.down)));
            y+=5;
        }
        var limb=new QuadCurve2D.Double(x,y+3,jointX,jointY,px,py);
        stroke(limb,INK,18);
        oval(px,py,18,14,INK);
        stroke(limb,far ? shade:fur,13);
        if (!far) {
            oval(x,y+1,19,14,fur);
            oval(x,y+5,16,12,fur);
        }
        oval(px,py,13,10,far ? new Color(0xf4daca):WHITE);
        if (!far) {
            for (int toe=-1;toe<=1;toe+=2)
                arc(px+toe*2,py+2.4,px+toe*2.6,py+3.4,px+toe*2.5,py+4.4,INK,.85);
        }
        g.setComposite(AlphaComposite.SrcOver);

    }

    private void head() {
        var old=g.getTransform();
        g.translate(hx,hy);
        g.scale(f<0 ? -1:1,1);
        g.rotate(-.16*(1-abs(f)));
        g.translate(-49,-50);
        g.drawImage(art.head,0,0,null);
        art.face(g,r.blink);
        g.setTransform(old);
    }
}
