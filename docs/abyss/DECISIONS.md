# DECISIONS · Les Abysses V4

## Jalon privé Encre alpha.37 · 17 décembre 2026

Conserver le tirage libre des sorties et le cadrage portrait indépendant. Les ornements sont déterministes, calculés après la génération et sans tirage de jeu. Réserver les motifs aux sols dégagés et donner la priorité aux rives et aux seuils. Une travée explorée peut stabiliser le décor visible. Les parties inconnues ou réservées aux décors spéciaux interdisent la grande façade. Plafond de quatre halos visibles. Aucune validation artistique sans essai en mouvement.


## Grandes façades · 17 décembre 2026

Une seule grande façade par alignement ininterrompu. Les surfaces humides, les seuils et les escaliers restent hors du regroupement. La visibilité partielle conserve les travées antérieures. Aucune orientation de parcours imposée.


## Seuils et galeries · 17 décembre 2026

Les seuils sont dessinés sur le sol voisin, jamais sur la porte. Une porte secrète garde le traitement du mur. Les arches restent prioritaires aux intersections. La direction de progression reste libre.


## Parois et berges · 17 décembre 2026

Les retours latéraux et les berges prennent place sur le sol sec visible. Les arcades ont priorité au pied des façades. Aucun tirage supplémentaire ni direction de parcours imposée.


## Arcades et soubassements · 17 décembre 2026

Prolonger les arches de une à trois cases par un pied de pilier sur le bord du sol sec. Conserver les portes, escaliers, plateformes et berges sans ce prolongement. Aucune orientation de parcours imposée.


## Contours régionaux et reliefs · 17 décembre 2026

XIII reste une référence graphique. La découpe des angles repose sur la géométrie locale et la graine sans tirage aléatoire supplémentaire. Les orientations des parcours restent libres.


## Sorties aléatoires et référence graphique · 17 décembre 2026

La planche XIII guide l’ambiance, les proportions, la profondeur et la continuité des décors. Chaque étage peut avoir un plan original et une sortie dans toute direction. Une sortie en bas à gauche est un résultat valide. Garder le cadrage portrait indépendant de la génération.


## Historique de la composition XIII · 17 décembre 2026

Priorité à la composition des cinq régions selon XIII. Reprendre les contours jouables et les grands volumes à l’échelle des étages, puis vérifier la perspective et les occultations en mouvement. Graine 1, étage 1, la sortie reste en bas à gauche. Différer objets, animations et personnages. Utiliser la direction entrée-sortie comme indicateur de composition, jamais comme mesure de fidélité artistique. Accepter une carte atypique pour éviter des relances sans fin liées au cadrage.


## Moulin et parois des Égouts · 17 décembre 2026

Les grands décors ont priorité. Le moulin et les écoulements restent statiques et limités aux murs. La trame de pierre se répète sur huit cases, avec 9 × 12 centres décalés indépendamment de la grille de déplacement. Pas de nouvelle texture chargée par le jeu.


## Rives et galeries · 17 décembre 2026

Les arcades restent dans les cases murales déjà réservées. Les reflets restent fixes dans la texture périodique du canal. Le relevé de végétation ne fait partie que du banc de tests.


## Forme des salles et perspective · 17 décembre 2026

Façonner les contours des quatre types de salles ordinaires déjà autorisés après les portes et avant les décors. Maintenir les exclusions des parties quotidiennes, branches, salles spéciales et boss. Préserver deux rangées de passage derrière un contrefort. Agir sur la perspective dessinée sans déplacer la grille tactile.


## Égouts · 17 décembre 2026

Respecter les emprises de jeu existantes. Les reflets restent dans les 46 × 22 pixels de chaque appui. La rive reste prioritaire si elle occupe déjà la case. Les planches V et XIII guident les matières et les volumes. Aucune image privée intégrée au jeu.


## Encre · Bestiaire des Égouts, Refuge et raccourcis · 16 décembre 2026

