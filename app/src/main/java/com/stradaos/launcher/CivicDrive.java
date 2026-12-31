package com.stradaos.launcher;

/** Honda Civic R18 5AT. Lecturas en unidades métricas, tiempos monotónicos. */
final class CivicDrive {
    static final float[] BASE = {99.3f, 57.1f, 38.1f, 26.9f, 19.6f};
    final float[] ratios = BASE.clone();
    private int shown, candidate, steady;
    private float previous;
    private long since, last;

    void setRatio(int i, float r) {
        ratios[i] = Float.isNaN(r) ? BASE[i] : Math.max(BASE[i]*.85f, Math.min(BASE[i]*1.15f, r));
    }

    int gear(float rpm, float speed, float throttle, long now) {
        if (!(rpm >= 650 && speed >= 8)) {
            steady = shown = candidate = 0;
            previous = 0;
            return 0;
        }
        float r = rpm / speed;
        int i = 0;
        for (int j = 1; j < ratios.length; j++)
            if (Math.abs(ratios[j]-r) < Math.abs(ratios[i]-r)) i = j;
        if (Math.abs(ratios[i]-r)/ratios[i] >= Math.min(.25f, .12f + 1/speed)) {
            steady = candidate = 0;
            if (now - last > 1500) shown = 0;
            return shown;
        }
        last = now;
        steady = Math.abs(r-previous) < previous*.015f && throttle < 30 && speed >= 40 ? steady+1 : 0;
        previous = r;
        if (steady >= 3) setRatio(i, ratios[i]*.98f + r*.02f);
        if (candidate != i+1) { candidate = i+1; since = now; }
        if (shown == 0 || now-since >= 400) shown = candidate;
        return shown;
    }

    static float fuel(float rpm, float speed, float direct, float maf, float absolute, float map,
                      float temp, float throttle, float load, float system, float lambda, float liters) {
        if (rpm < 100) return 0;
        if (direct >= 0) return direct;
        if (throttle < 16 && ((system == 4 && speed > 15 && rpm > 1100) ||
                (Float.isNaN(system) && speed > 20 && rpm > 1300 && load < 12))) return 0;
        if (!(maf > 0)) {
            if (absolute > 0) maf = absolute * .01184f * liters * rpm / 120;
            else if (map > 5) {
                if (!(temp >= -40 && temp <= 120)) temp = 30;
                maf = map * rpm * liters * .85f / (34.446f * (temp + 273.15f));
            } else return Float.NaN;
        }
        if (!(lambda >= .7f && lambda <= 1.3f)) lambda = 1;
        return maf * 3600 / (14.7f * lambda * 745);
    }

    static final class Delay {
        private int pending, active;
        private long since, last;
        int update(int level, long now, int seconds, int clearMs) {
            if (level != pending) { pending = level; since = now; }
            if (level != 0 && now-since >= 1000L*seconds) {
                active = level;
                last = now;
            } else if (now-last >= clearMs) active = 0;
            return active;
        }
    }
}
