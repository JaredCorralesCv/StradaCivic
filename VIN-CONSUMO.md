# Identificación y consumo · Strada Civic 2.63.0

## Identificación por VIN

Al conectar el Vgate, el launcher consulta el servicio 09 PID 02. Admite respuestas de una sola línea, tramas numeradas por el ELM y fragmentos con encabezado 49 02. Valida 17 caracteres y el [dígito de control norteamericano](https://www.law.cornell.edu/cfr/text/49/565.25). En Ajustes → Tu vehículo → Identificación por VIN se puede reconectar para repetir la lectura.

La tabla local proviene de consultas con prefijos parciales al [servicio vPIC de NHTSA](https://vpic.nhtsa.dot.gov/api/), por ejemplo [Civic LX 2008](https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/2HGFA165*8?format=json&modelyear=2008). Se usaron los identificadores 1HG, 2HG y JHM con año modelo 2008. El carácter 8 en la posición diez se interpreta dentro de esos patrones de ocho caracteres. La referencia estadounidense no garantiza el nombre del paquete en otros mercados ni detecta modificaciones o una ECU reemplazada.

| Patrón en posiciones 4 a 8 | Motor | Caja | Acabado de referencia |
| --- | --- | --- | --- |
| FA15 + 2, 3, 4, 5, 8 o 9 | R18A1 | 5MT | DX, DX, DX-G, LX, EX o EX-L |
| FA16 + 2, 3, 4, 5, 8 o 9 | R18A1 | 5AT | DX, DX, DX-G, LX, EX o EX-L |
| FG11 + 2, 6, 8 o 9 | R18A1 | 5MT | DX, LX, EX o EX-L |
| FG12 + 2, 6, 8 o 9 | R18A1 | 5AT | DX, LX, EX o EX-L |
| FA362 | LDA2 | CVT | Hybrid |
| FA465 | R18A4 | 5AT | GX |
| FA555 o FG215 | K20Z3 | 6MT | Si |

Se conserva el perfil existente del R18 5AT si falta un VIN verificable, con aviso visible. Con VIN válido sin coincidencia o con otro motor, se usa OBD genérico sin estimador R18 y con los límites generales de Strada. El R18 manual excluye las fichas específicas de caja automática de los códigos detectados. Las fichas manuales siguen disponibles como referencia. Los límites personalizados tienen prioridad y los acabados que usan el mismo motor comparten los valores de la aplicación. No son umbrales oficiales de Honda. La orientación sobre el [boletín 10-048](https://static.nhtsa.gov/odi/tsbs/2014/MC-10115799-9999.pdf) se limita a prefijos y año coincidentes y no confirma elegibilidad.

La identificación es local. La pantalla y el reporte de escaneo enmascaran la serie. La calibración usa una clave local derivada del VIN o, si no se valida, de la dirección del adaptador. No cambies el Vgate de carro en ese caso. Si el VIN aparece después, empieza otro intervalo. La opción independiente de enviar el VIN al servicio de IA sigue desactivada por defecto.

## Cómo comparar la estimación con la gasolinera

1. Con el auto estacionado y el Vgate conectado, en el primer llenado completo pon el parcial del tablero a cero. En Ajustes → Tu vehículo → Rendimiento de gasolina pulsa **Marcar tanque lleno**. El control necesita una lectura reciente de 0 km/h. Si hace falta, conecta el encendido después de terminar de cargar.
2. Mantén activo el monitor en los desplazamientos. Al siguiente lleno usa el mismo criterio de corte del surtidor. Pulsa **Registrar siguiente llenado**. Introduce los kilómetros del parcial y los litros repuestos desde el inicio, incluyendo las recargas parciales y el último llenado. No introduzcas el kilometraje total.
3. Confirma y vuelve a poner el parcial a cero. Se presenta el rendimiento de surtidor, el error de los litros estimados antes de corregir y el factor para el siguiente intervalo. Error positivo significa que la app estimó de más. El nuevo intervalo empieza automáticamente. [Método de llenado a llenado de FuelEconomy.gov](https://www.fueleconomy.gov/mpg/MPG.do?action=calcMPG).
4. Repite con varios tanques. Si se rechaza un intervalo, comprueba distancia y litros. Para iniciar una nueva comparación, usa **Reiniciar intervalo** en el siguiente tanque lleno. **Quitar calibración** descarta los factores. Estas acciones cierran el viaje en curso.

## Qué mide y qué estima

El caudal de la ECU (5E) tiene prioridad. Si falta, se usa flujo de aire (10), carga absoluta (43) o presión MAP (0B), en ese orden. MAF se convierte a litros con mezcla comandada (44), relación de referencia 14.7 y densidad supuesta de 745 g/L. MAP supone eficiencia volumétrica 0.85 y muestra un aviso si falta temperatura de admisión. Combustible, temperatura y enriquecimiento pueden introducir sesgo. [Estudio SAE 2014-01-1623 sobre límites del consumo estimado por OBD](https://saemobilus.sae.org/articles/use-fuel-economy-co-2-emissions-measurement-using-obd-data-us-light-duty-vehicles-2014-01-1623).

Un caudal cero solo se acepta en condiciones compatibles con retención. El corte inferido exige movimiento, acelerador bajo, carga baja, RPM suficientes y estado de combustible 4. Es una aproximación conservadora al [funcionamiento de la inyección del Civic 1.8](https://charm.li/Honda/2008/Civic%20L4-1.8L/Repair%20and%20Diagnosis/Powertrain%20Management/Fuel%20Delivery%20and%20Air%20Induction/Description%20and%20Operation/Fuel%20Supply%20System/). El filtro visual no altera la integración de litros. El promedio solo usa intervalos de hasta 5 segundos con velocidad y caudal simultáneos, cobertura mínima del 90 % y al menos 300 m. La cobertura mide datos observados, no detecta todo el tiempo con el equipo apagado.

La calibración aplica criterios internos de calidad, no especificaciones de Honda. Exige al menos 100 km, 10 a 65 L, cobertura conjunta del 95 %, distancia OBD dentro del 5 % del parcial, una fuente con al menos el 98 % del volumen y factor entre 0.70 y 1.30. Se acumulan litros sin corregir por fuente y se corrige solo la dominante descontando las demás. Los factores afectan lecturas futuras. La precisión en un auto concreto requiere contrastar varios llenados.