Code [f73a4208](https://github.com/asticosse/shattered-pixel-dungeon/commit/f73a4208d2bf163cb91a6bdeef670da10f1d15b3) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49784987868) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

Choix de réalisation en attente d’évaluation par le joueur.

- Distinguer les silhouettes du rat et du serpent dans le même espace et avec les mêmes durées d’animation. Maintenir le coefficient du Guerrier à 1,10 et le zoom de départ.
- Dans Encre, privilégier la petite cible visible de la case touchée lorsque son dessin recouvre celui du héros. Exclure les objets masqués et les pièges secrets de cette priorité.
- Montrer l’îlot, le solde et les trois bâtiments dès l’entrée dans le Refuge. Séparer les commandes de test et indiquer les conséquences d’un retrait de fragments de test. L’état ayant servi au calcul du prix et du solde doit rester valable jusqu’à la confirmation.
- Calculer la barre mobile selon la largeur réellement disponible. Réduire les bordures si nécessaire et réserver toute la zone de permutation. Les cinq commandes de XIII restent à composer.

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

[538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · Choix de réalisation pour le pilote V4. Conserver les identifiants de géométrie, les règles de jeu et les ressources des autres régions. Les neuf emplacements libres de la texture des Égouts reçoivent deux arches de deux et trois cases, deux retours de pilier et deux reflets. La variante dépend de la position de la travée et de sa largeur. Compter les travées précédentes faisait varier un mur visible selon la présence d’une porte derrière le brouillard.

Le calque existant donne priorité à la rive, aux couronnements et aux décors personnalisés. Les appuis dépendent des cases visibles. Aucun ajout sur la porte interactive. Maintenir pour l’instant le Guerrier à 1,10 et le zoom de départ. La comparaison de silhouettes ne vaut pas validation du jeu sur appareil.

---

## Historique · Laboratoire et Égouts · 16 décembre 2026

Le joueur demande le Laboratoire et le rapport. Le téléphone constitue sa seule interface. Les essais Android sont séparés du jeu normal. La partie standard reste accessible directement et le canal Encre reste privé pour les binaires. Le diagnostic peut être copié ou partagé après consultation. Aucun envoi en arrière-plan.

Choix techniques du lot [7d7dbdaa](https://github.com/asticosse/shattered-pixel-dungeon/commit/7d7dbdaab9419d7eecfa268bf781e666becfe7b3). Activité de débogage non exportée, processus distinct, cache et préférences dédiés. Durée de 90 secondes de dessin actif, capture facultative et neuf critères issus de la recette précédente. La graine 1 est un témoin technique indépendant de la vidéo de l’alpha.36. [Détails et limites](LABORATOIRE_ANDROID.md).

---

## Lot silhouettes de Yog-Dzewa — 15 décembre 2026

Base bc34811 : CI 49547851783 entièrement réussie, compilation et preuve des 38 poses et sept médaillons. Nouveau lot sans APK.

- Redessin des 62 slots de l'Œil, Yog-Dzewa et des six Poings : membrane courbe, cils et tendons articulés, paupière et regard animés, silhouettes différenciées (feu, racines, pourriture, rouille, lumière, ombre). Signaux de charge conservés. Dimensions logiques, indices UV, variantes, délais, effets, interactions et combat natifs inchangés. Aucun changement de terrain ou de progression.
- Test RED/GREEN isolé Java : 31 017 assertions sur 62 poses, déterminisme, marges transparentes, six masques de silhouette distincts, phases de charge et d'effondrement. L'aperçu statique reste géométrique et stylisé ; le boss ne dépasse pas son cadre logique et n'est pas encore intégré monumentalement à l'architecture.
- V4ActorAtlasProof étendu aux cinq atlas (100 poses, y compris les 38 précédentes) après génération Gradle. Nouvelle qualification CI nécessaire. Pas de test Android ni de nouvel APK. Priorités restantes : architecture à l'échelle des salles et des boss, autres espèces et portraits, décors emblématiques, autres interfaces et reliques.

---

## Lot silhouettes du bestiaire et sélection des héros — 15 décembre 2026

Base 85f7143 : CI 49545816409 entièrement réussie (menu V4, compilation et relectures indépendantes). Nouveau lot sans APK.

- Bestiaire : reprise de la planche VII-VIII originale (Abysses_V4.zip), carapaces et excroissances organiques. Deux variantes de crabes et l'araignée Spinner redessinées avec des courbes de Bézier, membres articulés, pinces, matière en dégradé et champignons intégrés à la silhouette. 30 dessins source 64×64, plus huit poses d'effondrement des crabes conservant le mécanisme de composition historique, soit 38 slots existants concernés. Aucun changement de monstre, statistique, collision, IA, cadence d'animation ou atlas logique ; variantes présentes déjà dans le jeu, aucune mécanique de corruption ajoutée. Art local RED/GREEN 7659 assertions, aperçu sur fond sombre contrôlé. Le style reste plus stylisé que les gravures de référence.
- Héros : sept médaillons à partir des portraits générés existants (ordre explicite des classes WARRIOR, MAGE, ROGUE, HUNTRESS, DUELIST, CLERIC, ARTIFICER). Atlas unique 512×256, 7 cellules de 128×128, dernière cellule transparente. En portrait, nouvelle grille 4+3 de 24 à 32 unités logiques dans la zone sûre ; médaillons 22 unités, maintien des actions visibles après sélection. Paysage et petits écrans gardent le rendu historique. Ne modifie ni les conditions de déverrouillage ni la sélection, la graine, les défis ou les informations de classe. Portraits existants recadrés, pas sept nouvelles peintures. RED/GREEN isolés : grille 113318 assertions, composition 165125 sur images de test synthétiques ; les véritables portraits et les atlas des 38 poses sont contrôlés après Gradle par V4ActorAtlasProof (à qualifier).
- Qualification complète non encore acquise pour ce lot ; aucun test sur Android. Aucun APK intermédiaire. Les grandes silhouettes des salles, les boss monumentaux, les autres espèces, les portraits complets et les décors iconiques restent ouverts. Ne pas considérer la fidélité aux planches acquise.

---

## Lot menu principal V4 — 15 décembre 2026

Base 437db9d : CI 49542282153 entièrement réussie, incluant la compilation et les relectures indépendantes. Les gouffres et le nouveau calcul de disposition du sac sont techniquement qualifiés, pas sur appareil.

- Menu principal : nouveau décor statique original généré en Java2D, cathédrale suspendue, ogives, rosace, racines et terrasse, déclinaisons portrait 480×800 et paysage 800×480. La zone des actions reste sombre. Le rendu est encore géométrique et moins détaillé que la planche VI-X ; ne pas le présenter comme la fidélité finale.
- Nouveau calcul V4TitleLayout des huit commandes : Jouer dominant, Refuge distinct, six accès secondaires, zone du titre et pied séparés, dispositions portrait/paysage et repli natif pour les petits écrans. Les huit actions, l'accès aux tests du camp, la mise à jour privée, les crédits et le changement de langue restent accessibles. Les icônes secondaires sont retirées si leur largeur dépasse la place disponible. Le lien du changelog pointe désormais vers abyss/m7-prison-v4. Les torches animées et le défilement natif ne sont pas instanciés pour le nouveau menu.
- RED/GREEN isolés : calcul de disposition 157252 assertions, art 1536006 assertions (opacité, répétabilité, zone sombre, détails). Qualification du raccord scène, des assets Gradle et des libellés sur écran réel à effectuer. Aucun APK intermédiaire.
- Les chantiers des volumes à l'échelle de la salle, décors distinctifs, reliques restantes, portraits et bestiaire restent ouverts. La prochaine passe privilégiera les silhouettes et détails à l'échelle de la salle puis les portraits et animations spécifiques, sans multiplier les retouches de palette.

---

## Lot profondeur des gouffres et inventaire — 15 décembre 2026

Base 6c055b5a qualifiée intégralement : CI 49534075491 réussie, archive 16877742344 vérifiée (SHA-256 c143f67a33c1b3de7beea5df99510521a78d2371648388e398a98f99e26ef60d), 150 niveaux et relectures indépendantes identiques. Les 27 états du refuge sont qualifiés techniquement ; rendu appareil à vérifier.

- Cité/Salles : réintroduire les 15 profils de gouffre jusque-là filtrés du cache compact. Indices 104..118, 119 réservé. Deux matières originales distinctes : ogives et niches de la Cité, replis anatomiques des Salles. Fond transparent, lèvre continue et paroi qui disparaît progressivement dans le vide ; les zones interactives, le terrain, les collisions et la couche de murs ne changent pas. Atlas 768×1440, +0,5625 Mio RGBA8 théorique par atlas sans mipmaps. Analyse des 60 cartes de la base : 1532 cases de gouffre bordées (490 Cité,1042 Salles), quinze configurations représentées. RED/GREEN du nouvel art sur extension locale des atlas de la CI : 85183 assertions. Le générateur complet et la topologie doivent être vérifiés par la CI suivante.
- Inventaire Encre : deux sections distinctes (équipement et sac), grille de cinq colonnes en portrait, jusqu'à dix colonnes de contenu en paysage ; dimensions adaptées aux marges réelles et au nombre d'objets, avec repli natif pour viewport trop réduit. Aucun changement de sélection, de capacité, d'identification, de clic ou de sauvegarde. Titres français. RED/GREEN Java du calcul de disposition : 728752 assertions. Compilation du raccord moteur et ergonomie tactile à qualifier.
- Reste : profondeur plus globale (silhouettes et volumes à l'échelle de la salle), décors iconiques, autres fenêtres et portraits/bestiaire. Ne pas déclarer la fidélité aux planches acquise sur les seuls contrôles statiques. Aucun APK intermédiaire.

---

## Complément refuge et qualification — 15 décembre 2026

CI 49533657047 : nouveaux tests des profils, des équipements/refuge et du modelé réussis, arrêt sur check-bag.py, dont le harnais isolé ne déclarait pas les trois constantes d'équipement ni la classe V4VisualState. Harnais corrigé : compile le mapping de production, contrôle les 55 références (28 existantes + 27 nouvelles) sur les 4096 cas de contexte et image. Nouveau test refuge RED/GREEN local : 248153 assertions ; atlas transparent 384×576 pour le niveau 2 des trois bâtiments (cheminée de forge, flèches du sanctuaire, auvent/provisions), combiné aux huit scènes pour distinguer les 27 états réels. Aucun changement de sauvegarde ou gameplay. Le rendu peint reste à affiner et la qualification complète reste à effectuer ; pas d'APK intermédiaire.

---

## Lot transversal V4 — 15 décembre 2026

Base 070ccf3d : CI 49530631449 intégralement réussie. 150 niveaux et replay identique. Nouveau lot sans APK :
- Cité/Salles : profils de parois continues sur 2/3 cellules, indices 88..102, atlas 768×1248 (+0,5625 Mio RGBA8 théorique par atlas). Comparaison sur les 144 cartes exportées hors Prison : 7187 overlays remplacés (3262 Cité, 3925 Salles), terrain et sol identiques ; aucun autre changement de relief. Les quatre régions non-Prison disposent désormais de ces profils, la Prison conserve son rendu spécifique.
- Équipements : 27 illustrations originales générées (12 bagues par apparence publique, 11 armures, 4 niveaux de chaussures/artefact), atlas 512×256, mapping sans divulgation d'identification/curse, rendu conditionnel Encre avec dimensions logiques natives préservées.
- Refuge : huit scènes 384×192 dans un atlas 768×768, pont et trois installations reflétant les acquisitions réelles. Fenêtre compacte avec détail, coût, confirmation, contrôle de l'achat et réouverture après sauvegarde. Aucun changement de progression ni de format de sauvegarde. Les niveaux 1 et 2 d'une installation partagent encore la même silhouette et diffèrent par le texte.
- Interface : finition bronze sur la zone RED_BUTTON du chrome, masques et autres zones inchangés. Personnages : lumière directionnelle sur les sept héros et les animations produites par CreatureArt, en préservant les contours alpha et les signaux chromatiques protégés. Ne pas extrapoler aux atlas spécialisés hors CreatureArt.
- Tests RED/GREEN isolés Java : 43824 profils, 597916 art des parois, 901007 illustrations, 568 mappings, 274001 finition ; régressions 8706 compact, 621952 cache, 2564301 rythme, 46704 longues voûtes, 128 voûtes. Comparaison générateur Gradle/isolé et qualification complète à confirmer par la nouvelle CI. Aucun test Android de ce lot.

| Chantier | État technique | Reste pour clôture graphique |
|---|---|---|
| Parois organiques continues | Étendues aux quatre régions | Vérifier les silhouettes à l'échelle de la salle et le raccord avec les portes |
| Profondeur et perspective | Reliefs longs et modelé améliorés | Vides, surplombs et plans de profondeur conformes aux planches |
| Liaison des volumes | Jonctions locales continues | Façades, sols et volumes doivent se lire comme un ensemble |
| Décors propres aux cinq régions | Palettes et profils distincts, Prison dédiée | Décors iconiques, variété et contrôle visuel par biome |
| Textures des objets | 27 équipements supplémentaires | Inventaire restant, vérifier les objets en jeu |
| Interfaces | Bronze et refuge illustré | Recomposition des autres fenêtres, typographie et lisibilité tactile |
| Héros et bestiaire | Modelé intégré sur sept héros et CreatureArt | Silhouettes, animations et boss spécialisés, contrôle en situation |
| Refuge | Huit états illustrés et achats reliés | Qualité picturale de la planche IX, différences visuelles niveau 2, recette appareil |

Demande utilisateur : enchaîner les huit chantiers jusqu'à leur clôture, sans proposer de version intermédiaire. Ne pas déclarer la liste terminée sur les seuls tests isolés ; comparer au référentiel V4 et qualifier le rendu et la fluidité sur appareil au jalon final. Pas de nouvel APK pendant la refonte.

---

## Lot parois continues — 15 décembre 2026

CI 31dab807 (49526382764) réussie, 150 niveaux et replay identique. Un seul virage élargi (graine 17, étage 11) : changer d'échelle. Lot suivant : profils continus des parois de 2/3 cellules dans les Égouts/Grottes, 15 indices 168..182, 183 réservé. 144 cartes hors Prison comparées : 9743 overlays remplacés (3340 Égouts,6403 Grottes), terrain, sol et autres overlays identiques. Tests RED/GREEN isolés : 36912 topologie, 298958 art ; régressions 2564301 rythme,621952 cache,8706 compact,128 voûtes,46704 longues voûtes. Atlas 768×2208 (+0,5625 Mio RGBA8 théorique par atlas sans mipmaps), compatibilité GL_MAX_TEXTURE_SIZE à mesurer sur Redmi. Aucun changement de terrain ou gameplay. CI du nouveau lot à qualifier. Les silhouettes restent trop rectilignes et les façades trop séparées, poursuivre la liaison des volumes puis décors et UI. Demande utilisateur explicite : pas de version intermédiaire, pas d'APK avant jalon graphique significatif.

---

## Lot virages organiques — 15 décembre 2026

Virages : ne modifier que TunnelRoom exact, niveau exact SewerLevel/CavesLevel, branche principale hors daily/replay, voisinage 3×3 entièrement intérieur, centre WALL strict, trois cellules EMPTY/EMPTY_DECO en L connectées, cinq voisins restants WALL stricts, centre non occupé. Une seule ouverture EMPTY_DECO par salle, déterministe et sans tirage. Ne pas modifier passerelles, portes ni salles de quête. Les anciennes graines peuvent varier ; contrôler routes et replay. Fréquence réelle non encore confirmée.

---

## Lot angles organiques et résidence des reliefs — 15 décembre 2026

Coins larges uniquement dans le whitelist existant, profondeur 1–4, branche principale, hors daily/replay. Min. 7×7 ; bloc intérieur 3×3 entièrement EMPTY/EMPTY_DECO, bordures WALL strictes, trois cases libres de heap/trap/plant/mob. Sinon repli au coin simple existant. Aucun tirage supplémentaire ; géométrie des anciennes graines potentiellement modifiée. Résidence : seulement les quatre reliefs régionaux exclusifs, après destruction de l'ancienne scène par Game.switchScene et avant construction des washes ; pas de suppression de l'atlas actif ni des ressources partagées/Prison/eau. Estimation RGBA8 maximale si les quatre précédemment chargés : 18 Mio -> 5,90625 Mio (Égouts/Grottes) ou 3,09375 Mio (Cité/Salles) ; économies théoriques 12,09375–14,90625 Mio, pas mesure appareil.

---

## Lot voûtes longues et couverture 25 étages — 15 décembre 2026

Voûtes longues : conserver les caps et les séquences de 1–3 cellules, répartir l'intérieur des longues suites en groupes complets de 2 ou 3, indices 160..166 ; 167 réservé. Aucun changement de terrain ou de sol. Une rangée atlas supplémentaire 96 px : +0,28125 Mio RGBA8 théorique par biome (sans mipmaps). Matrice étendue aux 25 étages de la progression principale, sans imposer une route de sortie directe aux boss verrouillés. Ne pas extrapoler aux sous-branches ni aux combats.

---

## Lot reproductibilité — 15 décembre 2026

Le guide garde son générateur indépendant (ne décale pas la RNG principale), initialisé avec `Dungeon.seedCurDepth() ^ 0x4755494445424F4FL`. L'herbe consomme un tirage par candidat, même en présence d'un objet ou personnage ; dans ce cas elle reste basse. Cela change potentiellement les résultats des anciennes graines mais pas les règles de hauteur ni d'occupation. Comparaison stricte uniquement pour profils neufs identiques ; pas de garantie de carte identique entre progressions de tutoriel différentes. Le type exact de l'occupant historique reste non confirmé.

---

## Lot voûtes et diagnostic herbe — 15 décembre 2026

Voûtes : atlas 768 × 1920 inchangé, réutilisation des indices 16,32,79,111 uniquement en overlay des Égouts/Grottes. Candidats : mur existant au-dessus d'une façade, aucun relief existant, raccord gauche/droite déterministe ; portes secrètes traitées comme murs. Le filtre natif skipCells de PrisonWash reste appliqué. Ne pas étendre sur sol ou landmark. Traces de peinture en diagnostic opt-in, sans tirage additionnel. La cause exacte de la divergence herbe reste inconnue.

---

## Lot raccords et reproductibilité — 15 décembre 2026

Choix technique : étendre les atlas compacts à 768 × 1056, conserver les 38 indices d'architecture existants ; réserver 38,39,86,87 ; 46 raccords secs 40..85. Les seuils, statues, étendues d'eau et EMPTY_SP gardent leur apparence native. Pas de modification de collision ni de zoom. Diagnostic de génération activé seulement par propriété JVM `abyss.trace.generation` pour graine 1 étage 1 branche 0 ; deux JVM et profils séparés, sans toucher aux tirages.

---

## Lot P0 post-alpha.35 — 15 décembre 2026

Choix technique de ce lot : varier les modules déjà qualifiés plutôt que changer les dimensions de l'atlas ou les collisions. Le cache ne considère équivalents que les terrains partageant les prédicats du relief ; la visibilité et le terrain natif restent indépendants. Les portes et changements non équivalents déclenchent une reconstruction. Le rendu Android et les gains de performances restent à mesurer.

---

## Volumes et mesures · 15 décembre 2026

Choix techniques réversibles sur [71272d10](https://github.com/asticosse/shattered-pixel-dungeon/tree/71272d100a68a1083216dd4d361619350f85fd5e). Les atlas régionaux sont générés à la compilation. Les sommets de murs utilisent la couche latérale existante. Les repères interactifs et les éléments personnalisés ont priorité. Les tabliers des Grottes utilisent uniquement des sols déjà présents entre deux rives. Le masque de collision et les règles de progression restent ceux du jeu. Les métriques Encre sont agrégées localement par scène sans envoi réseau. Les planches sont comparées sur des cartes identiques et séparément des mesures en jeu. [Méthode](TESTS.md).

---

## Cinq régions · 15 décembre 2026

La Prison occupe un seul étage. Les planches XIII, V, VI, VII, VIII, XI, XII et IX constituent la cible finale. Voir la [direction artistique](DIRECTION_ARTISTIQUE.md). Choix de mise en œuvre réversible pour préserver les 25 étages principaux et les quêtes existantes, Prison au 6, premières Grottes aux étages 7 à 10. Les paliers d’économie et la logique du boss sont indépendants du décor. La répartition définitive des autres étages reste ouverte.

---

## Historique des lots antérieurs

## Profondeur et commandes · 15 décembre 2026

La profondeur fait évoluer les matériaux de la Prison sur la carte existante. Les variations restent déterministes et indépendantes du personnage. Le sac, l’attente et l’examen reçoivent des médaillons. Les raccourcis restent configurables. [Ressources, calcul mémoire et limites](PRISON_PROFONDEUR.md).

---

## Prison et code ouvert · 15 décembre 2026

Le joueur a choisi B le 15 décembre 2026. Développer Les Abysses comme jeu commercial à code ouvert dans la continuité d’Android alpha.34, code 971. Conserver le socle et ses mentions, tracer les modifications et les ressources. Garder les sources correspondant à chaque binaire. Aucune mise en vente, publication, création de version publique ou diffusion automatique n’est autorisée par ce choix.

Les images de ferronnerie et de calcaire ont été générées pour ce lot à partir de la colonne Prison de la planche XIII du dossier V4. [arcades.jpg](art/arcades.jpg) est l’entrée du générateur [PrisonInk](art/PrisonInk.java). [floor.jpg](../../core/src/main/assets/abyss/v4/floor.jpg) est à la fois le sol visible et la source de sa variante assombrie. Les fonds de barre utilisent bag.jpg de la reprise précédente. Les droits de diffusion de l’ensemble des ressources restent à examiner.

---

## Reprise Android · 15 décembre 2026

La demande de reprise de l’alpha.34 prime sur les anciennes consignes M8. Les notes sur les insuffisances graphiques restent valables. La référence fonctionnelle est le jeu Android complet. La référence visuelle reste le cahier V4 illustré. La question sur une réécriture appelle une [évaluation](REPRISE_971.md). Aucun changement de moteur décidé.

## Historique antérieur à la reprise

## M8 · 15 décembre 2026

Retour du joueur sur M7.3, vidéo 1000060754.mp4 de 96 s. Cohérence 0/10, décor 3, personnages 2, animations 2, objets 0, interface 1, fluidité 5, fidélité 2. Le rendu par surimpression sur les anciennes cases est écarté. La composition de la planche XIII prime. L’héroïne encapuchonnée reprend le visuel de cette planche pour cet essai seulement. Le choix du Chevalier reste valable. Les règles du prototype ne modifient pas les règles du projet.

---

## M7.3 · 14 décembre 2026

La validation du pilote devient utile après regroupement des travaux sur géométrie des rives, seuils, acteurs, objets et interface. Le test démarre avec un héros débutant à l’étage 6. Ne tirer aucune conclusion d’équilibrage d’une mort rapide. Ne pas traiter une simulation Java2D comme une capture Android. Les conditions de redistribution restent à étudier avant toute diffusion. [Registre et provenance](QUALIFICATION_M73.md).

---

## M7.2 · 14 décembre 2026

Les sept captures 1000060743 à 1000060749 concernent M7.1. La mort du Guerrier à l’étage 6 ne suffit pas pour rééquilibrer le jeu. Conserver les règles et le calendrier des animations. Utiliser les mêmes données visuelles pour les secrets et leur terrain apparent. Limiter les remplacements aux scènes pilotes. Le squelette Vault conserve son rendu.

Ressources M7.2 · actors.png est une nouvelle illustration générée pour ce projet le 14 décembre 2026. PrisonInk.java en tire le médaillon et compose relief.png avec bars.png de M7.1. Conserver l’historique et vérifier les droits du socle et des ressources avant publication.

## Consignes et canal Encre · 14 décembre 2026

Le joueur abandonne le développement précédent. Réemploi ou réécriture autorisés dans V4. Nouvelles parties systématiques, sans migration des anciennes sauvegardes. Livraisons regroupées, éléments de reprise actualisés à chaque étape. Poser une question si une correction, un manque d’information ou une décision déterminante le nécessite. Pas de test systématique demandé au joueur. Les APK sont réservés aux versions de test et aux demandes expresses. Préparer la mise à jour depuis le jeu via un paquet de test à signature stable.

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

## Décision active M6e
Conserver la distinction fonctionnelle anneaux extérieurs/panneaux intérieurs des radiaux, les sources classiques, les indices et l'alpha. Les 3 variantes du fork sont générées pour Abysses seulement. Revue transversale M6e ouverte ; pas d'APK intermédiaire. Les textures ne sont pas définitives.

Retour utilisateur du 14/12/2026 sur alpha.33 (970, 6a2dde1) : 8/8 validés — mise à jour sans désinstallation, démarrage/nouvelle partie, lisibilité des sept héros et ennemis, qualité murs/sols/portes/objets, lisibilité interfaces/talents, fonctionnement arènes/événements, fluidité générale, bannière de défaite. Aucun défaut rapporté. Modèle appareil, mesures mémoire et cas rares détaillés non renseignés. Validation fonctionnelle déclarative, pas validation artistique définitive.

Demande utilisateur : produire maintenant un APK de test, avant la finition M6, sans déclarer les textures définitives.

La règle historique de défense obligatoire est remplacée par une rencontre facultative par étage admissible. L’ordre M1 à M8 est une proposition de planification. La couverture précède l’harmonisation. [Sources et périmètre](AUDIT_2026_12_14.md) · [Plan actif](PLAN_DEVELOPPEMENT.md)


---

## Archives antérieures au 14 décembre 2026

Les consignes et les priorités ci-dessous décrivent leurs versions respectives. En cas de divergence, appliquer la section active en tête de document.

# Décisions et hypothèses

| ID | Date | Décision | Statut / justification |
|---|---|---|---|
| D001 | 2026-12-11 | Amont v4.0.3 figé | Vérifié via GitHub ; ne pas mettre à jour sans analyse. |
| D002 | 2026-12-11 | Les Gardiens des Abysses, fr.abyssguardians.game, Java/LibGDX | Nom et identifiant provisoires proposés, code de l'overlay ; garder les packages historiques. |
| D003 | 2026-12-11 | VersionCode initial 934 | Conserver plancher compatibilité amont 932. |
| D004 | 2026-12-11 | Défense au tour par tour ; deux spawns internes | Proposition réversible pour limiter la complexité. |
| D005 | 2026-12-11 | Profil permanent séparé, crédit unique par expédition | Exigence utilisateur ; implémentation à concevoir et tester. |
| D006 | 2026-12-11 | GitHub source de vérité et CI manuelle | Proposition pour continuité et consommation de ressources. |
| D007 | 2026-12-11 | Gratuit/hors ligne sans publicité au départ | Hypothèse de conception, pas de garantie technique actuelle. |

Ajouter les changements de cap et les conséquences de migration ; ne pas supprimer une décision historique, la marquer remplacée.

## 2026-12-12
- Distant retenu : asticosse/shattered-pixel-dungeon ; master reste intact, développement sur abyss/develop. Pas de changement de branche par défaut sans décision utilisateur.
- CI déclenchée par [build apk] dans un commit poussé sur abyss/develop, puisque workflow_dispatch exige la présence du workflow sur la branche par défaut. Aucun secret de signature stocké. Le premier APK CI sera signé debug avec clé du runner ; ne pas supposer que deux builds CI auront la même signature.
- Pour la salle prototype, déplacements ennemis sur 4 voisins ; pas de diagonale. Le relais est un objectif virtuel accessible, les cases de spawn et le relais réservés. La rune occupe une case de construction, mais ne bloque pas la traversée. Une baliste bloque. Le test ignore les obstacles mobiles ; l'intégration devra vérifier les ennemis présents et le héros.

## Alpha.3
- Une apparition par tick autorisé par le moteur, décompte seulement après placement réussi ; pas de perte de vague si point occupé. Les identifiants d'acteurs doivent être uniques dans le moteur. En préparation, lancement manuel de chaque vague ; paramètres réversibles.
- WaveState conserve les identifiants encore actifs lors de la défaite pour le nettoyage par l'adaptateur. L'interface récompense ne garantit pas la transaction durable : le marqueur et le gain doivent être sauvegardés ensemble. Le snapshot en mémoire ne constitue pas encore un format de sauvegarde sur disque.
- Le fork est désormais autorisé ; conserver `master` intact, écrire uniquement sur `abyss/develop`.
- CI : API 36 explicitement pour le candidat debug faute de paquet 37 disponible sur le runner ; référence et valeur Gradle par défaut API 37. Ne pas considérer le build API 36 comme une validation de cible API 37.

## Alpha.4
- Format WaveState v1 borné et validé, enregistré dans le Bundle de Level seulement si le relais existe. Anciennes sauvegardes sans champ : null. Données malformées/version inconnue : exception explicite (pas de réinitialisation silencieuse ni de gain dupliqué). À tester avec le moteur, notamment sauvegardes endommagées ; définir le comportement de récupération avant version publique.
- Français par défaut en absence de préférence ; choix enregistré conservé. Pas de changement de signature ni d'API de référence.

## Alpha.5 — décision utilisateur et périmètre prototype
- D004 remplacée concernant le caractère facultatif : exploration puis activation du levier dans la salle des escaliers ; descente après victoire finale. Le concept s'applique à terme à chaque étage ; boss et passages alternatifs à concevoir.
- Test initial limité étage 1 des nouvelles parties normales ; anciennes parties et autres étages non bloqués. Levier/relais fusionnés visuellement ; sprite amont provisoire, soutien fixe gratuit 2 dégâts/tour portée 4. Ennemis 6 PV, dégâts 2, IA de déplacement originale provisoire (diagonales possibles). Trois vagues automatiques, perte autorise retry par levier (pas de récompense ni XP/butin, statistiques de kills amont à auditer). Ces choix réversibles évitent le softlock mais ne constituent pas l'équilibrage final.

## Alpha.6
- Budget de départ fixe 8 pour tester sans dépendre des ressources du donjon. À terme matériaux gagnés pendant l'exploration. Coûts 5/3 et effets 4 dégâts/Slow rayon 1 provisoires ; aucun remboursement/recharge au retry. Construction possible durant une vague en restant adjacent au levier ; confirmation gratuite, construction un tour. Visuels terrain statue/socle provisoires ; pas de prévisualisation graphique de portée ni de réparation/démontage. Constructions non destructibles pour ce prototype. Quatre directions pour la vérification conservatrice, IA originale toujours diagonale. Chutes potentiellement contournantes non corrigées.


## Alpha.7
Deux monnaies séparées. Fragments crédités immédiatement hors inventaire, dès étage 2 pour réduire farm de morts immédiates; clé UUID de run + profondeur, pas de réattribution après reprise. Réserve d'atelier coût 3, +1 matériau pour nouvelles runs. Pacte initial automatique, seulement décès de combat hostile sans ankh en case sûre, une fois par run; exemple de boss à chaque étage à concevoir. 15% des UUID sur premier décès admissible, pas 15% de toutes les morts. APK compilé exigé pour qualifier une alpha. Même applicationId et clé privée propriétaire; bouton ouvre le workflow, téléchargement/installation intégrés futurs.


## Alpha.8
Menu principal systématique au démarrage normal, même sans run, demandé par utilisateur. Démontage hors vague active : moitié du coût arrondie vers le bas (baliste 2, rune 1). Réparation relais pendant la vague : 1 matériau, jusqu'à 8 PV, 1 tour. Coûts provisoires. Prévisualisation par impulsion sur cases visibles et confirmation. Pas de temps dépensé avant validation.


## Alpha.11
Bastion permanent, monnaie fragments partagée avec bâtiments. Deux talents communs (2/3), deux branches de trois (3/4/6), finaux exclusifs, choix sans réinitialisation pour ce prototype. Coût d'un chemin final 18 fragments, tous les nœuds compatibles 25. Artillerie portée 5 dégâts 7 ; réseau rayon 2 durée 3 ; bonus hors défense +1 dégâts de base et +2 PV. Paramètres provisoires. Les autres arbres et la mobilité des balistes sont hors alpha.11.


## Alpha.12
Éclaireur : coût chemin 18 fragments, maximum compatible 25. Précision +2 score, vigilance +1 esquive, recherche volontaire +1 rayon, pièges +10 points de probabilité passive, explorateur +1 rayon passif, pas léger +5% vitesse, réflexes +2 esquive, voltigeur +15 points vitesse. Choix final exclusif, valeurs provisoires. Ne pas modifier le champ visuel ni la génération de cartes.


## Alpha.13–14.1
Décisions utilisateur : fin des trois vagues obligatoire même si pylône détruit ; escalier seul en cas de perte du pylône, coffre en cas de succès intact. Suppression du retry. Accès technique direct pour tests, grille de portée sans fenêtre de confirmation centrale, explication fragments au camp. Première spécialisation des six arbres de classe (12 talents existants enrichis, points acquis préservés). Choix provisoires développeur : récompense 50+25×étage or, accès technique uniquement avant lancement, double toucher pour construire, disparition des obstacles et séparation du givre des runes. Ancien ralentissement générique antérieur à alpha.14.1 peut expirer normalement. Trois propositions tactiques à arbitrer : intentions, commandes actives, ennemis spécialisés.


## Alpha.15
Le coffre privilégie une case libre adjacente, sinon la case disponible la plus proche ; ne supprime pas les objets existants. Exclure les salles du pylône de la génération standard d'objets, sans réduire le nombre global. Outils de test permanents dans cette alpha : compteur séparé de crédits de test, utilisables pour les achats ; ne pas assimiler à des fragments trouvés en jeu. +5 niveaux via earnExp, plafond 30. 66 talents de base et 36 sous-classe dotés d'un effet lié à la défense. Les talents d'armure restent à traiter. Valeurs provisoires.


## Alpha.16
Ordres tactiques accessibles à proximité du pylône : deux ordres partageant une recharge de 4 ticks actifs, pas de dépense de matériaux, coût 1 tour. Première version des intentions : information descriptive selon la situation, pas de prédiction garantie de case suivante. Valeurs provisoires.


## Alpha.17
Choix provisoires : upgrade 2 matériaux/1 tour, mouvement 2 cases/2 tours gratuit, amélioration non remboursée. Déplacement et upgrade avant ou pendant vague, démontage hors vague. Preview déplacement montre rayon théorique ; ligne de tir réelle au combat. Pas de nouvelle catégorie de tour dans ce lot.


## Alpha.18
Reset technique conserve fragments naturels et achats si finançables par ces fragments ; sinon tous les achats sont remboursés avant suppression des crédits de test, confirmation claire. Les achats historiques ne sont pas attribués à une origine de financement. Nouveau tower type bobine électrique, paramètres provisoires. Quatre coins sélectionnés uniformément parmi libres avec pseudo-aléatoire déterministe par run/étage/vague/ordinal.


## Alpha.19
Choix provisoires développeur : Gardien coûts identiques aux autres arbres, spécialisation Rempart/Survivant, effets additifs. Extension à 20 étages ordinaires, mêmes 3 vagues et 30 PV pylône, difficulté progressive à équilibrer. Pactes choisis avant la mort (sécurité du moteur), refus possible, pas de réanimation interactive ni boss supplémentaire original. Horde remplace un assaillant par un champion. Pixel art procédural sur carte sans remplacer les textures originales, indicateurs de cible probable uniquement, pas de prédiction exacte. Les anciennes cartes générées ne sont pas converties.


## Alpha.20
Utilisateur retient direction 3 HD néo-rétro, dark fantasy sobre adulte, FX modernes et exige véritables sprites au lieu d'icônes superposées. Les runs sont recommencés à chaque test : anciennes sauvegardes de parties ne doivent pas freiner les refontes. Ne pas effacer volontairement le profil du camp. Atlas initial trois tours × deux rangs, résolution 48×48, terrain dédié. Visuels produits par générateur original, effets courts sans modifier gameplay.


## Alpha.21
Choix visuels : assaillants humanoïdes masqués, silhouettes et palettes spécifiques à leur rôle, états du cristal. Atlas indexé transparent 48 px par pose, échelle logique 1/3. Les sprites sont utilisés par MobSprite et non des pictogrammes. Seuil de fissuration 15 PV.


## Alpha.22 — décision d'implémentation
Produire une passe globale et reproductible sur les ressources existantes en une version, avec dérivés PNG et repli natif. Limiter le 2x aux atlas <=1024 par côté et <=262144 pixels source pour la mémoire GPU ; les autres restent 1x avec palette. Conserver les couleurs très saturées, les alpha techniques, les identifiants, animations et collisions. Les formes non Abyss restent des dérivés des assets amont, pas des redessins originaux. Pas de changement de sauvegarde ou signature.


## Alpha.23
L'utilisateur exige une refonte réelle de chaque asset. Procédural vectoriel dessiné à partir de formes spécifiques, à 3x ; source utilisée uniquement pour taille et cellules occupées. Les 20 nouveaux atlas constituent un lot, pas la refonte intégrale. Un inventaire distingue la couverture réelle. Les anciennes textures non redessinées restent transitoires pour éviter des régressions. Aucun changement de gameplay.


## Décision utilisateur après alpha.23
La défense devient une salle facultative indépendante de la sortie. Réussite : coffre or ou équipement ; échec : suppression des assaillants et fin définitive de la salle. Aucune condition de descente. Graphismes alpha.23 rejetés : proportions et textures. Pixel art HD original, bords lissés, rendu dessin/peinture mais net ; quatre directions à comparer. Voir OPTIONAL_DEFENSE_ART_BRIEF.md.


## Alpha.24
Utilisateur : style A, couleurs D, décor animé. Décision d'implémentation : premier lot guerrier original raster, pas de réutilisation de la géométrie alpha.23 ; palettes d'armures provisoires ; 4x atlas, échelle +12 %, halos décoratifs et particules sans RNG ni effet de jeu. Le reste revient aux dérivés alpha.22. Pas de changement gameplay ; défense facultative reste en attente.


## Alpha.26 — salle Tower Defense facultative
Une salle spéciale indépendante à accès unique est générée sur les étages ordinaires éligibles (1–24 hors boss, branches et défis quotidiens). Les sorties natives reviennent ; progression libre à tous les états. Coordonnées internes persistées et distinctes de la sortie. Destruction du pylône : DEFEAT terminal, annulation des spawns, retrait des assaillants sans butin/XP, démontage des tours, aucun coffre. Victoire : un coffre unique, tirage provisoire 50% or, 1/6 arme, 1/6 armure, 1/6 bague, niveau du donjon. Si le joueur quitte l'étage en cours de défense, la rencontre reste enregistrée et reprend à son retour. Anciennes salles conservées pour lecture, états détruits migrés vers DEFEAT. Tests des règles et sérialisation adaptés ; CI et test Android à confirmer. Pas de RED local exécuté ni de revue indépendante. Aucun nouveau redessin, alpha.25 visuel conservé.

## Alpha.28 — arènes d’escalade et pièges portables
Décisions utilisateur : mode D, dégâts conservés en cas de victoire, mort en arène = éjection avec PV d'entrée, salle scellée, élite optionnelle, pièges inconnus ramassables/posables et barre de vie, choix avant la salle et bénédiction après succès.
Implémentation : WaveState mode arène distinct, codec 4; 3/5/7 ennemis puis champion unique, choix de l'autel à chaque palier, aucune vague automatique. Pylône invulnérable, pas de construction ni matériaux. Capture PV au premier pas dans la salle avant activation, porte murée pendant le défi, échec terminal et nettoyage des assaillants. Hero.die intercepte avant ankh/pacte. Restauration plafonnée à PV max actuel, 3 tours d'invulnérabilité, pas de remboursement des consommables; abandon par téléportation hors salle = échec sans restauration. Si case de sortie occupée, recherche d'une case sûre hors arène. Pas de rollback de l'inventaire, temps, états ou ressources. Coffre unique au palier choisi; élite : équipement +1 ou coffre du palier 3 et bénédiction majeure. Faveurs initiales : bouclier 6, hâte 8 tours ou qualité du butin +1 / or +25%. Bénédiction de sortie : adrénaline 10 tours, majeure 40 tours. Valeurs provisoires. Anciennes salles et codec conservés en lecture.
Pièges : un mécanisme aléatoire sur chaque étage ordinaire éligible, ramassable en sac, étiquettes aléatoires stables par partie, identification par pose ou parchemin, reconnaissance des types persistée. Pose adjacente libre, coût 1 tour, 4 maximum par étage, pas sur angles d'apparition. Acteurs alliés immobiles avec sprites des anciennes tours, barre de vie toujours visible, 8/6/7 PV, dégâts 2/1/1, portée 3/2/2, activation tous les 3 tours au plus, perte 1 PV à chaque activation, récupération sans régénérer les PV. Givre : Slow 2 tours; électrique : jusqu'à 2 cibles. Tous les héros peuvent les utiliser hors arène. Icône inventaire générique provisoire. Les anciennes extensions de talents de classe sont désactivées en arène et leurs descriptions retirées; anciens bonus du camp inactifs dans les nouvelles arènes mais menus/arbres et remboursement restent à refondre.
Prochaine étape : classe spécialisée « Fossoyeur de fer » / « Artificier déchu » (nom provisoire), arme initiale et pièges identifiés, deux spécialisations (sapeur contrôle / mécaniste durabilité), arbres et intégration des interfaces; audit des switches HeroClass avant ajout; refonte camp en préservant les fragments; remplacement visuel des héros en déchus. Aucun nouveau sprite héroïque dans ce lot.
Vérifications : nouvelles suites ArenaEscalationTest et TrapRulesTest intégrées à preflight. RED local non exécuté, CI et validation appareil à confirmer. Test moteur indispensable pour mort, ankh, DOT, sortie bloquée, téléportation, maintien des dégâts, reprise sauvegarde, pièges et interactions. Revue indépendante non réalisée.

## Alpha.29 — équilibrage des épreuves
Retour utilisateur : arène trop difficile, échec doit rendre seulement un tiers des PV d'entrée. Nouvelles vagues 2/3/4 puis 1 champion, 9 adversaires ordinaires au total contre 15 (-40%), limite de 2 assaillants actifs simultanément. Récompenses et faveurs conservées. Pas de soin entre vagues ; dégâts conservés en cas de victoire. Éjection après mort : max(1,min(PV max actuels, floor(PV entrée/3))), porte scellée et assaillants retirés, invulnérabilité de 3 tours inchangée. Les rencontres historiques non-arène gardent 3/5/7. Les sauvegardes alpha.28 d'une vague active peuvent finir le contingent déjà enregistré, puis utiliser le nouveau barème; validation conserve la borne historique. Nouveaux départs utilisent exclusivement 2/3/4/1. Saboteur d'anciennes tours retiré de la composition des nouvelles vagues ; chargeur et garde en troisième vague selon profondeur. Description du champion corrigée. Les mécanismes inconnus ne dévoilent plus leurs PV (identification par comparaison des durabilités supprimée).
Vérifications : ArenaEscalationTest enrichi avec 14 400 couples de PV, limite d'apparition, état terminal, sauvegarde et roster. CI alpha.28 confirmée réussie (49087182990). CI alpha.29 à vérifier; RED local non exécuté; test réel Android non effectué. Pas de modification artistique ni de nouvelle classe dans ce lot. Camp et Artificier restent prioritaires.

## Décision de chantier M6
L'alpha.33 reste la référence fonctionnelle ; ordre M6a–e selon la charte. Ne pas modifier le gameplay validé ni produire d'APK intermédiaire sans demande.


## M6b2/M6c2
Conserver la taille des héros et les silhouettes de l'alpha.33. Renforcer le contraste de la troisième rune, sans modifier la règle d'activation. Neuf finitions de matière par famille, pas de filtre global ni d'effet ajouté. Revue des atlas et validation Android à venir.
