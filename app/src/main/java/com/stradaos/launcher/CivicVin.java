package com.stradaos.launcher;

import java.util.Locale;

/** Identificación local por patrones de vPIC para el año modelo 2008. */
final class CivicVin {
    static final CivicVin DEFAULT = new CivicVin(null,"Civic 2008 · perfil previo","R18","5AT",true,false);
    static final CivicVin DEMO = new CivicVin(null,"Simulador","R18","5AT",true,false);
    final String vin, name, engine, gearbox;
    final boolean r18, automatic, bulletin;

    private CivicVin(String v,String name,String engine,String gearbox,boolean r18,boolean bulletin) {
        this.vin=v; this.name=name; this.engine=engine; this.gearbox=gearbox;
        this.r18=r18; this.automatic=r18 && gearbox.equals("5AT"); this.bulletin=bulletin;
    }

    String masked() { return vin == null ? "—" : vin.substring(0,8)+"•••••••••"; }
    String summary() { return name + (engine.isEmpty() ? "" : " · "+engine+" · "+gearbox); }
    String policy() {
        if (this==DEMO) return "Datos simulados. Sin identificación real.";
        if (this==DEFAULT) return "Sin VIN verificable. Se conserva la configuración anterior del Civic 1.8 automático.";
        if (!r18) return "OBD genérico. Sin estimación de marcha ni consumo del R18. Se conservan tus umbrales manuales.";
        return "Acabado según vPIC de EE. UU. Puede variar por mercado. Alertas del R18 y "+
            (automatic ? "diagnóstico 5AT." : "caja manual, sin cálculo 5AT.");
    }

    // Respuesta ELM con cabeceras desactivadas. Rechazar trozos perdidos o dos identificadores distintos.
    static String parse(String raw) {
        if (raw == null) return null;
        StringBuilder data = new StringBuilder();
        int frame=0, message=1;
        for (String line : raw.toUpperCase(Locale.US).replace(" ","").split("[\r\n]+")) {
            if (line.isEmpty() || line.equals("0902") || line.equals("014")) continue;
            if (line.matches("[0-9A-F]:[0-9A-F]+")) {
                if (Character.digit(line.charAt(0),16)!=frame++ || message!=1) return null;
                line=line.substring(2);
                if (frame==1) {
                    if (!line.startsWith("490201")) return null;
                    line=line.substring(6);
                }
            } else {
                if (frame!=0 || !line.startsWith("4902") || line.length()<6 ||
                        !line.substring(4,6).equals("0"+message++) || message>6) return null;
                line=line.substring(6);
            }
            if (!line.matches("[0-9A-F]+") || line.length()%2!=0) return null;
            data.append(line);
        }
        String hex=data.toString();
        if (hex.length()==40 && hex.startsWith("000000")) hex=hex.substring(6);
        if (hex.length()!=34) return null;
        StringBuilder text=new StringBuilder();
        for (int i=0;i<34;i+=2) text.append((char)Integer.parseInt(hex.substring(i,i+2),16));
        return text.toString().matches("[A-HJ-NPR-Z0-9]{17}") ? text.toString() : null;
    }

    static boolean valid(String v) {
        if (v==null || !v.matches("[A-HJ-NPR-Z0-9]{17}") || v.matches("(.)\\1{16}")) return false;
        int[] weights={8,7,6,5,4,3,2,10,0,9,8,7,6,5,4,3,2};
        int sum=0;
        for(int i=0;i<17;i++) {
            char c=v.charAt(i);
            int value=c<='9' ? c-'0' : "12345678012345070923456789".charAt(c-'A')-'0';
            sum+=value*weights[i];
        }
        return v.charAt(8)=="0123456789X".charAt(sum%11);
    }

    static CivicVin decode(String v) {
        if (!valid(v)) return DEFAULT;
        CivicVin other=new CivicVin(v,"VIN sin ficha compatible","","",false,false);
        if (v.charAt(9)!='8' || !v.substring(0,3).matches("1HG|2HG|JHM") || !v.substring(11).matches("[0-9]{6}")) return other;
        String code=v.substring(3,8);
        String body=code.startsWith("FG") ? "Coupé" : "Sedán";
        String trim,engine="R18A1",gear;
        if (code.matches("FA1[56][234589]|FG1[12][2689]")) {
            gear=code.matches("FA16.|FG12.") ? "5AT" : "5MT";
            switch(code.charAt(4)) {
                case '2': case '3': trim="DX"; break;
                case '4': trim="DX-G"; break;
                case '5': case '6': trim="LX"; break;
                case '8': trim="EX"; break;
                default: trim="EX-L";
            }
        } else if (code.equals("FA362")) { trim="Hybrid"; engine="LDA2"; gear="CVT"; }
        else if (code.equals("FA465")) { trim="GX"; engine="R18A4"; gear="5AT"; }
        else if (code.equals("FA555") || code.equals("FG215")) { trim="Si"; engine="K20Z3"; gear="6MT"; }
        else return other;
        return new CivicVin(v,"Civic 2008 "+body+" "+trim,engine,gear,engine.equals("R18A1"),!v.startsWith("JHM"));
    }
}
