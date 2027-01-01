package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Instrumentos horizontales. Las unidades y el origen de velocidad los gestiona Main. */
final class CivicDial extends Gauge {
    private final int theme, max, step;
    private final boolean miles;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arc = new RectF();
    private float speed;
    private boolean fix;
    private int display=1;
    void changeDisplay(){
        display=display==1?0:display==0?2:1;
        invalidate();
    }
    CivicDial(Context ctx,float scale,int theme,boolean miles) {
        super(ctx,scale);
        this.theme=theme; this.miles=miles;
        max=miles?120:theme==8?220:200;
        step=miles?10:20;
    }
    @Override public void setSpeed(float v,boolean ok) {
        speed=Math.max(0,v); fix=ok; invalidate();
    }
    @Override public void setRpm(float rpm) { }
    private void text(Canvas c,String str,float x,float y,float size,int color,boolean bold) {
        p.setColor(color); p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        p.setTextSize(size);
        c.drawText(str,x,y,p);
    }
    @Override protected void onDraw(Canvas c) {
        if(theme==6 && display==2){
            p.setStyle(Paint.Style.FILL);
            text(c,fix?String.valueOf(Math.round(speed)):"—",getWidth()/2f,getHeight()*.61f,getHeight()*.53f,Main.TEXT,true);
            text(c,miles?"mph":"km/h",getWidth()/2f,getHeight()*.78f,getHeight()*.09f,Main.TEXT,false);
            return;
        }
        boolean sport=theme==5, big=theme==8, simple=theme==3;
        float z=Math.min(getWidth()/320f,getHeight()/(sport?320f:big?290f:252f));
        if(z<=0)return;
        c.save();
        c.translate(getWidth()/2f,getHeight()/2f+(sport?0:big?17:31)*z);
        c.scale(z,z);
        float start=big?137:148, sweep=540-2*start;
        float angle=start+sweep*Math.min(1,speed/max);
        int accent=theme==6?0xffff4020:CivicLayout.ACCENT[theme], ink=Main.TEXT;
        int blank=Main.LIGHT?0xffe2e6ec:0x38ffffff;
        int r=sport?146:150;
        arc.set(-r,-r,r,r);
        p.setStyle(Paint.Style.STROKE);
        boolean analog=theme==6 && display==1;
        p.setStrokeWidth(analog?3:theme==6?18:big?8:11);
        p.setStrokeCap(sport?Paint.Cap.BUTT:Paint.Cap.ROUND);
        if(!sport){p.setColor(analog?ink:blank); c.drawArc(arc,start,sweep,false,p);}
        if(fix && speed>0 && !analog) {
            if(big && !Main.LIGHT){
                for(int k=1;k<=6;k++){
                    p.setStrokeWidth(8+k*3);p.setColor(0x14ff310a);c.drawArc(arc,start,angle-start,false,p);
                }
                p.setStrokeWidth(8);
            }
            p.setColor(accent);
            c.drawArc(arc,sport?start+sweep-(angle-start):start,angle-start,false,p);
        }
        p.setStrokeCap(Paint.Cap.BUTT);
        p.setStyle(Paint.Style.FILL);
        for(int i=0;i<=max*2/step;i++){
            int v=i*step/2;
            float a=(float)Math.toRadians(start+sweep*v/max);
            float dx=(float)Math.cos(a),dy=(float)Math.sin(a);
            boolean major=i%2==0;
            p.setColor(major?ink:big?accent:Main.MUTED);
            p.setStrokeWidth(major?2.6f:1.5f);
            if(theme!=6 || display==1)c.drawLine(dx*135,dy*135,dx*(major?121:128),dy*(major?121:128),p);
            if(major && (big || i%4==0 || v==max))
                text(c,String.valueOf(v),dx*105,dy*105+5,theme==6?17:big?13:16,simple||sport?Main.MUTED:ink,false);
        }
        if(fix && !big){
            c.save(); c.rotate(angle);
            p.setColor(sport||analog?accent:ink);
            p.setStrokeWidth(3.2f);
            c.drawLine(sport?86:theme==6 && display!=1?117:0,0,simple?65:134,0,p);
            c.restore();
            if(analog){p.setColor(ink);c.drawCircle(0,0,10,p);}
        }
        String val=fix?String.valueOf(Math.round(speed)):"—", unit=miles?"mph":"km/h";
        if(simple || theme==6 && display==1) text(c,val+" "+unit,0,78,20,Main.SOFT,false);
        else if(sport){
            p.setTextSkewX(-.17f);
            text(c,val,-20,22,66,ink,true);
            text(c,unit,58,22,17,Main.SOFT,false);
            p.setTextSkewX(0);
        } else {
            text(c,val,0,big?35:52,big?84:66,ink,!big);
            text(c,unit,0,big?65:-18,16,big?accent:ink,true);
        }
        c.restore();
    }
}

/** Fondo luminoso estático detrás de las tarjetas translúcidas. */
final class CivicLights extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int theme;
    CivicLights(Context c,int id){super(c); theme=id;}
    @Override protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight();
        if(theme==6){
            java.util.Random rand=new java.util.Random(831);
            int[] colors={0x904089fb,0x786ac4ff,0x98719eff,0x8875ddd7,0x8575caff};
            for(int i=0;i<55;i++){
                float x=w*rand.nextFloat(),y=h*(.28f+.8f*rand.nextFloat()),r=h*(.05f+rand.nextFloat()*.12f);
                int color=colors[i%colors.length];
                p.setShader(new RadialGradient(x,y,r,new int[]{color,color,color&0xffffff},new float[]{0,.4f,1},Shader.TileMode.CLAMP));
                c.drawCircle(x,y,r,p);
            }
        } else if(theme==5){
            float k=h/600;
            p.setShader(new RadialGradient(w/2+38*k,220*k,160*k,0x63ff3506,0x00ff380c,Shader.TileMode.CLAMP));
            c.drawCircle(w/2+38*k,220*k,160*k,p);p.setShader(null);
            RectF frame=new RectF(94*k,49*k,w-8*k,393*k);
            p.setStyle(Paint.Style.STROKE);
            for(int i=22;i>=1;i--){
                p.setColor(i==1?0xbdff411d:0x06ff3100);
                p.setStrokeWidth(i*k);
                c.drawRoundRect(frame,176*k,176*k,p);
            }
        }
    }
}
