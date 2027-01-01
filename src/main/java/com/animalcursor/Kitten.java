package com.animalcursor;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import static java.lang.Math.*;

/** Articulated drawing. All poses share a skeleton and the same facial landmarks. */
final class Kitten {
    static final int SIZE=192;
    final BufferedImage frame = new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_ARGB_PRE);
    private static final Color INK=new Color(0x592c19), WHITE=new Color(0xfffaf1),
            PINK=new Color(0xff9689), ROSE=new Color(0xe4666b);
    private Color fur, stripe, shade;
    private Graphics2D g;
    private Rig r;
    private double f, hip, shoulder, back, chest, hx, hy;

    void coat(Coat c) {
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
        f=r.facing;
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
        if (r.tap+r.groom<.1) leg(0);
        head();
        if (r.tap+r.groom>=.1) leg(0);
        if (r.eat>.02) dish();
        g.dispose();
    }

    private void tail() {
        double curl=min(1,r.down+r.sit);
        double tipX=64+f*(41+5*r.swish-19*curl+6*r.gallop);
        double tipY=34+5*r.swish+28*r.gallop+67*curl+10*r.crouch;
        var path=new CubicCurve2D.Double(hip,back+5,64+f*58,back+16,
                64+f*(22+12*curl),tipY+9,tipX,tipY);
        stroke(path,INK,18);
        stroke(path,fur,12.5);
        for (double t : new double[]{.48,.69,.97}) {
            double u=1-t;
            double x=u*u*u*path.x1+3*u*u*t*path.ctrlx1+3*u*t*t*path.ctrlx2+t*t*t*path.x2;
            double y=u*u*u*path.y1+3*u*u*t*path.ctrly1+3*u*t*t*path.ctrly2+t*t*t*path.y2;
            oval(x,y,12.7,12.7,t>.9 ? WHITE:stripe);
        }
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
        if (index==0) {
            px+=r.tap*(hx-f*29-px)+r.groom*(hx-f*(12-7*r.lick)-px);
            py+=r.tap*(hy+30-py)+r.groom*(hy+23-5*r.lick-py);
        }
        if (fore && index==0) y+=5*r.tap;
        double jointX=(x+px)*.5+f*(fore ? 4:-5)+f*(fore ? 1:-1)*lift*.5;
        double jointY=(y+py)*.5-2;
        if (!fore && !far) {
            g.setComposite(AlphaComposite.SrcOver.derive((float)(1-r.down)));
            y+=5;
        }
        var limb=new QuadCurve2D.Double(x,y+3,jointX,jointY,px,py);
        stroke(limb,INK,17);
        stroke(limb,far ? shade:fur,11.4);
        oval(px,py,17,14,INK);
        oval(px,py,11.7,9,far ? new Color(0xf4daca):WHITE);
        if(!far) line(px-1.4,py+3,px-1.2,py+4.4,INK,1);
        g.setComposite(AlphaComposite.SrcOver);
        if(index==0 && r.tap>.7) oval(px,py,5,4,PINK);
    }

    private void ear(int side) {
        var old=g.getTransform();
        g.translate(side*21,-16);
        g.rotate(side*(.15+.32*r.twitch+.11*r.pet));
        var ear=new Path2D.Double();
        ear.moveTo(-side*13,1);
        ear.quadTo(-side*5,-17,side*6,-18);
        ear.quadTo(side*13,-12,side*10,12);
        ear.closePath();
        fill(ear,fur);
        stroke(ear,INK,3.2);
        g.scale(.6,.65);
        fill(ear,PINK);
        g.setTransform(old);
    }

    private void head() {
        var old=g.getTransform();
        g.translate(hx,hy);
        g.rotate(f*(.055+.16*r.pet-.16*r.sleep-.14*r.eat*r.lick-.07*r.groom));
        g.scale(1,1-.10*r.down);
        ear(-1);
        ear(1);
        var face=new Ellipse2D.Double(-34,-26,68,54);
        fill(face,fur);
        stroke(face,INK,3.3);
        for(int i=-1;i<=1;i++) {
            double x=i*8-f*4;
            arc(x,-22+abs(i)*2,x-f*2,-18,x-f*2,-14-abs(i)*2,stripe,4.2);
        }
        g.translate(-f*5,0);
        oval(0,15,32,22,WHITE);
        for(int s : new int[]{-1,1}) {
            double x=s*13;
            oval(s*19,12,10,7,PINK);
            for (int i=0;i<2;i++) line(s*25,7+i*4,s*33,6+i*6,INK,1.7);
            double open=1-r.blink;
            if(open>.22) {
                oval(x,4,9,10*open,INK);
                oval(x-1,4-2*open,3,3*open,Color.WHITE);
            } else arc(x-4,4,x,4+(r.sleep>.5 ? 4:-4),x+4,4,INK,2.4);
        }
        oval(0,10,5,3,ROSE);
        if(r.yawn>.06) {
            oval(0,16,5+5*r.yawn,3+11*r.yawn,INK);
            oval(0,18+2*r.yawn,5,3*r.yawn,ROSE);
        } else {
            if(r.sleep<.4 && r.pet<.4) {
                oval(0,16,7,8,INK);
                oval(0,17,4.5,4.5,PINK);
            }
            for (int s : new int[]{-1,1}) arc(0,12,2*s,16,5*s,12,INK,1.6);
        }
        g.setTransform(old);
    }

    private void dish() {
        double x=64-f*39, y=111;
        g.setComposite(AlphaComposite.SrcOver.derive((float)r.eat));
        oval(x,y-5,38,19,INK);
        oval(x,y-5,32,14,ROSE);
        oval(x,y-9,30,7,WHITE);
        if(r.lick<.8) {
            oval(x,y-12,16,10,new Color(0x4ca79d));
            line(x+6,y-12,x+11,y-15,new Color(0x4ca79d),4);
            oval(x-4,y-13,2,2,INK);
        }
    }
}
