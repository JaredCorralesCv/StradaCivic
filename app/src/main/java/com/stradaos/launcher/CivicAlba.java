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
        d.setGradientRadius(11*s);
        d.setColors(ok?new int[]{0x9a32db95,0x7832db95,0x3032db95,0x0032db95}:
            new int[]{Main.MUTED,Main.MUTED,0x00808080,0x00808080});
        if(!ok)return d;
        GradientDrawable core=new GradientDrawable();
        core.setShape(GradientDrawable.OVAL);
        core.setColor(0xff30dc92);
        LayerDrawable light=new LayerDrawable(new Drawable[]{d,core});
        int inset=Math.round(6*s);
        light.setLayerInset(1,inset,inset,inset,inset);
        return light;
    }
    static final class Folder extends Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect=new RectF();
        Folder(){paint.setColor(Main.TEXT);}
        @Override public void draw(Canvas c){
            Rect b=getBounds();
            c.save();c.translate(b.left,b.top);c.scale(b.width()/22f,b.height()/22f);
            rect.set(2,4,11,12);c.drawRoundRect(rect,2.5f,2.5f,paint);
            rect.set(2,6,20,18);c.drawRoundRect(rect,2.6f,2.6f,paint);
            c.restore();
        }
        @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    static final class Timeline extends ProgressBar {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float s;
        Timeline(Context ctx,float scale){
            super(ctx,null,android.R.attr.progressBarStyleHorizontal);
            s=scale;setIndeterminate(false);
        }
        @Override protected synchronized void onDraw(Canvas c){
            float y=getHeight()*.5f,r=7.3f*s;
            float x=r+(getWidth()-2*r)*getProgress()/Math.max(1f,getMax());
            p.setColor(Main.LIGHT?0x26131b26:0x22d2dbe7);
            p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(3.5f*s);
            c.drawLine(2*s,y,getWidth()-2*s,y,p);
            p.setColor(Main.LIGHT?Main.TEXT:Color.WHITE);p.setStrokeWidth(3.8f*s);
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
        p.setColor(color);c.drawCircle(x,y,4.1f,p);
        p.setStrokeWidth(1.5f);
        c.save();c.translate(x,y);
        for(int i=0;i<8;i++){c.drawLine(0,-5.4f,0,-7.4f,p);c.rotate(45);}
        c.restore();
    }
}
