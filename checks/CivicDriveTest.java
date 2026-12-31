package com.stradaos.launcher;

public class CivicDriveTest {
    private static final float N = Float.NaN;
    private static void near(float actual, float expected) {
        assert Math.abs(actual-expected) < .001f : actual + " != " + expected;
    }
    public static void main(String[] args) throws Exception {
        CivicDrive d = new CivicDrive();
        for (int i=0; i<5; i++) {
            float speed = 20*(i+1);
            float rpm = CivicDrive.BASE[i]*speed;
            int g = d.gear(rpm, speed, 20, i*1000);
            assert g == (i == 0 ? 1 : i);
            assert d.gear(rpm, speed, 20, i*1000+400) == i+1;
        }
        assert d.gear(6000, 40, 20, 5000) == 5;
        assert d.gear(6000, 40, 20, 6000) == 0;
        for (int i=0; i<10; i++) d.gear(2000, 100, 50, 7000+i*200);
        near(d.ratios[4], 19.6f);
        for (int i=0; i<10; i++) d.gear(2000, 100, 20, 9000+i*200);
        assert d.ratios[4] > 19.6f;
        assert d.gear(800, 0, 0, 11100) == 0;
        assert d.gear(N, 80, 10, 11200) == 0;
        near(CivicFuel.sample(2000,80,0,10,30,45,25,10,12,4,1,1.8f).rate, 0);
        near(CivicFuel.sample(2000,80,N,10,30,45,25,20,45,2,1,1.8f).rate, 36000f/14.7f/745);
        near(CivicFuel.sample(2000,80,N,N,30,45,25,20,45,2,1,1.8f).rate, 10.656f*3600/14.7f/745);
        near(CivicFuel.sample(2000,80,N,N,N,45,25,20,45,2,1,1.8f).rate, 45f*2000*1.8f*.85f/34.446f/298.15f*3600/14.7f/745);
        near(CivicFuel.sample(2000,80,N,10,30,45,25,10,12,4,1,1.8f).rate, 0);
        assert Float.isNaN(CivicFuel.sample(2000,80,N,N,N,N,25,20,45,2,1,1.8f).rate);
        for (int seconds : new int[]{2,10,30,120}) {
            CivicDrive.Delay delay = new CivicDrive.Delay();
            assert delay.update(1, 0, seconds, 10000) == 0;
            assert delay.update(1, seconds*1000-1, seconds, 10000) == 0;
            assert delay.update(1, seconds*1000, seconds, 10000) == 1;
            assert delay.update(0, seconds*1000+100, seconds, 10000) == 1;
            assert delay.update(0, seconds*1000+10000, seconds, 10000) == 0;
        }
        CivicDrive.Delay alert = new CivicDrive.Delay();
        assert alert.update(1,0,30,10000) == 0;
        assert alert.update(2,29000,2,10000) == 0;
        assert alert.update(2,31000,2,10000) == 2;
        assert Updates.compare("2.61.1", "2.61.0-civic") > 0;
        assert Updates.compare("2.61.10", "2.61.9") > 0;
        Updates.Release r = new Updates.Release();
        r.version = Updates.safeVersion("v2.61.1");
        Updates.links(r);
        assert r.apkUrl.equals("https://github.com/JaredCorralesCv/StradaCivic/releases/download/v2.61.1/StradaCivic-2.61.1.apk");
        System.out.println("Civic Drive + Updates OK");
    }
}
