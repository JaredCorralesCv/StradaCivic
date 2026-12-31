package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.widget.TextView;

/** Reloj de matriz de puntos para Viaje. Conserva el formato del reloj del sistema. */
final class CivicClock extends TextView {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int[][] DIGITS={
        {14,17,17,17,17,17,14},{4,12,4,4,4,4,14},{14,17,1,2,4,8,31},
        {30,1,1,14,1,1,30},{2,6,10,18,31,2,2},{31,16,16,30,1,1,30},
        {14,16,16,30,17,17,14},{31,1,2,4,8,8,8},{14,17,17,14,17,17,14},
        {14,17,17,15,1,1,14},{0,0,1,0,1,0,0}};
    CivicClock(Context c){super(c);setTextColor(Main.TEXT);setSingleLine(true);}
    @Override protected void onDraw(Canvas canvas){
        String t=getText().toString();
        int j=0,n=0;
        while(j<t.length()){
            char ch=t.charAt(j);
            if(ch==':')n+=2;
            else if(Character.digit(ch,10)>=0)n+=6;
            else break;
            j++;
        }
        if(n==0){super.onDraw(canvas);return;}
        String suffix=t.substring(j).trim();
        float unit=Math.min(getHeight()/8f,getWidth()/(n+(suffix.isEmpty()?0:6f)));
        float x=unit*.7f,y=(getHeight()-6*unit)/2;
        p.setColor(Main.TEXT);
        for(int i=0;i<j;i++){
            int digit=t.charAt(i)==':'?10:Character.digit(t.charAt(i),10);
            for(int row=0;row<7;row++)
                for(int bit=0;bit<5;bit++)
                    if((DIGITS[digit][row]&(1<<bit))!=0)
                        canvas.drawCircle(x+(digit==10?0:4-bit)*unit,y+row*unit,unit*.38f,p);
            x+=(digit==10?2:6)*unit;
        }
        p.setTextSize(1.55f*unit);
        canvas.drawText(suffix,x,y+6*unit,p);
    }
}
