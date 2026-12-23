[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher

**Una pantalla de inicio para Google TV, pensada primero para el árabe y respetuosa con la privacidad, con horarios de oración, la fecha hijrí y las ligas de fútbol que sigues.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

### [Español](#español) · [English](README.md)

**[⬇ Descargar el APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Instalación](docs/INSTALL.md) · [Configuración](docs/CONFIG.md) · [Seguridad](SECURITY.md) · [Contribuir](CONTRIBUTING.md)

![Pantalla de inicio en árabe](docs/screenshots/home-arabic.png)

</div>

---

## Español

Compilado y probado en un Chromecast con Google TV 4K (Android 14), un Xiaomi Mi TV (Android 11), un Xiaomi Mi TV Stick (Android 9) y un TCL Smart TV Pro (Android 14): [qué se comprobó](docs/TESTED_DEVICES.md). Sin root. Sin cuenta. Totalmente reversible.

[Cómo se construyó](docs/JOURNEY.md) · [Úsalo con un asistente de IA](docs/AI_ASSISTANT_PROMPTS.md)

Construí esta aplicación con ayuda de la IA, y lo digo por transparencia.

### Por qué

La pantalla de inicio original de Google TV es un muro de anuncios y recomendaciones, habla inglés en un hogar árabe y no sabe nada de horarios de oración ni de las ligas que la gente de aquí sigue de verdad. HomeLab Launcher la reemplaza por una pantalla de inicio tranquila, de estilo cristal, que muestra **lo que importa de un vistazo** y luego se hace a un lado: tus aplicaciones, la próxima oración, el clima y el próximo partido de tu liga.

Está pensada sobre todo para hogares musulmanes y de habla árabe, pero no está ligada a un solo país: tú eliges la ciudad para los horarios de oración y las ligas para las tarjetas de fútbol.

**Una aplicación, cuatro estilos.** El mismo APK incluye cuatro conjuntos de fondos de pantalla, que eliges con el mando en *Configuración del launcher > Fondos de pantalla*, además de seis colores lisos:

| Estilo | Para | Fondos de pantalla |
|---|---|---|
| **HomeLab** | Aficionados al home lab y a la tecnología | Bastidores de servidores, una constelación de clúster, una terminal, circuitos, un pasillo de centro de datos, anillos de red, un chip, hebras de fibra |
| **Serene** | Cualquier hogar: el televisor de tus padres, una habitación de invitados, una sala de espera | Dieciséis escenas tranquilas: atardecer, crestas con neblina, agua quieta, dunas, estrellas de noche, aurora, mar al amanecer... nada personal |
| **Kids** | Un televisor para niños | Un cohete en el espacio, bajo el mar, un castillo con arcoíris, dinosaurios amigables, globos, un jardín nocturno, un tren de juguete, cometas, mariposas, globos aerostáticos, un pueblo nevado, un bosque de setas |
| **Islamic** | Un aspecto religioso y sereno | La Gran Mezquita y la Kaaba, la Mezquita del Profeta, una noche de Ramadán con faroles, mosaicos de estrellas, una media luna en el desierto, un arco iluminado. Sin personas y sin letras |
| **Color liso** | Quien no quiere imagen | Negro, azul marino, verde azulado, verde bosque, granate o grafito |

Una instalación nueva empieza con **Serene**. ¿Tienes un Google TV para los niños? Elige **Kids**, apaga las tarjetas de fútbol y ya está listo.

### Novedades de 4.0

- **Actualizar ahora es fácil:** la compilación online avisa de una versión nueva, la descarga del GitHub del proyecto cuando pulsas OK, comprueba su firma y Android te pide confirmación. Desde 3.x, instala 4.0 a mano una vez.
- **16 idiomas**, con urdu e indonesio nuevos (el hebreo ya no se incluye).
- **Oración:** selector de ciudad sin conexión (unas 200), método de cálculo según el país y las cuatro escuelas suníes para el Asr.
- **Tarjeta de Ramadán todo el año:** días que faltan, el día y el Eid.
- **Tarjetas en directo de La Meca y Medina** (desactivadas por defecto).
- **Estilos de salvapantallas:** digital grande, analógico, noche del Haram y faroles de Ramadán.
- **Fondos islámicos** y más imágenes en los otros conjuntos.
- **Ajustes del launcher rediseñados** y un manejo más seguro de `config.json`.

### Novedades de 3.1 y 3.2

- **Menú de la baldosa (3.2):** mantén pulsado OK (o pulsa Menú) sobre la baldosa de una aplicación para abrir una lista corta: **Abrir** o **Desinstalar**. Una pulsación corta sigue abriendo la aplicación. Desinstalar pasa el control al cuadro de confirmación del propio Android, y no se ofrece para el launcher ni para las aplicaciones del sistema que no se han tocado.
- **Buscar actualizaciones (3.1.2):** un nuevo chip en *Configuración del launcher* pregunta a GitHub por la versión más reciente y te avisa si la tuya es anterior. Nada se descarga ni se instala solo, y la versión sin conexión solo abre la página de versiones.
- **La configuración se aplica al salir con Home (3.1.1):** las aplicaciones por fila, el tamaño del texto, el muelle, las esquinas, los dígitos y los estilos se muestran de inmediato, no solo después de Atrás.
- **Estilo de escenas (3.1.0, desactivado por defecto):** una escena a pantalla completa con un reloj grande, cinco escenas que rotan (o siguen al sol), que eliges en *Configuración del launcher > Aspecto de la pantalla de inicio*. También hay un estilo **OLED** negro liso.
- **Más ligero en televisores pequeños (3.1.0):** el APK es mucho más pequeño (los fondos de pantalla ahora son WebP), y un televisor con poca memoria arranca con los efectos animados desactivados.
- **El contador de la oración coincide con la pantalla (3.1.1):** la tarjeta ya no muestra un minuto de más respecto a las dos horas que tiene al lado.

### Novedades de 3.0

La versión más grande desde la bifurcación. Cada opción nueva viene con el aspecto de 2.9 por defecto, así que actualizar no cambia nada hasta que elijas.

- **Ramadán y oración:** durante Ramadán, una tarjeta cuenta atrás hasta el **iftar** y hasta el final del **suhur**; durante unos minutos después de cada hora de oración, la tarjeta de oración indica que es la hora (sin sonido); y la **fecha hijrí** puede moverse hasta dos días en los países que siguen la observación de la luna.
- **Un muelle al costado:** coloca tus aplicaciones favoritas en una columna al final del lado de lectura, a la **derecha** en la pantalla en inglés y a la **izquierda** en la árabe, con el resto de aplicaciones junto a ella. La fila inferior de 2.9 sigue siendo el valor por defecto.
- **Más estilos, todos desde el televisor:** muelle de cristal flotante o plano, esquinas suaves o normales, un reloj de cristal, **dígitos arábigo-índicos** en cualquier idioma, y la intensidad del velo sobre el fondo de pantalla.
- **Ocultar aplicaciones** de la cuadrícula, **ignorar un botón del mando** pulsado por error, y que los partidos y el clima que llegan poco después de arrancar sin red se recuperen.
- **Una pantalla de configuración más tranquila y un interruptor para televisores que se atascan con las teclas mantenidas:** la configuración del launcher son cuatro secciones de cristal con vistas previas, y *Botones del mando* (Activado o Desactivado) permite que un televisor que cambia el volumen un solo paso por pulsación vuelva a repetir con normalidad al mantener Volumen.
- **Árabe para todo en GitHub:** la guía de instalación, la guía de configuración, las notas de seguridad, el registro de cambios y las notas de versión ahora también están en árabe, y también la ficha de la tienda.

### 2.9

- **Métodos de cálculo de la oración:** 14 métodos y el Asr hanafí, elegidos en el televisor; y las **ligas egipcia, emiratí, catarí y marroquí** (próximo partido).
- **Tus clubes destacan:** una estrella dorada en cada partido de tus clubes favoritos, y los dos próximos partidos de cada club, así que el partido de Al Hilal en la Champions League asiática aparece junto al de la liga.
- **Tamaño del texto** en el televisor: pequeño, mediano o grande (5, 4 o 3 tarjetas; el resto se turna en el último lugar).
- Una línea de hora de inicio corta que ya no se corta ni se invierte en árabe, y una fuente nueva, **IBM Plex Sans Arabic**.
- Se eliminaron las tarjetas de módulos y el modo Mover, que nunca funcionaron con el mando.

### 2.8

- **Todo desde el televisor, sin ordenador** (mantén OK en el botón de Configuración > *Configuración del launcher*): el idioma (idioma del televisor o uno de 16: inglés, árabe, catalán, alemán, español, francés, indonesio, polaco, portugués, ruso, serbio latino, tailandés, turco, urdu, chino simplificado y tradicional), los fondos de pantalla (HomeLab, Serene, **Kids**, **Islamic** o un color liso), **qué tarjetas se muestran** (horarios de oración, clima, fútbol, tus clubes: cada una activada o desactivada) y el **movimiento** (tranquilo, animado o desactivado).
- **Las tarjetas responden al mando:** desde las aplicaciones pulsa Arriba para llegar a ellas. OK en la tarjeta de clubes salta al siguiente club; OK en las demás abre la configuración.
- **Un APK listo para descargar** desde [Versiones](https://github.com/techdev-lab/homelab-launcher/releases/latest) (2.7), y **clubes favoritos** (2.6): hasta 10 clubes, el próximo partido o el partido en vivo de cada uno en cualquier competición.

Historial completo: [CHANGELOG.md](CHANGELOG.md).

### Descarga

| Archivo | Qué es |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **El que quiere la mayoría.** Todo: horarios de oración, fecha hijrí, clima, tarjetas de fútbol, clubes favoritos, los cuatro conjuntos de fondos de pantalla. |
| `HomeLab-Launcher-<version>-offline.apk` | Lo mismo sin ningún acceso a la red (sin clima ni fútbol). Para un televisor que debe permanecer sin conexión. |
| `SHA256SUMS.txt` | Sumas de comprobación, para confirmar que la descarga está íntegra. |

Instálalo como cualquier aplicación cargada manualmente: `adb install HomeLab-Launcher-<version>.apk`, o cópialo al televisor con una aplicación como *Send files to TV* o *Downloader* y ábrelo allí. Se instala **junto** a la pantalla de inicio original; convertirlo en la pantalla de inicio es un paso aparte y reversible ([INSTALL.md](docs/INSTALL.md)). Cada versión la compila y firma GitHub Actions a partir del código etiquetado ([cómo](docs/RELEASING.md)), así que no necesitas confiar en un archivo que te envíe una persona o un asistente de IA.

**Qué funciona justo después de instalar, y qué necesita un ordenador una vez.** Google TV reserva tres cosas para sus propias aplicaciones, así que necesitan un paso con un ordenador y `adb` (todo está en [INSTALL.md](docs/INSTALL.md), y todo es reversible):

| Función | Después de instalar el APK | Cómo |
|---|---|---|
| Pantalla de inicio con reloj, fecha hijrí, horarios de oración, clima, fútbol, clubes, fondos de pantalla y toda la configuración | Funciona: abre *HomeLab Launcher* desde tus aplicaciones | Nada que hacer |
| Tu ciudad para los horarios de oración y el clima | Necesita un archivo de configuración | Copia un ejemplo de `config/examples` y envíalo una vez ([CONFIG.md](docs/CONFIG.md)) |
| Abrirlo con el botón Home (reemplazar la pantalla de inicio de Google) | Necesita un ordenador una vez | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) paso 5) |
| Botón de YouTube en el mando | Necesita un ordenador una vez | Un comando `adb` ([INSTALL.md](docs/INSTALL.md) paso 6) |
| Protector de pantalla (reloj que se desliza con la fecha hijrí y la próxima oración) | Necesita un ordenador una vez | Un comando `adb`: el menú de Google TV oculta otros protectores de pantalla (paso 6) |

