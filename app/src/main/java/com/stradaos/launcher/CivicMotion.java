package com.stradaos.launcher;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;

/** Animaciones limitadas al tiempo de vida del tablero. */
final class CivicMotion {
    private static final int[] PAINT={0,0xffdedede,0xffec3545,0xff4684df,0xff514c52,0xffaa85bf};
    static void paint(ImageView car,int index){
        if(car instanceof CivicSedan){index=Math.max(0,Math.min(index,PAINT.length-1));((CivicSedan)car).finish(index,PAINT[index]);return;}
        if(index<=0 || index>=PAINT.length){car.clearColorFilter();return;}
        int color=PAINT[index];
        float[] m=new float[20];
        for(int i=0;i<3;i++){
            float k=((color>>(16-8*i))&255)/200f;
            m[5*i]=.28f*k;m[5*i+1]=.58f*k;m[5*i+2]=.14f*k;
        }
        m[18]=1;
        car.setColorFilter(new ColorMatrixColorFilter(m));
    }
    static int nextPaint(int index){return (index+1)%PAINT.length;}

    private ObjectAnimator spin;
    private View disc;
    void rotate(View v,boolean playing){
        if(!playing || disc!=v)stop();
        if(!playing || spin!=null)return;
        disc=v;
        float start=v.getRotation();
        spin=ObjectAnimator.ofFloat(v,"rotation",start,start+360);
        spin.setDuration(12700);
        spin.setInterpolator(new LinearInterpolator());
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.start();
    }
    void stop(){
        if(spin!=null)spin.cancel();
        disc=null;spin=null;
    }
    static void show(View view,boolean on,float distance){
        if(view==null)return;
        view.animate().cancel();
        if(on){
            view.setVisibility(View.VISIBLE);
            view.animate().translationY(0).alpha(1).setDuration(335)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f)).start();
        }else{
            view.animate().translationY(distance).alpha(0).setDuration(260).setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(()->view.setVisibility(View.INVISIBLE)).start();
        }
    }
    static int sample(Bitmap image,float x,float y){
        if(image==null || image.isRecycled())return 0xff25456e;
        try{
            int r=0,g=0,b=0;
            for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++){
                int c=image.getPixel((int)(image.getWidth()*(x+.08f*i)),(int)(image.getHeight()*(y+.08f*j)));
                r+=Color.red(c);g+=Color.green(c);b+=Color.blue(c);
            }
            return Color.rgb(r/12,g/12,b/12);
        }catch(RuntimeException ignored){return 0xff25456e;}
    }
    static GradientDrawable twilight(Bitmap image){
        int tint=sample(image,.7f,.28f);
        return new GradientDrawable(GradientDrawable.Orientation.BL_TR,
            new int[]{0xff09142a,0xff142542,Color.rgb(55+Color.red(tint)/3,83+Color.green(tint)/3,119+Color.blue(tint)/3)});
    }
    static GradientDrawable mood(Bitmap image){
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff03081a,0xff122b52,sample(image,.09f,.16f),0xff071629});
    }
}
