# Origine et modifications — 2026-12-11

Projet indépendant : Les Gardiens des Abysses, 0.1.0-alpha.1.
Base : Shattered Pixel Dungeon v4.0.3, commit `0fbf411d7e785c4cd99e2459d5361e2c534d65f6`.
Dépôt : https://github.com/00-Evan/shattered-pixel-dungeon

Pixel Dungeon : Oleg Dolya (Watabou), 2012–2015. Shattered Pixel Dungeon : Evan Debenham, 2014–2026. Les crédits et les fichiers de licence originaux sont conservés sans suppression. Ce projet dérivé n'est pas une version officielle et ne bénéficie d'aucune approbation du mainteneur amont.

Licence du code : GPLv3 ou ultérieure selon les en-têtes originaux. Les nouveaux fichiers de code et éléments graphiques de ce paquet sont proposés sous GPL-3.0-or-later. Conserver `LICENSE.txt` d'origine. Le statut individuel de chaque ressource tierce (polices, musique, graphismes) reste à inventorier avant diffusion publique ; ne pas supposer que toutes ont exactement les mêmes conditions.

Modifications : `build.gradle` (nom, identifiant, version), `android/src/main/AndroidManifest.xml` (icône), `android/src/main/res/drawable/abyss_launcher.xml` (nouvelle icône), `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/effects/BannerSprites.java` (titre distinct), `core/src/main/assets/interfaces/abyss_banners.png` (nouveau titre), `docs/abyss/generate_title.py` (source de génération du titre).

Le code des autres bannières, les traductions, le moteur, les crédits et les classes de sauvegarde sont conservés. Le français est sélectionnable dans les réglages et dépend initialement de la langue du système. Les boutons d'actualités/soutien de la base existent encore. Le build debug utilise les services de test amont ; ce n'est pas une garantie d'absence de réseau pour toutes les fonctionnalités. Ne pas utiliser assembleRelease ni publier avant remplacement des services amont et audit des ressources.

Pour chaque APK distribué, fournir le code source correspondant complet (y compris les scripts de compilation, ressources et licences) du commit exact, accessible aux destinataires, avec le hash SHA-256 de l'APK et les instructions de compilation. Cette archive de modifications seule n'est pas le code source complet du jeu.

## Alpha.2 — 2026-12-12
Nouveaux fichiers de code PlacementRules et contrôles Java sous GPL-3.0-or-later ; workflow et documentation de développement. Aucun retrait de crédit. Le fork est public ; l'archive overlay seule ne constitue toujours pas le code source complet correspondant à un APK.

## Alpha.3 — 2026-12-12
WaveState, WaveStateTest et check-wave.sh : GPL-3.0-or-later ; nouvelles règles autonomes sans modifications de la logique amont. Crédit et licence préservés.

## Égouts V4 · 16 décembre 2026

Nouvelles variantes de façade, reflets et piliers composés par `docs/abyss/art/RegionalFloorArt.java` à partir des matières du projet, de la planche de façades existante et du dessin procédural. Contrôles et témoin technique dans `docs/abyss/qa`, sous GPL-3.0-or-later. Aucun nouvel apport graphique externe ni changement de crédits pour ce lot.

## Bestiaire, Refuge et barre mobile V4 · 16 décembre 2026

Nouveaux tracés Java2D des rats et du serpent dans `AbyssArt.java` et éléments de décor dans `V4FinishArt.java`. Dessins procéduraux et matières du projet, sans ajout de ressources externes. Adaptation des fenêtres, de la sélection et de la barre native. Contrôles associés sous GPL-3.0-or-later. Crédits conservés.
