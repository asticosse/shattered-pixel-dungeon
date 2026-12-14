# M6 — Charte et harmonisation Abysses

Base fonctionnelle alpha.33 (6a2dde1) : retour utilisateur 8/8 du 14 décembre 2026 ; aucun défaut rapporté. Ce retour ne qualifie pas exhaustivement tous les cas de persistance ni l'esthétique définitive.

## Direction commune (choix de développement, réversible)
- Palette : encre #171D24, fer ardoise #52636C, bronze patiné #A98C60, os #C4BAA1. Accents régionaux : égouts vert humide #87A990, prison ambre #C39C72, cavernes cyan minéral #9BC7CA, cité or terni #C5AC73, salles rouges #D18C73. Les couleurs de statut, rareté, santé, pièges, verrou et crystal restent fonctionnelles.
- Lumière en haut à gauche, plans séparés par occlusion, teintes froides pour la profondeur, reflets localisés. Pas de halo généralisé, pas de particules supplémentaires.
- Pixel art lisible en taille logique : 400×225 pour illustrations 800×450, cellules HD conservées dans le jeu. Silhouettes originales, détails confinés aux matières, pas de filtre uniforme ni de modification des UV.
- Préserver les sept classes, leurs signes distinctifs et les proportions de l'alpha.33 ; ne pas réduire la taille des personnages.

## Ordre et critères
| Lot | Périmètre | Critère |
|---|---|---|
| M6a | Cinq scènes et 52 frames du décor titre | Profondeur, plans, matière, recadrages natifs, invariants d'atlas ; planches comparées à alpha.33 |
| M6b | Sols, murs, eaux, portes, accessoires, rencontres | Raccords, masques, contrastes et matériaux communs ; pas de géométrie modifiée |
| M6c | Héros, portraits, monstres, familiers, objets | Silhouettes, palettes, proportions, équipement, lisibilité à taille logique |
| M6d | UI, talents, badges, effets | Symboles secondaires, niveaux de contraste, états, quatre fonds radiaux, discrétion FX |
| M6e | Revue transversale et qualification | Comparatifs interrégions et familles, écarts documentés, M7 ensuite |

M6a : nouvelles compositions indépendantes des sources d'origine, perspective au sol, maçonnerie, arcs à voussoirs, retours de pierre, premier plan, détails propres aux cinq biomes. Le titre adopte le même métal, pierre, bronze et bois ; relief des blocs et coffres. Coordonnées, cadence, bordures des arches et textes conservés. Les tests existants restent en place, SceneFinishTest ajoute déterminisme et seuils indicatifs de richesse visuelle. Ces seuils ne mesurent pas la qualité artistique. Revue sur téléphone requise. Aucun APK.


M6b (première passe) : palette de pierre commune à la maçonnerie et à l'architecture, cinq couples sol/mur, sept palettes de portes utilisées par les vues frontales, latérales et ouvertes/cristal. Relief orienté, érosion confinée aux faces, reflets fins sur l'eau avec bords hérités, ferrures à rivets, textiles régionaux. Aucune modification du moteur, des UV ou des masques ; les contrôles stricts antérieurs restent actifs. MaterialHarmonyTest compare contraste et distinction des matériaux sur entrée neutre ; les tests réels des sept terrains/cinq eaux et portes restent obligatoires. Accessoires/rencontres et revue en jeu restent ouverts. QA à vérifier ; aucun APK.


## Preuves M6a/M6b
M6a : QA 49287199277 réussie à c19d8c5, 1 800 075 assertions illustrations, 450 020 perspective/matière, 920 547 titre ; compilation core, génération et planches. ZIP 16750639096, SHA256 066d866392356951cd2938b3b6afad7ed5b5f35c59f97b0c1dfa24ec25183088 vérifié. M6b première passe : QA 49287740124 réussie à d997d38, 61 463 assertions matériaux, 14 560 956 structures, 16 543 705 terrains, 6 068 883 architecture ; compilation core, génération et planches réussies. ZIP 16750399479, SHA256 1b83d70d3191229a3ed0407490dbd76e19ac9d165a595be5170123644ce9bc5c vérifié. Manifeste inchangé : 172 chemins, zéro alpha22_derivative. Comparatifs alpha.33/M6a et M6a/M6b inspectés : profondeur et cohérence améliorées, compositions encore géométriques, textures de murs avec raccords hérités ; accessoires/rencontres et revue en situation restent ouverts. Aucun APK produit, aucun test Android de M6. Alpha.33 (8/8 utilisateur) demeure le dernier binaire qualifié sur appareil au niveau général.
Reprise : finir M6b (accessoires, salles, rencontres), puis M6c (héros, ennemis, portraits et objets), M6d (interfaces, talents, badges, effets) et M6e (revue globale). M7 au jalon groupé ou demande explicite. Ne pas traiter les textures comme définitives.
