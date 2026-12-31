package com.stradaos.launcher;

public class CivicVinTest {
    static String synthetic(String code) {
        for(char c : "0123456789X".toCharArray()) {
            String v="2HG"+code+c+"8H000001";
            if(CivicVin.valid(v)) return v;
        }
        throw new AssertionError();
    }
    public static void main(String[] args) {
        assert CivicVin.valid("1M8GDM9AXKP042788");
        assert !CivicVin.valid("1M8GDM9AXKP042789");
        String v=synthetic("FA165"), hex="";
        for(char c:v.toCharArray()) hex+=String.format("%02X",(int)c);
        assert v.equals(CivicVin.parse("0902\r014\r0:490201"+hex.substring(0,6)+"\r1:"+hex.substring(6,20)+"\r2:"+hex.substring(20)));
        assert v.equals(CivicVin.parse("490201"+hex));
        assert CivicVin.parse("490201"+hex+"00")==null;
        assert CivicVin.parse("0:490201"+hex.substring(0,6)+"\r2:"+hex.substring(6))==null;
        String split="000000"+hex, raw="";
        for(int i=0;i<5;i++) raw+="49020"+(i+1)+split.substring(i*8,i*8+8)+"\r";
        assert v.equals(CivicVin.parse(raw));
        assert CivicVin.decode(v).name.endsWith("LX");
        assert CivicVin.decode(v).automatic && CivicVin.decode(v).bulletin;
        assert !CivicVin.decode(v).masked().contains("000001");
        assert CivicVin.decode(synthetic("FG129")).name.endsWith("EX-L");
        assert !CivicVin.decode(synthetic("FA155")).automatic;
        assert CivicVin.decode(synthetic("FA155")).r18;
        for(String code:new String[]{"FA465","FA362","FA555","FG215","ZZ999"}) assert !CivicVin.decode(synthetic(code)).r18;
        assert CivicVin.decode("INVALID")==CivicVin.DEFAULT;
        System.out.println("VIN OK");
    }
}
