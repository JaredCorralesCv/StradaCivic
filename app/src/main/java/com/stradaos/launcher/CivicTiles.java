package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.List;

final class CivicTiles extends View {
    final int id;
    final float scale;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final RectF box=new RectF();
    private final Main host;
    private List<String> services;
    private int current;
    int oilRow=-1;
    private final Path drop=new Path();
    List<Double> remaining;
    void scroll(int dir){
        if(services==null||services.size()<2)return;
        current=(current+dir+services.size())%services.size();
        invalidate();
        animate().cancel();
        setTranslationY(dir*32*scale);setAlpha(.42f);
        animate().translationY(0).alpha(1).setDuration(290).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }
    private Weather.Now weather;
    CivicTiles(Main main,int id,float scale) {
        super(main); this.id=id; this.scale=scale; host=main;
    }
    void tasks(List<String> rows){ services=rows; if(current>=rows.size())current=0;invalidate(); }
    void forecast(Weather.Now n){ weather=n; invalidate(); }
    private static final Typeface MEDIUM=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private void label(Canvas c,String text,float x,float y,float size,int color,float max,boolean bold){
        p.setColor(color); p.setTypeface(id==5?MEDIUM:bold?Typeface.DEFAULT_BOLD:id==4 && size==29?MEDIUM:id==3 && p.getTextAlign()==Paint.Align.RIGHT?MEDIUM:Typeface.DEFAULT);
        p.setTextSize(size);
        float width=p.measureText(text);
        if(width>max)p.setTextSize(size*max/width);
        c.drawText(text,x,y,p);
    }
    private void icon(Canvas c,Bitmap bmp,float x,float y,float size){
        if(bmp==null||bmp.isRecycled())return;
        p.setColor(Color.WHITE);
        if(Main.LIGHT)p.setColorFilter(new PorterDuffColorFilter(Main.TEXT,PorterDuff.Mode.SRC_IN));
        box.set(x,y,x+size,y+size);
        c.drawBitmap(bmp,null,box,p);
        p.setColorFilter(null);
    }
    @Override protected void onDraw(Canvas c){
        float w=getWidth()/scale,h=getHeight()/scale;
        c.save(); c.scale(scale,scale);
        p.setTextAlign(Paint.Align.LEFT);
        int ink=Main.TEXT, sub=Main.SOFT, warn=Main.LIGHT?0xffa65600:id==5?0xffffa52c:id==4?0xffffa326:id==3?0xffff993b:0xffffb438;
        if(services!=null){
            if(id==7){
                for(int i=0;i<Math.min(4,services.size());i++){
                    float top=i*100;
                    p.setColor(Main.INNER);box.set(4,top,w-4,top+90);c.drawRoundRect(box,15,15,p);
                    String[] pair=services.get(i).split("   ·   ",2);
                    label(c,pair[0],17,top+34,16,ink,w-34,true);
                    if(pair.length>1)label(c,pair[1],17,top+61,15,i<2?warn:sub,w-34,false);
                    if(remaining!=null && i<remaining.size()){
                        float used=1-Math.max(0,Math.min(1,remaining.get(i).floatValue()));
                        p.setColor(0x40888888);box.set(17,top+73,w-17,top+77);c.drawRoundRect(box,2,2,p);
                        p.setColor(i<2?warn:sub);box.right=17+(w-34)*used;c.drawRoundRect(box,2,2,p);
                    }
                }
            }else if(id==8){
                p.setTextAlign(Paint.Align.RIGHT);
                label(c,"Próximo mantenimiento",w-23,33,15,ink,w-36,true);
                if(services.size()>1){
                    float pos=59+current*(h-139)/(services.size()-1f);
                    p.setColor(0x50aaaabb);c.drawRect(w-9,59,w-7,h-44,p);
                    box.set(w-13,pos,w-3,pos+34);p.setColor(0x38ffffff);c.drawRoundRect(box,5,5,p);
                    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(sub);c.drawRoundRect(box,5,5,p);p.setStyle(Paint.Style.FILL);
                }
                for(int i=1;i<Math.min(3,services.size());i++){
                    String[] row=services.get((current+(i==1?services.size()-1:1))%services.size()).split("   ·   ",2);
                    if(row.length==2){
                        float top=i==1?47:h-85;
                        c.save(); c.clipRect(10,top,w-10,top+44);
                        label(c,row[1],w-19,top+(i==1?35:54),64,(ink&0xffffff)|0x35_000000,w-36,false);
                        c.restore();
                    }
                }
                String[] parts=services.get(current).split("   ·   ",2);
                if(parts.length==2){
                    String[] number=parts[1].split(" ",2);
                    label(c,number[0],w-18,h*.63f,86,ink,w-38,false);
                    if(number.length>1) label(c,number[1],Math.max(70,w-32-p.measureText(number[0])),h*.52f,18,sub,59,false);
                }
                label(c,parts[0],w-15,h-24,17,ink,w-32,true);
            } else if(id==4){
                for(int i=0;i<Math.min(2,services.size());i++){
                    float a=services.size()==1?w:(w-10)/2,x=i*(a+10);
                    p.setColor(Main.INNER); box.set(x,0,x+a,h); c.drawRoundRect(box,16,16,p);
                    String[] parts=services.get(i).split("   ·   ",2);
                    icon(c,host.asset("ic/"+(i==0?"verified_user":"air")+".png"),x+13,12,i==0?17:19);
                    label(c,parts[0],x+13,53,15,ink,a-26,true);
                    if(parts.length>1)label(c,parts[1],x+13,70,13,warn,a-26,false);
                    p.setColor(warn);c.drawCircle(x+a-15,16,3.5f,p);box.set(x+13,h-13,x+35,h-10);c.drawRoundRect(box,1.5f,1.5f,p);
                }
            } else {
                int n=Math.min(services.size(),id==6?1:id==5?3:4);
                float start=id==6?0:id==3?34:id==5?50:38;
                if(id==5){p.setColor(Main.LIGHT?Main.INNER:0xff202126);box.set(16,13,228,38);c.drawRoundRect(box,13,13,p);p.setColor(Main.RED);c.drawCircle(31,25,3.5f,p);}
                if(start>0)label(c,id==5?"PRÓXIMOS MANTENIMIENTOS":"Mantenimientos",id==5?42:17,id==5?30:25,id==5?11:16,id==5?Main.MUTED:ink,w-32,true);
                for(int i=0;i<n;i++){
                    String[] pair=services.get(i).split("   ·   ",2);
                    float y=start+(h-start-(id==3?10:id==5?16:6))*(i+.5f)/n+5;
                    p.setColor(i<2?warn:id==3 && !Main.LIGHT?0xffa1a8b2:Main.MUTED);
                    if(id==3){box.set(17,y-14,21,y+4);c.drawRoundRect(box,2,2,p);}else c.drawCircle(20,y-5,3,p);
                    int left=33;
                    if(id==3 || id==6){
                        String[] glyphs={"verified_user","air","oil_barrel","local_car_wash"};
                        if(id==3 && (i==oilRow || pair[0].toLowerCase(java.util.Locale.ROOT).contains("aceite"))){
                            CivicAlba.drop(c,p,drop,31,y-13,15,ink);
                        }else icon(c,host.asset("ic/"+(id==3 && i==2?"build":glyphs[i])+".png"),id==3?31:30,id==3?y-13:y-15,id==3?15:17);
                        left=56;
                    }
                    label(c,pair[0],left,y,15,ink,w*.50f,id==5);
                    p.setTextAlign(Paint.Align.RIGHT);
                    if(pair.length>1)label(c,pair[1],w-(id==3?18:15),y,id==3 || id==5?15:16,i<2?warn:id==5?Main.MUTED:sub,w*.28f,id!=3);
                    p.setTextAlign(Paint.Align.LEFT);
                }
            }
        } else if(weather==null){
            label(c,"Clima",19,h*.43f,22,ink,w-38,true);
            label(c,"Configurar clima",19,h*.68f,14,sub,w-38,false);
        } else {
            Weather.Now n=weather;
            if(id==7){
                icon(c,host.asset("ic/"+Weather.icon(n.code,n.day)+".png"),w/2-26,12,52);
                p.setTextAlign(Paint.Align.CENTER);
                label(c,Math.round(n.temp)+"°",w/2,121,49,ink,w-20,false);
                label(c,I18n.t(Weather.describe(n.code)),w/2,155,18,sub,w-20,false);
                for(int i=1;i<Math.min(5,n.days.size());i++){
                    Weather.Day day=n.days.get(i);
                    float top=178+(i-1)*59;
                    p.setColor(Main.INNER);box.set(3,top,w-3,top+51);c.drawRoundRect(box,14,14,p);
                    label(c,day.date==null?"+"+i:day.date.substring(Math.max(0,day.date.length()-5)),42,top+32,15,ink,65,true);
                    icon(c,host.asset("ic/"+Weather.icon(day.code,true)+".png"),88,top+12,24);
                    label(c,Math.round(day.hi)+"°   "+Math.round(day.lo)+"°",181,top+33,17,ink,116,true);
                }
                c.restore();return;
            }
            boolean wide=id==3||id==4;
            float sz=id==3?43:id==4?29:34;
            if(wide)label(c,n.city==null?"Clima":n.city,16,23,id==4?12:15,id==4?Main.MUTED:sub,w*.6f,false);
            float y=wide?(id==3?72:53):h*.48f;
            icon(c,host.asset("ic/"+Weather.icon(n.code,n.day)+".png"),id==4?74:wide?w-49:18,id==4?32:wide?18:22,id==4?24:wide?30:46);
            label(c,Math.round(n.temp)+"°",wide?16:79,y,sz,ink,id==3?144:id==4?55:95,!wide);
            if(id==3){
                p.setTextAlign(Paint.Align.RIGHT);
                label(c,I18n.t(Weather.describe(n.code)),w-19,y-5,15,Main.LIGHT?ink:0xffe8ebef,w*.46f,false);
                p.setTextAlign(Paint.Align.LEFT);
            }else label(c,I18n.t(Weather.describe(n.code)),id==4?106:wide?w*.65f:80,id==4?y-4:wide?y+3:y+26,id==4?12:15,ink,id==4?w-114:wide?w*.31f:w-91,false);
            if(!wide && n.today()!=null)
                label(c,Math.round(n.today().hi)+"° · "+Math.round(n.today().lo)+"°",w-94,41,14,sub,80,true);
            int count=Math.min(id==3?6:3,n.hours.size());
            if(wide)for(int i=0;i<count;i++){
                Weather.Hour hour=n.hours.get(i);
                float x=9+(w-18)*(i+.5f)/count;
                p.setTextAlign(Paint.Align.CENTER);
                label(c,hour.hour+":00",x,h*(id==3?.55f:.64f),12,Main.MUTED,44,false);
                String symbol=Weather.icon(hour.code,hour.day);
                if(wide && "umbrella".equals(symbol))CivicAlba.drop(c,p,drop,x-8,h*(id==4?.76f:.65f)-8,16,Main.LIGHT?ink:Color.WHITE);
                else if(wide && "wb_sunny".equals(symbol))CivicAlba.sun(c,p,x,h*(id==4?.76f:.65f),Main.LIGHT?ink:Color.WHITE);
                else icon(c,host.asset("ic/"+symbol+".png"),x-8,h*(id==4?.76f:.65f)-8,16);
                label(c,Math.round(hour.temp)+"°",x,h*(id==3?.795f:.91f),id==3?15:12,ink,40,true);
            }
        }
        c.restore();
    }
}
