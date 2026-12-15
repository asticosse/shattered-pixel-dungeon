# Recette utilisateur Alpha.36 — 15 décembre 2026

## Provenance
- APK Encre 0.1.0-alpha.36, code 973, sources 80b4dc6277fe2c3fb5a4273fda2fbe89081a154e.
- [CI signée réussie](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49555025686), [archive](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49555025686/artifacts/16885937456).
- SHA-256 APK : b295999995c2fabe563f10527ac1ac88d9c4cd5c59a7bc4d1c89f2adb8d19514. Certificat permanent et paquet Encre vérifiés par CI.
- Source utilisateur : notes Alpha.36 et vidéo 1000060777.mp4, durée 238,61 s, 1080×2400. Échantillonnage toutes les 10 s et sept vues détaillées (5, 15, 65, 95, 125, 165, 205 s). Vidéo non stockée dans Git. Pas d'audit complet de chaque image ni de mesure FPS. Les planches originales n'ont pas pu être rouvertes pour une comparaison directe pendant cette recette.

## Notes utilisateur (sur 5)

| Critère | Alpha.36 | État |
|---|---:|---|
| Installation sans désinstallation | 5 | Validé |
| Menu principal et sélection du héros | 5 | Validé |
| Qualité des environnements | 3 | Insuffisant |
| Perspective et profondeur | 3 | Insuffisant |
| Continuité des murs et des volumes | 2 | Prioritaire |
| Qualité des héros et du bestiaire | 2 | Prioritaire |
| Qualité des interfaces et du refuge | 2 | Prioritaire |
| Fluidité générale | 4 | À préserver |
| Fidélité aux planches originales | 1 | Bloquant artistique |

Total 27/45 (3/5). Pas de commentaire textuel supplémentaire. Les notes comparables à Alpha.35 indiquent perspective 3→3, héros/bestiaire 4→2, interfaces 4→2, fluidité 3→4, fidélité 2→1, installation 5→5. Les libellés des autres critères ont changé : pas de comparaison chiffrée directe.

## Constats visuels
- 00:05 et 00:15 : refuge et spécialisation Bastion. Fenêtres rectangulaires bleu-gris, boutons empilés, scène du refuge représentée par une petite île illustrée, icônes et textes de styles hétérogènes. Menu/sélection validés par le joueur, ne pas refaire leur ergonomie.
- 01:05 : Égouts, frises d'arches juxtaposées sur le bord supérieur, mur latéral et angle de porte en maçonnerie contrastant avec les arches ; eau verte et sol clair. Le contour organique n'assure pas une cohérence du volume entier.
- 01:35 : ponts, eau, bords de salles et piliers visuellement fragmentés ; forte lecture de la grille et alternance entre sols minéraux et planchers.
- 02:05 : salle en bois avec hauts murs de briques rectilignes, bord inférieur en série d'arches et contours sinueux à l'extérieur ; l'ensemble ressemble à un assemblage de textures plutôt qu'à un espace architectural continu.
- 02:45 et 03:25 : silhouettes et échelle très contrastées entre grand héros détaillé, petits objets et ennemis ; grandes zones noires hors visibilité, accentuant l'impression de salles isolées. Le brouillard et le contraste tactique doivent néanmoins être préservés.
- La vidéo échantillonnée montre principalement les étages 1 et 2, le refuge, le combat et l'écran de fin de partie. Les Grottes, la Cité, les Halls, Yog et la Prison ne sont pas qualifiés sur cette vidéo. Aucun taux de FPS déduit des métadonnées vidéo.

## Décision de reprise (proposition technique, pas une nouvelle validation artistique du joueur)
Geler les ajouts de variantes, d'objets et de poses non indispensables. Les tests de dimensions, alpha et déterminisme ne valent pas une acceptation esthétique. Conserver Java/LibGDX, logique de jeu, règles de visibilité, collisions, sauvegardes, signature et menu. Reprendre les planches XIII, V, VI, VII, VIII, XI, XII, IX comme référence obligatoire ; retrouver les images originales avant de choisir de nouvelles formes ou palettes. Ne pas confondre les rendus procéduraux actuels avec ces planches.

| Priorité | Chantier | Critère de sortie proposé |
|---|---|---|
| P0.1 | Scène témoin Égouts : composition originale de salle, sol, parois, angles, seuils, eau, ponts et occlusion en un ensemble cohérent | Comparaison côte à côte d'une capture moteur avec une planche originale ; raccords lisibles en salle et couloir, y compris au brouillard |
| P0.2 | Architecture de rendu : séparer carte logique et compositions visuelles de plusieurs cellules, ancrages, ordre de profondeur, masques ; éviter les retouches de tuiles isolées comme solution unique | Terrain et interactions inchangés ; aucune fuite FOV, aucun recouvrement trompeur |
| P0.3 | Échelle et style des héros, créatures, objets : planches raster de référence, silhouette, ancrage, ombres de contact, animations réellement cohérentes | Comparer un héros, deux ennemis courants et objets dans la scène témoin |
| P0.4 | Refuge et fenêtres : langage visuel commun, illustrations de refuge cohérentes, surfaces et hiérarchie des actions, typographie et icônes | Toutes fonctions conservées, coût/états lisibles, boutons tactiles et menu validé préservés |
| P1 | Étendre uniquement la grammaire validée aux cinq régions et aux boss (Prison sur un seul étage) | Captures réelles par région, pas seulement aperçus d'atlas |
| P1 | Performance et régression | Conserver fluidité utilisateur au moins 4/5 ; tests moteur, temps de composition et qualification appareil, pas de promesse FPS sans mesure |

Prochain APK après un changement visible cohérent, pas à chaque variante. Objectif proposé : fidélité et continuité au moins 4/5, profondeur/acteurs/interfaces au moins 4/5 et aucun recul sur installation/menu/selection/fluidité. La recette visuelle reste à faire, aucun nouvel APK ou code produit dans cette passe documentaire.
