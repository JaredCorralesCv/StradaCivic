package com.stradaos.launcher;

public class CivicTripTest {
    public static void main(String[] args) {
        CivicTrip t = new CivicTrip();
        long wall = 1750000000000L;
        for (int i=0;i<=60;i++) t.add(i*1000L,wall+i*1000L,1800,60,6,4,90);
        assert Math.abs(t.km-1) < .00001;
        assert Math.abs(t.liters-.1) < .00001;
        assert t.moving == 60000 && t.gears[3] == 60000;
        assert "10.0 km/L".equals(t.display("avg"));
        t.add(70000,wall+70000,800,0,1,0,92);
        assert t.running == 60000;
        for(int i=71;i<=130;i++) t.add(i*1000L,wall+i*1000L,800,0,1,0,95);
        assert t.idle == 60000 && t.running == 120000;
        assert Math.abs(t.idleLiters - 1.0/60) < .00001;
        assert t.hottest == 95 && t.maxSpeed == 60 && t.maxRpm == 1800;
        assert "30.0 km/h".equals(t.display("mean"));
        CivicTrip saved = CivicTrip.unpack(t.pack());
        assert saved.pack().equals(t.pack());
        assert !saved.expired(saved.last+CivicTrip.GAP-1) && saved.expired(saved.last+CivicTrip.GAP);
        saved.add(131000,wall+131000,0,0,0,0,95);
        saved.add(132000,wall+132000,1600,50,4,3,93);
        assert saved.running == 120000;
        for(int i=133;i<160;i++) saved.add(i*1000L,wall+i*1000L,1500,Float.NaN,Float.NaN,0,91);
        assert !saved.reliable() && saved.display("avg").equals("—");
        assert CivicTrip.unpack("bad").start == 0;
        assert "P0843".equals(CivicCodes.normalize("0843"));
        assert "P2A00".equals(CivicCodes.normalize(" p2a00 "));
        assert CivicCodes.normalize("P9843") == null;
        for(String code : CivicCodes.all.keySet()) assert code.equals(CivicCodes.normalize(code));
        assert CivicCodes.all.get("P0843").title.contains("2ª");
        assert CivicCodes.all.get("P0848").title.contains("3ª");
        assert CivicDtcRead.parse("4300",false,true).valid;
        assert !CivicDtcRead.parse("NODATA",true,true).valid;
        assert !CivicDtcRead.parse("43020301",false,true).valid;
        assert !CivicDtcRead.parse("47010301",false,true).valid;
        CivicDtcRead r = CivicDtcRead.parse("43010301\r43010843",false,true);
        assert r.valid && r.codes.toString().equals("[P0301, P0843]");
        r = CivicDtcRead.parse("00A\r0: 47 04 03 01 03 02\r1: 08 48 26 47",true,true);
        assert r.valid && r.codes.toString().equals("[P0301, P0302, P0848, P2647]");
        assert !CivicDtcRead.parse("0:43020301\r2:0302",false,true).valid;
        assert CivicDtcRead.parse("4303010000",false,false).codes.toString().equals("[P0301]");
        System.out.println("Civic Trip + OBD OK · "+CivicCodes.all.size()+" fichas");
    }
}
