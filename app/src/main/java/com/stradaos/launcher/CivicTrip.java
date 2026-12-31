package com.stradaos.launcher;

import java.util.Locale;

/** Un viaje OBD. Guarda acumulados, nunca posiciones ni muestras individuales. */
final class CivicTrip {
    static final long GAP = 30 * 60000L;
    long start, last, running, moving, idle, fuelTime, speedTime;
    double km, liters, idleLiters;
    float maxSpeed, maxRpm, hottest = Float.NaN;
    final long[] gears = new long[5];
    private long pairedTime;
    double pairedKm,pairedLiters;
    private long prev = -1;
    private float prevSpeed, prevRate;

    void pause() { prev = -1; }
    boolean expired(long wall) { return last > 0 && (wall < last || wall-last >= GAP); }

    void add(long tick, long wall, float rpm, float speed, float rate, int gear, float coolant) {
        if (!(rpm > 300 && rpm < 10000)) { pause(); return; }
        if (start == 0) start = wall;
        last = wall;
        if (!(speed >= 0 && speed < 300)) speed = Float.NaN;
        if (!(rate >= 0 && rate <= 100)) rate = Float.NaN;
        maxRpm = Math.max(maxRpm, rpm);
        if (speed > maxSpeed) maxSpeed = speed;
        if (coolant > -40 && coolant < 160 && (Float.isNaN(hottest) || coolant > hottest)) hottest = coolant;
        long dt = tick-prev;
        if (prev >= 0 && dt > 0 && dt <= 5000) {
            running += dt;
            boolean validSpeed = !Float.isNaN(speed + prevSpeed);
            boolean stopped = validSpeed && (speed + prevSpeed) / 2 < 1;
            if (validSpeed) {
                speedTime += dt;
                km += (speed + prevSpeed) * .5 * dt / 3600000;
                if (stopped) idle += dt;
                else {
                    moving += dt;
                    if (gear >= 1 && gear <= 5) gears[gear-1] += dt;
                }
            }
            if (!Float.isNaN(rate + prevRate)) {
                double used = (rate + prevRate) * .5 * dt / 3600000;
                liters += used;
                if (validSpeed) {
                    pairedTime+=dt;
                    pairedKm+=(speed+prevSpeed)*.5*dt/3600000;
                    pairedLiters+=used;
                }
                if (stopped) idleLiters += used;
                fuelTime += dt;
            }
        }
        prevSpeed = speed;
        prevRate = rate;
        prev = tick;
    }

    boolean reliable() { return running > 0 && pairedTime >= running*.9 && pairedLiters > 0 && pairedKm >= .3 && pairedKm/pairedLiters < 99.9; }

    String pack() {
        StringBuilder b = new StringBuilder();
        for (long v : new long[]{start,last,running,moving,idle,fuelTime,speedTime}) b.append(v).append(',');
        b.append(km).append(',').append(liters).append(',').append(idleLiters).append(',')
            .append(maxSpeed).append(',').append(maxRpm).append(',').append(hottest);
        for (long g : gears) b.append(',').append(g);
        return b.append(',').append(pairedTime).append(',').append(pairedKm).append(',').append(pairedLiters).toString();
    }

    static CivicTrip unpack(String data) {
        CivicTrip t = new CivicTrip();
        String[] a = data.split(",");
        if (a.length != 18 && a.length != 21) return t;
        try {
            t.start = Long.parseLong(a[0]); t.last = Long.parseLong(a[1]);
            t.running = Long.parseLong(a[2]); t.moving = Long.parseLong(a[3]); t.idle = Long.parseLong(a[4]);
            t.fuelTime = Long.parseLong(a[5]); t.speedTime = Long.parseLong(a[6]);
            t.km = Double.parseDouble(a[7]); t.liters = Double.parseDouble(a[8]); t.idleLiters = Double.parseDouble(a[9]);
            t.maxSpeed = Float.parseFloat(a[10]); t.maxRpm = Float.parseFloat(a[11]); t.hottest = Float.parseFloat(a[12]);
            for (int i=0; i<5; i++) t.gears[i] = Long.parseLong(a[13+i]);
            if (a.length==21) {
                t.pairedTime=Long.parseLong(a[18]);
                t.pairedKm=Double.parseDouble(a[19]);
                t.pairedLiters=Double.parseDouble(a[20]);
            } else if (t.fuelTime==t.running && t.speedTime==t.running) {
                t.pairedTime=t.running;
                t.pairedKm=t.km;
                t.pairedLiters=t.liters;
            }
            return t;
        } catch (NumberFormatException e) { return new CivicTrip(); }
    }

    static String duration(long ms) {
        return String.format(Locale.US, "%d:%02d:%02d", ms/3600000, ms/60000%60, ms/1000%60);
    }

    String display(String key) {
        if (start == 0) return "—";
        switch (key) {
            case "km": return speedTime > 0 ? String.format(Locale.US,"%.2f km", km) : "—";
            case "time": return duration(running);
            case "moving": return speedTime > 0 ? duration(moving) : "—";
            case "idle": return speedTime > 0 ? duration(idle) + " · " + Math.round(idle*100.0/speedTime) + "%" : "—";
            case "fuel": return fuelTime > 0 ? String.format(Locale.US,"%.2f L", liters) : "—";
            case "stopped": return fuelTime > 0 && speedTime > 0 ? String.format(Locale.US,"%.2f L", idleLiters) : "—";
            case "avg": return reliable() ? String.format(Locale.US,"%.1f km/L", pairedKm/pairedLiters) : "—";
            case "mean": return speedTime > 0 ? String.format(Locale.US,"%.1f km/h", km*3600000/speedTime) : "—";
            case "top": return speedTime > 0 ? Math.round(maxSpeed)+" km/h" : "—";
            case "rpm": return Math.round(maxRpm)+" rpm";
            case "hot": return Float.isNaN(hottest) ? "—" : Math.round(hottest)+" °C";
            case "paired": return running==0 ? "—" : Math.round(pairedTime*100.0/running)+"%";
            case "coverage": return running == 0 ? "—" : Math.round(speedTime*100.0/running)+"% · "+Math.round(fuelTime*100.0/running)+"%";
            default:
                if (key.matches("g[1-5]")) return duration(gears[key.charAt(1)-'1']);
                return "—";
        }
    }
}
