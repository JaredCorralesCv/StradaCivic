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
    // El mapa de luz se crea una vez en coordenadas locales de la carrocería.
    private static Bitmap beam;
    private static Bitmap beam(){
        if(beam!=null)return beam;
        int w=344,h=248;
        int[] pixels=new int[w*h];
        for(int j=0;j<h;j++){
            float distance=(h-j)*.5f;
            float t=distance/105f;
            float width=7+64*(float)Math.sin(Math.min(1f,t)*1.76f);
            float cx=86-12*(float)Math.sin(Math.min(1f,t)*2.8f);
            float power=(float)Math.pow(Math.max(0,1-t*t),1.48);
            for(int i=0;i<w;i++){
                float u=(i*.5f-cx)/width;
                float a=Math.max(0,1-u*u);
                int alpha=Math.round(174*power*a*a*a);
                pixels[j*w+i]=Color.argb(alpha,255,225-(int)(25*t),166-(int)(25*t));
            }
        }
        beam=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
        return beam;
    }
    private void bloom(Canvas c,float x,float y,float w,float h,int center,int mid){
        c.save();c.translate(x,y);c.scale(w,h);
        p.setShader(new RadialGradient(0,0,1,new int[]{center,mid,mid&0xffffff},new float[]{0,.33f,1},Shader.TileMode.CLAMP));
        c.drawCircle(0,0,1,p);p.setShader(null);c.restore();
    }
    private void headlights(Canvas c){
        if(!lights)return;
        p.setFilterBitmap(true);
        for(int side=-1;side<=1;side+=2){
            c.save();c.scale(side,1);
            rect.set(42-86,30-124,42+86,30);
            c.drawBitmap(beam(),null,rect,p);c.restore();
        }
    }
    private void lenses(Canvas c){
        if(!lights)return;
        for(int side=-1;side<=1;side+=2){
            c.save();c.scale(side,1);
            bloom(c,42,29,24,20,0xffffffff,0xd6ffdf96);
            bloom(c,42,29,11,7,0xffffffff,0xfffff6d5);
            c.save();c.rotate(-16,41,288);
            bloom(c,41,294,20,15,0xdedb231a,0x89d52114);
            bloom(c,41,289,14,8,0xffff533d,0xd6e52619);
            bloom(c,41,289,7,4,0xffffdcce,0xffff6650);
            c.restore();c.restore();
        }
    }
    @Override protected void onDraw(Canvas c){
        if(front && body!=null && !body.isRecycled()){
            c.drawBitmap(body,(getWidth()-body.getWidth())*.5f,getHeight()*1.015f-body.getHeight(),bodyPaint);
            return;
        }
        float k=Math.min(getHeight()/512f,getWidth()/174f);
        c.save();c.translate(getWidth()*.5f,getHeight()-338*k);c.scale(k,k);
        p.setColor(Color.WHITE);
        headlights(c);
        if(body!=null&&!body.isRecycled()){
            rect.set(-66,4,66,310);
            c.drawBitmap(body,null,rect,bodyPaint);
            lenses(c);c.restore();return;
        }
        for(int d:new int[]{-1,1}){
            c.save();c.scale(d,1);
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

            c.restore();
        }
        lenses(c);c.restore();
    }
}
