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
                add(MAP,310,48,372+extra,393);
                add(DIAL,12,34,286,168);
                add(PHOTO,12,218,286,366);
                add(WEATHER,694+extra,48,318,210);
                add(SERVICE,694+extra,270,318,171);
                add(MUSIC,310,453,702+extra,74);
                add(DOCK,430+extra/2,538,466,50);
                break;
            case 4:
                add(MAP,480,56,532+extra,532);
                add(DOCK,12,94,58,456);
                add(PHOTO,82,56,386,306);
                add(SPEED,82,362,386,100);
                add(SERVICE,94,472,362,104);
                add(MUSIC,494,438,304+extra,136);
                add(WEATHER,810+extra,438,188,136);
                break;
            case 5:
                add(MAP,680+extra,68,326,326);
                add(DOCK,12,62,74,526);
                add(DIAL,104,68,326,326);
                add(CENTER,481+extra/2,157,142,142);
                add(MUSIC,100,406,448+extra/2,182);
                add(SERVICE,560+extra/2,406,452+extra/2,182);
                break;
            case 6:
                add(MAP,14,15,270+extra*.25f,570);
                add(CLOCK,296+extra*.25f,15,390+extra*.75f,110);
                add(WEATHER,698+extra,15,312,110);
                add(DIAL,296+extra*.25f,136,302+extra*.25f,261);
                add(SERVICE,296+extra*.25f,397,302+extra*.25f,65);
                add(MUSIC,610+extra*.5f,136,400+extra*.5f,326);
                add(DOCK,296+extra*.25f,474,714+extra*.75f,111);
                break;
            case 7:
                add(MAP,0,0,1024+extra,600);
                add(DOCK,12,14,60,572);
                add(MUSIC,84,14,332,572);
                add(SPEED,534+extra/2,522,384,64);
                break;
            case 8:
                add(CLOCK,14,20,278,142);
                add(TRIP,12,308,280,218);
                if (map) add(MAP,304,20,440+extra,380);
                else add(DIAL,304,20,440+extra,380);
                add(SERVICE,756+extra,52,256,248);
                add(WEATHER,756+extra,422,256,104);
                add(MUSIC,304,422,440+extra,104);
                add(SWITCH,12,538,190,50);
                add(DOCK,214,538,798+extra,50);
                break;
        }
    }

    static View preview(Context ctx, int id) {
        android.widget.ImageView image=new android.widget.ImageView(ctx);
        image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        image.setContentDescription("Vista previa de Civic "+NAMES[id]+" con datos de ejemplo");
        try(java.io.InputStream stream=ctx.getAssets().open("civic-previews/"+id+".png")){
            BitmapFactory.Options opts=new BitmapFactory.Options();
            opts.inSampleSize=2;
            Bitmap screen=BitmapFactory.decodeStream(stream,null,opts);
            if(screen!=null) image.setImageBitmap(Bitmap.createBitmap(screen,0,0,screen.getWidth(),screen.getHeight()*552/600));
        } catch(java.io.IOException ignored) {
            image.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        return image;
    }
}
