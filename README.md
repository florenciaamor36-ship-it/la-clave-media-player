# La Clave Media Player

Proyecto nuevo, aislado y público durante el desarrollo. La meta es una app propia para reproducir archivos locales de audio/video y listas IPTV, con interfaz adecuada a cada tipo de pantalla.

## Alcance objetivo

- Android: teléfonos, tablets y Android TV/Google TV.
- Apple: iPhone, iPad y Apple TV (tvOS).
- Computadoras: Windows, macOS y Linux.
- Navegadores y televisores Tizen/webOS: no incluidos en la primera etapa; requieren clientes y motores distintos.

**Compatibilidad aún no verificada:** los targets son el objetivo del proyecto, no una promesa de que ya exista una app instalable en cada uno. Cada cliente deberá construirse y probarse en sus dispositivos reales. Ningún motor garantiza literalmente todos los codecs/perfiles en todos los aparatos; el hardware, los derechos DRM y la disponibilidad de cada decodificador ponen límites.

## Estado real

En esta primera base se implementa únicamente el parser compartido de listas Extended M3U, con pruebas para metadatos, grupos, URLs con encabezados y entradas malformadas. La integración del motor de reproducción, biblioteca local, EPG y las aplicaciones por plataforma todavía no está hecha. El workflow de GitHub Actions ejecutará las pruebas del módulo común.

## Arquitectura propuesta

- `core`: Kotlin Multiplatform para modelos y parsing de listas M3U/EPG, separado del motor y de la interfaz.
- Clientes por plataforma: controles táctiles en móvil, navegación D-pad/remoto en TV y controles de teclado/ratón en escritorio.
- Adaptadores de reproducción específicos por sistema. Se evaluará libVLC/VLCKit y Media3/AVFoundation según cobertura, integración, rendimiento y licencia; todavía no se vendorizó ni integró código de terceros.
- IPTV: el reproductor no incluye canales ni suscripciones. Cada persona debe cargar listas y fuentes que tenga derecho a usar.

## Estructura

- `core/src/commonMain`: parser y tipos compartidos.
- `core/src/commonTest`: pruebas unitarias comunes.
- `.github/workflows/core.yml`: CI para el módulo compartido.

## Ejecutar las pruebas

Requiere JDK 17 y Gradle 8.12:

```sh
gradle :core:jvmTest
```

## Licencias

El código de este primer módulo se escribió para este proyecto. Antes de integrar o distribuir motores multimedia se completará una revisión de las licencias de libVLC/VLCKit, Media3, codecs y paquetes nativos; las obligaciones de cada dependencia y los avisos de autoría se documentarán antes de publicar binarios.
