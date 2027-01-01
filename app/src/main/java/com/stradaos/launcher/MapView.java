package com.stradaos.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Tarjeta central: mapa estilizado con ruta roja (decorativo). */
public class MapView extends View {
    private final float s;
    private final float radius;
    private final Paint road = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint route = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final Path line = new Path();

    // carreteras en coordenadas normalizadas: x1,y1,x2,y2,ancho(px de diseño)
    private static final float[][] ROADS = {
        {-0.1f, 0.18f, 1.1f, 0.05f, 10}, {-0.1f, 0.45f, 1.1f, 0.30f, 14},
        {-0.1f, 0.78f, 1.1f, 0.60f, 8}, {0.12f, -0.1f, 0.30f, 1.1f, 8},
        {0.55f, -0.1f, 0.62f, 1.1f, 16}, {0.86f, -0.1f, 0.80f, 1.1f, 8},
    };
    // ruta en px de diseño (tarjeta 420x380)
    private static final float[] ROUTE = {248, 330, 246, 250, 240, 140, 330, 112, 470, 92};

    private int theme;
    MapView detail(int id){theme=id;return this;}
    private void blocks(Canvas c,float w,float h){
        boolean light=Main.MAP_LIGHT;
        int accent=theme==3?0xffff9941:Main.RED;
        float t=0;
        float x=theme==7 && w/s>930?w*.681f:w*.5f,y=h*(theme==4?.42f:.5f);
        c.drawColor(light?(theme==4?0xffdfecf7:0xfff1f2f5):theme==4?0xff10272e:theme==8?0xff131d37:theme==3?0xff191b1d:0xff1d2129);
        c.save();c.translate(x,y);c.scale(s,s);
        float turn=(float)Math.sin(t*.34f+.3f);
        float scroll=t*34;
        c.save();
        c.rotate(turn*19);c.translate(0,scroll);
        int first=(int)(-scroll/85)-10;
        fill.setColor(light?0xffb6dfef:theme==8?0xff192949:0xff142c43);
        line.reset();line.moveTo(-201,-1800);line.cubicTo(-645,-800,-52,-395,-362,940);
        road.setColor(fill.getColor());road.setStrokeWidth(52);c.drawPath(line,road);
        for(int i=-11;i<9;i++)for(int j=first;j<first+20;j++){
            int seed=(i*1931+j*7919)&65535;
            float u=i*85+9,v=j*85+9;
            if(seed%17==0){
                fill.setColor(light?0xffc2e5d6:theme==8?0xff1c3246:0xff193b30);
                c.drawRoundRect(new RectF(u,v,u+72,v+105),21,21,fill);
            }else{
                fill.setColor(light?0x0e244266:0x0affffff);
                for(int k=0;k<6;k++){
                    seed=(seed*571+37)&65535;
                    float l=u+seed%50,r=v+(seed>>6)%55;
                    c.drawRect(l,r,l+12+seed%12,r+8+seed%11,fill);
                }
            }
        }
        int street=light?0xffffffff:theme==4?0xff2e5059:theme==8?0xff344573:theme==3?0xff303337:0xff373d48;
        int avenue=light?0xffffffff:theme==4?0xff426977:theme==8?0xff586e9e:theme==3?0xff494c51:0xff515b6c;
        road.setColor(street);road.setStrokeWidth(5);
        for(int i=-11;i<=11;i++){
            float a=i*85;
            line.reset();line.moveTo(a,-1850);line.cubicTo(a-140,-1180,a+146,-740,a,0);line.cubicTo(a-46,245,a+67,420,a,920);c.drawPath(line,road);
        }
        for(int i=first;i<=first+20;i++){
            float a=i*85;
            road.setColor(i%4==0?avenue:street);road.setStrokeWidth(i%4==0?12:5);
            line.reset();line.moveTo(-1100,a);line.cubicTo(-600,a+198,-280,a-135,0,a);line.cubicTo(180,a+71,250,a-58,660,a);c.drawPath(line,road);
        }
        if(theme==4||theme>=6){
            road.setColor(light?0xffffdd92:0xff90733b);road.setStrokeWidth(16);
            c.drawLine(-1160,-1150,340,590,road);
        }
        c.restore();
        line.reset();line.moveTo(24,580);line.cubicTo(-5,290,12,122,0,0);
        line.cubicTo(-4,-88,turn*49,-158,-14,-440);
        road.setColor(avenue);road.setStrokeWidth(12);c.drawPath(line,road);
        float bend=-322+(scroll%510);
        line.reset();line.moveTo(0,0);
        if(bend<-43 && theme!=3 && theme!=7){
            line.cubicTo(0,bend*.25f,turn*12,bend+8,28,bend);
            line.cubicTo(85,bend-10,196,bend+4,570,bend-128);
        }else line.cubicTo(-4,-88,turn*49,-158,-14,-440);
        c.drawPath(line,road);
        route.setColor(accent);route.setStrokeWidth(8);c.drawPath(line,route);
        route.setColor(0x90ffffff);route.setStrokeWidth(2);c.drawPath(line,route);
        fill.setColor((accent&0xffffff)|0x28000000);c.drawCircle(0,0,29,fill);
        fill.setColor((accent&0xffffff)|0x55000000);c.drawCircle(0,0,21,fill);
        line.reset();line.moveTo(0,-15);line.lineTo(10,10);line.lineTo(0,5);line.lineTo(-10,10);line.close();
        fill.setColor(accent);c.drawPath(line,fill);
        route.setColor(Color.WHITE);route.setStrokeWidth(2.6f);c.drawPath(line,route);
        c.restore();
    }

