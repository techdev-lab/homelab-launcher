[English](README.md) · [Arabic](README.ar.md) · [Español](README.es.md) · [Français](README.fr.md)

<div align="center">

# HomeLab Launcher

**Un écran d'accueil pour Google TV, d'abord pensé pour l'arabe et respectueux de la vie privée, avec les horaires de prière, la date hégirienne et vos championnats de football.**

[![CI](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml/badge.svg)](https://github.com/techdev-lab/homelab-launcher/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/techdev-lab/homelab-launcher?label=APK)](https://github.com/techdev-lab/homelab-launcher/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Min SDK 26](https://img.shields.io/badge/min%20SDK-26-3DDC84?logo=android&logoColor=white)

**[⬇ Télécharger l'APK](https://github.com/techdev-lab/homelab-launcher/releases/latest)** · [Installation](docs/INSTALL.md) · [Configuration](docs/CONFIG.md) · [Sécurité](SECURITY.md) · [Contribuer](CONTRIBUTING.md)

![Écran d'accueil en anglais](docs/screenshots/home-english.png)

</div>

- **Horaires de prière et date hégirienne hors ligne**, avec choix de la ville sur la télévision.
- **16 langues :** anglais, arabe, catalan, allemand, espagnol, français, indonésien, polonais, portugais, russe, serbe (latin), thaï, turc, ourdou, chinois simplifié et chinois traditionnel.
- **Cartes football** pour vos championnats et clubs favoris (version online uniquement).
- **Quatre jeux de fonds d'écran :** HomeLab, Serene, Kids et Islamic.
- **Sans publicité ni compte**, sans outil de suivi.
- **Mise à jour depuis l'application** (version online).

Conçu et testé sur un Chromecast avec Google TV 4K (Android 14), un Xiaomi Mi TV (Android 11), un Xiaomi Mi TV Stick (Android 9) et un TCL Smart TV Pro (Android 14) : [ce qui a été vérifié](docs/TESTED_DEVICES.md). Ces vérifications ont été faites avec les versions 3.0.0 à 3.1.2. Android 8.0 ou plus récent est requis. Sans root. Sans compte. Les changements peuvent être annulés ; le dernier recours est une réinitialisation d'usine, qui efface la télévision.

[Comment il a été construit](docs/JOURNEY.md) · [Invites pour l'utiliser avec un assistant IA](docs/AI_ASSISTANT_PROMPTS.md)

J'ai construit cette application avec l'aide de l'IA, et je le précise par transparence.

L'écran d'accueil d'origine de Google TV est un mur de publicités et de recommandations, et il ne connaît rien aux horaires de prière ni aux championnats que suivent les gens d'ici. HomeLab Launcher le remplace par un écran d'accueil calme, au style verre, qui montre **l'essentiel d'un coup d'œil** puis s'efface : vos applications, la prochaine prière, la météo et le prochain match de votre championnat.

Il est conçu d'abord pour les foyers musulmans et arabophones, mais il n'est lié à aucun pays : vous choisissez la ville pour les horaires de prière et les championnats pour les cartes football.

## Nouveautés de 4.0

- **Mise à jour intégrée (version online) :** elle signale une nouvelle version, la télécharge depuis le GitHub du projet quand vous appuyez sur OK, contrôle sa signature, puis Android demande votre confirmation.
- **16 langues**, avec l'ourdou et l'indonésien.
- **Prière :** choix de la ville hors ligne (environ 200), méthode de calcul selon le pays et les quatre écoles sunnites pour l'Asr.
- **Carte Ramadan toute l'année**, nouveaux styles d'économiseur d'écran et cartes en direct de La Mecque et Médine (désactivées par défaut).
- **Fonds d'écran islamiques**, plus d'images dans les autres séries, paramètres repensés et traitement plus sûr de `config.json`.
- **4.0.2 :** les paramètres affichent le numéro de version ; des flèches en haut et en bas signalent les lignes masquées ; un écran que le système refuse d'ouvrir affiche un message au lieu de fermer le lanceur.
- **4.0.2 :** les applications sur un stockage USB adopté reviennent à l'accueil au montage du disque ; avec les chiffres latins, l'horloge garde une largeur fixe.
- **4.0.1 :** aucun changement fonctionnel ; publiée pour tester la mise à jour intégrée.

> **Depuis la 3.x, installez la 4.x à la main une fois.** Après la mise à jour, vérifiez le bouton YouTube de la télécommande : `adb install -r` désactive le service des boutons ; l'effet de la mise à jour intégrée sur celui-ci n'a pas été testé.

Historique complet : [CHANGELOG.md](CHANGELOG.md).

## Captures d'écran

| Arabe | Grille des applications |
|---|---|
| ![Écran d'accueil en arabe](docs/screenshots/home-arabic.png) | ![Grille des applications](docs/screenshots/app-grid.png) |

| Barre latérale, anglais (droite) | Barre latérale, arabe (gauche) |
|---|---|
| ![Barre latérale en anglais](docs/screenshots/side-dock-english.png) | ![Barre latérale en arabe](docs/screenshots/side-dock-arabic.png) |

| Paramètres du lanceur, anglais | Paramètres du lanceur, arabe |
|---|---|
| ![Paramètres en verre en anglais](docs/screenshots/settings-glass-english.png) | ![Paramètres en verre en arabe](docs/screenshots/settings-glass-arabic.png) |

| Sélecteur de ville, anglais | Réglages des fonds, anglais |
|---|---|
| ![Sélecteur de ville en anglais](docs/screenshots/city-picker-english.png) | ![Réglages des fonds en anglais](docs/screenshots/settings-wallpapers-english.png) |

| Réglages des fonds, arabe | Réglages de prière, arabe |
|---|---|
| ![Réglages des fonds en arabe](docs/screenshots/settings-wallpapers-arabic.png) | ![Réglages de prière en arabe](docs/screenshots/settings-prayer-arabic.png) |

## Téléchargement

| Fichier | Ce que c'est |
|---|---|
| `HomeLab-Launcher-<version>.apk` | **Celui que la plupart des gens veulent.** Tout : horaires de prière, date hégirienne, météo, cartes football, clubs favoris, les quatre jeux de fonds d'écran. |
| `HomeLab-Launcher-<version>-offline.apk` | La même chose sans aucun accès réseau (ni météo, ni football, ni mise à jour intégrée). Pour une télévision qui doit rester hors ligne. |
| `SHA256SUMS.txt` | Sommes de contrôle, pour vérifier que le téléchargement est intact. |

À télécharger depuis les [Versions](https://github.com/techdev-lab/homelab-launcher/releases/latest). Installez-le comme n'importe quelle application chargée manuellement : `adb install HomeLab-Launcher-<version>.apk`, ou copiez-le sur la télévision avec une application comme *Send files to TV* ou *Downloader* et ouvrez-le là-bas. Il s'installe **à côté** de l'écran d'accueil d'origine ; en faire l'écran d'accueil est une étape séparée et réversible ([INSTALL.md](docs/INSTALL.md)). Chaque version est compilée et signée par GitHub Actions à partir du code source du tag ([comment](docs/RELEASING.md)), vous n'avez donc pas à faire confiance à un fichier envoyé par une personne ou par un assistant IA.

## Ce qui fonctionne sans ordinateur

| Fonction | Après l'installation de l'APK | Comment |
|---|---|---|
| Écran d'accueil avec horloge, fonds d'écran, clubs favoris (version online) et réglages | Fonctionne | Ouvrez *HomeLab Launcher* depuis vos applications |
| Horaires de prière et météo de votre ville | Fonctionne | *Paramètres du lanceur > Prière et Ramadan > Ville* ; aucun fichier de configuration (météo : version online) |
| Cartes de championnats, date hégirienne dans l'en-tête (nécessite `"hijri_date": true` dans config.json), choix des applications de la barre, actualités | Demande un ordinateur une fois | Envoyez un fichier de configuration ([CONFIG.md](docs/CONFIG.md), exemples dans `config/examples`) |
| L'ouvrir avec le bouton Home (remplacer l'écran d'accueil de Google) | Demande un ordinateur une fois | `scripts/Set-TvhomeAsHome.ps1` ([INSTALL.md](docs/INSTALL.md) étape 5) |
| Bouton YouTube de la télécommande | Demande un ordinateur une fois | Une commande `adb` ([INSTALL.md](docs/INSTALL.md) étape 6) |
| Économiseur d'écran (horloge glissante avec la date hégirienne et la prochaine prière) | Demande un ordinateur une fois | Une commande `adb` : le menu de Google TV masque les autres économiseurs d'écran (étape 6) |

## Démarrage rapide

Il vous faut un ordinateur Windows, macOS ou Linux sur le même Wi-Fi que la télévision, et environ 30 minutes.

> [!WARNING]
> **Notez d'abord le mot de passe de votre Wi-Fi.** Faire de tvhome l'écran d'accueil peut faire oublier à la télévision un réseau enregistré.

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
5. Pour les cartes de championnats ou votre propre barre : copiez `config/config.example.json`, modifiez-le ([docs/CONFIG.md](docs/CONFIG.md)) et envoyez-le :
   ```bash
   adb push config.json /sdcard/Android/data/com.gathin.tvhome/files/config.json
   ```
6. Faites-en l'écran d'accueil avec `scripts/Set-TvhomeAsHome.ps1` (essai à blanc d'abord). Ensuite activez le bouton YouTube et l'économiseur d'écran. Voir [INSTALL.md](docs/INSTALL.md). Cette étape de l'écran d'accueil demande PowerShell : le script utilise des variables d'environnement Windows et l'étape n'a pas été vérifiée sur macOS ni sur Linux. Gardez la commande de retour arrière sous la main (le minuteur de sécurité sur la télévision peut ne pas s'exécuter si la liaison adb tombe) :
   ```powershell
   .\scripts\Set-TvhomeAsHome.ps1 -Alias livingroom -Rollback -ConfirmText "CONFIRM ROLLBACK livingroom"
   ```
7. Quand vous avez terminé, désactivez le **débogage sans fil** sur la télévision.

Pour le retirer, suivez [UNINSTALL.md](docs/UNINSTALL.md). **Ne désinstallez pas tvhome tant qu'il est la seule application d'accueil :** rendez d'abord l'accueil au lanceur d'origine.

> [!WARNING]
> **Ne désactivez jamais le lanceur d'origine (`launcherx`) tant que `setupwraith` est encore activé.** Google TV affiche alors son assistant de configuration comme écran d'accueil et peut tourner en boucle au démarrage. Le script procède dans le bon ordre ; si vous le faites à la main, suivez [INSTALL.md](docs/INSTALL.md) à la lettre. Récupération, si cela arrive : [réinitialisation d'usine avec le bouton à l'arrière](docs/INSTALL.md#rescue).

## Fonctions

**Prière et Ramadan**
- 19 méthodes de calcul (les 14 premières comparées à api.aladhan.com à moins de 2 minutes près), quatre écoles pour l'Asr et un réglage par heure, le tout calculé sur la télévision ([détails](docs/CONFIG.md)).
- Date hégirienne (Umm al-Qura), ajustable de deux jours au maximum selon l'observation de la lune.
- Carte Ramadan toute l'année : jours restants (estimés), compte à rebours de l'iftar et du suhoor, dix dernières nuits et Aïd. Alerte visuelle et silencieuse à chaque heure de prière.
- Les cartes de La Mecque et Médine ouvrent la page de la chaîne saoudienne Quran TV ou Sunnah TV dans l'application qui gère le lien.

**Football et météo (version online)**
- Une carte par groupe de championnats ; un match en direct d'abord, sinon le prochain dans les 7 jours.
- Jusqu'à 10 clubs favoris (version online uniquement) choisis avec la télécommande, avec une étoile dorée sur leurs matchs.
- Météo de la même ville (Open-Meteo, sans clé).

**Apparence et économiseur d'écran**
- Quatre jeux de fonds d'écran qui changent toutes les quelques minutes, ou six couleurs unies. Une installation neuve démarre sur **Serene** ; choisissez **Kids** pour la télévision des enfants.
- Accueil classique, Scenes ou OLED ; barre en bas ou sur le côté ; taille du texte, coins, horloge et chiffres.
- Économiseurs d'écran : horloge glissante classique, grand numérique, analogique, nuit du Haram, lanternes de Ramadan.

| Jeu | Images | Contenu |
|---|---|---|
| **HomeLab** | 12 | Baies de serveurs, une constellation de serveurs, un terminal, des circuits, une allée de centre de données, des anneaux réseau, une puce, des fibres optiques |
| **Serene** | 16 | Seize scènes calmes : crépuscule, crêtes dans la brume, eau calme, dunes, ciel étoilé, aurore boréale, mer à l'aube... rien de personnel |
| **Kids** | 12 | Une fusée dans l'espace, sous la mer, un château arc-en-ciel, des dinosaures sympathiques, des ballons, un jardin de nuit, un train jouet, des cerfs-volants, des papillons, des montgolfières, un village enneigé, une forêt de champignons |
| **Islamic** | 6 | La Grande Mosquée et la Kaaba, la mosquée du Prophète, une nuit de Ramadan avec des lanternes, des carreaux étoilés, un croissant dans le désert, une arche illuminée. Sans personnes et sans écriture |

**Écran et télécommande**
- Réglages sur la télévision (maintenez OK sur le bouton Paramètres) : masquer des applications, ignorer une touche, activer ou désactiver les cartes.
- Appui long sur OK sur une tuile pour ouvrir ou désinstaller une application.
- Le bouton YouTube de la télécommande Chromecast continue de fonctionner sans le lanceur d'origine.
- Une capsule VPN verte ou rouge pour l'application VPN indiquée dans la configuration.
- L'arabe et l'ourdou s'écrivent de droite à gauche. En arabe, les noms d'applications, de championnats et d'équipes connues sont aussi en arabe ; dans les autres langues que l'anglais, ces noms restent en anglais.

## Autorisations et confidentialité

| Autorisation ou composant | Version | À quoi elle sert |
|---|---|---|
| `INTERNET` | online uniquement | Football (tableau des scores public d'ESPN, et l'API gratuite de TheSportsDB pour les championnats égyptien, émirien, qatari et marocain), météo (Open-Meteo, qui reçoit les coordonnées de la ville), les flux RSS que vous configurez, la vérification des mises à jour (`api.github.com` : à la demande, et au plus une fois par jour, activée par défaut) et le téléchargement d'une mise à jour demandée (`github.com`, `*.githubusercontent.com`). HTTPS uniquement, délais courts, taille limitée. Rien ne s'installe tout seul. |
| `REQUEST_INSTALL_PACKAGES` | online uniquement | Remet la mise à jour du lanceur à l'installateur Android, qui demande confirmation à chaque fois. |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | les deux | La pastille Wi-Fi. |
| `REQUEST_DELETE_PACKAGES` | les deux | Permet au menu des tuiles de demander au système de désinstaller une application ; c'est le système qui affiche sa propre confirmation. |
| `ACCESS_FINE_LOCATION` | les deux | Android 10 et versions ultérieures ne permettent de lire le nom du réseau Wi-Fi qu'avec cette autorisation. Aucun code de l'application n'appelle une API de localisation ; la ville se choisit sur la télévision ou se saisit dans la configuration. |
| Services d'accessibilité (`HomeKeyService`, `InputKeyService`) | les deux, sur option | Font fonctionner les boutons Home et Input de la télécommande après la désactivation du lanceur d'origine. Ils ne voient que les événements de touches, pas le contenu des fenêtres, et restent désactivés tant que vous ne les activez pas. |
| Économiseur d'écran (`ClockDream`) | les deux | Un daydream que vous choisissez dans les Paramètres. |

Pas d'outil de suivi, pas de comptes, pas de rapport de plantage, pas de configuration à distance. La liste complète de ce que l'application et l'installation font à la télévision se trouve dans [SECURITY.md](SECURITY.md).

## Limites

- Testé sur **Chromecast with Google TV 4K** (`sabrina`, Android 14), **Xiaomi Mi TV MOOR2** (Android 11), **Xiaomi Mi TV Stick** (Android 9) et **TCL Smart TV Pro G08** (Android 14), voir [Appareils testés](docs/TESTED_DEVICES.md). Le modèle HD (`boreal`) devrait se comporter de la même façon, mais n'a pas été testé. Sur d'autres Android TV, l'application fonctionne, mais les étapes pour en faire l'écran d'accueil diffèrent.
- Une heure de prière peut différer de quelques minutes d'un calendrier imprimé ; `prayer_adjust` la décale. Les cinq dernières méthodes ne sont pas encore comparées à api.aladhan.com.
- Les championnats égyptien, émirien, qatari et marocain n'affichent que le prochain match, sans score en direct. Koweït, Jordanie, Tunisie et Algérie manquent encore.
- Les équipes inconnues s'affichent en anglais. Ajouter un championnat se fait par une modification JSON : voir [CONTRIBUTING.md](CONTRIBUTING.md).

<a id="build"></a>

## Compilation

Il faut JDK 17 et le SDK Android (plateforme 34, build-tools 34).

```bash
cd launcher
./gradlew testOnlineReleaseUnitTest assembleOnlineRelease   # football + météo
./gradlew assembleOfflineRelease                             # aucun réseau du tout
```

Les APK sont générés dans `launcher/app/build/outputs/apk/<flavor>/release/`. Ils sont signés avec votre clé de débogage locale, ce qui suffit pour un chargement manuel. Votre propre compilation ne peut pas mettre à jour sur place un APK Release (clé différente) : désinstallez d'abord, ou gardez une seule source. Versions : [docs/RELEASING.md](docs/RELEASING.md).

```
launcher/           application Android (Java), tests dans app/src/test
config/             config.example.json et exemples prêts pour quelques villes
scripts/            utilitaires PowerShell : inventaire, make-Home, kit one-shot, avec une suite de tests sur une fausse télévision
wallpapers/         fonds d'écran générés et intégrés à l'APK : homelab/ (12), serene/ (16), kids/ (12), islamic/ (6), avec leurs générateurs
docs/               guide d'installation, référence de configuration, notes de conception, l'histoire du projet, invites pour l'IA, captures d'écran
```

## Contribuer

- **Un bug ?** Ouvrez un signalement avec le formulaire de rapport de bug. Il demande la version de l'application, la compilation et l'appareil, et vous rappelle de retirer les adresses IP et les clés.
- **Envie d'aider ?** [CONTRIBUTING.md](CONTRIBUTING.md) indique ce qui est le plus utile : des noms d'équipes en arabe pour davantage de championnats, une source gratuite pour les championnats arabes qui manquent (et leurs scores en direct), et des tests sur d'autres appareils.
- **Un problème de sécurité ?** Suivez [SECURITY.md](SECURITY.md) au lieu d'ouvrir un signalement public.

## Crédits et licence

HomeLab Launcher est une bifurcation du lanceur `tvhome` de [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (MIT), c'est pourquoi le paquet Android reste `com.gathin.tvhome`. Polices : Outfit et IBM Plex Sans Arabic, toutes deux sous SIL Open Font License 1.1. Données : tableau des scores public d'ESPN, [TheSportsDB](https://www.thesportsdb.com), Open-Meteo. Les options de barre en verre et d'horloge en verre s'inspirent de [tvOS Launcher](https://github.com/techgenius1/tvOS-Launcher) de techgenius (Apache-2.0) ; merci. Détails dans [NOTICE.md](NOTICE.md). Le style d'accueil *Scenes* s'inspire de l'écran d'accueil de [couch-tv](https://github.com/Seagey/couch-tv) de Seagey (MIT) ; ses cinq images de scène sont utilisées avec mention, aucun code n'a été repris.

Licence MIT, voir [LICENSE](LICENSE).
