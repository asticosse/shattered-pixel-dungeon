# Première qualification Android · Prison d’ivoire

## M7.3 · 14 décembre 2026

Premier APK signé Encre · 0.1.0-alpha.34-PRISON-INDEV, code 971. Paquet fr.abyssguardians.game.indev.encre, distinct des anciennes installations. Source [fa7bbd13](https://github.com/asticosse/shattered-pixel-dungeon/tree/fa7bbd13e9dce16f84692b35ca3f1ba3866cac6d) sur abyss/m7-prison-v4. [Compilation Android et signature](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49365732464). Départ à l’étage 6. Installation et rendu sur téléphone à confirmer. Aucune publication GitHub Releases. Prochain code à distribuer au minimum 972 avec une version supérieure.

- Empreinte SHA-256 du paquet LesAbysses_Encre_M73.apk (nom de livraison du fichier LesAbysses-encre.apk) `8febb5398ca4d930633dfb266d406c1265e3b35a6c619ffd274a6cdd38220874`
- Certificat permanent SHA-256 `d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b`
- [Essai, couverture et provenance](QUALIFICATION_M73.md) · [Planche de contrôle](qa/PrisonProof.jpg) · [Canal](CANAL_ENCRE.md)

---

## M7.1 · Prison V4 · 14 décembre 2026

Sur la branche abyss/m7-prison-v4, le questionnaire V4 remplace le gel de M6e. Priorité à la Prison de la planche XIII avec bandeau XIII, coloris plus ternes et salles variées. Le Chevalier suit VI. Conserver les règles de jeu. Aucun changement sur abyss/develop.

APK expérimental [a78af3f](https://github.com/asticosse/shattered-pixel-dungeon/tree/a78af3fa5bee6435e8324d629e1c3c1c69b21993) basé sur 5928d3a, version 0.1.0-alpha.33-PRISON-INDEV. Identifiant séparé fr.abyssguardians.game.indev.prison et certificat de débogage éphémère. Aucun déploiement OTA. [Compilation](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49351432602) réussie, 203 contrôles d’intégration. SHA-256 APK 1f99d98fb8e871e8da9efbd8b9c3e35486ec5c5e850327dc071bbf7efe040f40. Signature v2 et contenu vérifiés hors téléphone. Voir [PRISON_V4.md](PRISON_V4.md). Prochaine étape : qualification visuelle du premier trajet avec Guerrier, puis raccords, équipement et poses de combat. Aucune validation appareil.


### Essai

Installer séparément « Abysses · Prison V4 ». Créer une nouvelle partie Guerrier. Le chargement prépare les cinq premiers étages avant d’arriver au sixième. La génération des étages ne donne aucun niveau ni équipement supplémentaire au héros. La difficulté de cette zone ne sert donc pas de test d’équilibrage. La signature de l'application habituelle reste intacte. Une autre compilation de ce prototype avec une nouvelle clé pourra nécessiter la suppression de cette seule application de test.

- Contrôler à l’arrivée la lisibilité du sol, le raccord tous les onze carreaux et l’absence de grille parasite. Comparer les alignements de barreaux sur des murs de trois cases et plus, avec les portes et les angles.
- Faire un aller-retour en couloir. Les sols ordinaires visités hors champ doivent perdre leur couleur. Le brouillard et le voile des zones cartographiées restent ceux du jeu. Le sol est seul concerné par la désaturation.
- Tester la marche dans les deux sens, le changement de direction, le repos, le combat et le retour au repos. Deux directions par miroir, une pose à déplacement vertical. Guerrier uniquement. Les actions spéciales, le combat, le déguisement et les autres classes utilisent encore les dessins antérieurs. Aucun remplacement dynamique de l’équipement.
- Vérifier coffre, pièce facultative, escalier, sauvegarde et reprise. Noter la graine en cas de problème. Capturer le même carrefour au premier passage et au retour. Comparer le résultat à XIII. Les raccords, le contour des salles et le bandeau illustré restent à développer.

### Production et traçabilité

Java, GameScene, InterlevelScene, HeroSprite, PrisonWash et PrisonLayout. android/build.gradle réserve le suffixe PRISON-INDEV à la démonstration. Ne pas fusionner tel quel dans le canal de mise à jour. Le workflow prison-preview.yml ne publie aucune release. Les textures locales proviennent du lot d’illustrations originales V4 créé le 14 décembre 2026 dans le projet du joueur. floor.jpg et memory.jpg 704², bars.png 384 × 128 et knight.png 256². Ne pas présumer que l’audit des droits est terminé.

Test de sélection de textures en local : 4 773 696 cas sur sept constantes Terrain isolées et valeurs numériques de 0 à 45, 47 largeurs de mur. Pour le reproduire sur les vraies classes après compilation, depuis PowerShell à la racine du dépôt :

```powershell
.\gradlew.bat :core:abyssIntegrationCheck :android:assembleDebug -PabyssAndroidSdk=36
javac -encoding UTF-8 -cp core/build/classes/java/main -d build/prison-qa docs/abyss/qa/PrisonLayoutTest.java
java -ea -cp "build/prison-qa;core/build/classes/java/main" com.shatteredpixel.shatteredpixeldungeon.tiles.PrisonLayoutTest
Get-FileHash android/build/outputs/apk/debug/android-debug.apk -Algorithm SHA256
```

Le test isolé ne couvre ni les shaders ni les interactions tactiles. Le SHA d’une recompilation peut varier notamment avec la clé de débogage. Le projet de référence complet correspond au commit de l’APK, pas aux entrées historiques de la documentation.
