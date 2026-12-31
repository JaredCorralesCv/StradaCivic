package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.ArrayList;

/** Coordenadas compartidas entre la galería y el tablero horizontal. */
final class CivicLayout {
    static final String[] NAMES = {"", "Pulso", "Brisa", "Alba", "Glaciar", "Órbita", "Prisma", "Atlas", "Viaje"};
    static final int[] BASE = {0,0,0,0xff242936,0xff132737,0xff100e12,0xff101933,0xff0b1320,0xff09152c};
    static final int[] TILE = {0,0,0,0xff303747,0xff203846,0xff1b1b22,0xff293449,0xff192232,0xff1b2b45};
    static final int[] ACCENT = {0,0,0,0xffff9436,0xff409be9,0xffff3814,0xffff7957,0xfff94d30,0xffff5735};
    static final int MAP=0, DIAL=1, PHOTO=2, SPEED=3, MUSIC=4, WEATHER=5, SERVICE=6, DOCK=7,
        CLOCK=8, TRIP=9, CENTER=10, SWITCH=11;
    static final class Tile {
        final int type;
        final float x,y,w,h;
        Tile(int t,float x,float y,float w,float h) {
            type=t; this.x=x; this.y=y; this.w=w; this.h=h;
        }
    }
    final ArrayList<Tile> tiles = new ArrayList<>();
    private void add(int type,float x,float y,float w,float h) { tiles.add(new Tile(type,x,y,w,h)); }
    CivicLayout(int id, float extra, boolean map) {
        switch(id) {
            case 3:
                add(MAP,308,62,368+extra,393);
                add(DIAL,12,62,284,184);
                add(PHOTO,12,256,284,332);
                add(WEATHER,688+extra,62,324,208);
                add(SERVICE,688+extra,282,324,173);
                add(MUSIC,308,467,704+extra,66);
                add(DOCK,350+extra/2,542,620,50);
                break;
            case 4:
                add(MAP,480,62,532+extra,379);
                add(DOCK,12,94,58,456);
                add(PHOTO,82,62,386,292);
                add(SPEED,82,362,386,92);
                add(SERVICE,82,462,386,126);
                add(MUSIC,480,451,318+extra,137);
                add(WEATHER,808+extra,451,204,137);
                break;
            case 5:
                add(MAP,680+extra,68,326,326);
                add(DOCK,12,62,74,526);
                add(DIAL,104,68,326,326);
                add(CENTER,448+extra/2,166,214,130);
                add(MUSIC,100,406,448+extra/2,182);
                add(SERVICE,560+extra/2,406,452+extra/2,182);
                break;
            case 6:
                add(MAP,12,62,278+extra,526);
                add(CLOCK,302+extra,62,388,108);
                add(WEATHER,702+extra,62,310,108);
                add(DIAL,302+extra,182,300,242);
                add(SERVICE,302+extra,434,300,54);
                add(MUSIC,614+extra,182,398,306);
                add(DOCK,302+extra,500,710,88);
                break;
            case 7:
                add(MAP,428,62,584+extra,450);
                add(DOCK,12,62,60,526);
                add(MUSIC,84,62,332,526);
                add(SPEED,492+extra/2,522,456,66);
                break;
            case 8:
                add(CLOCK,12,62,280,142);
                add(TRIP,12,316,280,210);
                if (map) add(MAP,304,62,440+extra,350);
                else add(DIAL,304,62,440+extra,350);
                add(SERVICE,756+extra,62,256,238);
                add(WEATHER,756+extra,422,256,104);
                add(MUSIC,304,422,440+extra,104);
                add(SWITCH,12,538,190,50);
                add(DOCK,214,538,798+extra,50);
                break;
        }
    }

    static View preview(Context ctx, final int id) {
        return new View(ctx) {
            final CivicLayout scene = new CivicLayout(id,0,false);
            final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c) {
                float z = Math.min(getWidth()/1024f,getHeight()/600f);
                c.save();
                c.translate((getWidth()-1024*z)/2,(getHeight()-600*z)/2);
                c.scale(z,z);
                p.setColor(BASE[id]);
                c.drawRoundRect(new RectF(0,0,1024,600),30,30,p);
                for (Tile t : scene.tiles) {
                    float mx=t.x+t.w/2, my=t.y+t.h/2;
                    p.setColor(t.type==MAP ? 0xff405167 : TILE[id]);
                    float r=id==5 && (t.type==DIAL || t.type==MAP) ? 163 : 24;
                    c.drawRoundRect(new RectF(t.x,t.y,t.x+t.w,t.y+t.h),r,r,p);
                    p.setColor(ACCENT[id]);
                    if (t.type==MAP) {
                        p.setStrokeWidth(13);
                        c.drawLine(mx-34,my+t.h*.32f,mx+30,my-t.h*.32f,p);
                        c.drawCircle(mx,my,26,p);
                    } else if (t.type==DOCK) {
                        for(int i=0;i<7;i++) c.drawCircle(t.h>t.w?mx:t.x+t.w*(i+.5f)/7,
                            t.h>t.w?t.y+t.h*(i+.5f)/7:my,11,p);
                    } else {
                        if (t.type==DIAL) {
                            float a=Math.min(t.w,t.h)*.41f;
                            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(12);
                            c.drawArc(new RectF(mx-a,my-a,mx+a,my+a),145,250,false,p);
                            p.setStyle(Paint.Style.FILL);
                        }
                        p.setTextAlign(Paint.Align.CENTER);
                        p.setTextSize(Math.min(55,t.h*.55f)); p.setColor(Color.WHITE);
                        c.drawText(new String[]{"","68","CIVIC","51","♫","24°","Servicio","","10:20","Viaje","OBD","Mapa"}[t.type],mx,my+p.getTextSize()*.32f,p);
                    }
                }
                c.restore();
            }
        };
    }
}
