[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher

**Una pantalla de inicio para Google TV, pensada primero para el árabe y respetuosa con la privacidad, con horarios de oración, la fecha hijrí y las ligas de fútbol que sigues.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

**[⬇ Descargar el APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Instalación](docs/INSTALL.md) · [Configuración](docs/CONFIG.md) · [Seguridad](SECURITY.md) · [Contribuir](CONTRIBUTING.md)

![Pantalla de inicio en inglés](docs/screenshots/home-english.png)

</div>

- **Horarios de oración y fecha hijrí sin conexión**, con selector de ciudad en el televisor.
- **16 idiomas:** inglés, árabe, catalán, alemán, español, francés, indonesio, polaco, portugués, ruso, serbio (latino), tailandés, turco, urdu, chino simplificado y chino tradicional.
- **Tarjetas de fútbol** de tus ligas y clubes favoritos (solo versión en línea).
- **Cuatro conjuntos de fondos:** HomeLab, Serene, Kids e Islamic.
- **Sin anuncios ni cuentas**, sin analítica.
- **Actualización desde la propia aplicación** (versión en línea).

Compilado y probado en un Chromecast con Google TV 4K (Android 14), un Xiaomi Mi TV (Android 11), un Xiaomi Mi TV Stick (Android 9) y un TCL Smart TV Pro (Android 14): [qué se comprobó](docs/TESTED_DEVICES.md). Esas comprobaciones se hicieron con las versiones 3.0.0 a 3.1.2. Requiere Android 8.0 o posterior. Sin root. Sin cuenta. Los cambios se pueden deshacer; el último recurso de rescate es un restablecimiento de fábrica, que borra el televisor.

[Cómo se construyó](docs/JOURNEY.md) · [Indicaciones para usarlo con un asistente de IA](docs/AI_ASSISTANT_PROMPTS.md)

Construí esta aplicación con ayuda de la IA, y lo digo por transparencia.

La pantalla de inicio original de Google TV es un muro de anuncios y recomendaciones y no sabe nada de horarios de oración ni de las ligas que la gente de aquí sigue de verdad. HomeLab Launcher la reemplaza por una pantalla de inicio tranquila, de estilo cristal, que muestra **lo que importa de un vistazo** y luego se hace a un lado: tus aplicaciones, la próxima oración, el clima y el próximo partido de tu liga.

Está pensada sobre todo para hogares musulmanes y de habla árabe, pero no está ligada a un solo país: tú eliges la ciudad para los horarios de oración y las ligas para las tarjetas de fútbol.

## Novedades de 4.0

- **Actualización integrada (versión en línea):** avisa de una versión nueva, la descarga del GitHub del proyecto cuando pulsas OK, comprueba su firma y Android te pide confirmación.
- **16 idiomas**, con urdu e indonesio.
- **Oración:** selector de ciudad sin conexión (unas 200), método de cálculo según el país y las cuatro escuelas suníes para el Asr.
- **Tarjeta de Ramadán todo el año**, nuevos estilos de salvapantallas y tarjetas en directo de La Meca y Medina (desactivadas por defecto).
- **Fondos islámicos**, más imágenes en los otros conjuntos, ajustes rediseñados y un manejo más seguro de `config.json`.
- **4.0.2:** los ajustes muestran el número de versión; flechas arriba y abajo indican las filas ocultas; una pantalla que el sistema no permite abrir muestra un mensaje en lugar de cerrar el launcher.
- **4.0.2:** las aplicaciones en almacenamiento USB adoptado vuelven a la pantalla de inicio al montarse la unidad; con dígitos latinos el reloj mantiene un ancho fijo.
- **4.0.1:** sin cambios funcionales; se publicó para probar la actualización integrada.

> **Desde 3.x, instala 4.x a mano una vez.** Después de actualizar, revisa el botón de YouTube del mando: `adb install -r` desactiva el servicio de botones; el efecto de la actualización integrada sobre él no se ha probado.

Historial completo: [CHANGELOG.md](CHANGELOG.md).

## Capturas de pantalla

| Árabe | Cuadrícula de aplicaciones |
|---|---|
| ![Pantalla de inicio en árabe](docs/screenshots/home-arabic.png) | ![Cuadrícula de aplicaciones](docs/screenshots/app-grid.png) |

| Dock lateral, inglés (derecha) | Dock lateral, árabe (izquierda) |
|---|---|
| ![Dock lateral en inglés](docs/screenshots/side-dock-english.png) | ![Dock lateral en árabe](docs/screenshots/side-dock-arabic.png) |

| Ajustes del lanzador, inglés | Ajustes del lanzador, árabe |
|---|---|
| ![Ajustes de cristal en inglés](docs/screenshots/settings-glass-english.png) | ![Ajustes de cristal en árabe](docs/screenshots/settings-glass-arabic.png) |

| Selector de ciudad, inglés | Ajustes de fondos de pantalla, inglés |
|---|---|
| ![Selector de ciudad en inglés](docs/screenshots/city-picker-english.png) | ![Ajustes de fondos de pantalla en inglés](docs/screenshots/settings-wallpapers-english.png) |

| Ajustes de fondos de pantalla, árabe | Ajustes de oración, árabe |
|---|---|
| ![Ajustes de fondos de pantalla en árabe](docs/screenshots/settings-wallpapers-arabic.png) | ![Ajustes de oración en árabe](docs/screenshots/settings-prayer-arabic.png) |

## Descarga

| Archivo | Qué es |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **El que quiere la mayoría.** Todo: horarios de oración, fecha hijrí, clima, tarjetas de fútbol, clubes favoritos, los cuatro conjuntos de fondos de pantalla. |
| `HomeLab-Launcher-<version>-offline.apk` | Lo mismo sin ningún acceso a la red (sin clima, fútbol ni actualización integrada). Para un televisor que debe permanecer sin conexión. |
| `SHA256SUMS.txt` | Sumas de comprobación, para confirmar que la descarga está íntegra. |

Se descargan desde [Versiones](https://github.com/techdev-lab/homelab-launcher/releases/latest). Instálalo como cualquier aplicación cargada manualmente: `adb install HomeLab-Launcher-<version>.apk`, o cópialo al televisor con una aplicación como *Send files to TV* o *Downloader* y ábrelo allí. Se instala **junto** a la pantalla de inicio original; convertirlo en la pantalla de inicio es un paso aparte y reversible ([INSTALL.md](docs/INSTALL.md)). Cada versión la compila y firma GitHub Actions a partir del código etiquetado ([cómo](docs/RELEASING.md)), así que no necesitas confiar en un archivo que te envíe una persona o un asistente de IA.

## Qué funciona sin ordenador

| Función | Después de instalar el APK | Cómo |
|---|---|---|
| Pantalla de inicio con reloj, fondos, clubes favoritos (versión en línea) y ajustes | Funciona | Abre *HomeLab Launcher* desde tus aplicaciones |
| Horarios de oración y clima de tu ciudad | Funciona | *Ajustes del lanzador > Oración y Ramadán > Ciudad*; sin archivo de configuración (clima: versión en línea) |
| Tarjetas de ligas, fecha hijrí en la cabecera (necesita `"hijri_date": true` en config.json), elegir las aplicaciones del dock, noticias | Necesita un ordenador una vez | Envía un archivo de configuración ([CONFIG.md](docs/CONFIG.md), ejemplos en `config/examples`) |
| Abrirlo con el botón Home (reemplazar la pantalla de inicio de Google) | Necesita un ordenador una vez | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) paso 5) |
| Botón de YouTube en el mando | Necesita un ordenador una vez | Un comando `adb` ([INSTALL.md](docs/INSTALL.md) paso 6) |
| Salvapantallas (reloj que se desliza con la fecha hijrí y la próxima oración) | Necesita un ordenador una vez | Un comando `adb`: el menú de Google TV oculta otros salvapantallas (paso 6) |

