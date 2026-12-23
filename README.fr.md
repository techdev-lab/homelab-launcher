[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher

**Un écran d'accueil pour Google TV, d'abord pensé pour l'arabe et respectueux de la vie privée, avec les horaires de prière, la date hégirienne et vos championnats de football.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

### [Français](#français) · [English](README.md)

**[⬇ Télécharger l'APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Installation](docs/INSTALL.md) · [Configuration](docs/CONFIG.md) · [Sécurité](SECURITY.md) · [Contribuer](CONTRIBUTING.md)

![Écran d'accueil en arabe](docs/screenshots/home-arabic.png)

</div>

---

## Français

Conçu et testé sur un Chromecast avec Google TV 4K (Android 14), un Xiaomi Mi TV (Android 11), un Xiaomi Mi TV Stick (Android 9) et un TCL Smart TV Pro (Android 14) : [ce qui a été vérifié](docs/TESTED_DEVICES.md). Sans root. Sans compte. Entièrement réversible.

[Comment il a été construit](docs/JOURNEY.md) · [Utiliser avec un assistant IA](docs/AI_ASSISTANT_PROMPTS.md)

J'ai construit cette application avec l'aide de l'IA, et je le précise par transparence.

### Pourquoi

L'écran d'accueil d'origine de Google TV est un mur de publicités et de recommandations, il parle anglais à un foyer arabophone, et il ne connaît rien aux horaires de prière ni aux championnats que suivent les gens d'ici. HomeLab Launcher le remplace par un écran d'accueil calme, au style verre, qui montre **l'essentiel d'un coup d'œil** puis s'efface : vos applications, la prochaine prière, la météo et le prochain match de votre championnat.

Il est conçu d'abord pour les foyers musulmans et arabophones, mais il n'est lié à aucun pays : vous choisissez la ville pour les horaires de prière et les championnats pour les cartes football.

**Une application, quatre styles.** Le même APK contient quatre jeux de fonds d'écran, à choisir avec la télécommande dans *Paramètres du lanceur > Fonds d'écran*, ainsi que six couleurs unies :

| Style | Pour | Fonds d'écran |
|---|---|---|
| **HomeLab** | Passionnés de home lab et de technologie | Baies de serveurs, une constellation de grappe, un terminal, des circuits, une allée de centre de données, des anneaux réseau, une puce, des fibres optiques |
| **Serene** | Tous les foyers : la télévision de vos parents, une chambre d'amis, une salle d'attente | Seize scènes calmes : crépuscule, crêtes dans la brume, eau calme, dunes, ciel étoilé, aurore boréale, mer à l'aube... rien de personnel |
| **Kids** | Une télévision pour enfants | Une fusée dans l'espace, sous la mer, un château arc-en-ciel, des dinosaures sympathiques, des ballons, un jardin de nuit, un train jouet, des cerfs-volants, des papillons, des montgolfières, un village enneigé, une forêt de champignons |
| **Islamic** | Une ambiance religieuse et apaisante | La Grande Mosquée et la Kaaba, la mosquée du Prophète, une nuit de Ramadan avec des lanternes, des carreaux étoilés, un croissant dans le désert, une arche illuminée. Sans personnes et sans écriture |
| **Couleur unie** | Qui ne veut pas d'image | Noir, bleu marine, sarcelle, vert forêt, bordeaux ou graphite |

Une installation neuve démarre sur **Serene**. Vous avez un Google TV pour les enfants ? Choisissez **Kids**, désactivez les cartes football, et c'est prêt.

### Nouveautés de 4.0

- **Les mises à jour sont simples :** la version online signale une nouvelle version, la télécharge depuis le GitHub du projet quand vous appuyez sur OK, contrôle sa signature, puis Android demande votre confirmation. Depuis la 3.x, installez la 4.0 à la main une fois.
- **16 langues**, avec l'ourdou et l'indonésien (l'hébreu n'est plus inclus).
- **Prière :** choix de la ville hors ligne (environ 200), méthode de calcul selon le pays et les quatre écoles sunnites pour l'Asr.
- **Carte Ramadan toute l'année :** jours restants, jour du mois et Aïd.
- **Cartes en direct de La Mecque et Médine** (désactivées par défaut).
- **Styles d'écran de veille :** grand numérique, analogique, nuit du Haram et lanternes de Ramadan.
- **Fonds d'écran islamiques** et plus d'images dans les autres séries.
- **Paramètres du lanceur repensés** et traitement plus sûr de `config.json`.

### Nouveautés de 3.1 et 3.2

- **Menu des tuiles (3.2) :** appuyez longuement sur OK (ou sur Menu) sur une tuile d'application pour ouvrir une courte liste : **Ouvrir** ou **Désinstaller**. Un appui bref lance toujours l'application. Désinstaller passe la main à la boîte de confirmation d'Android elle-même, et le lanceur ainsi que les applications système non modifiées ne sont pas proposés.
- **Rechercher les mises à jour (3.1.2) :** une nouvelle pastille dans *Paramètres du lanceur* interroge GitHub pour connaître la dernière version et vous indique si la vôtre est plus ancienne. Rien ne se télécharge ni ne s'installe tout seul, et la version hors ligne ouvre simplement la page des versions.
- **Les réglages s'appliquent quand vous quittez avec Home (3.1.1) :** nombre d'applications par rangée, taille du texte, barre latérale, coins, chiffres et styles s'affichent tout de suite, et plus seulement après Retour.
- **Style scènes (3.1.0, désactivé par défaut) :** une scène plein écran avec une grande horloge, cinq scènes qui défilent (ou suivent le soleil), à choisir dans *Paramètres du lanceur > Apparence de l'accueil*. Il existe aussi un style **OLED** noir uni.
- **Plus léger sur les petites télévisions (3.1.0) :** l'APK est beaucoup plus petit (les fonds d'écran sont désormais en WebP), et un téléviseur peu doté en mémoire démarre avec les effets animés désactivés.
- **Le compte à rebours de la prière correspond à l'écran (3.1.1) :** la carte n'affiche plus une minute de trop par rapport aux deux heures à côté.

### Nouveautés de 3.0

La plus grande version depuis la bifurcation. Chaque nouvelle option reprend par défaut l'apparence de 2.9, donc une mise à jour ne change rien tant que vous ne choisissez pas.

- **Ramadan et prière :** pendant le Ramadan, une carte affiche un compte à rebours jusqu'à l'**iftar** et jusqu'à la fin du **suhoor** ; pendant quelques minutes après chaque heure de prière, la carte de prière indique que l'heure est venue (sans son) ; et la **date hégirienne** peut être décalée de deux jours au maximum pour les pays qui suivent l'observation de la lune.
- **Une barre latérale :** placez vos applications favorites dans une colonne à l'extrémité du côté de lecture, à **droite** sur l'écran anglais et à **gauche** sur l'écran arabe, avec les autres applications à côté. La rangée du bas de la 2.9 reste la valeur par défaut.
- **Plus de styles, tous réglables depuis la télévision :** barre en verre flottante ou plate, coins doux ou normaux, une horloge en verre, des **chiffres arabo-indiens** dans les deux langues, et l'intensité du voile sur le fond d'écran.
- **Masquer des applications** de la grille, **ignorer une touche de la télécommande** pressée par erreur, et des matchs et une météo qui reviennent vite après un démarrage sans réseau.
- **Un écran de réglages plus calme, et un interrupteur pour les téléviseurs qui bégaient sur les touches maintenues :** les Paramètres du lanceur sont quatre sections en verre avec aperçus, et *Touches de la télécommande* (Activé ou Désactivé) permet à un téléviseur qui ne change le volume que d'un cran par pression de répéter normalement quand on maintient Volume.
- **L'arabe pour tout sur GitHub :** le guide d'installation, le guide de configuration, les notes de sécurité, le journal des modifications et les notes de version existent désormais aussi en arabe, et la fiche du store également.

### 2.9

- **Méthodes de calcul de la prière :** 14 méthodes et l'Asr hanafite, à choisir sur la télévision ; et les **championnats égyptien, émirien, qatari et marocain** (prochain coup d'envoi).
- **Vos clubs se voient :** une étoile dorée sur chaque match de vos clubs favoris, et les deux prochains matchs de chaque club, si bien que le match d'Al Hilal en Ligue des champions d'Asie apparaît à côté de celui du championnat.
- **Taille du texte** sur la télévision : petite, moyenne ou grande (5, 4 ou 3 cartes ; les autres tournent à la dernière place).
- Une ligne d'heure de coup d'envoi courte, qui n'est plus coupée ni inversée en arabe, et une nouvelle police, **IBM Plex Sans Arabic**.
- Les cartes de modules et le mode Déplacer, qui ne fonctionnaient jamais avec la télécommande, ont disparu.

### 2.8

- **Tout depuis la télévision, sans ordinateur** (maintenez OK sur le bouton Paramètres > *Paramètres du lanceur*) : la langue (langue de la télévision ou l'une des 16 : anglais, arabe, catalan, allemand, espagnol, français, indonésien, polonais, portugais, russe, serbe latin, thaï, turc, ourdou, chinois simplifié et traditionnel), les fonds d'écran (HomeLab, Serene, **Kids**, **Islamic** ou une couleur unie), **quelles cartes s'affichent** (horaires de prière, météo, football, vos clubs : chacune activée ou désactivée), et le **mouvement** (calme, animé ou désactivé).
- **Les cartes répondent à la télécommande :** depuis les applications, appuyez vers le haut pour les atteindre. OK sur la carte des clubs passe au club suivant ; OK sur les autres ouvre les paramètres.
- **Un APK prêt à télécharger** depuis les [Versions](https://github.com/techdev-lab/homelab-launcher/releases/latest) (2.7), et les **clubs favoris** (2.6) : jusqu'à 10 clubs, le prochain match ou le match en direct de chacun, dans n'importe quelle compétition.

Historique complet : [CHANGELOG.md](CHANGELOG.md).

### Téléchargement

| Fichier | Ce que c'est |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **Celui que la plupart des gens veulent.** Tout : horaires de prière, date hégirienne, météo, cartes football, clubs favoris, les quatre jeux de fonds d'écran. |
| `HomeLab-Launcher-<version>-offline.apk` | La même chose sans aucun accès réseau (ni météo ni football). Pour une télévision qui doit rester hors ligne. |
| `SHA256SUMS.txt` | Sommes de contrôle, pour vérifier que le téléchargement est intact. |

Installez-le comme n'importe quelle application chargée manuellement : `adb install HomeLab-Launcher-<version>.apk`, ou copiez-le sur la télévision avec une application comme *Send files to TV* ou *Downloader* et ouvrez-le là-bas. Il s'installe **à côté** de l'écran d'accueil d'origine ; en faire l'écran d'accueil est une étape séparée et réversible ([INSTALL.md](docs/INSTALL.md)). Chaque version est compilée et signée par GitHub Actions à partir du code étiqueté ([comment](docs/RELEASING.md)), vous n'avez donc pas à faire confiance à un fichier envoyé par une personne ou par un assistant IA.

**Ce qui fonctionne juste après l'installation, et ce qui demande un ordinateur une fois.** Google TV réserve trois éléments à ses propres applications, il faut donc une étape avec un ordinateur et `adb` (tout est dans [INSTALL.md](docs/INSTALL.md), et tout est réversible) :

| Fonction | Après l'installation de l'APK | Comment |
|---|---|---|
| Écran d'accueil avec horloge, date hégirienne, horaires de prière, météo, football, clubs, fonds d'écran et tous les réglages | Fonctionne : ouvrez *HomeLab Launcher* depuis vos applications | Rien à faire |
| Votre ville pour les horaires de prière et la météo | Demande un fichier de configuration | Copiez un exemple depuis `config/examples`, puis envoyez-le une fois ([CONFIG.md](docs/CONFIG.md)) |
| L'ouvrir avec le bouton Home (remplacer l'écran d'accueil de Google) | Demande un ordinateur une fois | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) étape 5) |
| Bouton YouTube de la télécommande | Demande un ordinateur une fois | Une commande `adb` ([INSTALL.md](docs/INSTALL.md) étape 6) |
| Économiseur d'écran (horloge glissante avec la date hégirienne et la prochaine prière) | Demande un ordinateur une fois | Une commande `adb` : le menu de Google TV masque les autres économiseurs d'écran (étape 6) |

### Ce que vous obtenez

| | |
|---|---|
| **Arabe et anglais de bout en bout** | Suit la langue de la télévision, ou sa propre langue : choisissez-la dans *Paramètres du lanceur*. En arabe, tout l'écran est en arabe, de droite à gauche, y compris les noms d'applications, de championnats et 156 noms d'équipes, et l'économiseur d'écran suit la même langue. En anglais, tout est en anglais. Toutes les chaînes du lanceur sont aussi traduites en catalan, allemand, espagnol, français, indonésien, polonais, portugais, russe, serbe latin, thaï, turc, ourdou (de droite à gauche) et chinois simplifié et traditionnel (les noms d'applications, de championnats et d'équipes restent en anglais). |
| **Horaires de prière, hors ligne** | 19 méthodes de calcul (Umm al-Qura par défaut, égyptienne, Golfe, Dubaï, Qatar, Koweït, Jordanie, Maroc, Algérie, Tunisie, Turquie, Ligue islamique mondiale, ISNA, Karachi, France, Russie, Singapour, Malaisie, Indonésie) et Asr standard ou hanafite, à choisir sur la télévision. Calculées sur la télévision à partir des coordonnées que vous définissez : sans réseau et sans recherche de position. Les 14 premières ont été comparées à api.aladhan.com à moins de 2 minutes près ; les cinq dernières utilisent leurs angles publiés et n'ont pas encore été comparées ; `prayer_adjust` décale une heure de quelques minutes si votre calendrier imprimé diffère. |
| **Sélecteur de ville, hors ligne** | Environ 200 villes par région, à choisir avec la télécommande dans *Paramètres du lanceur > Prière et Ramadan*. Le choix est conservé lors des envois de configuration, jusqu'à ce que `config.json` indique un autre lieu. Les heures suivent l'horloge et le fuseau horaire de la ville choisie. |
| **Date hégirienne** | Calendrier Umm al-Qura de l'ICU de la plateforme, à côté de la date grégorienne, avec un ajustement de deux jours au maximum pour les pays qui suivent l'observation de la lune. |
| **Ramadan** | Jours restants avant le Ramadan toute l'année (estimés), puis le jour, le temps restant jusqu'à l'iftar ou jusqu'à la fin du suhoor, les dix dernières nuits et les jours restants avant l'Aïd al-Fitr (estimés). Le début se choisit sur la télévision, à deux jours près. Silencieux. Une alerte visuelle à chaque heure de prière. |
| **Styles d'économiseur d'écran** | Classique, grande numérique, cadran à aiguilles, nuit au Haram (La Mecque ou Médine) ou lanternes du Ramadan, trois couleurs, changement facultatif toutes les 10 minutes et aperçu, dans *Paramètres du lanceur > Économiseur d'écran*. |
| **Carte Ramadan** | Visible toute l'année tant qu'elle est activée : jours restants (estimés), le jour ou l'Aïd. Les heures d'iftar et de suhoor demandent un lieu de prière. |
| **La Mecque et Médine en direct** | Deux cartes facultatives (un interrupteur, désactivé par défaut) qui ouvrent la page en direct de la chaîne saoudienne Quran TV ou de la chaîne saoudienne Sunnah TV dans l'application qui gère le lien. Pas de lecteur et pas de nouvelle permission. |
| **Cartes football** | Une carte par groupe de championnats, côte à côte, par exemple le Championnat saoudien (Saudi Pro League) et « les grands championnats européens ». Un match en direct d'abord, sinon le prochain coup d'envoi dans les 7 jours. Les championnats **égyptien, émirien, qatari et marocain** fonctionnent aussi (prochain coup d'envoi, sans score en direct). Les matchs de vos clubs favoris portent une étoile dorée. |
| **Fonds d'écran** | Quatre jeux intégrés, **HomeLab**, **Serene**, **Kids** et **Islamic**, qui changent toutes les quelques minutes, ou une couleur unie ; à choisir sur la télévision. Vos propres images fonctionnent toujours via la configuration. |
| **Réglages sur la télévision** | Maintenez OK sur le bouton Paramètres : langue, applications par rangée, fonds d'écran et leur atténuation, cartes affichées, taille du texte, position de la barre, style de la barre et de l'horloge, chiffres, méthode de prière et Asr, alerte de prière, date hégirienne, clubs favoris, applications masquées, mouvement, et *Rechercher les mises à jour*, qui interroge GitHub pour une version plus récente (version en ligne ; rien ne s'installe tout seul). Aucun ordinateur nécessaire. |
| **Clubs favoris** | Choisissez jusqu'à 10 clubs avec la télécommande (Al Hilal, Al Nassr, Man City...). Une carte affiche les deux prochains matchs ou le match en direct de chaque club, dans n'importe quelle compétition, championnat, coupe ou continentale, un toutes les 5 secondes, et chaque match de vos clubs reçoit une étoile dorée. |
| **Météo** | Conditions actuelles pour la même ville (Open-Meteo, gratuit, sans clé). |
| **Votre barre** | Les applications de votre choix (YouTube, Netflix, Shahid, Jellyfin, un lecteur IPTV, n'importe quoi) dans une rangée en bas ou une colonne sur le côté, le reste dans une grille. |
| **Touches de la télécommande** | Le bouton YouTube de la télécommande Chromecast continue de fonctionner après la disparition du lanceur d'origine. |
| **Économiseur d'écran** | Une horloge fine qui glisse sur l'écran avec la date hégirienne, la prochaine prière et une lueur de couleur lente (pas de rémanence sur l'écran). |
| **Indicateur VPN** | Indiquez votre application VPN (par exemple WireGuard) et la pastille Wi-Fi affiche une capsule verte « VPN » tant que le tunnel est actif, rouge s'il est tombé. |
| **Mise à jour intégrée** | La version `online` signale une nouvelle version (vérification quotidienne, désactivable), la télécharge depuis le GitHub du projet quand vous appuyez sur OK, contrôle sa signature, puis Android demande votre confirmation. La version `offline` n'a ni réseau ni autorisation d'installation. |
| **Deux versions** | `online` (football, météo) et `offline` (aucune autorisation INTERNET du tout). |
| **Léger et privé** | Environ 3 à 4 Mo avec les polices et 46 fonds d'écran. Pas d'analyse, pas de comptes, pas de publicité. La version offline ne peut pas atteindre le réseau. |

| Anglais | Arabe | Grille des applications |
|---|---|---|
| ![Écran d'accueil en anglais](docs/screenshots/home-english.png) | ![Écran d'accueil en arabe](docs/screenshots/home-arabic.png) | ![Grille des applications](docs/screenshots/app-grid.png) |

| Barre latérale, anglais (droite) | Barre latérale, arabe (gauche) |
|---|---|
| ![Barre latérale en anglais](docs/screenshots/side-dock-english.png) | ![Barre latérale en arabe](docs/screenshots/side-dock-arabic.png) |

| Paramètres du lanceur, anglais | Paramètres du lanceur, arabe |
|---|---|
| ![Paramètres en verre en anglais](docs/screenshots/settings-glass-english.png) | ![Paramètres en verre en arabe](docs/screenshots/settings-glass-arabic.png) |

### Démarrage rapide

Il vous faut un ordinateur Windows, macOS ou Linux sur le même Wi-Fi que la télévision, et environ 30 minutes.

1. **Lisez [docs/INSTALL.md](docs/INSTALL.md) une fois, d'un bout à l'autre.** Il indique l'ordre exact et le seul piège qui peut faire entrer la télévision dans une boucle de démarrage.
2. Installez les [platform-tools Android](https://developer.android.com/tools/releases/platform-tools) officiels (adb).
3. Sur la télévision : mettez le système à jour, activez les options pour développeurs et le **débogage sans fil**, puis appairez :
   ```bash
   adb pair <TV-IP>:<PAIR-PORT> <CODE>
   adb connect <TV-IP>:<PORT>
   ```
4. [Téléchargez l'APK](https://github.com/techdev-lab/homelab-launcher/releases/latest) (ou [compilez-le](#build)) et installez-le comme une application normale ; l'écran d'accueil d'origine reste en place :
   ```bash
   adb install HomeLab-Launcher-<version>.apk
   ```
5. Copiez `config/config.example.json`, définissez votre ville et vos championnats ([docs/CONFIG.md](docs/CONFIG.md)), puis envoyez-le :
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Faites-en l'écran d'accueil avec `scripts/Set-TvhomeAsHome.ps1` (essai à blanc d'abord). Ensuite activez le bouton YouTube et l'économiseur d'écran. Voir [INSTALL.md](docs/INSTALL.md).

> [!WARNING]
> **Ne désactivez jamais le lanceur d'origine (`launcherx`) tant que `setupwraith` est encore activé.** Google TV affiche alors son assistant de configuration comme écran d'accueil et peut tourner en boucle au démarrage. Le script procède dans le bon ordre ; si vous le faites à la main, suivez [INSTALL.md](docs/INSTALL.md) à la lettre. Récupération, si cela arrive : [réinitialisation d'usine avec le bouton à l'arrière](docs/INSTALL.md#rescue).

<a id="build"></a>
### Compilation

Il faut JDK 17 et le SDK Android (plateforme 34, build-tools 34).

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # football + météo
./gradlew assembleOfflineRelease                             # aucun réseau du tout
```

Les APK sont générés dans `launcher/app/build/outputs/apk/<flavor>/release/`. Ils sont signés avec votre clé de débogage locale, ce qui suffit pour un chargement manuel. Votre propre compilation ne peut pas mettre à jour sur place un APK Release (clé différente) : désinstallez d'abord, ou gardez une seule source. Versions : [docs/RELEASING.md](docs/RELEASING.md).

### Structure du dépôt

```
launcher/           application Android (Java), tests dans app/src/test
config/             config.example.json et exemples prêts pour quelques villes
scripts/            utilitaires PowerShell : inventaire, make-Home, kit one-shot, avec une suite de tests sur une fausse télévision
wallpapers/         fonds d'écran générés et intégrés à l'APK : homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), avec leurs générateurs
docs/               guide d'installation, référence de configuration, notes de conception, l'histoire de la compilation, assistants IA, captures d'écran
```

### Autorisations et confidentialité

| Autorisation ou composant | Version | À quoi elle sert |
|---|---|---|
| `INTERNET` | online uniquement | Football (tableau public d'ESPN, et l'API gratuite de TheSportsDB pour les championnats égyptien, émirien, qatari et marocain), météo (Open-Meteo), les flux RSS que vous configurez, la vérification des mises à jour (`api.github.com` : à la demande et au plus une fois par jour) et le téléchargement d'une mise à jour demandée (`github.com`, `*.githubusercontent.com`). HTTPS uniquement, délais courts, taille limitée. Rien ne s'installe tout seul. |
| `REQUEST_INSTALL_PACKAGES` | online uniquement | Remet la mise à jour du lanceur à l'installateur Android, qui demande confirmation à chaque fois. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | les deux | La pastille Wi-Fi. |
| `REQUEST_DELETE_PACKAGES` | les deux | Permet au menu des tuiles de demander au système de désinstaller une application ; c'est le système qui affiche sa propre confirmation. |
| `ACCESS_FINE_LOCATION` | les deux | Android 10 et versions ultérieures ne permettent de lire le nom du réseau Wi-Fi qu'avec cette autorisation. Aucun code de l'application n'appelle une API de localisation ; la ville pour les horaires de prière et la météo est saisie dans la configuration. |
| Services d'accessibilité (`HomeKeyService`, `InputKeyService`) | les deux, sur option | Font fonctionner les boutons Home et Input de la télécommande après la désactivation du lanceur d'origine. Ils ne voient que les événements de touches, pas le contenu des fenêtres, et restent désactivés tant que vous ne les activez pas. |
| Économiseur d'écran (`ClockDream`) | les deux | Un daydream que vous choisissez dans les Paramètres. |

Pas d'analyse, pas de comptes, pas de rapport de plantage, pas de configuration à distance. La liste complète de ce que l'application et l'installation font à la télévision se trouve dans [SECURITY.md](SECURITY.md).

### État et limites

- Testé sur **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) et **TCL Smart TV Pro G08** (Android 14), voir [Appareils testés](docs/TESTED_DEVICES.md). Le modèle HD (`boreal`) devrait se comporter de la même façon, mais il n'a pas été testé. Autres appareils Android TV : l'application fonctionne, mais les étapes pour en faire l'écran d'accueil diffèrent.
- Horaires de prière : **19 méthodes** (Umm al-Qura par défaut, égyptienne, Golfe, Dubaï, Qatar, Koweït, Jordanie, Maroc, Algérie, Tunisie, Turquie, MWL, ISNA, Karachi, France, Russie, Singapour, Malaisie, Indonésie) et Asr standard ou hanafite, à choisir sur la télévision ou dans la configuration ; les 14 premières ont été testées contre api.aladhan.com. Une méthode peut encore différer de quelques minutes d'un calendrier national imprimé ; `prayer_adjust` décale chaque heure.
- Les données football viennent du tableau public d'ESPN (Saudi Pro League, les grands championnats européens, les Ligues des champions AFC et CAF, la Gulf Cup) et, pour les championnats **égyptien, émirien, qatari et marocain**, de l'API gratuite de TheSportsDB : prochain coup d'envoi uniquement, sans scores en direct. Koweït, Jordanie, Tunisie et Algérie manquent encore.
- Les noms d'équipes en arabe couvrent le championnat saoudien, les cinq grands championnats européens, et les clubs de la Ligue des champions UEFA et AFC (156 équipes). Les équipes inconnues s'affichent en anglais. Ajouter un championnat se fait par une modification JSON : voir [CONTRIBUTING.md](CONTRIBUTING.md).

### Contribuer et assistance

- **Un bug ?** Ouvrez un signalement avec le formulaire de rapport de bug. Il demande la version de l'application, la compilation et l'appareil, et vous rappelle de retirer les adresses IP et les clés.
- **Envie d'aider ?** [CONTRIBUTING.md](CONTRIBUTING.md) indique ce qui est le plus utile : des noms d'équipes en arabe pour davantage de championnats, une source gratuite pour les championnats arabes qui manquent (et leurs scores en direct), et des tests sur d'autres appareils.
- **Un problème de sécurité ?** Suivez [SECURITY.md](SECURITY.md) au lieu d'ouvrir un signalement public.

### Crédits et licence

HomeLab Launcher est une bifurcation du lanceur `tvhome` de [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), c'est pourquoi le paquet Android reste `com.gathin.tvhome`. Polices : Outfit et IBM Plex Sans Arabic, toutes deux sous SIL Open Font License 1.1. Données : tableau public d'ESPN, Open-Meteo. Les options de barre en verre et d'horloge en verre s'inspirent de [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) de techgenius (Apache-2.0) ; merci. Détails dans [NOTICE.md](NOTICE.md). Le style d'accueil *Scenes* s'inspire de l'écran d'accueil de [couch-tv](https://github.com/Seagey/couch-tv) de Seagey (MIT) ; ses cinq images de scène sont utilisées avec mention, aucun code n'a été repris.

Licence MIT, voir [LICENSE](LICENSE).

---

## Version arabe

La version arabe complète se trouve dans [README.ar.md](README.ar.md).

</div>
