package com.stradaos.launcher;

import java.io.IOException;
import java.util.*;

public class CivicSppTest {
    static class Fake implements CivicSpp.Channel {
        List<String> sent = new ArrayList<>();
        String first = "4100BE3FA813";
        boolean reject;
        public String send(String c, int ms) {
            sent.add(c);
            if (c.equals("ATE0") && sent.size() == 1) return "?";
            if (reject && c.startsWith("ATSPA")) return "?";
            if (!c.equals("0100")) return "OK";
            return Collections.frequency(sent, c) == 1 ? first : "4100BE3FA813";
        }
    }
    public static void main(String[] args) throws Exception {
        assert "AA:BB:CC:DD:EE:FF".equals(CivicSpp.mac("aabbccddeeff"));
        assert "AA:BB:CC:DD:EE:FF".equals(CivicSpp.mac("aa-bb-cc-dd-ee-ff"));
        assert CivicSpp.mac("AA:BB:CC") == null;
        assert Arrays.equals(CivicSpp.order(-1), new int[]{0,1,2});
        assert Arrays.equals(CivicSpp.order(1), new int[]{1,0,2});
        assert Arrays.equals(CivicSpp.order(2), new int[]{2,0,1});
        Fake f = new Fake();
        CivicSpp.detect(f, "ATSP0", "6");
        assert f.sent.contains("ATSPA6") && !f.sent.contains("ATSP0");
        assert Collections.frequency(f.sent, "ATE0") == 2;
        f = new Fake();
        f.first = "NODATA";
        CivicSpp.detect(f, "ATSP0", "6");
        assert Collections.frequency(f.sent, "0100") == 2 && f.sent.contains("ATSP0");
        f = new Fake();
        f.reject = true;
        CivicSpp.detect(f, "ATSP0", "6");
        assert f.sent.contains("ATSP0");
        f = new Fake();
        CivicSpp.detect(f, "ATSP7", "6");
        assert f.sent.contains("ATSP7") && !f.sent.contains("ATSPA6");
        for (String bad : new String[]{"", "4100AB", "STOPPED", "NODATA"}) {
            f = new Fake();
            f.first = bad;
            try { CivicSpp.detect(f, "ATSP0", ""); throw new AssertionError(bad); }
            catch (IOException expected) { assert expected.getMessage().contains("0100"); }
        }
        System.out.println("Civic SPP OK");
    }
}
