package com.stradaos.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Carátula circular con anillo de progreso (estilo de la referencia). */
public class PlayerArt extends View {
    private final float s;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint prog = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint art = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private Bitmap bitmap, placeholder;
    private float progress = -1f; // -1 = sin duración
    /** Tema Aurora: carátula cuadrada con esquinas redondas y el avance alrededor, con la misma forma. */
    private boolean square;
    private final android.graphics.Path sqPath = new android.graphics.Path(), sqSeg = new android.graphics.Path();
    private final float[] sqPos = new float[2];
    private float sqW, sqH;

    public PlayerArt(Context c, float scale, Bitmap placeholderIcon) {
        super(c);
        s = scale;
        placeholder = placeholderIcon;
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(Main.BTN);
        ring.setStrokeWidth(4 * s);
        prog.setStyle(Paint.Style.STROKE);
        prog.setColor(Main.RED);
        prog.setStrokeWidth(4 * s);
        prog.setStrokeCap(Paint.Cap.ROUND);
        knob.setColor(Main.RED);
        bg.setColor(Main.INNER);
    }

    /** Tema Faro: carátula cuadrada con esquinas redondas que llena la vista, sin anillo (el avance va aparte). */
    private boolean tile;
    void setTile(int fill) {
        tile = true;
        bg.setColor(fill);
        invalidate();
    }

    private void drawTile(Canvas c, float w, float h) {
        float side = Math.min(w, h), k = side * (alba ? .25f : .18f);
        box.set((w - side) / 2, (h - side) / 2, (w + side) / 2, (h + side) / 2);
        if (bitmap != null && !bitmap.isRecycled()) {
            BitmapShader sh = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            float scale = Math.max(box.width() / bitmap.getWidth(), box.height() / bitmap.getHeight());
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate(box.centerX() - bitmap.getWidth() * scale / 2f, box.centerY() - bitmap.getHeight() * scale / 2f);
            sh.setLocalMatrix(m);
            art.setShader(sh);
            c.drawRoundRect(box, k, k, art);
        } else {
            c.drawRoundRect(box, k, k, bg);
            if (placeholder != null) {
                float sz = box.width() * 0.46f;
                RectF d = new RectF(box.centerX() - sz / 2, box.centerY() - sz / 2, box.centerX() + sz / 2, box.centerY() + sz / 2);
                Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                p.setAlpha(150);
                if (Main.LIGHT) p.setColorFilter(new android.graphics.PorterDuffColorFilter(Main.MUTED, android.graphics.PorterDuff.Mode.SRC_IN));
                c.drawBitmap(placeholder, null, d, p);
            }
        }
    }

    /** Sport Cockpit: carátula redonda que llena la vista, con un resplandor del acento alrededor (sin anillo). */
    boolean orbitDisc;
    private boolean disc;
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int glowColor;
    private float glowR = -1;
    void setDisc(int fill, int glowCol) {
        disc = true;
        bg.setColor(fill);
        glowColor = glowCol;
        glowR = -1;
        invalidate();
    }

    private void drawDisc(Canvas c, float w, float h) {
        float cx = w / 2f, cy = h / 2f, R = Math.min(w, h) / 2f, ra = R * (orbitDisc?.835f:.80f);
        // resplandor con trazos cada vez más anchos y tenues (sin degradado: el emulador de Android 14 dibuja rayas
        // con los radiales que no empiezan en el centro y se ha llegado a caer)
        glow.setShader(null);
        glow.setStyle(Paint.Style.STROKE);
        float band = R - ra;
        for (int i = 0; i < 4; i++) {
            float wdt = band * (0.35f + 0.22f * i);
            glow.setStrokeWidth(wdt);
            glow.setColor(Aurora.a(glowColor, orbitDisc?.10f-.022f*i:.30f-.065f*i));
            c.drawCircle(cx, cy, ra + wdt / 2, glow);
        }
        if(orbitDisc){glow.setColor(0x9aff3914);glow.setStrokeWidth(2*s);c.drawCircle(cx,cy,ra+s,glow);}
        glow.setStyle(Paint.Style.FILL);
        if (bitmap != null && !bitmap.isRecycled()) {
            BitmapShader sh = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            float scale = Math.max(2 * ra / bitmap.getWidth(), 2 * ra / bitmap.getHeight());
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate(cx - bitmap.getWidth() * scale / 2f, cy - bitmap.getHeight() * scale / 2f);
            sh.setLocalMatrix(m);
            art.setShader(sh);
            c.drawCircle(cx, cy, ra, art);
        } else {
            c.drawCircle(cx, cy, ra, bg);
            if (placeholder != null) {
                float sz = ra * 0.8f;
                RectF d = new RectF(cx - sz / 2, cy - sz / 2, cx + sz / 2, cy + sz / 2);
                Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                p.setAlpha(170);
                if (Main.LIGHT) p.setColorFilter(new android.graphics.PorterDuffColorFilter(Main.MUTED, android.graphics.PorterDuff.Mode.SRC_IN));
                c.drawBitmap(placeholder, null, d, p);
            }
        }
    }

