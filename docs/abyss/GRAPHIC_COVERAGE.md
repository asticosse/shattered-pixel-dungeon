# Couverture graphique Abysses — lot régional et interfaces (14 décembre 2026)

Objectif : terminer la couverture puis harmoniser l'ensemble ; ne pas assimiler un filtre générique ou un pass matériau à une refonte complète.

| Famille | État technique | Reste avant la validation artistique |
|---|---|---|
| Illustrations régionales | cinq compositions M1 à 800×450, recadrages natifs conservés | QA réussie, planches inspectées : profondeur et détail à renforcer pendant M6 ; Android |
| Titre | 52 compositions originales M3a, quatre atlas, mêmes coordonnées logiques ; titre français conservé exactement | profondeur, perspective, mouvement et lisibilité mobile |
| Héros | 6 héros et Artificier, poses/armures et 7 portraits originaux à 800×450 | proportions, détails, rendu Android et cohérence globale |
| Ennemis et invocations | 32 atlas principaux et plusieurs atlas secondaires traités | audit exhaustif de chaque image et animation |
| Sols, murs, eaux | 7 terrains et 5 eaux, chambre Rift indépendante | raccords en situation réelle, matériaux et palette |
| Portes | frontales redessinées ; profils latéraux M2 dessinés et découpés sur masques natifs | QA et planches M2 validées techniquement ; jonctions en jeu à confirmer |
| Végétation | 42 dessins, 98 cases d'atlas réservées, trois états | rendu, occultation et lisibilité |
| Accessoires | tonneaux, barricades, chaudrons, drains ; cage au sol, piédestaux, éboulis | cage suspendue et structures métalliques M2 traitées sur masques natifs ; QA et planches M2 examinées ; rendu en jeu et autres accessoires à confirmer |
| Objets | 359 emplacements déclarés redessinés par les tests existants | slot natif 47 non référencé dans ItemSpriteSheet, audit de l'inventaire et des projectiles |
| Familier | 7 poses du rat, 8e case vide | validation de l'animation et audit d'autres familiers |
| Salles/événements | autels, runes, marchand, marqueurs, chambre dimensionnelle | portail, icônes et interfaces des autres rencontres |
| Interface | premier pass sur chrome, status_pane, menu_pane, toolbar, boss_hp, talent_button, menu_button, radial_menu ; 28 glyphes de navigation, 16 états en deux tailles et 24 talents de premier palier originaux | M3b : 21 planches et 1 358 lignes de revue ; 374 cellules en relief seul, 98 badges et 5 autres atlas dérivés, 8 surfaces, texte de défaite/victoire français, états et lisibilité sur écran réel ; historiques conservés volontairement |
| Effets | 9 effets, 16 particules, 8 symboles de sorts redessinés en 4× | autres FX et projectiles, validation des teintes et lisibilité en combat |
| Classique HD | reporté | pipeline indépendant après finition Abysses |

## Critères de fin

- Inventaire `abyss-art-inventory.tsv` produit à chaque génération : les entrées `alpha22_derivative` ou `regional_material_pass` ne prouvent pas une refonte complète. Les statuts `authored_*` ne garantissent pas que tous les pixels d'un atlas soient redessinés.
- Conservation de la taille logique, des UV, des états fonctionnels, des masques et des raccords. Tests isolés puis atlas réels, CI complète et recette Android.
- Harmonisation des silhouettes, palettes, contrastes et niveaux de détail seulement après couverture. Aucun changement de gameplay pour les lots graphiques.
- Ne pas déclarer la refonte achevée avant examen du manifeste complet et vérification visuelle sur Android.
