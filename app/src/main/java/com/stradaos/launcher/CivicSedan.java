package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.widget.ImageView;

/** Vista cenital del sedán. Las luces son un efecto decorativo. */
final class CivicSedan extends ImageView {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final RectF rect=new RectF();
    private int color=0xffbebbb4;
    private boolean lights;
    private Bitmap body;
    private final boolean front;
    private final Paint bodyPaint=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
    private int paintIndex=1;
    private void loadBody(){
        if(getHeight()==0)return;
        int h=front?Math.round(getHeight()*1.66f):Math.round(getHeight()*.69f);
        String[] names=front?new String[]{"beige","white","red","blue","graphite","platinum"}:
            new String[]{"silver","white","red","blue","black","silver"};
        body=front?Carbono.carBitmap(getContext(),names[paintIndex],Math.round(h*.526f),h):
            Faro.carBitmap(getContext(),names[paintIndex],Math.round(h*.436f),h,!Main.LIGHT);
        bodyPaint.setColorFilter(paintIndex==5?new PorterDuffColorFilter(0x58a45191,PorterDuff.Mode.SRC_ATOP):null);
    }
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);loadBody();}
    void finish(int index,int rgb){
        paintIndex=index;loadBody();finishColor(rgb);
    }
    CivicSedan(Context context,boolean front){super(context);this.front=front;setWillNotDraw(false);}
    void finishColor(int rgb){ color=rgb==0?0xffbebbb4:rgb;invalidate(); }
    void lights(boolean enabled){lights=enabled;invalidate();}
    private int tint(float k){
        return Color.rgb(Math.min(255,Math.round(Color.red(color)*k)),Math.min(255,Math.round(Color.green(color)*k)),Math.min(255,Math.round(Color.blue(color)*k)));
    }
    private void box(Canvas c,float x,float y,float w,float h,float r,int fill){
        p.setColor(fill);rect.set(x,y,x+w,y+h);c.drawRoundRect(rect,r,r,p);
    }
    private void lamp(Canvas c,float x,float y,int rgb,float radius){
        p.setShader(new RadialGradient(x,y,radius,new int[]{rgb,rgb&0xafffffff,rgb&0xffffff},new float[]{0,.21f,1},Shader.TileMode.CLAMP));
        c.drawCircle(x,y,radius,p);p.setShader(null);
    }
    @Override protected void onDraw(Canvas c){
        if(front && body!=null && !body.isRecycled()){
            c.drawBitmap(body,(getWidth()-body.getWidth())*.5f,getHeight()*1.015f-body.getHeight(),bodyPaint);
            return;
        }
        float k=Math.min(getHeight()/496f,getWidth()/174f);
        c.save();c.translate(getWidth()*.5f,getHeight()-338*k);c.scale(k,k);
        p.setColor(Color.WHITE);
        if(body!=null&&!body.isRecycled()){
            if(lights){
                for(int side=-1;side<=1;side+=2){
                    c.save();c.scale(side,1);
                    c.rotate(8,39,30);c.scale(1,3.6f,39,30);
                    p.setShader(new RadialGradient(39,30,53,new int[]{0xabffdda0,0x53ffe4ac,0x00ffeab6},new float[]{0,.45f,1},Shader.TileMode.CLAMP));
                    c.drawRect(-14,-23,92,30,p);
                    p.setShader(null);c.restore();
                }
            }
            rect.set(-66,4,66,310);
            c.drawBitmap(body,null,rect,bodyPaint);
            if(lights)for(int side=-1;side<=1;side+=2){
                c.save();c.scale(side,1);
                c.scale(1,.72f,39,33);lamp(c,39,33,0xbcffe8b8,33);c.restore();
                c.save();c.scale(side,1);c.scale(1,.7f,37,296);lamp(c,37,296,0xeaff1b15,32);c.restore();
            }
            c.restore();return;
        }
        for(int d:new int[]{-1,1}){
            c.save();c.scale(d,1);
            if(lights){
                p.setShader(new LinearGradient(0,31,0,-156,0x70ffdfa0,0x00ffdfac,Shader.TileMode.CLAMP));
                path.reset();path.moveTo(40,27);path.lineTo(33,-156);path.lineTo(122,-156);path.lineTo(55,27);path.close();c.drawPath(path,p);
                p.setShader(null);
            }
            box(c,54,94,19,11,5,tint(.6f));
            box(c,56,95,15,6,3,tint(1.16f));
            c.restore();
        }
        path.reset();path.moveTo(-54,23);path.cubicTo(-47,2,47,2,54,23);
        path.cubicTo(65,69,60,239,54,299);path.cubicTo(51,326,-51,326,-54,299);
        path.cubicTo(-60,239,-65,69,-54,23);path.close();
        p.setShader(new LinearGradient(-61,0,61,0,new int[]{tint(.38f),tint(1.45f),tint(.78f),tint(1.13f),tint(.74f),tint(1.3f),tint(.35f)},new float[]{0,.09f,.18f,.42f,.76f,.91f,1},Shader.TileMode.CLAMP));
        c.drawPath(path,p);p.setShader(null);
        box(c,-53,71,106,211,42,0xff11151b);
        p.setShader(new LinearGradient(-49,78,40,150,0xff4a5056,0xff12151b,Shader.TileMode.CLAMP));
        path.reset();path.moveTo(-51,91);path.quadTo(0,61,51,91);path.lineTo(39,138);path.quadTo(0,124,-39,138);path.close();c.drawPath(path,p);
        p.setShader(null);
        path.reset();path.moveTo(-39,134);path.quadTo(0,119,39,134);path.lineTo(38,223);path.quadTo(0,234,-38,223);path.close();
        p.setShader(new LinearGradient(-40,0,40,0,new int[]{tint(.7f),tint(1.14f),tint(.94f),tint(.68f)},null,Shader.TileMode.CLAMP));
        c.drawPath(path,p);p.setShader(null);
        box(c,-34,138,68,36,6,0xff181a1c);
        box(c,-32,140,64,32,5,0xff292b30);
        path.reset();path.moveTo(-39,226);path.quadTo(0,235,39,226);path.lineTo(47,268);path.quadTo(0,289,-47,268);path.close();
        p.setShader(new LinearGradient(-36,226,39,271,0xff303439,0xff101317,Shader.TileMode.CLAMP));c.drawPath(path,p);p.setShader(null);
        p.setStrokeWidth(.8f);p.setColor(0x33ffffff);
        for(int i=0;i<7;i++)c.drawLine(-36,235+5*i,36,235+5*i,p);
        for(int d:new int[]{-1,1}){
            c.save();c.scale(d,1);
            p.setColor(0x54000000);p.setStrokeWidth(1.1f);
            c.drawLine(39,29,48,80,p);c.drawLine(49,274,52,292,p);
            p.setColor(0x67ffffff);c.drawLine(37,29,46,78,p);
            c.drawLine(41,140,41,224,p);
            box(c,40,147,14,4,1,0xff46494b);
            box(c,41,205,12,4,1,0xff44464a);
            box(c,37,18,16,7,3,0xffe9dbc2);
            box(c,34,296,18,10,4,0xff92101c);
            if(lights){lamp(c,44,22,0xffffeac3,28);lamp(c,44,303,0xffff1724,34);}
            c.restore();
        }
        c.restore();
    }
}
