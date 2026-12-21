# Ruche Android — projet WebView (basé sur Ruche HTML)

## État réel — à lire en premier
**Ce projet n'a jamais été ouvert, compilé ni exécuté.** L'environnement dans lequel il a été
préparé n'a ni Android Studio, ni le SDK Android, ni Gradle, ni accès à Internet (nécessaire pour
télécharger les outils de compilation). Aucun fichier `.apk` n'est donc fourni : seul le **projet
source complet** l'est, prêt à être ouvert et compilé sur un ordinateur équipé de ces outils.
Je ne prétends à aucun moment que ce code a été vérifié par une compilation réelle — seulement
relu avec attention.

## Les trois versions du jeu (ne pas les confondre)
- **Ruche Godot** (`Ruche_Prototype_0_3.zip`) : la version principale, en GDScript, avec sa propre
  logique de jeu, sa propre sauvegarde (`user://save.json`), son propre rendu. C'est elle qui sera
  un jour exportée directement en APK par Godot (feuille de route v0.5).
- **Ruche HTML** (`ruche.html`, artefact publié) : un jumeau du jeu en HTML/CSS/JS, pensé pour
  tourner dans un navigateur, avec sa propre sauvegarde (`localStorage`).
- **Ruche Android** (ce dossier) : une **coquille native Android** qui n'ajoute aucune logique de
  jeu. Elle affiche simplement `app/src/main/assets/www/ruche.html` (copie exacte de la version
  HTML) dans une WebView plein écran. Toute la logique du jeu reste dans ce fichier HTML.

Conséquence pratique : si vous modifiez le gameplay, modifiez `ruche.html` puis remplacez le
fichier dans `app/src/main/assets/www/`. Le code Java (`MainActivity.java`) n'a pas besoin de
changer pour un simple ajustement de gameplay — uniquement si vous voulez changer le comportement
natif (icône, orientation, bouton retour, etc.).

## Architecture du projet Android
```
RucheAndroid/
├── settings.gradle, build.gradle, gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle                 (applicationId com.ruche.android, minSdk 24, targetSdk 34)
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml      (portrait forcé, plein écran, pas de permission Internet)
        ├── java/com/ruche/android/MainActivity.java   (WebView, immersif, bouton retour)
        ├── assets/www/ruche.html    (copie exacte de la version HTML du jeu)
        └── res/
            ├── values/strings.xml   (nom de l'app : "Ruche")
            ├── values/styles.xml    (thème plein écran sans barre de titre)
            └── mipmap-*/ic_launcher*.png  (icône — voir note ci-dessous)
```

