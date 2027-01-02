package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.ArrayList;

/** Coordenadas compartidas entre la galería y el tablero horizontal. */
final class CivicLayout {
    static final String[] NAMES = {"", "Pulso", "Brisa", "Alba", "Glaciar", "Órbita", "Prisma", "Atlas", "Viaje"};
    static final int[] BASE = {0,0,0,0xff0c0e10,0xff132737,0xff0c0d10,0xff101933,0xff0b1320,0xff09152c};
    static final int[] TILE = {0,0,0,0xff191b1d,0xff11191d,0xff17181c,0xff293449,0xff192232,0xff1b2b45};
    static final int[] ACCENT = {0,0,0,0xffff9436,0xff409be9,0xffff3814,0xffff7957,0xfff94d30,0xffff5735};
    static final int MAP=0, DIAL=1, PHOTO=2, SPEED=3, MUSIC=4, WEATHER=5, SERVICE=6, DOCK=7,
        CLOCK=8, TRIP=9, CENTER=10, SWITCH=11, VIDEO=12, SUMMARY=13;
    static final class Tile {
        final int type;
        final float x,y,w,h;
        Tile(int t,float x,float y,float w,float h) {
            type=t; this.x=x; this.y=y; this.w=w; this.h=h;
        }
    }
    final ArrayList<Tile> tiles = new ArrayList<>();
    private void add(int type,float x,float y,float w,float h) { tiles.add(new Tile(type,x,y,w,h)); }
    CivicLayout(int id, float extra, boolean map,int orbit,int trip,boolean video,boolean swap) {
        switch(id) {
            case 3:
                add(MAP,318,48,360+extra,392);
                add(PHOTO,18,77,286,498);
                add(DIAL,26,29,270,162);
                add(WEATHER,690+extra,48,320,211);
                add(SERVICE,690+extra,270,320,170);
                add(MUSIC,318,452,692+extra,72);
                add(DOCK,450+extra/2,534,428,48);
                break;
            case 4:
                add(MAP,486,56,522+extra,528);
                add(DOCK,15,114,56,412);
                add(PHOTO,86,56,388,306);
                add(SPEED,86,366,388,100);
                add(SERVICE,102,470,356,100);
                add(MUSIC,501,438,298+extra,132);
                add(WEATHER,811+extra,438,182,132);
                break;
            case 5:
                if(orbit==0)add(MAP,682+extra,79,300,300);
                else add(orbit==1?MAP:VIDEO,102,58,906+extra,342);
                add(DOCK,15,58,74,526);
                if(orbit==0){
                    add(DIAL,128,79,300,300);
                    add(CENTER,497+extra/2,170,118,118);
                }
                add(MUSIC,104,410,444+extra/2,174);
                add(SERVICE,560+extra/2,410,446+extra/2,174);
                break;
            case 6:
                add(MAP,16,16,267+extra*.25f,501);
                add(CLOCK,296+extra*.25f,15,390+extra*.75f,110);
                add(WEATHER,698+extra,15,312,110);
                add(DIAL,296+extra*.25f,136,302+extra*.25f,265);
                add(SERVICE,296+extra*.25f,401,302+extra*.25f,61);
                add(MUSIC,610+extra*.5f,136,400+extra*.5f,326);
                add(DOCK,296+extra*.25f,474,714+extra*.75f,111);
                break;
            case 7:
                add(MAP,0,0,1024+extra,600);
                add(DOCK,12,82,60,502);
                add(MUSIC,84,14,332,572);
                add(SPEED,528+extra/2,520,384,65);
                break;
            case 8:
                if(trip==2){
                    float half=(990+extra)/2;
                    add(SUMMARY,12,10,1000+extra,106);
                    add(MAP,swap?22+half:12,128,half,395);
                    add(VIDEO,swap?12:22+half,128,half,395);
                }else if(trip==1){
                    add(CLOCK,12,8,282,96);
                    add(DIAL,12,109,282,204);
                    add(TRIP,12,319,282,104);
                    add(MUSIC,12,429,282,94);
                    add(video?VIDEO:MAP,305,12,707+extra,511);
                }else{
                add(CLOCK,14,20,278,142);
                add(TRIP,12,308,280,218);
                if (map) add(MAP,304,20,440+extra,380);
                else add(DIAL,304,20,440+extra,380);
                add(SERVICE,756+extra,41,256,278);
                add(WEATHER,756+extra,422,256,104);
                add(MUSIC,304,422,440+extra,104);
                }
                add(SWITCH,12,536,192,54);
                add(DOCK,216,536,426+extra,54);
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
            if(screen!=null) image.setImageBitmap(screen);
        } catch(java.io.IOException ignored) {
            image.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        return image;
    }
}
