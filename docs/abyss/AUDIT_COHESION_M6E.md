# Audit de cohésion graphique M6e — avant refonte définitive

Date : 14 décembre 2026. Décision de l'utilisateur : analyser, puis refondre intégralement selon un nouveau brief. Le présent audit est un diagnostic, pas une direction artistique validée ni une recette de refonte.

## 1. Références et méthode

- APK alpha.33, code 970, source 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2, SHA256 APK 409b7e7225637aa651486013483de132342378cdfd2c0afbd071dbf0b027b49c, retour utilisateur 8/8. Source M6 graphique 5e3de6f6fccbfe530d18afb4daade70e40d262b1.
- [Qualification 49297833054](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49297833054), commit 6420114cfe701574d56a1a3b3739ffdad11a4b44 : seul ArtReview.java change. Génération séparée de la source alpha.33 épinglée et du candidat M6. Compilation, tests isolés et intégration réussis. APK ignoré.
- Archive QA 16757720278, SHA256 3c5070e377155d1f5f73668a6bb1f67e74e60cefdeac00c01d356facc7cc929a, ZIP intègre (291 entrées). Tableaux cohesion-review/assets.tsv, cohesion-review/hero-frames.tsv, actor-review/frames.tsv, items.tsv, ui/effect-glyphs.tsv. Exports des 50 textures alpha33/m6 avec transparence et résolution réelles ; comparaison par pixels et revue visuelle de planches de familles, montages de cellules et portraits.
- Limites : pas de rendu GL ni de nouvelle session Android, pas de capture de parcours ou mesure FPS/mémoire, pas de revue individuelle exhaustive de toutes les cellules et transitions animées. Les montages ne représentent pas des cartes générées par le moteur. Changement de pixels ne mesure ni qualité ni originalité.

## 2. Couverture et différences mesurées

| Périmètre | Résultat |
|---|---|
| 50 textures complémentaires | Dimensions identiques pour les deux versions ; 48 avec différence visible ; eau fissure et weak_floor inchangés. |
| 7 atlas terrain régionaux, 1024² | Entre 36,97 % et 47,02 % de pixels visibles modifiés (selon union visible) ; alpha identique. |
| 5 eaux régionales, 128² | 43,14 % à 87,89 % ; alpha identique ; eau fissure inchangée. |
| 11 atlas de salles spéciales | Variations 0 à 49,26 % ; alpha identique. |
| 7 portraits et 5 scènes, 800×450 | 89,59 % à 100 % de pixels visibles modifiés ; alpha identique. Le décor commun représente une part majeure de l'image. |
| 4 atlas de titre | Tous modifiés ; 856 pixels alpha différents dans archs uniquement, à contrôler en animation ; pas de défaut établi. |
| 7 héros, 8 rangées d'armure × 21 cellules | 1 176 non vides, 815 avec changement visible, zéro différence alpha ; dimensions 1024×512. |
| 32 ennemis, 657 frames déclarées | 761 892 pixels changés sur 856 398 pixels non transparents (88,96 %), aucun écart alpha ; rendu global souvent très proche. |
| 45 atlas secondaires, 368 cases inventaire, 28 atlas UI/FX | Comparaisons existantes ; 364 cases inventaire modifiées ; case 47 réservée à préserver. |
| 118 glyphes nommés | 60 items, 46 états/coups, 12 perforants ; contrat des noms/indices/UV validé. |

Héros par atlas : guerrier 4,53 % (147/168 cellules modifiées), mage 3,19 % (147), voleur 0,18 % (38), chasseuse 10,79 % (147), duelliste 10,76 % (147), clerc 0,53 % (21), Artificier 16,13 % (168). Ce sont des différences de pixels visibles, pas un score artistique.

## 3. Diagnostic de cohésion (appréciation visuelle)