### Lo que obtienes

| | |
|---|---|
| **Árabe e inglés de principio a fin** | Sigue el idioma del televisor, o uno propio: elígelo en *Configuración del launcher*. En árabe, toda la pantalla está en árabe, de derecha a izquierda, incluidos los nombres de las aplicaciones, de las ligas y 156 nombres de equipos, y el protector de pantalla sigue el mismo idioma. En inglés, todo está en inglés. Todas las cadenas del launcher están traducidas además a catalán, alemán, español, francés, indonesio, polaco, portugués, ruso, serbio latino, tailandés, turco, urdu (de derecha a izquierda) y chino simplificado y tradicional (los nombres de aplicaciones, ligas y equipos siguen en inglés). |
| **Horarios de oración, sin conexión** | 19 métodos de cálculo (Umm al-Qura por defecto, egipcio, Golfo, Dubái, Catar, Kuwait, Jordania, Marruecos, Argelia, Túnez, Turquía, Liga Musulmana Mundial, ISNA, Karachi, Francia, Rusia, Singapur, Malasia, Indonesia) y Asr estándar o hanafí, elegidos en el televisor. Se calculan en el televisor a partir de las coordenadas que configuras: sin red y sin búsqueda de ubicación. Los primeros 14 se han contrastado con api.aladhan.com con una diferencia de menos de 2 minutos; los últimos cinco usan sus ángulos publicados y todavía no se han contrastado con ella; `prayer_adjust` desplaza una hora unos minutos si tu calendario impreso difiere. |
| **Selector de ciudad, sin conexión** | Unas 200 ciudades por región, elegidas con el mando en *Configuración del launcher > Oración y Ramadán*. Se mantiene al enviar configuraciones hasta que `config.json` indique otro lugar. Las horas siguen el reloj y la zona horaria de la ciudad elegida. |
| **Fecha hijrí** | Calendario Umm al-Qura del ICU de la plataforma, junto a la fecha gregoriana, con un ajuste de hasta dos días para los países que siguen la observación de la luna. |
| **Ramadán** | Días que faltan para Ramadán todo el año (estimado), luego el día, el tiempo que falta para el iftar o para el final del suhur, las últimas diez noches y los días que faltan para el Eid al-Fitr (estimado). El inicio se puede elegir en el televisor, hasta dos días antes o después. En silencio. Una alerta visual en cada hora de oración. |
| **Estilos de salvapantallas** | Clásico, digital grande, analógico redondo, noche en el Haram (La Meca o Medina) o faroles de Ramadán, tres colores, cambio opcional cada 10 minutos y vista previa, en *Configuración del launcher > Salvapantallas*. |
| **Tarjeta de Ramadán** | Visible todo el año mientras esté activada: días que faltan (estimado), el día o el Eid. Las horas de iftar y suhur necesitan un lugar de oración. |
| **La Meca y Medina en directo** | Dos tarjetas opcionales (un interruptor, desactivado por defecto) que abren la página en directo de la TV del Corán saudí o de la TV de la Sunna saudí en la aplicación que gestiona el enlace. Sin reproductor y sin permisos nuevos. |
| **Tarjetas de fútbol** | Una tarjeta por grupo de ligas, una al lado de otra, por ejemplo la Liga Profesional Saudí y "las grandes ligas europeas". Primero un partido en vivo; si no, el próximo inicio dentro de 7 días. Las ligas **egipcia, emiratí, catarí y marroquí** también funcionan (próximo inicio, sin marcador en vivo). Los partidos de tus clubes favoritos llevan una estrella dorada. |
| **Fondos de pantalla** | Cuatro conjuntos integrados, **HomeLab**, **Serene**, **Kids** e **Islamic**, que cambian cada pocos minutos, o un color liso; se eligen en el televisor. Tus propias imágenes siguen funcionando mediante la configuración. |
| **Configuración en el televisor** | Mantén OK en el botón de Configuración: idioma, aplicaciones por fila, fondos de pantalla y su atenuación, qué tarjetas se muestran, tamaño del texto, posición del muelle, aspecto del muelle y del reloj, dígitos, método de oración y Asr, alerta de oración, fecha hijrí, clubes favoritos, aplicaciones ocultas, movimiento, y *Buscar actualizaciones*, que pregunta a GitHub por una versión más nueva (compilación en línea; nada se instala solo). No necesita ordenador. |
| **Clubes favoritos** | Elige hasta 10 clubes con el mando (Al Hilal, Al Nassr, Man City...). Una tarjeta muestra los dos próximos partidos o en vivo de cada club en cualquier competición, liga, copa o continental, uno cada 5 segundos, y cada partido de tus clubes lleva una estrella dorada. |
| **Clima** | Condiciones actuales para la misma ciudad (Open-Meteo, gratuito, sin clave). |
| **Tu muelle** | Las aplicaciones que elijas (YouTube, Netflix, Shahid, Jellyfin, un reproductor IPTV, cualquiera) en una fila abajo o en una columna al costado, y el resto en una cuadrícula. |
| **Botones del mando** | El botón de YouTube del mando de Chromecast sigue funcionando después de que el launcher original deje de estar. |
| **Protector de pantalla** | Un reloj fino que se desliza por la pantalla con la fecha hijrí, la próxima oración y un resplandor de color lento (sin quemado de pantalla). |
| **Indicador de VPN** | Indica tu aplicación de VPN (por ejemplo WireGuard) y la píldora de Wi-Fi muestra una cápsula verde "VPN" mientras el túnel está activo, y roja si se cayó. |
| **Actualización integrada** | La compilación `online` avisa de una versión nueva (comprobación diaria, se puede desactivar), la descarga del GitHub del proyecto cuando pulsas OK, comprueba su firma y Android te pide confirmación. La compilación `offline` no tiene red ni permiso de instalación. |
| **Dos compilaciones** | `online` (fútbol, clima) y `offline` (sin permiso INTERNET en absoluto). |
| **Pequeño y privado** | Unos 3 a 4 MB con las fuentes y 46 fondos de pantalla. Sin analítica, sin cuentas, sin anuncios. La compilación offline no puede llegar a la red. |