    void setSquare(int track, int fill) {
        square = true;
        ring.setColor(track);
        bg.setColor(fill);
        invalidate();
    }

    boolean civicFade, alba;
    private boolean civicCover;
    private Bitmap previous;
    private long artSince;
    private int tint;
    void cover(){ civicCover=true; }
    private void drawCover(Canvas c) {
        float w=getWidth(), h=getHeight();
        box.set(0,0,w,h);
        if(bitmap!=null && !bitmap.isRecycled()){
            BitmapShader image=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
            float k=Math.max(w/bitmap.getWidth(),h/bitmap.getHeight());
            if(w>2*h)k=Math.max(w*.66f/bitmap.getWidth(),h/bitmap.getHeight());
            Matrix m=new Matrix();
            m.setScale(k,k);
            m.postTranslate((w-k*bitmap.getWidth())/(w>2*h?1:2),(h-k*bitmap.getHeight())/2);
            image.setLocalMatrix(m);
            art.setShader(image);
        } else art.setShader(new android.graphics.LinearGradient(0,0,w,h,0xff654677,0xff142c4a,Shader.TileMode.CLAMP));
        c.drawRoundRect(box,22*s,22*s,art);
        boolean banner=w>2*h;
        art.setShader(banner?new android.graphics.LinearGradient(0,0,w,0,
            new int[]{tint,tint,0x1106091b},new float[]{0,.27f,1},Shader.TileMode.CLAMP)
            :new android.graphics.LinearGradient(0,h*.38f,0,h,0x00000000,0xce06091b,Shader.TileMode.CLAMP));
        c.drawRoundRect(box,22*s,22*s,art);
        art.setShader(null);
    }

    public void setArt(Bitmap b) {
        if(civicFade && bitmap!=b){
            previous=bitmap;
            artSince=android.os.SystemClock.uptimeMillis();
            tint=CivicMotion.sample(b,.48f,.53f);
        }
        bitmap = b;
        invalidate();
    }

    public void setProgress(float p) {
        progress = p;
        invalidate();
    }

    /** Contorno redondeado que empieza arriba al centro y va en el sentido del reloj (para medir el avance). */
    private void buildSquarePath(float l, float t, float r, float b, float k) {
        android.graphics.Path p = sqPath;
        p.reset();
        float cx = (l + r) / 2;
        p.moveTo(cx, t);
        p.lineTo(r - k, t);
        p.arcTo(new RectF(r - 2 * k, t, r, t + 2 * k), -90, 90);
        p.lineTo(r, b - k);
        p.arcTo(new RectF(r - 2 * k, b - 2 * k, r, b), 0, 90);
        p.lineTo(l + k, b);
        p.arcTo(new RectF(l, b - 2 * k, l + 2 * k, b), 90, 90);
        p.lineTo(l, t + k);
        p.arcTo(new RectF(l, t, l + 2 * k, t + 2 * k), 180, 90);
        p.lineTo(cx, t);
    }