| Famille | Diagnostic | Priorité de refonte |
|---|---|---|
| Héros jouables / portraits | Trois niveaux de traitement : guerrier/mage/voleur détaillés et texturés ; chasseuse/duelliste/clerc plus fins et schématiques ; Artificier très cubique, aplats plus gros. Portraits polygonaux, visages simplifiés, poses frontales proches, différent langage du sprite. Le lien équipement, silhouette et portrait est incomplet. | Très haute |
| Ennemis et boss | Silhouettes distinctes (crabe, squelette, machines, golem, œil), palette cohérente au sein des familles. Beaucoup de géométrie et d'aplats ; densité de détail plus faible que les trois héros détaillés. Variations de matière M6 généralement subtiles. Les boss ne se détachent pas toujours par un traitement spécifique. | Très haute |
| Environnements | Palette par région claire, contours des portes lisibles ; sols répétés créent un damier de motifs et de joints très visibles. Grottes et deux mines ont quasiment le même langage de pierre sur les cases communes, malgré accessoires distinctifs. Cité et prison partagent formes et ferrures. Fissure très régulière, impression de grille froide ; détails spécifiques à examiner en jeu. | Très haute |
| Illustrations et titre | Cinq scènes enrichies mais quatre compositions à succession d'arches (égouts, prison, cité, halls), même point de vue frontal et perspective peu profonde. Grottes distinctes mais cristaux encore triangulaires. Le décor de titre peut partager la matière, mais dépend des couches et de l'animation. | Haute |
| Salles rares / décor | Salles de boss et quêtes parfois plus chargées ou saturées (vitraux, tapis, orbes) que les maçonneries régionales. Traps, pylônes et sanctuaires possèdent une identité propre mais ne partagent pas tous le même traitement de contours ou relief. | Haute |
| Objets et équipements | Familles et tailles fonctionnelles distinctes, mais nombreux gabarits identiques dont seules teintes/runes varient (potions, baguettes, anneaux, pierres). Le vocabulaire des matériaux doit se retrouver entre équipement porté et icône. Ne pas révéler l'identité d'un objet inconnu. | Haute |
| Interfaces / talents | Encadrements sombres et teintes de classe cohérents, pictogrammes encore proches et parfois minuscules ; plusieurs systèmes (cadres, badges, icônes forge, HUD) ont une épaisseur de trait et densité différentes. Anneau extérieur/panneau intérieur radial volontairement distinct : préserver leur fonction. | Haute |
| Effets / eaux | Effets d'ambiance sobres, choix validé sur alpha.33 à reconfirmer dans le nouveau brief. Eaux plutôt floues/nuageuses, contraste avec traits nets ; lave saturée et couleurs d'états utiles à conserver sémantiquement. Certains effets combattent la lisibilité à petite taille : non confirmé en jeu. | Moyenne à haute |

Synthèse : le principal défaut n'est pas une palette inadéquate mais l'absence d'une grammaire commune de dessin : densité, volumes, perspective, proportions, contours, traitement des ombres, détails, rythme des motifs. Les systèmes sont couverts techniquement, mais les graphismes n'ont pas encore l'unité d'une production conçue avec une direction unique. Les nombreuses passes de retouche ne constituent pas une refonte totale homogène.

## 4. Invariants à transmettre au futur brief

- Architecture moteur : taille logique des cases 16×16, cellules héros 12×15 ; coordonnées, indices, marges transparentes et mécanismes de filtrage/scale doivent être explicitement respectés ou migrés avec tests. Pour chaque famille, distinguer taille logique, résolution générée et taille affichée. Les 8 rangées/21 cellules héros ne sont pas 1 176 animations indépendantes.
- Héros/classes, silhouettes reconnaissables, états, variantes d'armure, animations, PV/jauges, états des pièges, distinction runes active/inactive et couleurs fonctionnelles, portes et escaliers, objets connus/inconnus. Garder les règles de gameplay alpha.33, progression, formats de sauvegarde et mise à jour OTA ; vérifier la compatibilité au moment du jalon.
- Conserver les contrats Java, source et crédits ; aucune licence d'une nouvelle ressource présumée. Sources classiques séparées. Toute texture refondue doit être reproductible et mappée à son consommateur réel.
- Ne pas verrouiller la future palette, le style, la résolution esthétique ou les proportions artistiques sans le nouveau brief. Décider d'abord le langage commun puis des prototypes représentatifs à taille réelle : une scène, un héros + poses, un ennemi, un objet, une interface et un effet, intégrés dans la même composition. Après validation, généraliser toutes les familles et tester sur téléphone. Les prototypes ne doivent pas être présentés comme une version installable.

## 5. État de clôture

M6e : audit de cohésion des ressources terminé dans le périmètre des planches et comparaisons décrit, validation artistique et runtime non effectuées. Le chantier de refonte intégrale est explicitement suspendu à la réception des nouvelles consignes. Aucune retouche d'asset de production ni changement de gameplay dans ce lot ; aucun APK. M7 (qualification Android) et M8 (Classique HD) ne sont pas lancés.