| Inglés | Árabe | Cuadrícula de aplicaciones |
|---|---|---|
| ![Pantalla de inicio en inglés](docs/screenshots/home-english.png) | ![Pantalla de inicio en árabe](docs/screenshots/home-arabic.png) | ![Cuadrícula de aplicaciones](docs/screenshots/app-grid.png) |

| Muelle lateral, inglés (derecha) | Muelle lateral, árabe (izquierda) |
|---|---|
| ![Muelle lateral en inglés](docs/screenshots/side-dock-english.png) | ![Muelle lateral en árabe](docs/screenshots/side-dock-arabic.png) |

| Configuración del launcher, inglés | Configuración del launcher, árabe |
|---|---|
| ![Configuración de cristal en inglés](docs/screenshots/settings-glass-english.png) | ![Configuración de cristal en árabe](docs/screenshots/settings-glass-arabic.png) |

### Inicio rápido

Necesitas un ordenador con Windows, macOS o Linux en la misma red Wi-Fi que el televisor, y unos 30 minutos.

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
5. Copia `config/config.example.json`, define tu ciudad y tus ligas ([docs/CONFIG.md](docs/CONFIG.md)) y envíalo:
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Conviértelo en la pantalla de inicio con `scripts/Set-TvhomeAsHome.ps1` (primero una simulación). Luego activa el botón de YouTube y el protector de pantalla. Consulta [INSTALL.md](docs/INSTALL.md).

