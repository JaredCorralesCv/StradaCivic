package com.stradaos.launcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Respuestas 43/47 del ELM sin cabeceras. No confundir falta de respuesta con cero códigos. */
final class CivicDtcRead {
    final List<String> codes = new ArrayList<>();
    boolean valid;
    private boolean incomplete;

    static CivicDtcRead parse(String raw, boolean pending, boolean can) {
        CivicDtcRead result = new CivicDtcRead();
        String header = pending ? "47" : "43";
        StringBuilder frame = null;
        int index = 0;
        for (String line : raw.toUpperCase(Locale.US).replace(" ","").split("[\\r\\n]+")) {
            if (line.length() == 0) continue;
            if (line.matches("[0-9A-F]:[0-9A-F]+")) {
                int part = Character.digit(line.charAt(0),16);
                if (part == 0 && index != 16) {
                    if (frame != null) result.decode(frame.toString(),header,can);
                    frame = new StringBuilder();
                    index = 0;
                }
                if (frame == null || part != (index & 15)) { result.incomplete = true; continue; }
                frame.append(line.substring(2));
                index++;
            } else {
                if (frame != null) { result.decode(frame.toString(),header,can); frame = null; }
                if (line.matches("[0-9A-F]{3}")) continue;
                result.decode(line,header,can);
            }
        }
        if (frame != null) result.decode(frame.toString(),header,can);
        result.valid &= !result.incomplete;
        return result;
    }

    private void decode(String data,String header,boolean can) {
        int offset = can ? 4 : 2;
        if (!data.startsWith(header) || !data.matches("[0-9A-F]+") || data.length() < offset || data.length()%2 != 0) {
            incomplete = true;
            return;
        }
        int count = can ? Integer.parseInt(data.substring(2,4),16) : (data.length()-2)/4;
        if (data.length() < offset+count*4 || (!can && (data.length()-2)%4 != 0)) { incomplete = true; return; }
        valid = true;
        for (int i=0; i<count; i++,offset+=4) {
            int v = Integer.parseInt(data.substring(offset,offset+4),16);
            if (v == 0) continue;
            String code = "PCBU".charAt(v >> 14) + String.format(Locale.US,"%04X", v & 0x3fff);
            if (!codes.contains(code)) codes.add(code);
        }
    }
}
