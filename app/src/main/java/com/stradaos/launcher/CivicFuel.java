package com.stradaos.launcher;

import java.util.Locale;

/** Caudal sin filtrar para integrar. El filtro de presentación nunca modifica los litros. */
final class CivicFuel {
    static final int NONE=0, DIRECT=1, MAF=2, ABS=3, MAP=4;
    static final String[] NAMES={"Sin lectura","ECU · PID 5E","MAF · estimado","Carga absoluta · estimado","MAP · aproximado"};
    final float rate;
    final int source;
    final String note;
    static final CivicFuel MISSING = new CivicFuel(Float.NaN,NONE,"");
    private CivicFuel(float rate,int source,String note) {
        this.rate=rate; this.source=source; this.note=note;
    }

    static CivicFuel sample(float rpm,float speed,float direct,float maf,float abs,float map,
                            float temp,float throttle,float load,float system,float lambda,float liters) {
        if (!(rpm > 300 && rpm < 9000)) return MISSING;
        // El bit de lazo abierto por sí solo también puede indicar alta carga.
        boolean coasting = speed > 5 && rpm > 900 && throttle < 16 && load < 25;
        if (direct >= .1f && direct <= 90) return new CivicFuel(direct,DIRECT,"");
        if (direct == 0 && coasting && (system == 4 || Float.isNaN(system))) return new CivicFuel(0,DIRECT," · corte");
        int src;
        String note="";
        float air;
        if (maf >= .3f && maf <= 200) { src=MAF; air=maf; }
        else if (abs > 0 && abs <= 130) {
            src=ABS;
            air=abs*.01184f*liters*rpm/120;
        } else if (map >= 5 && map <= 115) {
            src=MAP;
            if (!(temp >= -40 && temp <= 120)) { temp=30; note=" · temperatura supuesta"; }
            air=map*rpm*liters*.85f/(34.446f*(temp+273.15f));
        } else return MISSING;
        if (coasting && system==4) return new CivicFuel(0,src," · corte probable");
        if (!(lambda>=.65f && lambda<=1.35f)) {
            lambda=1;
            if (system!=2) note+=" · mezcla supuesta";
        }
        float rate=air*3600/(14.7f*lambda*745);
        return rate>0 && rate<=90 ? new CivicFuel(rate,src,note) : MISSING;
    }

    static final class Display {
        private long last;
        private float speed,rate;
        private int source;
        float consumption(long tick,float kmh,float lph,int src) {
            if (!(kmh>=3 && kmh<300 && lph>0)) { source=NONE; return Float.NaN; }
            long dt=tick-last;
            if (source!=src || dt<=0 || dt>5000) { speed=kmh; rate=lph; }
            else {
                float a=(float)(1-Math.exp(-dt/1800.0));
                speed+=a*(kmh-speed);
                rate+=a*(lph-rate);
            }
            source=src;
            last=tick;
            // No convertir una cifra fuera de escala en un rendimiento ficticio de 99.9.
            return speed/rate>99.9 ? Float.NaN : rate*100/speed;
        }
    }

    /** Ventana entre llenados. Guarda los litros sin corregir por fuente para no realimentar el factor. */
    static final class Tank {
        final double[] raw=new double[5], actual=new double[5], baseline=new double[5];
        boolean active;
        long observed, covered;
        double km;
        private long last=-1;
        private float speed;
        private CivicFuel previous=MISSING;
        String receipt="";
        void pause() { last=-1; previous=MISSING; }
        void begin() {
            pause(); km=0; observed=covered=0; active=true;
            java.util.Arrays.fill(raw,0);
        }
        void add(long tick,float v,CivicFuel f) {
            if (!active) return;
            long dt=tick-last;
            if (last>=0 && dt>0) {
                observed+=dt;
                if (dt<=5000 && v>=0 && v<300 && speed>=0 && speed<300) {
                    km+=(v+speed)*dt/7200000.0;
                    if (previous.source!=NONE && f.source!=NONE) {
                        covered+=dt;
                        raw[previous.source]+=previous.rate*dt/7200000.0;
                        raw[f.source]+=f.rate*dt/7200000.0;
                    }
                }
            }
            last=tick; speed=v; previous=f;
        }
        int dominant() {
            int best=0;
            for(int i=1;i<5;i++) if (raw[i]>raw[best]) best=i;
            return best;
        }
        double total() { return raw[1]+raw[2]+raw[3]+raw[4]; }
        double correctedExcept(int skip) {
            double sum=0;
            for (int i=1;i<5;i++) if (i!=skip) sum+=raw[i]*factor(i);
            return sum;
        }
        float factor(int src) { return baseline[src]>0 ? (float)(actual[src]/baseline[src]) : 1; }
        String problem(double distance,double fill) {
            if (!active) return "Primero marca un tanque lleno.";
            if (!(distance>=100 && fill>=10 && fill<=65)) return "Usa al menos 100 km y entre 10 y 65 L.";
            if (observed<=0 || covered < observed*.95) return "Faltan muestras válidas de velocidad o consumo.";
            if (!(Math.abs(km/distance-1)<=.05)) return "La distancia OBD difiere más del 5 % del odómetro.";
            if (total()<=0 || raw[dominant()] < total()*.98) return "Se mezclaron fuentes de consumo o faltan datos.";
            double correction=(fill-correctedExcept(dominant()))/raw[dominant()];
            if (!(correction>=.7 && correction<=1.3)) return "Diferencia superior al 30 %. Verifica los datos y repite el ciclo.";
            return null;
        }
        boolean finish(double distance,double fill) {
            if (problem(distance,fill)!=null) return false;
            int i=dominant();
            if (baseline[i]>150) { baseline[i]*=.5; actual[i]*=.5; }
            double estimate=correctedExcept(0);
            actual[i]+=fill-correctedExcept(i);
            baseline[i]+=raw[i];
            receipt=String.format(Locale.US,"%.1f km / %.2f L = %.2f km/L. Estimación anterior %.2f L (%+.1f%%). Nuevo ajuste · %s × %.3f",distance,fill,distance/fill,estimate,100*(estimate/fill-1),NAMES[i],factor(i));
            begin();
            return true;
        }
        String pack() {
            StringBuilder b=new StringBuilder(active?"1":"0");
            b.append('|').append(observed).append('|').append(covered).append('|').append(km);
            for(double[] a:new double[][]{raw,actual,baseline}) for(int i=1;i<5;i++) b.append('|').append(a[i]);
            return b.append('|').append(receipt).toString();
        }
        static Tank load(String data) {
            Tank t=new Tank();
            String[] a=data.split("[|]",-1);
            if (a.length!=17) return t;
            try {
                t.active=a[0].equals("1"); t.observed=Long.parseLong(a[1]);
                t.covered=Long.parseLong(a[2]); t.km=Double.parseDouble(a[3]);
                int j=4;
                for(double[] slot:new double[][]{t.raw,t.actual,t.baseline})
                    for(int i=1;i<5;i++) slot[i]=Double.parseDouble(a[j++]);
                t.receipt=a[16];
                for(int i=1;i<5;i++) if (!(t.factor(i)>=.7f && t.factor(i)<=1.3f)) return new Tank();
                return t;
            } catch (NumberFormatException ex) { return new Tank(); }
        }
    }
}
