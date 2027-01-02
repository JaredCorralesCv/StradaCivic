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
    private final Path pointer=new Path();
    private float speed;
    private boolean fix;
    private int display=1;
    private float needleSpeed;
    private long needleTime;
    void changeDisplay(){
        display=display==1?2:display==2?0:1;
        animate().cancel();
        setScaleX(.92f);setScaleY(.92f);setAlpha(.42f);
        animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(235).start();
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
        long now=android.os.SystemClock.uptimeMillis();
        long dt=now-needleTime;needleTime=now;
        if(!fix || dt>450 || Math.abs(needleSpeed-speed)<.35f)needleSpeed=speed;
        else {
            needleSpeed+=(speed-needleSpeed)*(1-(float)Math.exp(-dt/74f));
            postInvalidateDelayed(16);
        }
        float angle=start+sweep*Math.min(1,needleSpeed/max);
        int accent=theme==6?0xffff4020:CivicLayout.ACCENT[theme], ink=Main.TEXT;
        int blank=Main.LIGHT?0xffe2e6ec:0x38ffffff;
        int r=sport?146:150;
        arc.set(-r,-r,r,r);
        p.setStyle(Paint.Style.STROKE);
        boolean analog=theme==6 && display==1;
        p.setStrokeWidth(analog?3:theme==6?18:big?8:11);
        p.setStrokeCap(sport?Paint.Cap.BUTT:Paint.Cap.ROUND);
        if(!sport && !simple){
            p.setColor(analog?ink:blank);
            c.drawArc(arc,start,sweep,false,p);
        }
        if(sport){
            arc.set(-144,-144,144,144);
            p.setColor(0x30ff380d);p.setStrokeWidth(17);
            c.drawArc(arc,start+sweep*.8f,sweep*.2f,false,p);
            p.setColor(accent);p.setStrokeWidth(13);
            c.drawArc(arc,start+sweep*.8f,sweep*.2f,false,p);
        }
        if(fix && speed>0 && !analog && !sport) {
            if(simple){
                for(int k=3;k>0;k--){
                    p.setStrokeWidth(12+3*k);
                    p.setColor(0x0eff9028);
                    c.drawArc(arc,start,angle-start,false,p);
                }
                p.setStrokeWidth(12);
            }
            if(big && !Main.LIGHT){
                for(int k=1;k<=6;k++){
                    p.setStrokeWidth(8+k*3);p.setColor(0x14ff310a);c.drawArc(arc,start,angle-start,false,p);
                }
                p.setStrokeWidth(8);
            }
            p.setColor(accent);
            c.drawArc(arc,start,angle-start,false,p);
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
            if(simple){
                p.setColor(Main.LIGHT?ink:Color.WHITE);
                p.setStrokeWidth(major?3.5f:2.1f);
                float end=major?114:123;
                c.drawLine(dx*136,dy*136,dx*end,dy*end,p);
            }else if(theme!=6 || display==1)c.drawLine(dx*135,dy*135,dx*(major?121:128),dy*(major?121:128),p);
            if(major && (big || i%4==0 || v==max))
                text(c,String.valueOf(v),dx*(simple?95:sport?99:105),dy*(simple?95:sport?99:105)+5,simple?19:theme==6?17:big?13:16,simple?Main.SOFT:sport?Main.MUTED:ink,false);
        }
        if(fix && !big){
            c.save(); c.rotate(angle);
            p.setColor(sport||analog?accent:ink);
            p.setStrokeWidth(3.2f);
            if(simple){
                p.setColor(Main.LIGHT?ink:Color.WHITE);
                pointer.reset();pointer.moveTo(0,-4);pointer.lineTo(65,-1.1f);
                pointer.lineTo(65,1.1f);pointer.lineTo(0,4);pointer.close();
                c.drawPath(pointer,p);
            }else if(sport){
                pointer.reset();pointer.moveTo(116,-3.7f);pointer.lineTo(141,-1);pointer.lineTo(141,1);pointer.lineTo(116,3.7f);pointer.close();
                p.setColor(0xffff3a13);c.drawPath(pointer,p);
                if(angle>=start+sweep*.8f){p.setColor(0xffffdbbc);p.setStrokeWidth(1.7f);c.drawLine(119,0,141,0,p);}
            }else c.drawLine(theme==6 && display!=1?117:0,0,134,0,p);
            c.restore();
            if(analog){p.setColor(ink);c.drawCircle(0,0,10,p);}
        }
        String val=fix?String.valueOf(Math.round(speed)):"—", unit=miles?"mph":"km/h";
        if(simple || theme==6 && display==1) text(c,val+" "+unit,0,78,20,Main.SOFT,false);
        else if(sport){
            p.setTextSkewX(-.17f);
            float size=val.length()>2?55:70;
            p.setTextSize(size);p.setTypeface(Typeface.DEFAULT_BOLD);
            float valueWidth=p.measureText(val);
            p.setTextSize(19);p.setTypeface(Typeface.DEFAULT);
            float unitWidth=p.measureText(unit);
            text(c,val,-(unitWidth+7)/2,22,size,ink,true);
            text(c,unit,(valueWidth+7)/2,22,19,Main.MUTED,false);
            p.setTextSkewX(0);
        } else {
            text(c,val,0,big?35:52,big?84:66,ink,!big);
            text(c,unit,0,big?65:-18,16,big?accent:ink,true);
        }
        c.restore();
    }
}

/** Luz ambiental detrás de las tarjetas translúcidas. */
final class CivicLights extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int theme;
    private Bitmap glow;
    private final long origin=android.os.SystemClock.uptimeMillis();
    CivicLights(Context c,int id){super(c); theme=id;}
    @Override protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight();
        if(theme==6){
            float t=(android.os.SystemClock.uptimeMillis()-origin)*.00052f;
            if(!isShown())return;
            if(glow==null){
                glow=Bitmap.createBitmap(180,110,Bitmap.Config.ARGB_8888);
                Canvas g=new Canvas(glow);
                p.setShader(new RadialGradient(90,55,55,new int[]{0xcc90e4ff,0x994eacff,0x003f86ff},new float[]{0,.36f,1},Shader.TileMode.CLAMP));
                g.drawCircle(90,55,55,p);p.setShader(null);p.setFilterBitmap(true);
            }
            for(int i=0;i<6;i++){
                float x=w*(.34f+i*.105f+.11f*(float)Math.sin(.7f*t+i));
                float y=h*(.38f+.18f*(float)Math.cos(t+i*.92f));
                c.save();c.translate(x,y);c.rotate(-23+12*(float)Math.sin(t+i*.64f));
                c.scale(w/202f,h/325f);p.setAlpha(i==1?185:115);
                c.drawBitmap(glow,-90,-55,p);c.restore();
            }
            if(!Main.LIGHT && getWindowVisibility()==VISIBLE)postInvalidateDelayed(50);
        } else if(theme==5){
            float k=h/600;
            p.setStyle(Paint.Style.FILL);
            p.setShader(new RadialGradient(w/2+43*k,229*k,188*k,0x38ff3506,0x00ff380c,Shader.TileMode.CLAMP));
            c.drawCircle(w/2+43*k,229*k,188*k,p);p.setShader(null);
            RectF frame=new RectF(102*k,58*k,w-16*k,400*k);
            p.setStyle(Paint.Style.STROKE);
            for(int i=56;i>=4;i-=4){
                p.setColor(0x02ff2900);
                p.setStrokeWidth(i*k);
                c.drawRoundRect(frame,171*k,171*k,p);
            }
        }
    }
}