    private void drawSquare(Canvas c, float w, float h) {
        // margen = radio del puntito + un poco: así el puntito del avance nunca se corta en el borde de la vista
        float in = 5.5f * s;
        float side = Math.min(w, h), l = (w - side) / 2 + in, t = (h - side) / 2 + in;
        float r = l + side - 2 * in, b = t + side - 2 * in, k = side * 0.22f;
        if (w != sqW || h != sqH) { buildSquarePath(l, t, r, b, k); sqW = w; sqH = h; }
        ring.setStrokeWidth(3 * s);
        prog.setStrokeWidth(3 * s);
        c.drawPath(sqPath, ring);
        if (progress >= 0) {
            android.graphics.PathMeasure pm = new android.graphics.PathMeasure(sqPath, false);
            float len = pm.getLength() * Math.max(0f, Math.min(1f, progress));
            sqSeg.reset();
            pm.getSegment(0, len, sqSeg, true);
            sqSeg.rLineTo(0, 0);   // Android 4.4 y antes: sin esto el tramo no se dibuja
            c.drawPath(sqSeg, prog);
            if (pm.getPosTan(len, sqPos, null)) c.drawCircle(sqPos[0], sqPos[1], 4f * s, knob);
        }
        float g = 6 * s, ik = Math.max(2 * s, k - g);
        box.set(l + g, t + g, r - g, b - g);
        if (bitmap != null && !bitmap.isRecycled()) {
            BitmapShader sh = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            float scale = Math.max(box.width() / bitmap.getWidth(), box.height() / bitmap.getHeight());
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate(box.centerX() - bitmap.getWidth() * scale / 2f, box.centerY() - bitmap.getHeight() * scale / 2f);
            sh.setLocalMatrix(m);
            art.setShader(sh);
            c.drawRoundRect(box, ik, ik, art);
        } else {
            c.drawRoundRect(box, ik, ik, bg);
            if (placeholder != null) {
                float sz = box.width() * 0.4f;
                RectF d = new RectF(box.centerX() - sz / 2, box.centerY() - sz / 2, box.centerX() + sz / 2, box.centerY() + sz / 2);
                Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                p.setAlpha(150);
                if (Main.LIGHT) p.setColorFilter(new android.graphics.PorterDuffColorFilter(Main.MUTED, android.graphics.PorterDuff.Mode.SRC_IN));
                c.drawBitmap(placeholder, null, d, p);
            }
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        if(previous!=null){
            long elapsed=android.os.SystemClock.uptimeMillis()-artSince;
            if(elapsed<330 && !previous.isRecycled()){
                Bitmap next=bitmap;
                bitmap=previous;paintArt(c);bitmap=next;
                int layer=c.saveLayerAlpha(0,0,getWidth(),getHeight(),(int)(elapsed*255/330),Canvas.ALL_SAVE_FLAG);
                paintArt(c);c.restoreToCount(layer);postInvalidateDelayed(16);return;
            }
            previous=null;
        }
        paintArt(c);
    }
    private void paintArt(Canvas c) {
        if(civicCover){drawCover(c);return;}
        float w = getWidth(), h = getHeight();
        if (disc) { drawDisc(c, w, h); return; }
        if (tile) { drawTile(c, w, h); return; }
        if (square) { drawSquare(c, w, h); return; }
        float cx = w / 2f, cy = h / 2f;
        float rr = Math.min(w, h) / 2f - 8 * s;      // radio del anillo
        float ra = rr - 12 * s;                       // radio de la carátula

        box.set(cx - rr, cy - rr, cx + rr, cy + rr);
        c.drawCircle(cx, cy, rr, ring);
        if (progress >= 0) {
            float sweep = Math.max(0f, Math.min(1f, progress)) * 360f;
            c.drawArc(box, -90f, sweep, false, prog);
            double a = Math.toRadians(-90f + sweep);
            c.drawCircle(cx + (float) (rr * Math.cos(a)), cy + (float) (rr * Math.sin(a)), 6 * s, knob);
        }

        if (bitmap != null && !bitmap.isRecycled()) {
            BitmapShader sh = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            float scale = Math.max(2 * ra / bitmap.getWidth(), 2 * ra / bitmap.getHeight());
            Matrix m = new Matrix();
            m.setScale(scale, scale);
            m.postTranslate(cx - bitmap.getWidth() * scale / 2f, cy - bitmap.getHeight() * scale / 2f);
            sh.setLocalMatrix(m);
            art.setShader(sh);
            c.drawCircle(cx, cy, ra, art);
        } else {
            c.drawCircle(cx, cy, ra, bg);
            if (placeholder != null) {
                float sz = ra * 0.8f;
                RectF d = new RectF(cx - sz / 2, cy - sz / 2, cx + sz / 2, cy + sz / 2);
                Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                p.setAlpha(150);
                if (Main.LIGHT) p.setColorFilter(new android.graphics.PorterDuffColorFilter(Main.MUTED, android.graphics.PorterDuff.Mode.SRC_IN));
                c.drawBitmap(placeholder, null, d, p);
            }
        }
    }
}
