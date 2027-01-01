package com.animalcursor;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

// Original artwork is split at the neckline and tail joint only for locomotion.
final class Artwork {
    private static BufferedImage read(String file) {
        try {
            return ImageIO.read(Artwork.class.getResource("/cat/"+file+".png"));
        } catch (IOException e) {
            throw new IllegalStateException(file,e);
        }
    }

    private static final BufferedImage CAT=read("sprites"), REST=read("rest"),
            ACTIONS=read("actions"), MEAL=read("meal");
    final BufferedImage cat, rest, actions, meal, head, tail, body;
    final Color fur;

    private static BufferedImage palette(BufferedImage source, Coat coat) {
        if (coat == Coat.GINGER) return source;
        int w=source.getWidth(), h=source.getHeight();
        int[] pixels=source.getRGB(0,0,w,h,null,0,w);
        for (int i=0;i<pixels.length;i++) pixels[i]=coat.tint(pixels[i]);
        var out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
        out.setRGB(0,0,w,h,pixels,0,w);
        return out;
    }

    private BufferedImage part(int... points) {
        var path = new Polygon();
        for (int i=0;i<points.length;i+=2) path.addPoint(points[i],points[i+1]);
        var out=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=out.createGraphics();
        g.setClip(path);
        g.drawImage(cat,0,0,null);
        g.dispose();
        return out;
    }

    Artwork(Coat coat) {
        fur=new Color(coat.base);
        cat=palette(CAT,coat);
        rest=palette(REST,coat);
        actions=palette(ACTIONS,coat);
        meal=palette(MEAL,coat);
        head=part(0,0,88,0,87,42,79,64,74,70,65,75,54,78,40,77,31,74,0,74);
        tail=part(88,16,123,16,123,81,101,79,92,68,88,63);
        body=part(0,0,87,0,87,62,92,68,101,79,128,82,128,128,0,128);
    }

    private void eye(Graphics2D g, double x, double y, double closed) {
        if (closed<.04) return;
        g.setColor(fur);
        g.fill(new Ellipse2D.Double(x-5.8,y-5.8,11.6,11.6));
        g.setColor(new Color(0x552617));
        if (closed>.78) {
            g.setStroke(new BasicStroke(2.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.draw(new QuadCurve2D.Double(x-4,y,x,y-4,x+4,y+1));
        } else {
            double h=10*(1-closed);
            g.fill(new Ellipse2D.Double(x-4.6,y-h/2,9.2,h));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x-2.5,y-h*.4,2.7,h*.25));
        }
    }

    void face(Graphics2D g,double closed) {
        eye(g,32.5,50.7,closed);
        eye(g,56.8,56.3,closed);
    }

    static void tile(Graphics2D g, BufferedImage image, int col, int row) {
        g.drawImage(image,0,0,128,128,col*128,row*128,col*128+128,row*128+128,null);
    }

    void pose(Graphics2D g, Rig r) {
        double dy=1.35*r.breath;
        int frame=(int)Math.clamp(r.elapsed/switch(r.pose) {
            case GROOM -> 170;
            case EAT -> 180;
            case JUMP -> 90;
            default -> 100;
        },0,8);
        switch (r.pose) {
            case TAP -> tile(g,cat,frame,0);
            case EAT -> tile(g,meal,frame,0);
            case GROOM,JUMP -> tile(g,actions,frame,r.pose==Motion.Pose.JUMP ? 1:0);
            case SIT,LIE,SLEEP,STRETCH -> {
                g.translate(0,-dy);
                g.scale(1,1+dy/112);
                if (r.pose==Motion.Pose.SIT) {
                    g.rotate(-.08*r.pet,57,112);
                    tile(g,rest,0,0);
                    eye(g,35.5,48.5,Math.max(r.pet,r.blink));
                    eye(g,62.5,53,Math.max(r.pet,r.blink));
                } else if (r.pose==Motion.Pose.LIE) tile(g,rest,1,0);
                else if (r.pose==Motion.Pose.SLEEP) {
                    tile(g,rest,0,1);
                    if (r.twitch>.01) {
                        g.clipRect(59,19,21,32);
                        g.rotate(.08*r.twitch,63,50);
                        tile(g,rest,0,1);
                    }
                } else {
                    g.translate(0,3*r.stretch);
                    tile(g,rest,1,1);
                    if (r.yawn>.06) {
                        g.setColor(new Color(0x592c19));
                        g.fill(new Ellipse2D.Double(39,81,8,4+10*r.yawn));
                        g.setColor(new Color(0xff9689));
                        g.fill(new Ellipse2D.Double(40,82+6*r.yawn,6,2+3*r.yawn));
                    }
                }
            }
            default -> throw new IllegalStateException();
        }
    }
}
