package com.stradaos.launcher;

public class CivicFuelTest {
    static final float N=Float.NaN;
    static CivicFuel flow(float direct,float maf,float abs,float map) {
        return CivicFuel.sample(2000,60,direct,maf,abs,map,25,20,40,2,1,1.8f);
    }
    static void near(double x,double expected) {
        assert Math.abs(x-expected)<.0001 : x+" vs "+expected;
    }
    public static void main(String[] args) {
        CivicFuel direct=flow(6,10,40,40);
        assert direct.source==CivicFuel.DIRECT;
        assert Elm.value(0x5e,new byte[]{1})==null;
        near(Elm.value(0x5e,new byte[]{0,120}),6);
        near(Elm.value(0x10,new byte[]{3,(byte)232}),10);
        near(Elm.value(0x44,new byte[]{(byte)128,0}),1);
        assert flow(0,10,40,40).source==CivicFuel.MAF;
        assert flow(3276,655,40,40).source==CivicFuel.ABS;
        assert flow(N,0,257,40).source==CivicFuel.MAP;
        assert flow(N,0,257,255)==CivicFuel.MISSING;
        assert CivicFuel.sample(2500,60,N,15,40,40,25,10,70,4,1,1.8f).rate>0;
        assert CivicFuel.sample(2500,60,N,15,40,40,25,10,10,4,1,1.8f).rate==0;
        CivicFuel.Display display=new CivicFuel.Display();
        near(display.consumption(0,60,6,1),10);
        assert Float.isNaN(display.consumption(500,60,0,1));
        assert Float.isNaN(display.consumption(1000,0,1,1));
        near(display.consumption(1600,40,8,1),20);
        CivicFuel.Tank t=new CivicFuel.Tank();
        t.begin();
        for(int i=0;i<=7200;i++) t.add(1000L*i,60,direct);
        near(t.km,120); near(t.total(),12);
        assert !t.finish(50,12);
        assert !t.finish(150,12);
        assert !t.finish(120,50);
        assert !t.finish(120,Double.NaN);
        assert t.finish(120,13.2);
        near(t.factor(1),1.1); near(t.factor(2),1);
        assert t.active && t.total()==0;
        t=CivicFuel.Tank.load(t.pack());
        near(t.factor(1),1.1);
        for(int i=0;i<=7200;i++) t.add(1000L*i,60,direct);
        assert t.finish(120,12);
        near(t.factor(1),1.05);
        t.begin();
        for(int i=0;i<=7200;i++) t.add(1000L*i,60,i<4000 ? direct : flow(N,10,N,N));
        assert !t.finish(120,11);
        t.begin();
        for(int i=0;i<=7200;i++) t.add(1000L*i,60,i<6000 ? direct : CivicFuel.MISSING);
        assert !t.finish(120,11);
        t.begin();
        t.add(1000,60,direct); t.add(9000,60,direct);
        near(t.total(),0); near(t.km,0);
        CivicTrip trip=new CivicTrip();
        for(int i=0;i<=100;i++) trip.add(i*1000L,1000L+i*1000L,2000,60,i<4 ? N : 6,3,90);
        assert trip.reliable();
        near(trip.pairedKm/trip.pairedLiters,10);
        CivicTrip copy=CivicTrip.unpack(trip.pack());
        assert copy.reliable();
        near(copy.pairedKm/copy.pairedLiters,10);
        System.out.println("Fuel + calibration OK");
    }
}
