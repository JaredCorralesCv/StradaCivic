package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Emblema de Órbita. */
final class CivicBadge extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap logo;
    CivicBadge(Main c){super(c);logo=c.asset("logo.png");setContentDescription("Monitor del Civic");}
    @Override protected void onDraw(Canvas c){
        float r=getWidth()*.5f;
        c.save();
        c.translate(r,getHeight()*.5f);
        c.scale(r/60,r/60);
        paint.setColor(0xffff3510);
        c.drawCircle(0,0,59,paint);
        paint.setColor(0xff0b0c0d);
        c.drawCircle(0,0,56,paint);
        paint.setColor(0xffff3510);
        c.drawCircle(0,0,51,paint);
        paint.setColor(0xff0b0c0d);
        c.drawCircle(0,0,39,paint);
        if(logo!=null && !logo.isRecycled()){
            Path clip=new Path();clip.addCircle(0,0,50,Path.Direction.CW);c.clipPath(clip);
            paint.setFilterBitmap(true);paint.setColor(Color.WHITE);
            c.drawBitmap(logo,null,new RectF(-54,-54,54,54),paint);c.restore();return;
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8);
        paint.setColor(Color.WHITE);
        c.drawArc(new RectF(-27,-27,27,27),41,277,false,paint);
        paint.setStrokeWidth(5);
        paint.setColor(0xffff3912);
        c.drawArc(new RectF(-16,-16,16,16),41,277,false,paint);
        paint.setStyle(Paint.Style.FILL);
        c.restore();
    }
}

/** El contorno se pinta una sola vez, sobre el mapa o el video. */
final class OrbitFrame extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds=new RectF();
    OrbitFrame(Context c){super(c);}
    @Override protected void onDraw(Canvas c){
        float h=getHeight(), stroke=Math.max(1f,1.5f*h/342);
        bounds.set(0,0,getWidth(),h);
        bounds.inset(stroke/2,stroke/2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(0xeaff3914);
        c.drawRoundRect(bounds,h/2,h/2,paint);
    }
    static final class Tab extends android.graphics.drawable.Drawable {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        @Override protected void onBoundsChange(Rect b){
            if(b.isEmpty())return;
            float inset=b.height()*.55f;
            path.reset();path.moveTo(b.left,b.bottom);path.lineTo(b.left+inset,b.top);
            path.lineTo(b.right-inset,b.top);path.lineTo(b.right,b.bottom);path.close();
            paint.setShader(new LinearGradient(0,b.top,0,b.bottom,0xf437302e,0xf3181313,Shader.TileMode.CLAMP));
        }
        @Override public void draw(Canvas c){c.drawPath(path,paint);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        @Override public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}
    }
}