### Choix techniques et pourquoi
- **WebView native (Java), pas Cordova/Capacitor** : c'est la solution la plus simple et la plus
  légère pour un jeu déjà autonome en HTML/CSS/JS sans dépendance externe. Elle évite d'installer
  un framework tiers supplémentaire alors que `ruche.html` n'a besoin d'aucune API de plugin natif
  (pas de notifications, pas d'achats, pas de capteurs).
- **Aucune permission Internet** : le jeu ne charge aucune ressource externe (pas de police ni de
  script CDN), donc l'app fonctionne entièrement hors connexion dès l'installation.
- **`localStorage` conservé** : `setDomStorageEnabled(true)` est activé dans `MainActivity`, donc
  la sauvegarde du jeu (déjà écrite en JS) fonctionne telle quelle dans la WebView, sans rien
  réécrire.
- **Bouton retour Android** : il est intercepté et transmis au jeu en JavaScript (ferme un panneau
  ouvert, annule une sélection ou un déplacement en cours) avant de quitter l'application — pour
  éviter qu'un retour accidentel ferme le jeu en pleine partie.
- **Orientation verrouillée en portrait** et **plein écran immersif** (barre de statut et barre de
  navigation masquées, réapparaissent d'un balayage), conformément aux exigences.

### Icône — important
L'icône fournie (`ic_launcher*.png`, un hexagone brun avec une silhouette d'abeille simplifiée)
est un **placeholder généré automatiquement**, pas un choix artistique définitif : le vrai logo de
Ruche est encore en discussion (3 pistes à l'étude). Remplacez ces fichiers dès que l'identité
visuelle finale sera choisie.

## Pour compiler l'APK vous-même
1. Installez **Android Studio** (il embarque le SDK Android et Gradle).
2. Ouvrez le dossier `RucheAndroid/` avec « Open an existing project ». Android Studio régénère
   automatiquement le wrapper Gradle manquant (`gradlew`, `gradle-wrapper.jar`) lors de la
   synchronisation — c'est normal, ce binaire ne peut pas être fourni sans accès Internet.
3. Laissez Gradle synchroniser (il télécharge les dépendances `androidx.appcompat` et
   `androidx.activity`, listées dans `app/build.gradle`).
4. Menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. L'APK généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk` — installable
   directement sur le Moto G24 (activer « Sources inconnues » si besoin).
6. Pour une version signée destinée au Play Store, utilisez **Build → Generate Signed Bundle / APK**
   avec un keystore (étape prévue à la feuille de route v0.5 du projet Godot, identique ici).

En ligne de commande (si Android Studio/SDK sont déjà installés et sur le PATH) :
```
cd RucheAndroid
gradle wrapper        # une seule fois, génère gradlew + gradle-wrapper.jar
./gradlew assembleDebug
```

## Compiler depuis un téléphone, sans rien installer (GitHub Actions)
Un fichier `.github/workflows/build-apk.yml` est inclus : il compile l'APK sur les serveurs de
GitHub (gratuits), sans toucher au téléphone. Il utilise directement la commande `gradle` (pas
`./gradlew`), donc l'absence du binaire `gradle-wrapper.jar` dans ce zip n'est pas un problème ici.

**Étapes, entièrement faisables depuis un navigateur mobile :**
1. Décompresser `RucheAndroid.zip` sur le téléphone (la plupart des gestionnaires de fichiers
   Android savent le faire nativement).
2. Sur github.com (se créer un compte gratuit si besoin), créer un **nouveau dépôt vide** (sans
   README), par exemple nommé `ruche-android`.
3. Dans ce dépôt, utiliser **Add file → Upload files**, et essayer de sélectionner le dossier
   `RucheAndroid` entier décompressé (beaucoup de navigateurs Android permettent de choisir un
   dossier complet dans le sélecteur de fichiers). Si la structure des sous-dossiers n'est pas
   conservée, recommencer dossier par dossier : on peut taper un chemin (ex. `app/src/main/java/
   com/ruche/android`) juste au-dessus de la zone de dépôt avant d'envoyer les fichiers de ce
   sous-dossier — GitHub crée les dossiers automatiquement.
4. Vérifier en particulier que `.github/workflows/build-apk.yml` est bien arrivé à cet emplacement
   exact (les dossiers commençant par un point sont parfois masqués par les gestionnaires de
   fichiers : si besoin, utiliser **Add file → Create new file**, taper tel quel le chemin
   `.github/workflows/build-apk.yml` dans le champ du nom, puis coller le contenu du fichier).
5. Aller dans l'onglet **Actions** du dépôt : la compilation démarre automatiquement après
   l'envoi des fichiers (ou lancer manuellement via **Run workflow** si elle ne démarre pas).
6. Attendre la coche verte (quelques minutes), ouvrir l'exécution terminée, et télécharger
   l'artefact **ruche-debug-apk** (c'est un .zip contenant l'APK).
7. Décompresser ce .zip sur le téléphone pour obtenir `app-debug.apk`, puis l'ouvrir pour
   l'installer (autoriser « sources inconnues » pour l'application utilisée si demandé).

Cet APK est un **APK de debug**, suffisant pour tester sur le Moto G24, mais pas signé pour une
publication sur le Play Store (ceci reste une étape de la feuille de route v0.5).

## Fonctionnalités testées / non testées

**Vérifié ici (lecture de code, sans exécution)** :
- Cohérence du code Java (types, imports, API Android utilisées existent bien dans les versions
  ciblées minSdk 24 / targetSdk 34).
- Le HTML copié dans `assets/www/` est identique à la version qui fonctionne comme artefact publié.
- Aucune ressource externe requise par `ruche.html` (confirmé en relisant son code : aucune URL ni
  police distante).

**Non vérifié — à tester vous-même après compilation** :
- Compilation réelle (erreurs Gradle éventuelles, versions de dépendances).
- Rendu visuel réel sur écran Android (tailles de bouton, zones tactiles, aucun élément coupé).
- Comportement du bouton retour en situation réelle de jeu.
- Persistance de la sauvegarde (`localStorage`) après fermeture complète de l'app, et non simple
  mise en arrière-plan.
- Performances et consommation mémoire sur un Moto G24 réel.
- Affichage correct sur différentes tailles/résolutions d'écran Android (un seul appareil cible
  a été pris en compte dans la conception, pas testé sur plusieurs).