> [!WARNING]
> **Nunca desactives el launcher original (`launcherx`) mientras `setupwraith` siga activo.** Google TV entonces recurre a su asistente de configuración como pantalla de inicio y puede entrar en bucle al arrancar. El script lo hace en el orden seguro; si lo haces a mano, sigue [INSTALL.md](docs/INSTALL.md) al pie de la letra. Rescate, si ocurre: [restablecimiento de fábrica con el botón de la parte trasera](docs/INSTALL.md#rescue).

<a id="build"></a>
### Compilar

Se necesitan JDK 17 y el SDK de Android (plataforma 34, build-tools 34).

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # fútbol + clima
./gradlew assembleOfflineRelease                             # sin red en absoluto
```

Los APK se generan en `launcher/app/build/outputs/apk/<flavor>/release/`. Se firman con tu clave de depuración local, lo que basta para instalarlos manualmente. Tu propia compilación no puede actualizar un APK de Release en su lugar (clave distinta): desinstala primero, o mantente con una sola fuente. Versiones: [docs/RELEASING.md](docs/RELEASING.md).

### Estructura del repositorio

```
launcher/           aplicación Android (Java), pruebas en app/src/test
config/             config.example.json y ejemplos listos para algunas ciudades
scripts/            ayudas en PowerShell: inventario, make-Home, kit de un solo uso, con una suite de pruebas con un televisor simulado
wallpapers/         fondos de pantalla generados e incluidos en el APK: homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), con sus generadores
docs/               guía de instalación, referencia de configuración, notas de diseño, la historia de la compilación, asistentes de IA, capturas
```

### Permisos y privacidad

| Permiso o componente | Compilación | Para qué sirve |
|---|---|---|
| `INTERNET` | solo online | Fútbol (marcador público de ESPN, y la API gratuita de TheSportsDB para las ligas egipcia, emiratí, catarí y marroquí), clima (Open-Meteo), las fuentes RSS que configures, la comprobación de actualizaciones (`api.github.com`: al pulsar y como máximo una vez al día) y la descarga de una actualización que pidas (`github.com`, `*.githubusercontent.com`). Solo HTTPS, tiempos cortos, tamaño limitado. Nada se instala solo. |
| `REQUEST_INSTALL_PACKAGES` | solo online | Entrega la actualización del launcher al instalador de Android, que pide confirmación cada vez. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | ambas | La píldora de Wi-Fi. |
| `REQUEST_DELETE_PACKAGES` | ambas | Permite que el menú de la baldosa pida al sistema desinstalar una aplicación; el propio sistema muestra su confirmación. |
| `ACCESS_FINE_LOCATION` | ambas | Android 10 y posteriores solo permiten a una aplicación leer el nombre de la red Wi-Fi con este permiso. Ningún código de la aplicación llama a una API de ubicación; la ciudad para los horarios de oración y el clima se escribe en la configuración. |
| Servicios de accesibilidad (`HomeKeyService`, `InputKeyService`) | ambas, opcionales | Hacen que los botones Home e Input del mando funcionen después de desactivar el launcher original. Solo ven las pulsaciones de teclas, no el contenido de las ventanas, y permanecen desactivados hasta que los actives. |
| Protector de pantalla (`ClockDream`) | ambas | Un daydream que eliges en Configuración. |

Sin analítica, sin cuentas, sin informes de fallos y sin configuración remota. La lista completa de lo que la aplicación y la instalación hacen en el televisor está en [SECURITY.md](SECURITY.md).

### Estado y límites

- Probado en **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) y **TCL Smart TV Pro G08** (Android 14), ver [Dispositivos probados](docs/TESTED_DEVICES.md). El modelo HD (`boreal`) debería comportarse igual, pero no se probó. Otros dispositivos Android TV: la aplicación funciona, pero los pasos para activarla como pantalla de inicio cambian.
- Horarios de oración: **19 métodos** (Umm al-Qura por defecto, egipcio, Golfo, Dubái, Catar, Kuwait, Jordania, Marruecos, Argelia, Túnez, Turquía, MWL, ISNA, Karachi, Francia, Rusia, Singapur, Malasia, Indonesia) y Asr estándar o hanafí, elegidos en el televisor o en la configuración; los primeros 14 se probaron contra api.aladhan.com. Un método todavía puede diferir unos minutos de un calendario nacional impreso; `prayer_adjust` desplaza cada hora.
- Los datos de fútbol vienen del marcador público de ESPN (Liga Profesional Saudí, las grandes ligas europeas, las Champions League de AFC y CAF, la Copa del Golfo) y, para las ligas **egipcia, emiratí, catarí y marroquí**, de la API gratuita de TheSportsDB: solo el próximo inicio, sin marcadores en vivo. Kuwait, Jordania, Túnez y Argelia todavía faltan.
- Los nombres de equipos en árabe cubren la liga saudí, las cinco grandes ligas europeas, y los clubes de la Champions League de la UEFA y de la AFC (156 equipos). Los equipos desconocidos se muestran en inglés. Añadir una liga es una edición de JSON: ver [CONTRIBUTING.md](CONTRIBUTING.md).

### Contribuir y soporte

- **¿Un error?** Abre un issue con el formulario de reporte de errores. Pide la versión de la aplicación, la compilación y el dispositivo, y te recuerda eliminar las direcciones IP y las claves.
- **¿Quieres ayudar?** [CONTRIBUTING.md](CONTRIBUTING.md) enumera lo más útil: nombres de equipos en árabe para más ligas, una fuente gratuita para las ligas árabes que faltan (y marcadores en vivo para ellas), y pruebas en otros dispositivos.
- **¿Un problema de seguridad?** Sigue [SECURITY.md](SECURITY.md) en lugar de abrir un issue público.

### Créditos y licencia

HomeLab Launcher es una bifurcación del launcher `tvhome` de [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), por eso el paquete Android sigue siendo `com.gathin.tvhome`. Fuentes: Outfit e IBM Plex Sans Arabic, ambas bajo la SIL Open Font License 1.1. Datos: marcador público de ESPN, Open-Meteo. Las opciones de muelle de cristal y de reloj de cristal se inspiraron en [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) de techgenius (Apache-2.0); gracias. Detalles en [NOTICE.md](NOTICE.md). El estilo de inicio *Scenes* se inspira en la pantalla de inicio de [couch-tv](https://github.com/Seagey/couch-tv) de Seagey (MIT); sus cinco imágenes de escena se usan con crédito, no se ha tomado ningún código.

Licencia MIT, ver [LICENSE](LICENSE).

---

## Versión en árabe

La versión en árabe completa está en [README.ar.md](README.ar.md).

</div>
