package com.stradaos.launcher;

import java.io.IOException;
import java.util.Locale;

/** Compatibilidad con la sesión Bluetooth clásica de Civic Launcher. */
final class CivicSpp {
    private CivicSpp() {}

    static String mac(String value) {
        String s = value.trim().toUpperCase(Locale.US).replace('-', ':');
        if (s.matches("[0-9A-F]{12}")) s = s.replaceAll("(..)(?!$)", "$1:");
        return s.matches("([0-9A-F]{2}:){5}[0-9A-F]{2}") ? s : null;
    }

    static int[] order(int last) {
        if (last == 1) return new int[]{1, 0, 2};
        if (last == 2) return new int[]{2, 0, 1};
        return new int[]{0, 1, 2};
    }

    interface Channel {
        String send(String command, int timeout) throws IOException;
    }

    static boolean valid(String reply) {
        return reply.matches("(?s).*4100[0-9A-F]{8}.*");
    }

    static String detect(Channel channel, String sp, String hint) throws IOException {
        for (String command : new String[]{"ATE0", "ATL0", "ATS0", "ATH0", "ATAT1"}) {
            if (!channel.send(command, 3000).contains("OK")) channel.send(command, 3000);
        }
        if ("ATSP0".equals(sp) && hint.matches("[1-9ABC]") &&
                channel.send("ATSPA" + hint, 3000).contains("OK")) {
            String reply = channel.send("0100", 15000);
            if (valid(reply)) return reply;
        }
        channel.send(sp, 3000);
        String reply = channel.send("0100", 15000);
        if (!valid(reply)) throw new IOException("Bluetooth conectado. Sin respuesta válida del auto (0100). Revisa el contacto y el protocolo.");
        return reply;
    }
}
