package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.widget.ProgressBar;

/** Elementos de presentación exclusivos del tablero Alba. */
final class CivicAlba {
    private CivicAlba(){}
    static Drawable signal(float s, boolean ok) {
        GradientDrawable d=new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        d.setGradientRadius(8*s);
        d.setColors(ok?new int[]{0xff5fffa9,0xff28d77c,0x2825df80,0x0025df80}:
            new int[]{Main.MUTED,Main.MUTED,0x00808080,0x00808080});
        d.setStroke(0,Color.TRANSPARENT);
        return d;
    }
    static final class Timeline extends ProgressBar {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float s;
        Timeline(Context ctx,float scale){
            super(ctx,null,android.R.attr.progressBarStyleHorizontal);
            s=scale;setIndeterminate(false);
        }
        @Override protected synchronized void onDraw(Canvas c){
            float y=getHeight()*.5f,r=6.6f*s;
            float x=r+(getWidth()-2*r)*getProgress()/Math.max(1f,getMax());
            p.setColor(Main.LIGHT?0x26131b26:0x22d2dbe7);
            p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(3.5f*s);
            c.drawLine(2*s,y,getWidth()-2*s,y,p);
            p.setColor(Main.TEXT);
            c.drawLine(2*s,y,x,y,p);
            c.drawCircle(x,y,r,p);
        }
    }
    static void drop(Canvas canvas,Paint paint,Path drop,float x,float y,float size,int color){
        canvas.save();canvas.translate(x,y);canvas.scale(size/18,size/18);
        drop.reset();drop.moveTo(9,1);
        drop.cubicTo(7,3,2.8f,7.5f,2.8f,11);
        drop.cubicTo(2.8f,19,15.2f,19,15.2f,11);
        drop.cubicTo(15.2f,7.5f,11,3,9,1);drop.close();
        paint.setColor(color);canvas.drawPath(drop,paint);
        paint.setColor(Main.CARD);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.3f);
        drop.reset();drop.moveTo(5.4f,11);drop.quadTo(5.7f,13.9f,8.3f,14.2f);canvas.drawPath(drop,paint);
        paint.setStyle(Paint.Style.FILL);canvas.restore();
    }
    static void sun(Canvas c,Paint p,float x,float y,int color){
        p.setColor(color);c.drawCircle(x,y,4.6f,p);
        p.setStrokeWidth(1.5f);
        c.save();c.translate(x,y);
        for(int i=0;i<8;i++){c.drawLine(0,-6.1f,0,-8.1f,p);c.rotate(45);}
        c.restore();
    }
}