    public MapView(Context c, float scale, float radiusPx) {
        super(c);
        s = scale;
        radius = radiusPx;
        road.setStyle(Paint.Style.STROKE);
        road.setStrokeCap(Paint.Cap.ROUND);
        road.setStrokeJoin(Paint.Join.ROUND);
        road.setColor(Main.MAP_LIGHT ? 0xFFD3D8E0 : 0xFF2B2F38);
        route.setStyle(Paint.Style.STROKE);
        route.setStrokeCap(Paint.Cap.ROUND);
        route.setStrokeJoin(Paint.Join.ROUND);
        setLayerType(LAYER_TYPE_SOFTWARE, null); // clipPath fiable en GPUs antiguas
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        clip.reset();
        clip.addRoundRect(new RectF(0, 0, w, h), radius, radius, Path.Direction.CW);
        cv.save();
        cv.clipPath(clip);
        if(theme>=3){blocks(cv,w,h);cv.restore();return;}
        cv.drawColor(Main.MAP_LIGHT ? 0xFFEDF0F4 : 0xFF1A1D23);
        for (float[] r : ROADS) {
            road.setStrokeWidth(r[4] * s);
            cv.drawLine(r[0] * w, r[1] * h, r[2] * w, r[3] * h, road);
        }
        line.reset();
        line.moveTo(-0.1f * w, 0.95f * h);
        line.lineTo(0.45f * w, 0.55f * h);
        line.lineTo(1.1f * w, 0.85f * h);
        road.setStrokeWidth(6 * s);
        cv.drawPath(line, road);

        float kx = w / 420f, ky = h / 380f;
        line.reset();
        line.moveTo(ROUTE[0] * kx, ROUTE[1] * ky);
        for (int i = 2; i < ROUTE.length; i += 2) line.lineTo(ROUTE[i] * kx, ROUTE[i + 1] * ky);
        route.setColor((Main.RED & 0x00FFFFFF) | 0x40000000);
        route.setStrokeWidth(14 * s);
        cv.drawPath(line, route);
        route.setColor(Main.RED);
        route.setStrokeWidth(5 * s);
        cv.drawPath(line, route);

        float px = 242 * kx, py = 196 * ky;
        fill.setColor((Main.RED & 0x00FFFFFF) | 0x40000000);
        cv.drawCircle(px, py, 18 * s, fill);
        fill.setColor(Color.WHITE);
        cv.drawCircle(px, py, 9 * s, fill);
        fill.setColor(Main.RED);
        cv.drawCircle(px, py, 6 * s, fill);
        cv.restore();
    }
}
