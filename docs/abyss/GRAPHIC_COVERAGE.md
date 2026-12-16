# GRAPHIC COVERAGE · Les Abysses V4

## Encre · Bestiaire des Égouts, Refuge et raccourcis · 16 décembre 2026

Code [f73a4208](https://github.com/asticosse/shattered-pixel-dungeon/commit/f73a4208d2bf163cb91a6bdeef670da10f1d15b3) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49784987868) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

| Élément | Déjà intégré | À vérifier ou à dessiner |
|---|---|---|
| [Rat et serpent](art/AbyssArt.java) | Deux séries de 15 images et une série de 14, soit 44 images. Durées et tailles conservées. | Lecture au pied des portes, mouvement et superposition avec les indicateurs. |
| Guerrier | Appui au sol, symétrie et ombre contrôlés par calcul. | Bras en attaque et passage du seuil dans les deux sens. |
| [Refuge](art/V4FinishArt.java) | Huit vues de base retouchées par dessin procédural. Les ajouts de niveau 2 permettent 27 combinaisons. | Rendu avec les commandes en portrait et en paysage, états avant et après achat. |
| Barre d’actions | Largeurs des raccourcis corrigées, permutation et inversion contrôlées. | Composition des cinq commandes de XIII, portrait, santé et étage. |

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

[538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · [Générateur des reliefs](art/RegionalFloorArt.java). La texture des Égouts utilise 184 emplacements de 96 × 96 dans la même surface de 768 × 2 208. Les identifiants 12, 13 et 14, 15, 112 composent les arches longues. Les paires 128 et 159 ainsi que 167 et 183 servent aux jambages et aux reflets. Les Grottes conservent leurs ponts aux identifiants 12 à 15. Les autres régions, les sols, la mémoire et le fond de l’eau n’ont pas changé.

Le [comparatif technique](qa/SewerWitness.java) atteste les raccords sur la carte exportée. La scène animée complète reste à vérifier sur Android.

---

## Consignes et canal Encre · 14 décembre 2026

V4 reste la cible. Aucun changement de dessin livré dans ce lot. La Prison est maintenant prévue dans le canal normal Encre ainsi que dans la variante à départ direct. Seules les réalisations de M7.1 sont compilées à ce jour. Le style antérieur n’est pas à poursuivre.

[Instructions](../../AGENTS.md) · [Canal de test](CANAL_ENCRE.md) · [Reprise](PROMPT_REPRISE.md)

---

## Archives antérieures à la décision V4


## M7.1 · Prison V4 · 14 décembre 2026

Sur la branche abyss/m7-prison-v4, le questionnaire V4 remplace le gel de M6e. Priorité à la Prison de la planche XIII avec bandeau XIII, coloris plus ternes et salles variées. Le Chevalier suit VI. Conserver les règles de jeu. Aucun changement sur abyss/develop.

APK expérimental [a78af3f](https://github.com/asticosse/shattered-pixel-dungeon/tree/a78af3fa5bee6435e8324d629e1c3c1c69b21993) basé sur 5928d3a, version 0.1.0-alpha.33-PRISON-INDEV. Identifiant séparé fr.abyssguardians.game.indev.prison et certificat de débogage éphémère. Aucun déploiement OTA. [Compilation](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49351432602) réussie, 203 contrôles d’intégration. SHA-256 APK 1f99d98fb8e871e8da9efbd8b9c3e35486ec5c5e850327dc071bbf7efe040f40. Signature v2 et contenu vérifiés hors téléphone. Voir [PRISON_V4.md](PRISON_V4.md). Prochaine étape : qualification visuelle du premier trajet avec Guerrier, puis raccords, équipement et poses de combat. Aucune validation appareil.

## Historique M6e — audit avant refonte

Demande utilisateur : poursuivre l'analyse de la cohésion, puis effectuer une refonte totale définitive selon de nouvelles consignes à recevoir. La direction artistique M6 demeure provisoire ; ne pas engager de nouvelle création, retouche de production, changement de gameplay ou compilation APK à ce stade. Ne pas traiter les choix historiques de palette ou de style comme une validation de la future refonte. Le prochain chantier artistique commence après réception des nouvelles consignes. Alpha.33 reste la référence fonctionnelle validée 8/8.

Audit M6e sur le code graphique 5e3de6f (documentation 202a018), complété par le commit exclusivement QA 6420114. [QA 49297833054](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49297833054) réussie : tests isolés, compilation core, génération et intégration ; 50 textures exactes supplémentaires et 1 176 cellules de héros comparées à alpha.33 (SHA 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2). Archive 16757720278, SHA256 3c5070e377155d1f5f73668a6bb1f67e74e60cefdeac00c01d356facc7cc929a, intégrité ZIP vérifiée, 291 entrées. 815 cellules héros modifiées, toutes non vides et alpha strictement identique ; 657 cellules ennemis également sans écart alpha. 50 textures complémentaires de dimensions identiques, 48 modifiées en pixels visibles, seule arches du titre avec 856 pixels d'alpha différents (à examiner dans les animations, pas preuve de défaut). Aucun changement de production ni APK. Bilan détaillé : [AUDIT_COHESION_M6E.md](AUDIT_COHESION_M6E.md). Revue d'atlas et montages hors moteur, pas validation Android ni inspection individuelle exhaustive de toutes les poses.

**Suite :** conserver l'état actuel et les contrats d'atlas comme référence technique ; ne reprendre la refonte artistique qu'après les nouvelles consignes. M7 et M8 différés. Ne pas appliquer l'ancien ordre de retouches de M6e à la place du nouveau brief.

## Point actif — M6c3, M6d1 et M6d2 qualifiés techniquement

M6c3 : ba2abc7, correction champion et M6d1 e285bb1. QA 49292676736 initialement échouée (aucun pixel éligible sur le champion de coffre), seuils adaptés aux matériaux semi-transparents, alpha strictement conservé ; [QA 49293302635](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49293302635) réussie. ForkActorFinishTest 340 750, PanelMaterialArtTest 5 178 496, StatusTalentArtTest 3 548 942, InterfaceDecorationArtTest 4 260 604, UiHarmonyTest 2 310 742 assertions. 842/63/505 pixels natifs modifiés dans acteurs/pièges/champion. Les sources classiques et règles restent inchangées. Les quatre fonds radiaux modifiés conservent la distinction volontaire anneau extérieur (200/140) et panneau intérieur (120/90), vérifiée dans RadialMenu.java. ZIP 16753059680 SHA256 a9750aa6a0d834e4a9f393b96044bdb13d7eb5401481b3adb17f5bc7be143f98 vérifié.

M6d2 : 5e3de6f6fccbfe530d18afb4daade70e40d262b1, [QA 49294009677](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49294009677) réussie ; EffectGlyphContractTest 174, RemainingEffectArtTest 1 038 557 assertions, compilation core, génération et intégration réussies. 118 glyphes nommés (60 objets, 46 effets/coups et 12 variantes perforantes), indices/UV natifs conservés. Comparaison exacte au SHA alpha.33 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2 : 32 atlas principaux (657 frames modifiées, aucun pixel d'alpha modifié), 45 atlas secondaires, 28 atlas UI/FX, 368 cases inventaire (364 modifiées, 0/47/67/505 inchangées). Manifeste 172 chemins, 157 textures générées contre 154 au baseline, 0 alpha22_derivative, 3 nouvelles variantes fork. ZIP 16755605478 SHA256 f0e4444a97d6faab6fe2f1d70c7ae6d7af144c38e09fc6ee8878c425c38a00b6 vérifié, 189 entrées. Planches synthétiques ennemis, acteurs secondaires, inventaire, radiaux et icônes examinées ; détails parfois discrets et géométriques, pas de preuve de qualité finale ni de lisibilité en situation réelle. APK 49294009732 volontairement ignoré. Aucun test Android M6 ; alpha.33 (8/8 utilisateur) reste la référence fonctionnelle.

**Reprise prioritaire : M6e**, revue transversale selon [M6_REVIEW.md](M6_REVIEW.md), compléter comparatifs exacts des environnements, scènes, héros et animations, corriger les défauts établis et conserver les invariants. M7 : APK groupé au jalon de qualification ou demande explicite ; M8 Classique HD ensuite. Toutes textures provisoires.

M6b2/M6c1 : f4c018b puis f71d4f1. QA 49289558774 a échoué sur la distinction chromatique de la troisième rune ; teinte active corrigée #B7D58D, tracé conservé, test inchangé. [QA 49289772369](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49289772369) réussie : EncounterHarmonyTest 598 384, EngravedHeroesTest 61 536, ForgedHeroArtTest 10 808, HeroPortraitArtTest 2 160 037, RelicInventoryArtTest 1 126 933 assertions. ZIP 16752146833 SHA256 e9205c05eb68799618851da4c93efceaaf8c582aaaf8e6a53e276a9be1bf89e8 vérifié. 18 variantes d'accessoires, 23 images de rencontre, 7 portraits au décor architectural commun, armures et détails objets ; 359 UV inchangés. Les sept portraits comparés visuellement : cohérence accrue, silhouettes conservées, rendu encore géométrique.

M6c2 : 92c122a, [QA 49290239937](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49290239937) réussie : CreatureMaterialFinishTest 206 246, CreatureArtTest 2 355 740 (657 images dans 32 atlas), RareEncounterArtTest 30 829 (38 images), WildEncounterArtTest 219 361 (44 images), StatueArtTest 71 images distinctes. Compilation core, génération et planches réussies. ZIP 16753336816 SHA256 ca017476dcc125210d7d5f5aeee30fd8d58a456f2d2ce1da0954bf31a53bcc58 vérifié. 172 chemins, zéro alpha22_derivative, inventaire stable. Le nouvel export ne contient pas encore de planches individuelles des 32 principaux atlas ennemis et du compagnon ; tests réels réussis mais revue visuelle exhaustive non exécutée. Les neuf finitions de matière ne sont pas un redessin intégral. Aucun APK produit, aucun test Android de M6, aucun changement de gameplay.

Ancien point de reprise dépassé : voir M6e en tête du document.

M6a : QA 49287199277 réussie à c19d8c5, 1 800 075 assertions illustrations, 450 020 perspective/matière, 920 547 titre ; compilation core, génération et planches. ZIP 16750639096, SHA256 066d866392356951cd2938b3b6afad7ed5b5f35c59f97b0c1dfa24ec25183088 vérifié. M6b première passe : QA 49287740124 réussie à d997d38, 61 463 assertions matériaux, 14 560 956 structures, 16 543 705 terrains, 6 068 883 architecture ; compilation core, génération et planches réussies. ZIP 16750399479, SHA256 1b83d70d3191229a3ed0407490dbd76e19ac9d165a595be5170123644ce9bc5c vérifié. Manifeste inchangé : 172 chemins, zéro alpha22_derivative. Comparatifs alpha.33/M6a et M6a/M6b inspectés : profondeur et cohérence améliorées, compositions encore géométriques, textures de murs avec raccords hérités ; accessoires/rencontres et revue en situation restent ouverts. Aucun APK produit, aucun test Android de M6. Alpha.33 (8/8 utilisateur) demeure le dernier binaire qualifié sur appareil au niveau général.
Ancien point de reprise dépassé : voir M6e en tête du document.

Retour utilisateur du 14/12/2026 sur alpha.33 (970, 6a2dde1) : 8/8 validés — mise à jour sans désinstallation, démarrage/nouvelle partie, lisibilité des sept héros et ennemis, qualité murs/sols/portes/objets, lisibilité interfaces/talents, fonctionnement arènes/événements, fluidité générale, bannière de défaite. Aucun défaut rapporté. Modèle appareil, mesures mémoire et cas rares détaillés non renseignés. Validation fonctionnelle déclarative, pas validation artistique définitive.

Objectif : terminer la couverture puis harmoniser l'ensemble ; ne pas assimiler un filtre générique ou un pass matériau à une refonte complète.

| Famille | État technique | Reste avant la validation artistique |
|---|---|---|
| Illustrations régionales | cinq compositions M1 à 800×450, recadrages natifs conservés | QA réussie, planches inspectées : profondeur et détail à renforcer pendant M6 ; Android |
| Titre | 52 compositions originales M3a, quatre atlas, mêmes coordonnées logiques ; titre français conservé exactement | profondeur, perspective, mouvement et lisibilité mobile |
| Héros | 6 héros et Artificier, poses/armures et 7 portraits originaux à 800×450 | proportions, détails, rendu Android et cohérence globale |
| Ennemis et invocations | 32 atlas principaux et plusieurs atlas secondaires traités | M4a : 70 images dans six atlas ; audit des cellules réservées et animation en jeu |
| Sols, murs, eaux | 7 terrains et 5 eaux, chambre Rift indépendante | raccords en situation réelle, matériaux et palette |
| Portes | frontales redessinées ; profils latéraux M2 dessinés et découpés sur masques natifs | QA et planches M2 validées techniquement ; jonctions en jeu à confirmer |
| Végétation | 42 dessins, 98 cases d'atlas réservées, trois états | rendu, occultation et lisibilité |
| Accessoires | tonneaux, barricades, chaudrons, drains ; cage au sol, piédestaux, éboulis | cage suspendue et structures métalliques M2 traitées sur masques natifs ; QA et planches M2 examinées ; rendu en jeu et autres accessoires à confirmer |
| Objets | 359 emplacements déclarés redessinés par les tests existants | 359 cases et dimensions concordantes avec ItemSpriteSheet ; slot 47 sans déclaration conservé, usages indirects et projectiles à examiner |
| Familier | 7 poses du rat, 8e case vide | validation de l'animation et audit d'autres familiers |
| Salles/événements | autels, runes, marchand, marqueurs, chambre dimensionnelle | portail, icônes et interfaces des autres rencontres |
| Interface | M3 : 430 glyphes déclarés, 98 badges, 26 icônes Artificier, 6 atlas décors, bannière FR, 8 matériaux sur géométries natives ; 277 historiques et identité conservés | harmonisation des motifs et contrastes, boutons radiaux à unifier, sélection, textes et teintes à tester sur téléphone |
| Effets | 9 effets, 16 particules, 8 symboles de sorts redessinés en 4× ; M4b : 60 icônes objets, 58 glyphes combat, 48 flammes | flammes réduites, lisibilité des glyphes, projectiles et teintes à examiner en jeu |
| Classique HD | reporté | pipeline indépendant après finition Abysses |

## Critères de fin

- Inventaire `abyss-art-inventory.tsv` produit à chaque génération : les entrées `alpha22_derivative` ou `regional_material_pass` ne prouvent pas une refonte complète. Les statuts `authored_*` ne garantissent pas que tous les pixels d'un atlas soient redessinés.
- Conservation de la taille logique, des UV, des états fonctionnels, des masques et des raccords. Tests isolés puis atlas réels, CI complète et recette Android.
- Harmonisation des silhouettes, palettes, contrastes et niveaux de détail seulement après couverture. Aucun changement de gameplay pour les lots graphiques.
- Ne pas déclarer la refonte achevée avant examen du manifeste complet et vérification visuelle sur Android.

## M6a
Cinq compositions régionales en profondeur et 52 éléments du titre retouchés selon la [charte M6](M6_HARMONISATION.md). Couverture conservée ; QA à vérifier ; aucun changement de gameplay. Toutes les textures restent provisoires.


M6b (première passe) : palette de pierre commune à la maçonnerie et à l'architecture, cinq couples sol/mur, sept palettes de portes utilisées par les vues frontales, latérales et ouvertes/cristal. Relief orienté, érosion confinée aux faces, reflets fins sur l'eau avec bords hérités, ferrures à rivets, textiles régionaux. Aucune modification du moteur, des UV ou des masques ; les contrôles stricts antérieurs restent actifs. MaterialHarmonyTest compare contraste et distinction des matériaux sur entrée neutre ; les tests réels des sept terrains/cinq eaux et portes restent obligatoires. Accessoires/rencontres et revue en jeu restent ouverts. QA à vérifier ; aucun APK.
