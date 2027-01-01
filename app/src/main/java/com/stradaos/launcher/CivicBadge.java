package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Emblema de Órbita. */
final class CivicBadge extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap logo;
    CivicBadge(Main c){super(c);logo=c.asset("logo.png");setContentDescription("Monitor del Civic");}
    @Override protected void onDraw(Canvas c){
        float r=getWidth()*.5f;
        c.save();
        c.translate(r,getHeight()*.5f);
        c.scale(r/60,r/60);
        paint.setColor(0xffff3510);
        c.drawCircle(0,0,59,paint);
        paint.setColor(0xff0b0c0d);
        c.drawCircle(0,0,56,paint);
        paint.setColor(0xffff3510);
        c.drawCircle(0,0,51,paint);
        paint.setColor(0xff0b0c0d);
        c.drawCircle(0,0,39,paint);
        if(logo!=null && !logo.isRecycled()){
            Path clip=new Path();clip.addCircle(0,0,50,Path.Direction.CW);c.clipPath(clip);
            paint.setFilterBitmap(true);paint.setColor(Color.WHITE);
            c.drawBitmap(logo,null,new RectF(-51,-51,51,51),paint);c.restore();return;
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8);
        paint.setColor(Color.WHITE);
        c.drawArc(new RectF(-27,-27,27,27),41,277,false,paint);
        paint.setStrokeWidth(5);
        paint.setColor(0xffff3912);
        c.drawArc(new RectF(-16,-16,16,16),41,277,false,paint);
        paint.setStyle(Paint.Style.FILL);
        c.restore();
    }
}
