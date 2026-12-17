# Les Abysses · Cible illustrée du 15 décembre 2026

## Sorties aléatoires et référence graphique · 17 décembre 2026

La planche XIII guide l’ambiance, les proportions, la profondeur et la continuité des décors. Chaque étage peut avoir un plan original et une sortie dans toute direction. Une sortie en bas à gauche est un résultat valide. Garder le cadrage portrait indépendant de la génération. Évaluer par exemple les méandres et les reflets des Égouts, le rythme des alcôves de la Prison, le vide sous les ponts des Grottes, les courbes monumentales de la Cité et les nervures des Salles démoniaques. Varier les silhouettes et les chemins à chaque partie.


## Encre · Bestiaire des Égouts, Refuge et raccourcis · 16 décembre 2026

Code [f73a4208](https://github.com/asticosse/shattered-pixel-dungeon/commit/f73a4208d2bf163cb91a6bdeef670da10f1d15b3) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49784987868) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

Le rat se distingue par la ligne de son dos, les pointes de sa fourrure, sa patte levée et deux pelages. Le serpent déplace sa courbe en S, relève la tête et projette la langue lors de l’attaque. Comparer les silhouettes en déplacement à la largeur d’une case, surtout contre un jambage sombre. Le Guerrier reste à 1,10.

Au Refuge, la galerie éclairée, les stalactites et les racines situent l’îlot. Le dessin doit laisser les bâtiments identifiables aux niveaux 0, 1 et 2. Contrôler leur lecture en petit format. Pour XIII, traiter ensemble la hiérarchie du bandeau et la silhouette des cinq commandes sans masquer le terrain. L’évaluation en jeu reste ouverte.

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

[538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · Le pilote combine les pierres patinées, les arches enracinées et une lanterne chaude au-dessus d’un renfoncement vert sombre. Les arches ont une portée de deux ou trois cases. L’ombre prolonge le bas de la voûte jusqu’à la façade. À proximité d’une porte, le jambage se limite au mur latéral. Une rive existante prime sur le reflet supplémentaire.

Les extraits du [comparatif technique](qa/SewerWitness.java) couvrent deux seuils à 96 px par case, sans personnage ni brouillard. Vérifier la lisibilité du passage et la profondeur en mouvement par rapport à XIII et V. Les proportions du Guerrier ont été comparées à zoom fixe dans [les tests](TESTS.md). La pose d’attaque reste à voir près du pilier. La fidélité demeure notée 1/5 sur le dernier APK évalué.

---

## Historique · Laboratoire et Égouts · 16 décembre 2026

Le [témoin des Égouts](LABORATOIRE_ANDROID.md) permet de retrouver la scène sur une même version. La règle des roues est intégrée en [7d7dbdaa](https://github.com/asticosse/shattered-pixel-dungeon/commit/7d7dbdaab9419d7eecfa268bf781e666becfe7b3). Vérifier la répartition des arches secondaires en mouvement, la variation des piliers et la continuité avec l’eau et le passage. Rouvrir les planches XIII et V avant de modifier les raccords. Le Guerrier et les éléments du décor doivent être évalués au même zoom. La note de fidélité de la dernière recette reste à 1/5 tant que le joueur n’a pas réévalué la scène.

---

## Références originales récupérées — 15 décembre 2026

Le ZIP exact Abysses_V4.zip (42 598 538 octets) a été récupéré et ouvert. Les neuf planches originales et trois documents sont identifiés par [le manifeste](references/manifest.json). [Procédure permanente](references/README.md) et `check-reference.py` : intégrité du ZIP et des douze membres, test positif et refus d'une archive absente/altérée observés localement. Les fichiers d'origine restent privés dans la bibliothèque, le dépôt étant public. Chaque session doit rouvrir les planches pertinentes avant production visuelle. Ne pas substituer des aperçus d'atlas. Comparaison réelle XIII / Alpha.36 à 01:05 : héros disproportionné, raccords de portes et parois discontinus, profondeur insuffisante. Premier ajustement du dessin spécial Guerrier (1,50 → 1,10, -26,7 %, ancrages inchangés), test de proportions ajouté au contrôle existant ; CI et rendu téléphone à qualifier. Aucun APK. La composition de salle demeure le P0.1 ; menu et sélection validés ne sont pas à refaire. Ne pas considérer les objectifs Alpha.37 comme acquis.

---

## Retour Alpha.36 — priorité à la fidélité visuelle (15 décembre 2026)

[Recette utilisateur et audit vidéo](RECETTE_ALPHA36.md) : installation et menu/sélection 5/5, environnements et profondeur 3/5, continuité/acteurs/interfaces 2/5, fluidité 4/5, fidélité 1/5. La validation technique ne vaut pas validation artistique. Cette décision de reprise remplace les anciennes priorités de simple multiplication des textures. P0 : retrouver les planches V4 originales, produire une scène témoin Égouts cohérente au niveau salle/couloir, traiter raccords portes/parois/eau et profondeur, harmoniser échelle des acteurs/objets et interfaces/refuge. Garder la grille logique, les règles de jeu, le menu et le canal signé. Étendre aux cinq régions seulement après preuve visuelle ; Prison un seul étage. Pas de nouvelle palette arbitraire, pas de refonte de gameplay, pas d'APK intermédiaire. Les références illustrées n'ont pas été retrouvées lors de cette recette : comparaison directe à effectuer avant de présenter un rendu comme fidèle. Aucun test appareil des régions tardives dans la vidéo échantillonnée. Objectifs de sortie proposés détaillés dans la recette.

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

Le lot précédent n'a donné que 3 angles larges sur 150 niveaux : effet visuel global insuffisant. Les virages isolés sont maintenant élargis dans les tunnels compatibles, sans changer les textures. Ne pas présenter ces variations géométriques comme la refonte finale ; reprendre ensuite la silhouette organique continue à plus grande échelle, comparer aux planches V/XIII.

---

## Lot angles organiques et résidence des reliefs — 15 décembre 2026

Contours : nouvelle variante de coin en L sur trois cases des Égouts, uniquement dans les salles ordinaires compatibles. La taille et la fréquence réelles restent à mesurer sur la matrice native ; ne pas assimiler cette modification à une refonte complète des silhouettes. Aucun nouvel atlas ni modification des planches. Prochain chantier : formes variées et raccords de passages, puis UI.

---

## Lot voûtes longues et couverture 25 étages — 15 décembre 2026

Voûtes longues Égouts/Grottes : continuité sur 2–3 cases, crêtes irrégulières et nervures régionales sans rupture à l'intérieur du motif. 7 indices ajoutés par atlas, joint avec les anciens caps pixel-exact aux extrémités. Montage hors moteur sur cartes d8ed9ad8, fonds neutres. La géométrie des salles reste trop rectiligne par rapport aux planches V/XIII ; ne pas présenter cette étape comme une refonte finale.

---

## Lot voûtes et diagnostic herbe — 15 décembre 2026

Élévation des Égouts/Grottes : extension de la silhouette vers les murs épais, crête irrégulière, pierre et matière minérale distinctes, ombre de contact sur la façade. 4 indices existants non utilisés par atlas, aucune augmentation des dimensions. Comparatif hors moteur sur cartes d847ce9c, fonds neutres. La répétition à l'échelle d'une case reste visible : chantier de variation à grande échelle ouvert. Fidélité aux planches V/XIII et rendu appareil non validés.

---

## Lot raccords et reproductibilité — 15 décembre 2026

Raccords secs de la Cité et des Salles démoniaques : 46 modules par région avec marbre chaud ou matière rouge brune, angles arrondis, liseré et ombre de contact, transparence centrale. Atlas étendus à 768 × 1056, soit +1 769 472 octets RGBA8 théoriques par atlas sans mipmaps ; 38 modules existants inchangés. Montage local sur vraies cartes de 6bd57419 à fond neutre, hors moteur. Les contours restent trop proches de la grille : prochaine priorité, volumes de grande hauteur et silhouettes plus continues, en particulier les Égouts et Grottes.

---

## Lot P0 post-alpha.35 — 15 décembre 2026

Comparatif post-alpha.35 : rythme des travées moins mécanique sur les quatre régions ; recomposition à échelle identique de cartes générées par le moteur, hors moteur et sans acteurs. Aucun nouvel atlas. Cette étape ne suffit pas à atteindre V/XIII : poursuivre les silhouettes continues, les angles rentrants, la hauteur, la variété des parois et les ombres.

---

## Architecture peinte du 15 décembre 2026

[Sources du rendu](https://github.com/asticosse/shattered-pixel-dungeon/tree/71272d100a68a1083216dd4d361619350f85fd5e) · [Générateur](art/RegionalFloorArt.java) · [Planche source du projet](art/arcades.jpg) · [Protocole de comparaison](TESTS.md)

Le 15 décembre 2026, génération originale pour Les Abysses avec OpenAI ImageGen. La planche de 1 536 × 1 024 est conservée pour la fabrication sous forme JPEG 1 152 × 768, qualité 91, sous-échantillonnage 4:4:4. Empreinte SHA-256 du JPEG `e4d3f0f0ebf742305c1dfe245de85c1d67f7993683b22441424f900d4b359ca8`. Quatre bandes de deux motifs, découpées à la compilation pour des largeurs d’une à trois cases. Conserver ce fichier dans les sources des futurs binaires. Les mentions et licences du socle sont conservées. Aucune diffusion publique.

| Région | Motifs | Couverture des atlas de relief |
|---|---|---|
| Égouts | Roue de cuivre, grilles et racines | 149 modules, 768 × 1 920 |
| Grottes | Fossile, champignons et ponts d’os | 153 modules, 768 × 1 920 |
| Cité | Vitraux et bibliothèque | 38 modules, 768 × 480 |
| Salles démoniaques | Œil ambré, côtes et membranes | 38 modules, 768 × 480 |

La Prison garde son atlas propre et son unique étage. Les deux atlas compacts réservent 12 façades, 7 parois, 4 couronnes et 15 raccords. Coût RGBA8 théorique par atlas sans mipmaps, 768 × 480 × 4 = 1 474 560 octets, soit 1,41 Mio. Pour chacun des grands atlas, l’ajout de 192 lignes représente 768 × 192 × 4 = 589 824 octets, soit 0,56 Mio. La mémoire réelle et le filtrage sur téléphone restent à contrôler.

Le comparatif des cartes témoins montre le remplacement des façades et l’arrondi de certains angles du canal. Le tracé reste surtout orthogonal et les motifs se répètent sur les longues parois. Les proportions, ombres, superpositions, passages et contrastes doivent encore être revus dans le moteur.

---

## Qualification du lot post-alpha.35 · 15 décembre

[CI 49506487190](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190) réussie sur [f2c9de5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/f2c9de5c24489ef3fd66ac624c01257a5d20ec2e) : 84 cartes natives, 135 814 assertions, 11 cellules de pont et 11 coins organiques, 18 768 assertions ponts/bois, 1 266 cache/atlas, 1 024 configurations de coins, 203 contrôles moteur, 130 modules dans chaque atlas, génération et cmp réussis, 2 300 fichiers suivis. Artefact [16862082774](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190/artifacts/16862082774), SHA-256 ZIP `cf4e4eaf2179f2d46c8cf14dc1d3fd9b5206b08468e659d67a3ca17cd7145b0c`, récupéré et vérifié. RED initial sur cache absent ; correction de la jonction du bois puis adaptation de la vérification des sols spéciaux : sept EMPTY_SP avec passable=false/solid=false/avoid=false natifs sur graine 77777 étage 4, comportement préservé, cause précise non établie ; test vérifie l'identité des flags et exclut le bord de carte. Aucun APK produit depuis alpha.35 / 972.

Le montage hors moteur montre des matériaux plus homogènes et une eau plus sombre, mais les façades restent de petites formes répétées, les silhouettes essentiellement quadrillées. 11 coins sur 24 étages ordinaires des Égouts (six graines) : premier changement de géométrie, pas une refonte globale. Priorité P0 suivante : remplacer les surplombs rectangulaires historiques, les couronnes et joints par des volumes continus et courbes ; produire une comparaison sur vraie carte générée (sans prétendre qu'il s'agit d'une capture moteur), traiter les murs adjacents aux sols spéciaux et les ponts de gouffres natifs. Puis traitement Cité/Salles démoniaques et habillage des interfaces historiques. Ne pas augmenter le zoom par défaut sans mesure du champ utile ; conserver le réglage de l'utilisateur. Fluidité 3/5 : instrumenter les temps de trame et les reconstructions, ne pas déduire le FPS d'une vidéo d'enregistrement. Le cache réduit les recompositions mais les mesures Redmi restent ouvertes.

## Retour vidéo alpha.35 · 15 décembre

Retour du joueur Alpha.35 / 972, 15 décembre : installation 5, démarrage 5, graphismes Égouts 3, lisibilité des passages 5, profondeur 3, acteurs 4, interface 4, fluidité 3, fidélité 2. Total 34/45, moyenne 3,78/5. Vidéo 97,92 s, 1080 × 2400 ; observations : bois historique très géométrique (2/30/38/46 s), corridors droits, grandes zones noires selon le zoom, catalogue natif rouge (15 s), profondeur faible malgré murs lisibles. Ne pas déduire le FPS du débit vidéo. La mise à jour et le départ normal sont validés par le joueur. Priorités P0 : fidélité V/XIII et fluidité ; préserver les notes 5/5 et 4/5. Première correction : bois texturé distinct de l'ancienne tuile EMPTY_SP, quatre modules et orientation selon voisins ; eau peinte périodique 256 × 256 et animation native à vitesse visuelle réduite. Coins biseautés dans quatre types de salles ordinaires des Égouts, uniquement avec cinq voisins muraux et trois cases intérieures ordinaires connectées, sans objets/pièges/PNJ. Les salles d'entrée, de sortie, d'arène et les puzzles ne sont pas modifiées. Ce choix réduit localement la surface accessible, sans changer l'économie ou les mécanismes. Vérifier la recette réelle. Aucun nouveau visuel ImageGen dans ce lot.

## Jalon Encre alpha.35 · 15 décembre

Les murs latéraux sont composés sur une couche distincte après les murs natifs, avant les décors spécifiques, pour éviter de les recouvrir par l'ancien atlas. Les sommets de portes latérales et les bibliothèques restent natifs. Le brouillard et l'occultation du moteur demeurent actifs. [CI 49496979621](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49496979621) réussie sur ae8a9396 : 84 cartes réelles, 133 672 assertions, 11 cellules de pont, 1 682 cas topologiques et 18 759 assertions ponts, 203 contrôles moteur, 256 modules. Huit trajets requièrent les obstacles ouvrables/recherchables/destructibles supplémentaires ; accès structurel validé sans preuve des clés/consommables. La version vise à évaluer les Égouts et Grottes en mouvement ; les autres biomes ne sont pas finalisés. Rendu et performance sur appareil non confirmés.

## Murs latéraux et arrière · 15 décembre

Sept profils de parois supplémentaires par biome : rives arrière et latérales, jonctions sur deux ou trois côtés, relief de roche texturé, nervures minérales ou maçonnerie et racines. Seules les cellules solides bordant une salle sont habillées ; les façades existantes restent prioritaires, les portes secrètes sont strictement équivalentes aux murs. Atlas 768 × 1632, 126 modules Égouts et 130 Grottes. La taille théorique RGBA8 augmente de 0,28 Mio par atlas (hors cache). Aucun changement de terrain. Le jalon demandé vise une partie normale sur Android, non une conformité artistique définitive.

## Ponts d'os des Grottes · 15 décembre

Ajout de quatre modules de pont (deux sens, deux variantes) à l'atlas Grottes existant, sans augmenter sa taille. Balustrades osseuses irrégulières, joints continus, centre transparent. Seules les cellules de sol ordinaire entre deux gouffres opposés et deux cellules de sol longitudinales sont sélectionnées ; les états des pièges sont visuellement équivalents, les repères spéciaux et autres biomes ne sont pas modifiés. Ce choix volontairement conservateur ne transforme pas les cartes ni les collisions. Les ponts se substituent au liseré sec de la cellule, les parois restent calculées dans les gouffres voisins. Le montage illustratif utilise un chemin préexistant synthétique, pas un niveau généré. Poursuivre les volumes organiques, vérifier la fréquence réelle des ponts sur les graines et leur lisibilité en jeu.

## Qualification des reliefs · 15 décembre

[98287bc4](https://github.com/asticosse/shattered-pixel-dungeon/commit/98287bc43b8f2ecb82895ea24c6aa809e08fa531), [CI 49491376771](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49491376771) réussie : 1 674 cas de topologie/variation/parois, 119 cellules par atlas, couverture maximale des rives 4 409/9 216 pixels (47,84 %), 203 contrôles d'intégration, génération identique octet par octet, 2 294 fichiers suivis. Artefact [16856142385](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49491376771/artifacts/16856142385), ZIP testé, trois fichiers, SHA-256 1356990b8bd6a09e589a4176d786c9cccd70aa7d0219b67ce214c6e78d26b8e6. Montage récupéré et inspecté : variation visible et parois sous le chemin, mais formes encore régulières, faces latérales peu développées et perspective loin de V/XIII. Ne pas considérer le rendu définitif. Aucun essai Android ou de niveau généré.

## Variation et parois des gouffres · 15 décembre

Après inspection du montage du lot 43fa50b5 (ZIP 16855497341, SHA-256 795933477c25e5b1589acf2406ae1906d4e8c8b7ba14c2dc276c40761e82e1c5), les façades restaient trop répétitives et les corniches ne donnaient pas de véritable profondeur. Deux familles alternées déterministes par biome : voûtes rondes et pointues enracinées pour Égouts, arcs osseux et irréguliers avec champignons pour Grottes. Les arcs reçoivent la matière texturée, pas seulement une teinte plate. Quinze profils de parois supplémentaires dessinés dans les cases CHASM, avec faces descendantes, ouvertures sombres, racines ou concrétions et contours latéraux. Le vide reste infranchissable et la partie inférieure de chaque face nord seule reste transparente. Chaque atlas 768 × 1536 contient 119 cellules utilisées, 12 façades, 92 rives et corniches, 15 profils de parois. Budget théorique RGBA8 sans mipmap 4,5 Mio par atlas chargé (hors cache). Aucune transformation du terrain, aucun pont artificiel, aucune nouvelle illustration source ; dessin Java2D et regions.jpg déjà tracé. Vérifier la CI et le montage nouveau. La fidélité de la projection et la variation des grandes compositions restent ouvertes.

## Volumes pilotes Égouts et Grottes · 15 décembre

Nouvelle couche native dédiée à ces deux régions. Six modules de façade par biome : arches complètes sur une, deux ou trois cases, racines sur maçonnerie des Égouts, nervures osseuses, cristaux et concrétions des Grottes. Les 46 contours humides et 46 contours secs (rayon de raccord 24 px, bande maximale 13 px après détection d'une rive excessive) réutilisent la topologie des rives de la Prison, avec matière et clair-obscur propres. Les corniches sèches suivent également les gouffres ; aucun pont n'est ajouté au terrain. Les illustrations d'entrée restent regions.jpg ; les formes originales sont dessinées par Java2D dans [RegionalFloorArt.java](art/RegionalFloorArt.java), sans modification de l'image source. Les deux atlas 768 × 1344 (96 px par case) sont générés par Gradle ; un seul atlas de relief régional actif à la fois, soit 3,94 Mio en RGBA8 sans mipmap, hors alignement, cache et mémoire du moteur. Préserver les portes, escaliers, objets, pièges, visibilité et collisions natifs. L'assemblage statique est fourni comme contrôle technique, pas comme preuve de qualité sur Android. La passe suivante doit compléter les parois latérales et les volumes au-dessus de la grille, la variété des travées, les ponts sur chemins existants et la composition générale V/XIII. Les deux régions restantes ne sont pas modifiées.

## Raccords et mémoire · 15 décembre 2026

[RegionalFloorArt](art/RegionalFloorArt.java) produit deux PNG 1024 × 1024 à partir du fichier original regions.jpg (SHA-256 inchangé ; voir registre ci-dessous). Chaque matériau 512 × 512 est traité séparément ; bandes périphériques de 24 px, mélange progressif des bords opposés, intérieur 464 × 464 intact. Les surfaces mémorisées sont désaturées (25 % de la composante chromatique avant atténuation) et assombries à 66 % ; les valeurs sont provisoires et à comparer aux planches dans le moteur. PrisonWash conserve les mêmes UV et la logique de visibilité ; la Prison garde son atlas dédié. Aucun volume nouveau ni capture Android dans ce lot. Les deux PNG sont générés par Gradle, pas de dérivé binaire commité. En RGBA8 sans mipmap, le second atlas ajoute théoriquement 4 Mio pour une région concernée, non mesurés sur Redmi. Le tracé de la Cité traverse une bande de raccord : vérifier les motifs répétitifs et les éventuels effets de miroir. Les nouveaux volumes illustrés des Égouts et des Grottes restent le prochain chantier.

Décision du joueur du 15 décembre 2026. La Prison occupe un seul étage. Les huit planches ci-dessous définissent le rendu final. Le nom historique de la branche et du canal de démarrage rapide ne définit pas la direction du jeu.

Ouvrir les originaux dans [Abysses_V4.zip](https://chatgpt.com/library?file_id=libfile_fde3_f-f5d1116bbc008191bf6720339b09604a_535ddfdb96d48191989a6e555858a0b3&account_id=personal), dossier Planches. Plusieurs numéros partagent un fichier. L'ancien code et l'ordre des tâches de cette archive sont dépassés.

| Planche | Fichier | Comparaison à effectuer dans le jeu |
|---|---|---|
| XIII · Dédale | XIII_Dedale.png | Cadrage portrait, largeur des passages, chemins irréguliers et lisibles, portrait circulaire, santé, profondeur, cinq actions en médaillons. Mesurer les proportions sur écran entier. |
| V · Les cinq profondeurs | V_Regions.png | Reconnaître la région sans son titre par les silhouettes, la matière, les bords et les vides. Garder les sols lisibles et la couleur en retrait. |
| VI · Les Déchus | VI_X_Menu.png | Cathédrale suspendue au-dessus du vide, chevalier déchu ocre, superposition des plaques, visages par classe. La partie X du même fichier reste utile pour le sac à onglets sur parchemin. |
| VII · Les assimilés | VII_VIII_Bestiaire.png | Comparer chaque créature saine et assimilée à la taille du jeu. Pattes, carapaces et éventails de chair restent lisibles en mouvement. |
| VIII · Boss | VII_VIII_Bestiaire.png | Lire le corps du géant dans l’architecture, main au-dessus du seuil ou ailes en voûte. Vérifier la lisibilité des menaces et des cases accessibles. |
| XI · Les reliques | IX_XI_XII_Refuge.png | Décliner anneau, bottes, heaume et fioles. Vérifier les changements de matière dans le sac et sur le héros. Aucune révélation d’une malédiction avant identification. |
| XII · L’Artificière | IX_XI_XII_Refuge.png | Cape rouge identifiable, pièges dotés de leurs propres silhouettes. Vérifier pose, déclenchement, état et interaction tactile sur fond chargé. |
| IX · Le refuge | IX_XI_XII_Refuge.png | Îlot suspendu, arbre mort, foyer. Montrer les dépenses de fragments par la restauration du pont puis des installations. Comparer avant et après retour de l’expédition. |

## Géographie de travail

Seule la durée de la Prison est imposée. L’emplacement 6 reprend le pilote. L’extension des Grottes conserve la longueur du parcours et les jalons des quêtes. Ne pas en déduire une durée définitive pour chaque autre région.

| Étages | Région | Prochaine passe des murs et des volumes |
|---|---|---|
| 1–5 | Égouts | Canaux vert-de-gris, racines sur arcs de nacre, reflets discrets |
| 6 | Prison | Calcaire gris, grilles cintrées, visages pris dans le fer et quelques foyers ambrés |
| 7–15 | Grottes | Gouffres bleutés, ponts d’os, spores et concrétions rouille. Distinguer les premières galeries du cœur des Grottes. |
| 16–20 | Cité | Grandes ogives ivoire, vitraux et bibliothèques inversées |
| 21–25 | Salles démoniaques | Côtes en arcs, membranes et valves. Accentuer l’anatomie des parois en profondeur. |

Conserver les annexes et l’épilogue à part. La corruption parcourt le monde. Dans la Prison, les quatre variantes d’arcades coexistent par travée. Sur le héros, seuls les pactes et les équipements transforment le corps.

## État réel et recette

[Contrôle statique des matières](art/regions.jpg) produit avec les indices Java. Les quatre sols régionaux et le sol de Prison sont câblés sur les variantes Encre. Le test ne contient ni caméra ni acteurs. Les murs des autres régions, le menu, les héros, le bestiaire, le refuge, les reliques et les cinq commandes doivent encore être comparés aux originaux et complétés. Certains textes, décors de quête, ennemis et le scénario du boss du 10 proviennent encore du chapitre historique.

Prochain contrôle sur nouvelle partie Encre standard, départ dans les Égouts. Relever les passages 5→6→7, le fabricant de baguettes avant le 10, les deux phases du boss, la sortie vers le 11 et le forgeron. Vérifier les retours, la visibilité, les pièges, la lecture de la descente, les interactions et les raccords tous les huit carreaux. Pour chaque région, capturer repos, marche, combat et retour dans une salle explorée avec le même zoom. Ne déclarer aucune conformité à partir d'une planche statique.

## Origine des matières

Le 15 décembre 2026, génération originale pour le projet avec OpenAI ImageGen. Atlas 2 × 2 de sols vus du dessus, encre et aquarelle, calcaire humide et racines, roche bleutée à inclusions ocre, marbre à rosace et tissu veiné. Conversion JPEG 1 024 × 1 024, qualité 91, échantillonnage 4:4:4. Fichier core/src/main/assets/abyss/v4/regions.jpg, SHA-256 ad1fb03ab335f8eef15af0140384ee15c3b0b9796b325eb8c92eb12fdec8b2df. Conserver cette source avec chaque distribution correspondante. Examen des droits avant publication toujours à réaliser.
