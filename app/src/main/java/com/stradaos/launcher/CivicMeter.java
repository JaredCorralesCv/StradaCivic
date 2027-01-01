package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.widget.ProgressBar;

final class CivicMeter extends ProgressBar {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wave=new Path();
    private final boolean speed;
    CivicMeter(Context c,boolean speed){
        super(c,null,android.R.attr.progressBarStyleHorizontal);
        this.speed=speed;
        setIndeterminate(false);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
    }
    @Override protected synchronized void onDraw(Canvas c){
        float a=getProgress()/(float)Math.max(1,getMax()),w=getWidth(),mid=getHeight()/2f;
        if(speed){
            float step=w/42f;
            p.setStrokeWidth(step*.58f);
            for(int i=0;i<42;i++){
                p.setColor(i<42*a?Main.RED:Main.LIGHT?0x33000000:0x44ffffff);
                c.drawLine((i+.5f)*step,mid*.35f,(i+.5f)*step,mid*1.65f,p);
            }
        }else{
            p.setStrokeWidth(mid*.34f);
            p.setColor(Main.LIGHT?0x33000000:0x44ffffff);
            c.drawLine(w*a,mid,w,mid,p);
            p.setColor(Main.RED);
            wave.reset();wave.moveTo(0,mid);
            for(float x=0;x<w*a;x+=2)wave.lineTo(x,mid+(float)Math.sin(x*.23)*mid*.44f);
            c.drawPath(wave,p);
        }
        if(!speed){p.setStyle(Paint.Style.FILL);p.setColor(Main.TEXT);c.drawCircle(w*a,mid,mid*.58f,p);p.setStyle(Paint.Style.STROKE);return;}
        p.setStrokeWidth(3);
        p.setColor(Main.TEXT);
        c.drawLine(Math.max(2,w*a),2,Math.max(2,w*a),getHeight()-2,p);
    }
}
