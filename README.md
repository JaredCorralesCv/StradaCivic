# Strada Civic

Launcher Android para el Honda Civic 2008 con motor R18 y transmisión automática de cinco velocidades. Adaptación independiente de [StradaOS 2.61.0](https://github.com/lordnordic-debug/StradaOS/commit/2e1dd72) bajo [GPL-3.0](LICENSE). Mantiene la interfaz de StradaOS, con cambios en la conexión, telemetría, alertas y distribución. No es una versión oficial de StradaOS ni de Honda.

[Descargar el APK más reciente](https://github.com/JaredCorralesCv/StradaCivic/releases/latest)

## Novedades de 2.64.2

Órbita incorpora el emblema de Strada incluido en el proyecto, instrumentos centrados y una carátula más grande. Atlas añade un botón de navegación en la barra lateral. Prisma muestra una iluminación azul en movimiento y alterna entre aguja, cifra y arco. Viaje identifica el mantenimiento seleccionado con una barra lateral. Ahora la aguja suaviza los cambios entre lecturas y la cifra sigue mostrando la última velocidad recibida.

Las rutas reales conservan sus coordenadas y muestran una línea central de contraste. Los trazados de ejemplo de las capturas y sus carátulas pertenecen a la demostración. La aplicación instalada usa la ubicación y las portadas del reproductor del usuario.

## Novedades de 2.64.1

Alba y Glaciar usan las vistas cenital y frontal de los vehículos que incluye StradaOS. Mantén pulsado el vehículo para alternar entre el modelo y la foto del Civic. Si ya elegiste una foto personalizada, se conserva. Las luces de Alba son decorativas.

El reproductor mezcla las carátulas durante el cambio de pista. Viaje adapta la franja de música al color de la portada. El mapa de Alba usa una ruta naranja y los seis tableros tienen un marcador con halo. Las calles y nombres del recorrido de prueba son ilustrativos. El mapa en vivo conserva los datos de navegación de StradaOS.

## Novedades de 2.64.0

En Ajustes → Personalización → Temas gratis, elige un tablero horizontal. Las imágenes de la galería se grabaron a 1024 × 600 en modo oscuro y con la barra del sistema oculta. La demostración simula el recorrido, las carátulas y los datos del vehículo. En el carro se utilizan las fuentes disponibles en el dispositivo.

- **Alba**. Toca el sedán para cambiar la pintura. Desliza hacia arriba o abajo para encender o apagar las luces de la ilustración. Mantén pulsado el carro para elegir tu foto.
- **Glaciar**. Desliza hacia arriba o abajo en el panel izquierdo para ocultar o recuperar la música y el clima. También puedes tocar la flecha del mapa.
- **Órbita**. Desliza la zona superior o toca los indicadores para cambiar entre instrumentos, mapa y video. La carátula gira durante la reproducción.
- **Prisma**. Toca el velocímetro para cambiar entre tres vistas. Mantén pulsado para abrir el panel del vehículo.
- **Atlas**. Usa la columna junto a la carátula para ver los servicios, el clima y el viaje. Desliza el panel hacia la izquierda para ampliar el mapa y toca la nota musical para volver.
- **Viaje**. Desliza en los mantenimientos para recorrerlos. Usa los controles inferiores para ampliar el mapa o el video, dividir la pantalla e intercambiar los paneles.

Configura los temas con el vehículo estacionado. Se mantienen los controles de seguridad del reproductor de video.

## Novedades de 2.63.3

Se ajustaron los seis tableros para pantallas 1024 × 600. Las capturas se tomaron con Ajustes → Sistema → Ocultar la barra del sistema. La opción se puede cambiar en cualquier momento. Viaje muestra la altitud cuando el GPS la informa y permite abrir el reproductor de video existente. Atlas incorpora una columna de controles y Prisma ofrece acceso al panel de conexión del teléfono.

## Novedades de 2.63.2

Se renovaron los seis tableros horizontales. Las capturas de la galería usan datos de demostración en un emulador de 1024 × 600. Cada tarjeta usa tus datos y la carátula de tu reproductor cuando están disponibles.

| Alba | Glaciar |
|---|---|
| ![Alba](app/src/main/assets/civic-previews/3.png) | ![Glaciar](app/src/main/assets/civic-previews/4.png) |
| Órbita | Prisma |
| ![Órbita](app/src/main/assets/civic-previews/5.png) | ![Prisma](app/src/main/assets/civic-previews/6.png) |
| Atlas | Viaje |
| ![Atlas](app/src/main/assets/civic-previews/7.png) | ![Viaje](app/src/main/assets/civic-previews/8.png) |

## Novedades de 2.63.1

En Ajustes → Personalización → Temas gratis, Pulso muestra RPM y marcha estimada. Brisa combina la imagen del vehículo con consumo instantáneo y promedio. Toca la tarjeta para abrir el monitor o mantén pulsado para cambiar la foto.

Seis diseños adicionales para pantalla horizontal usan los controles de Strada Civic. Alba prioriza los servicios y el clima, Glaciar amplía la foto, Órbita combina instrumentos circulares, Prisma reúne mapa y música en tarjetas, Atlas amplía el reproductor y Viaje permite alternar entre mapa y velocímetro. En vertical se conserva la distribución clásica para estos seis. El modo claro u oscuro sigue la configuración del usuario. Las miniaturas son ilustrativas.

En Temas premium → Mis temas activados puedes comprobar qué temas reconoce esta instalación. Las licencias se siguen validando en la pantalla correspondiente.

## Novedades de 2.63.0

En **Ajustes → Tu vehículo → Identificación por VIN** se muestra el perfil obtenido de la ECU. En **Rendimiento de gasolina** puedes consultar la fuente del cálculo y calibrar entre llenados. [Guía de identificación y verificación del consumo](VIN-CONSUMO.md).

## Novedades de 2.62.0

- **Ajustes → Tu vehículo → Estadísticas de conducción** muestra el tiempo en marcha, ralentí, consumo, máximos, distribución por marcha y diez viajes anteriores. El historial comienza con esta versión.
- **Diagnóstico Civic** ofrece 52 códigos de referencia, búsqueda sin conexión, lectura de confirmados y pendientes y datos del motor. Consulta la [guía técnica y sus fuentes](DIAGNOSTICO.md).
- **Foto del vehículo → Usar Civic 2008** recupera la imagen incluida. Se conserva cualquier foto elegida previamente.

## Instalación y actualizaciones

Instala el APK sobre Strada Civic 2.61.0-civic sin desinstalar. Esa versión anterior todavía consulta las publicaciones de StradaOS. A partir de 2.61.1 abre **Ajustes → Acerca de → Actualizar Strada Civic**. Elige **Descargar e instalar** y confirma en Android. Si la pantalla lo pide, autoriza la instalación desde Strada Civic. También puedes activar o desactivar la consulta periódica en Acerca de.

El canal usa GitHub Releases de este repositorio y un archivo update.json de respaldo. Antes de abrir el instalador compara el paquete, el código de versión y la firma. El identificador com.stradaos.launcher.civic permite conservar Civic y StradaOS por separado.

## Vehículo

- La conexión Bluetooth clásica del Vgate admite selección directa, dirección MAC o emparejamiento. Solo una app debe ocupar el adaptador a la vez.
- En **Ajustes → Tu vehículo → Marcha y consumo**, configura la barra de Strada. La selección inicial muestra marcha, refrigerante, consumo instantáneo y promedio. Si ya elegiste tus datos, añade Marcha estimada a la selección de hasta cuatro.
- La marcha se infiere por RPM y velocidad. No lee la posición de la palanca. Puede discrepar con el convertidor desbloqueado. En parado desaparece. El aprendizaje se limita al 15 % de las relaciones iniciales.
- El modo métrico muestra km/L en circulación y L/h al detenerse. El cálculo prioriza caudal directo, MAF, carga absoluta y finalmente presión de admisión con cilindrada de 1.8 L. Los litros del viaje son una estimación. El simulador queda separado del promedio guardado y del aprendizaje.
- En **Tu vehículo → Escáner OBD-II → Alertas** se pueden editar los umbrales. Valores iniciales del perfil Civic: refrigerante a 105 °C durante 30 s y 110 °C durante 2 s, batería por debajo de 12.2 V durante 120 s con motor en marcha o de 11.9 V durante 10 s con motor apagado, RPM desde 6500 y aviso de Check Engine. Estos valores reproducen el perfil del proyecto, sin validación de fábrica.

## Compilación

Abre el proyecto en Android Studio con Android SDK 35. El canal Civic se genera con la tarea assembleDebug, con depuración desactivada. No uses assembleRelease para distribuir este canal. Las compilaciones locales con un certificado diferente no actualizan la publicación.

~~~powershell
.\gradlew.bat :app:assembleDebug
.\checks\test.ps1
~~~

Para publicar, aumenta versionCode y versionName en app/build.gradle, conserva el certificado de firma original fuera del repositorio, actualiza update.json y publica una versión estable con etiqueta vX.Y.Z y archivo StradaCivic-X.Y.Z.apk. No se requieren credenciales de GitHub en la pantalla.

[Privacidad del proyecto original](PRIVACY.md) · [Código original de StradaOS](https://github.com/lordnordic-debug/StradaOS)