## Inicio rápido

Necesitas un ordenador con Windows, macOS o Linux en la misma red Wi-Fi que el televisor, y unos 30 minutos.

> [!WARNING]
> **Anota primero la contraseña de tu Wi-Fi.** Convertir tvhome en la pantalla de inicio puede hacer que el televisor olvide una red guardada.

1. **Lee [docs/INSTALL.md](docs/INSTALL.md) una vez, de principio a fin.** Tiene el orden exacto y la única trampa que puede dejar el televisor en un bucle de arranque.
2. Instala las [platform-tools de Android](https://developer.android.com/tools/releases/platform-tools) oficiales (adb).
3. En el televisor: actualiza el sistema, activa las opciones de desarrollador y la **depuración inalámbrica**, y luego vincula:
   ```bash
   adb pair <TV-IP>:<PAIR-PORT> <CODE>
   adb connect <TV-IP>:<PORT>
   ```
4. [Descarga el APK](https://github.com/techdev-lab/homelab-launcher/releases/latest) (o [compílalo](#build)) e instálalo como una aplicación normal; la pantalla de inicio original se mantiene:
   ```bash
   adb install HomeLab-Launcher-<version>.apk
   ```
5. Para tarjetas de ligas o tu propio dock: copia `config/config.example.json`, edítalo ([docs/CONFIG.md](docs/CONFIG.md)) y envíalo:
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Conviértelo en la pantalla de inicio con `scripts/Set-TvhomeAsHome.ps1` (primero una simulación). Luego activa el botón de YouTube y el salvapantallas. Consulta [INSTALL.md](docs/INSTALL.md). Este paso de la pantalla de inicio necesita PowerShell: el script usa variables de entorno de Windows y el paso no se ha verificado en macOS ni en Linux. Ten listo el comando para deshacer (el temporizador de seguridad del televisor puede no ejecutarse si se cae la conexión adb):
   ```powershell
   .\scripts\Set-TvhomeAsHome.ps1 -Alias livingroom -Rollback -ConfirmText "CONFIRM ROLLBACK livingroom"
   ```
7. Cuando termines, desactiva la **depuración inalámbrica** en el televisor.

Para quitarlo, sigue [UNINSTALL.md](docs/UNINSTALL.md). **No desinstales tvhome mientras sea la única aplicación de inicio:** devuelve antes el inicio al launcher original.

> [!WARNING]
> **Nunca desactives el launcher original (`launcherx`) mientras `setupwraith` siga activo.** Google TV entonces recurre a su asistente de configuración como pantalla de inicio y puede entrar en bucle al arrancar. El script lo hace en el orden seguro; si lo haces a mano, sigue [INSTALL.md](docs/INSTALL.md) al pie de la letra. Rescate, si ocurre: [restablecimiento de fábrica con el botón de la parte trasera](docs/INSTALL.md#rescue).

## Funciones

**Oración y Ramadán**
- 19 métodos de cálculo (los primeros 14 contrastados con api.aladhan.com con menos de 2 minutos de diferencia), cuatro escuelas para el Asr y ajuste por hora, todo calculado en el televisor ([detalles](docs/CONFIG.md)).
- Fecha hijrí (Umm al-Qura), ajustable hasta dos días según la observación de la luna.
- Tarjeta de Ramadán todo el año: días que faltan (estimado), cuenta atrás del iftar y del suhur, últimas diez noches y Eid. Alerta visual y silenciosa en cada hora de oración.
- Las tarjetas de La Meca y Medina abren la página de Saudi Quran TV o Saudi Sunnah TV en la aplicación que gestiona el enlace.

**Fútbol y clima (versión en línea)**
- Una tarjeta por grupo de ligas; primero un partido en vivo, si no el próximo dentro de 7 días.
- Hasta 10 clubes favoritos (solo versión en línea) elegidos con el mando, con una estrella dorada en sus partidos.
- Clima de la misma ciudad (Open-Meteo, sin clave).

**Aspecto y salvapantallas**
- Cuatro conjuntos de fondos que cambian cada pocos minutos, o seis colores lisos. Una instalación nueva empieza con **Serene**; elige **Kids** para el televisor de los niños.
- Aspecto clásico, Scenes u OLED; dock abajo o al costado; tamaño del texto, esquinas, reloj y dígitos.
- Salvapantallas: reloj deslizante clásico, digital grande, analógico, noche del Haram, faroles de Ramadán.

| Conjunto | Imágenes | Contenido |
|---|---|---|
| **HomeLab** | 12 | Bastidores de servidores, una constelación de clúster, una terminal, circuitos, un pasillo de centro de datos, anillos de red, un chip, hebras de fibra |
| **Serene** | 16 | Dieciséis escenas tranquilas: atardecer, crestas con neblina, agua quieta, dunas, estrellas de noche, aurora, mar al amanecer... nada personal |
| **Kids** | 12 | Un cohete en el espacio, bajo el mar, un castillo con arcoíris, dinosaurios amigables, globos, un jardín nocturno, un tren de juguete, cometas, mariposas, globos aerostáticos, un pueblo nevado, un bosque de setas |
| **Islamic** | 6 | La Gran Mezquita y la Kaaba, la Mezquita del Profeta, una noche de Ramadán con faroles, mosaicos de estrellas, una media luna en el desierto, un arco iluminado. Sin personas y sin letras |

**Pantalla y mando**
- Ajustes en el televisor (mantén OK en el botón de Ajustes): ocultar aplicaciones, ignorar un botón del mando, activar o desactivar tarjetas.
- Mantén pulsado OK en un icono para abrir o desinstalar una aplicación.
- El botón de YouTube del mando de Chromecast sigue funcionando sin el launcher original.
- Una cápsula VPN verde o roja para la aplicación de VPN que indiques en la configuración.
- El árabe y el urdu van de derecha a izquierda. En árabe, los nombres de aplicaciones, ligas y equipos conocidos también salen en árabe; en los demás idiomas distintos del inglés esos nombres siguen en inglés.

## Permisos y privacidad

| Permiso o componente | Versión | Para qué sirve |
|---|---|---|
| `INTERNET` | solo en línea | Fútbol (marcador público de ESPN, y la API gratuita de TheSportsDB para las ligas egipcia, emiratí, catarí y marroquí), clima (Open-Meteo, que recibe las coordenadas de la ciudad), las fuentes RSS que configures, la comprobación de actualizaciones (`api.github.com`: al pulsar, y como máximo una vez al día, activada por defecto) y la descarga de una actualización que pidas (`github.com`, `*.githubusercontent.com`). Solo HTTPS, tiempos cortos, tamaño limitado. Nada se instala solo. |
| `REQUEST_INSTALL_PACKAGES` | solo en línea | Entrega la actualización del launcher al instalador de Android, que pide confirmación cada vez. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | ambas | El indicador de Wi-Fi. |
| `REQUEST_DELETE_PACKAGES` | ambas | Permite que el menú del icono pida al sistema desinstalar una aplicación; el propio sistema muestra su confirmación. |
| `ACCESS_FINE_LOCATION` | ambas | Android 10 y posteriores solo permiten a una aplicación leer el nombre de la red Wi-Fi con este permiso. Ningún código de la aplicación llama a una API de ubicación; la ciudad se elige en el televisor o se escribe en la configuración. |
| Servicios de accesibilidad (`HomeKeyService`, `InputKeyService`) | ambas, opcionales | Hacen que los botones Home e Input del mando funcionen después de desactivar el launcher original. Solo ven las pulsaciones de teclas, no el contenido de las ventanas, y permanecen desactivados hasta que los actives. |
| Salvapantallas (`ClockDream`) | ambas | Un daydream que eliges en Ajustes. |

Sin analítica, sin cuentas, sin informes de fallos y sin configuración remota. La lista completa de lo que la aplicación y la instalación hacen en el televisor está en [SECURITY.md](SECURITY.md).

## Límites

- Probado en **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) y **TCL Smart TV Pro G08** (Android 14), ver [Dispositivos probados](docs/TESTED_DEVICES.md). El modelo HD (`boreal`) debería comportarse igual, pero no se probó. En otros Android TV la aplicación funciona, pero los pasos para ponerla como pantalla de inicio cambian.
- Una hora de oración puede diferir unos minutos de un calendario impreso; `prayer_adjust` la desplaza. Los últimos cinco métodos todavía no se han contrastado con api.aladhan.com.
- Las ligas egipcia, emiratí, catarí y marroquí muestran solo el próximo partido, sin marcador en vivo. Faltan Kuwait, Jordania, Túnez y Argelia.
- Los equipos desconocidos se muestran en inglés. Añadir una liga es una edición de JSON: ver [CONTRIBUTING.md](CONTRIBUTING.md).

<a id="build"></a>

## Compilar

Se necesitan JDK 17 y el SDK de Android (plataforma 34, build-tools 34).

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # fútbol + clima
./gradlew assembleOfflineRelease                             # sin red en absoluto
```

Los APK se generan en `launcher/app/build/outputs/apk/<flavor>/release/`. Se firman con tu clave de depuración local, lo que basta para instalarlos manualmente. Tu propia compilación no puede actualizar un APK de Release en su lugar (clave distinta): desinstala primero, o mantente con una sola fuente. Versiones: [docs/RELEASING.md](docs/RELEASING.md).

```
launcher/           aplicación Android (Java), pruebas en app/src/test
config/             config.example.json y ejemplos listos para algunas ciudades
scripts/            ayudas en PowerShell: inventario, make-Home, kit de un solo uso, con una suite de pruebas con un televisor simulado
wallpapers/         fondos de pantalla generados e incluidos en el APK: homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), con sus generadores
docs/               guía de instalación, referencia de configuración, notas de diseño, la historia del proyecto, indicaciones para IA, capturas
```

## Contribuir

- **¿Un error?** Abre un issue con el formulario de reporte de errores. Pide la versión de la aplicación, la compilación y el dispositivo, y te recuerda eliminar las direcciones IP y las claves.
- **¿Quieres ayudar?** [CONTRIBUTING.md](CONTRIBUTING.md) enumera lo más útil: nombres de equipos en árabe para más ligas, una fuente gratuita para las ligas árabes que faltan (y marcadores en vivo para ellas), y pruebas en otros dispositivos.
- **¿Un problema de seguridad?** Sigue [SECURITY.md](SECURITY.md) en lugar de abrir un issue público.

## Créditos y licencia

HomeLab Launcher es una bifurcación del launcher `tvhome` de [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), por eso el paquete Android sigue siendo `com.gathin.tvhome`. Fuentes: Outfit e IBM Plex Sans Arabic, ambas bajo la SIL Open Font License 1.1. Datos: marcador público de ESPN, [TheSportsDB](https://www.thesportsdb.com), Open-Meteo. Las opciones de dock de cristal y de reloj de cristal se inspiraron en [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) de techgenius (Apache-2.0); gracias. Detalles en [NOTICE.md](NOTICE.md). El estilo de inicio *Scenes* se inspira en la pantalla de inicio de [couch-tv](https://github.com/Seagey/couch-tv) de Seagey (MIT); sus cinco imágenes de escena se usan con crédito, no se ha tomado ningún código.

Licencia MIT, ver [LICENSE](LICENSE).
