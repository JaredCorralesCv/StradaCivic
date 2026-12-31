package com.stradaos.launcher;

import java.util.Map;
import java.util.TreeMap;
import java.util.Locale;

/** Fichas locales. Las familias agrupadas se mantienen separadas del diccionario SAE de Strada. */
final class CivicCodes {
    static final Map<String,CivicCodes> all = new TreeMap<>();
    final String title, check;
    final int level;
    private CivicCodes(String title, String check, int level) {
        this.title=title; this.check=check; this.level=level;
    }
    static String normalize(String input) {
        String s = input.trim().toUpperCase(Locale.US);
        if (s.matches("[0-3][0-9A-F]{3}")) s = "P"+s;
        return s.matches("[PCBU][0-3][0-9A-F]{3}") ? s : null;
    }
    private static void add(String codes, String title, String check) {
        for (String code : codes.split(" ")) all.put(code,new CivicCodes(title,check,code.startsWith("P03") ? 3 : 2));
    }
    static {
        String mix = "Compara las correcciones corta y larga del banco 1 con el motor caliente en lazo cerrado. Si hay códigos de MAF, MAP, A/F o EGR, revisa primero esos circuitos. Registra la carga y las RPM del cuadro congelado.";
        add("P0171","Mezcla pobre · banco 1",mix);
        add("P0172","Mezcla rica · banco 1",mix);
        add("P0101 P0102 P0103","Medición del flujo de aire · MAF","Contrasta el caudal con las RPM y la carga. Revisa el conducto de admisión y el circuito del sensor antes de atribuirlo al MAF.");
        add("P0107 P0108 P1128 P1129","Presión del múltiple · MAP","Compara MAP y presión barométrica con el motor apagado. Distingue un fallo de señal de una fuga de admisión.");
        add("P1078","Admisión variable · posición de bajas RPM","Comprobar el accionamiento y la posición de la válvula IMT del múltiple.");
        add("P0133 P1157 P1172 P2195 P2238 P2252 P2A00","Relación aire/combustible · sensor 1","En el R18A1 el sensor anterior al catalizador es A/F. Revisa su circuito y los demás códigos de mezcla. La tensión de una sonda convencional no basta para evaluarlo.");
        add("P0134 P0135","Calentador del sensor A/F delantero","Revisar alimentación, conexiones y calentador del sensor 1. Distinguirlo del sensor posterior al catalizador.");
        String fire = "Si parpadea Check Engine, evita exigir el motor y detente en un lugar seguro. Conserva el cuadro congelado. Revisar encendido, inyección y compresión antes de cambiar piezas.";
        add("P0300","Fallas de combustión aleatorias o múltiples",fire);
        for (int i=1;i<=4;i++) {
            add("P030"+i,"Falla de combustión · cilindro "+i,fire);
            add("P035"+i,"Circuito de bobina · cilindro "+i,"Cruza el dato con P030"+i+". Comprobar el conector, la alimentación y la señal de mando de la bobina.");
        }
        add("P0335","Sin señal del cigüeñal · CKP","Guardar la condición de arranque y verificar el circuito CKP. Las RPM calculadas pueden dejar de ser fiables.");
        add("P0339","Señal intermitente del cigüeñal · CKP","Revisar conector y cableado del CKP. Anota si coincidió con una interrupción del motor.");
        add("P0401","Recirculación insuficiente · EGR","Verificar el paso de gases y el funcionamiento de la válvula EGR. Registrar los demás códigos de admisión.");
        add("P0420","Eficiencia del catalizador · banco 1","Comprueba primero si hay fallas de combustión o mezcla y fugas de escape. Contrasta el sensor A/F delantero con la sonda posterior antes de sustituir el catalizador.");
        String evap = "Comprueba el cierre y el sello del tapón. Si reaparece, pide una prueba de fugas del circuito EVAP y de su válvula de purga.";
        add("P0455","Fuga grande de vapores · EVAP",evap);
        add("P0456","Fuga muy pequeña de vapores · EVAP",evap+" En algunas unidades Honda documentó fugas internas de purga. Confirmar aplicabilidad por VIN.");
        add("P0457","Fuga EVAP · posible tapón flojo o ausente",evap);
        add("P0497","Caudal de purga EVAP insuficiente","Revisar el paso de vapores, las mangueras y el control de la válvula de purga.");
        String ect = "ECT1 mide en el motor y ECT2 en el radiador. El indicador OBD genérico no muestra ambos. Con el motor frío, comparar sensores y revisar el circuito indicado.";
        add("P0117","ECT1 · señal eléctrica baja",ect);
        add("P0118","ECT1 · señal eléctrica alta",ect);
        add("P0128","Calentamiento anormal del refrigerante",ect+" Verificar la evolución de temperatura y el termostato.");
        add("P2183","ECT2 · lectura fuera de rango",ect);
        add("P2184","ECT2 · señal eléctrica baja",ect);
        add("P2185","ECT2 · señal eléctrica alta",ect);
        String vtec = "Revisar nivel de aceite y comprobar en taller presión, interruptor y mando de la válvula de balancines. El código por sí solo no identifica la pieza.";
        add("P2646","VTEC · no se activa",vtec);
        add("P2647","VTEC · permanece activado",vtec);
        add("P2648","Solenoide de aceite de balancines · señal baja","Revisar el circuito eléctrico del solenoide VTEC. "+vtec);
        add("P2649","Solenoide de aceite de balancines · señal alta","Revisar el circuito eléctrico del solenoide VTEC. "+vtec);
        String shaft = "Registrar si parpadea D. Comprobar la señal, el conector y el cableado con diagnóstico Honda. La marcha estimada por el launcher no verifica el sensor.";
        add("P0717","5AT · sin señal del eje de entrada",shaft);
        add("P0722","5AT · sin señal del eje de salida",shaft);
        add("P0741","5AT · bloqueo del convertidor sin acoplar","Registrar velocidad, carga y RPM del fallo. Verificar ATF y mando hidráulico del bloqueo con equipo Honda. El deslizamiento estimado no confirma una avería.");
        add("P0796","5AT · regulación de presión C sin activar","Comprobar nivel y fugas de ATF, solenoide C y circuito hidráulico con el procedimiento Honda.");
        String pressure = "El PCM detecta circuito abierto o interruptor sin activar. Comprobar primero interruptor, terminales y cableado. Este código eléctrico no demuestra desgaste del embrague.";
        add("P0843","5AT · interruptor de presión de 2ª",pressure);
        add("P0848","5AT · interruptor de presión de 3ª",pressure);
    }
}
