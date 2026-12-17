# CHANGELOG · Les Abysses V4

## Jalon privé Encre alpha.37 · 17 décembre 2026

Encre 0.1.0-alpha.37, code 974, démarrage standard. [Sources d288d362](https://github.com/asticosse/shattered-pixel-dungeon/tree/d288d362f49c55b9dbae3db9982bacd7dbc83f65) · [Contrôles Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665978) · [APK signé](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665865). SHA-256 de l’APK `f7e0a075c447de822f40f0bf4ef5bc7f2b1fba91e0a5db837e6cb347ef4c5e12`. Aucune diffusion publique ni OTA. Installation, fluidité et fidélité artistique à vérifier sur téléphone.

Les façades déjà explorées conservent leurs travées quand une extrémité sort du champ. Les motifs de sol occupent les espaces dégagés des cinq régions. Les reflets de l’eau et l’éclairage au pied des murs suivent le terrain visible. Les lueurs apparaissent progressivement, les particules varient selon le milieu. Les étages 7 à 10 utilisent les tons des Grottes. La Prison reste au 6.


## Grandes façades · 17 décembre 2026

[Code 3f3b3a5e](https://github.com/asticosse/shattered-pixel-dungeon/tree/3f3b3a5e3b062bbcddddfbd7b0030228abaec93d) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50091071111). Grandes façades des cinq régions. Les 150 cartes et 150 relevés de végétation sont identiques à 73634bff. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalRenderCache.indexGalleries regroupe deux ou trois travées entières sur quatre à six cases. Un octet par case conserve largeur et position. La grande façade et son pied sont affichés si toutes les cases concernées sont visibles et sans exclusion personnalisée. Sinon, le dessin antérieur reste actif. RegionalFloorArt ajoute 150 images à arcade.png, désormais de 832 × 1 920 pixels. Les 240 indices précédents sont conservés. Surcoût théorique RGBA8 sans mipmaps de 2,34 Mio, hors pilote et copies.


## Seuils et galeries · 17 décembre 2026

[Code 73634bff](https://github.com/asticosse/shattered-pixel-dungeon/tree/73634bff0077b4335b6223acdcac0cd008a2e4d3) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50081844641). Seuils, chenaux et galeries. Les 150 cartes et 150 relevés de végétation sont identiques à 69331e84. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

PrisonLayout.composeSideRuns alterne les modules doubles et triples selon la longueur disponible. RegionalFloorArt change de motif selon la largeur dans les Grottes, la Cité et les Salles démoniaques. Les 190 indices existants de arcade.png sont conservés dans un atlas de 512 × 1 920. RegionalRenderCache.architecturalFrame sélectionne 50 nouvelles variantes pour les approches de portes et les rives transversales sur sol sec visible.


## Parois et berges · 17 décembre 2026

[Code 69331e84](https://github.com/asticosse/shattered-pixel-dungeon/tree/69331e84e4c2921962a44ec9c837777182bd0cd8) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50079233128). Parois longues, angles et berges. Les 150 cartes et 150 relevés de végétation sont identiques à ee4aefd7. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalFloorArt porte arcade.png à 384 × 2 048. Les 60 premières cases conservent leurs indices. Chaque région ajoute 18 angles de pilier et 8 combinaisons latérales de murs et de berges. RegionalRenderCache.architecturalFrame filtre la visibilité, les limites de ligne et les exclusions. PrisonWash réutilise la couche des arcades. SideRunArt peint les reliefs longs des Grottes, de la Cité et des Salles démoniaques à partir de la planche arcades.jpg.


## Arcades et soubassements · 17 décembre 2026

[Code ee4aefd7](https://github.com/asticosse/shattered-pixel-dungeon/tree/ee4aefd7bd37d4ed429fa8e87b34da912e74a0ed) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50065989208). Arcades et pieds de pilier dans les cinq régions. Les 150 cartes et 150 relevés de végétation sont identiques à e3977a51. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalFloorArt produit arcade.png (384 × 640, 60 images de 64 px). Les piliers et la corniche sont dessinés avec leur soubassement avant découpe. RegionalRenderCache.arcade reprend la largeur et la position des arches existantes. PrisonWash ajoute une couche au terrain, partagée avec le cache de relief, réévaluée lors des changements de visibilité. Elle exige deux cellules visibles et écarte les murs personnalisés signalés par skipCells.


## Contours régionaux et reliefs · 17 décembre 2026

[Code e3977a51](https://github.com/asticosse/shattered-pixel-dungeon/tree/e3977a5152da39db0c78b2e9fb5fdd0b65e13e6b) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50060065295). Sur 150 étages générés, 577 855 assertions. Par rapport à 4e9c377d, 71 des 120 cartes ordinaires diffèrent et les 30 cartes de boss sont identiques. La nouvelle découpe touche 25 cases de Prison, 151 des Grottes, 36 de la Cité et 31 des Salles démoniaques. Les Égouts conservent leur découpe. Sorties principales inchangées en nombre par direction (34 nord, 30 est, 33 sud, 23 ouest). Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegularPainter.shapeRooms intervient après les portes et avant l’eau, les herbes et les pièges. Douze classes ordinaires sont admissibles hors Égouts. Les deux côtés doivent être fermés et un passage intérieur doit rester libre. Les cellules occupées sont protégées. Les Égouts conservent le traitement SewerPainter. RegionalFloorArt dessine des bordures sur les 405 variantes d’ombrage en utilisant les sommets communs, sans couche de rendu supplémentaire.


## Sorties aléatoires et référence graphique · 17 décembre 2026

[Code 4e9c377d](https://github.com/asticosse/shattered-pixel-dungeon/commit/4e9c377d2f824e2d1339258f4e99985b5688a155) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50007660204). Sur 150 étages générés, 577 850 assertions. Sorties principales des 120 étages ordinaires par rapport à l’entrée, 34 au nord, 30 à l’est, 33 au sud et 23 à l’ouest. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Suppression du biais nord et du filtrage des cartes horizontales. Aucun changement de caméra ou de textures dans cette correction.


## Historique de la composition XIII · 17 décembre 2026

[Code a7d9b275](https://github.com/asticosse/shattered-pixel-dungeon/commit/a7d9b275818c799af758e0ac8f8f5c737d3246ef) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50005242003). Sur 150 étages générés, 117 des 120 étages ordinaires ont une sortie principalement au nord contre 32 auparavant. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Les étages ordinaires de la branche principale hors défis quotidiens utilisent des boucles orientées par région. Le cadrage portrait vise 9,5 cases de large avant correction manuelle. Les ombres de contact suivent les parois visibles des cinq régions. La projection reste orthogonale. Les cartes de boss gardent leur générateur.


## Moulin et parois des Égouts · 17 décembre 2026

[ce46e32c](https://github.com/asticosse/shattered-pixel-dungeon/commit/ce46e32cade16efe6bb4bffc3e76880708e6f84f) · Moulin des Égouts, retours de galerie, dalles et ombres au sol.


## Rives et galeries · 17 décembre 2026

[b52bcf6e](https://github.com/asticosse/shattered-pixel-dungeon/commit/b52bcf6e477ad6c71a5d31fdc5677a5b69edbe75) · Arcades sous les rives des Égouts, arrondis aux jonctions, matière des couronnements et reflets aquatiques. Ajout du contrôle des cases herbeuses dans les exports de test.


## Forme des salles et perspective · 17 décembre 2026

[c23ffbb2](https://github.com/asticosse/shattered-pixel-dungeon/commit/c23ffbb2f6b6d47482b72accac85b036f502175a) · Étage 1 à 4, contours asymétriques et contreforts sur les grands pans libres. Extrémités de voûte abaissées autour d’un sommet central, lumière latérale différenciée.


## Égouts · 17 décembre 2026

[75d9fc5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/75d9fc5c302f5d44aaf1a87a7bb2d9225081d5f4) · Voûtes des Égouts gravées sur toute la portée, racines, ombres de contact et reflet sous les appuis de roue. Aucun changement de carte, de caméra ou de dimensions des textures.


## Encre · Qualification isolée des commandes XIII · 17 décembre 2026

[Correction des cadres](https://github.com/asticosse/shattered-pixel-dungeon/commit/2228f5bde2cc0c241c3b9dc3af6ef08c1c04c825) : débordement reproduit au pixel (3,0), marge protégée et jointures arrondies. [Tests permanents](https://github.com/asticosse/shattered-pixel-dungeon/commit/b995efbc1024cb1c53e5beb3a7f13bfa123bd608) : déterminisme des commandes et des deux cadres, dimensions et transparence du périmètre. Java 21 local sur transcription des méthodes commands, trim et auxiliaires : 4 912 assertions réussies après correction. Ce contrôle isolé ne vaut pas compilation Android ou exécution de la suite complète. Aucun APK produit. Prochaine action : qualification CI, puis comparaison des volumes Égouts et recette Android du pilote XIII. Dernier APK testé alpha.36 / 973.

---

## Encre · Suite des commandes XIII · 17 décembre 2026

Code [65627064](https://github.com/asticosse/shattered-pixel-dungeon/commit/65627064dc19c7b38e685c768d787a5a17b168c9) : gravures des dents et rivets du piège, lèvre intérieure et ornements végétaux des cadres et du bandeau. Atlas et interactions inchangés en dimensions. Compilation et rendu de cette révision non qualifiés. Aucun APK produit. Prochaine action : contrôle du générateur et des atlas, puis volumes des Égouts et qualification Android du pilote XIII.

---

## Encre · Affinement des commandes XIII · 16 décembre 2026

Code [7595c50](https://github.com/asticosse/shattered-pixel-dungeon/commit/7595c50e5874cf53bbe4599d934461b79b794ffa) : coutures et patine du sac, reflets de potion, gravures du sablier et détails de la main. Dimensions et interactions inchangées. Contrôle Java de cette révision non confirmé ; APK signé non produit (workflow ignoré). Dernier APK testé : alpha.36 code 973. Prochaine action : vérifier le générateur et les atlas, affiner piège et encadrements, puis qualifier le rendu XIII sur Android. Ne pas généraliser avant qualification du pilote.

---

## Encre · Bestiaire des Égouts, Refuge et raccourcis · 16 décembre 2026

Code [f73a4208](https://github.com/asticosse/shattered-pixel-dungeon/commit/f73a4208d2bf163cb91a6bdeef670da10f1d15b3) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49784987868) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

- [fe5e7534](https://github.com/asticosse/shattered-pixel-dungeon/commit/fe5e753444c131970358d698103711c8d82839fe) · Deux pelages du rat et un serpent aux poses distinctes. Correction de la sélection tactile et de l’inspection des objets masqués.
- [4d53b7e0](https://github.com/asticosse/shattered-pixel-dungeon/commit/4d53b7e07cb73b879fab9dded1f4944f007d7c48) · L’îlot apparaît dès l’ouverture du Refuge. Coûts, niveaux et solde visibles ensemble. Nouvelles illustrations et disposition adaptée à la hauteur. Contrôle du solde et de la validité des confirmations des bâtiments et des trois voies de talents.
- [f73a4208](https://github.com/asticosse/shattered-pixel-dungeon/commit/f73a4208d2bf163cb91a6bdeef670da10f1d15b3) · Suppression des chevauchements reproduits entre les raccourcis et les boutons de la barre mobile d’Encre. Ajout du [contrôle des positions](qa/check-toolbar-layout.py) à la vérification continue.

Voir les [résultats et limites](TESTS.md) et le [parcours Android](LABORATOIRE_ANDROID.md).

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

Code [538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49744132796) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

- Ajout des arches à lanterne, retours de porte et reflets à la base de la roue. Raccord de la voûte à la façade et des bords de sol sec.
- Correction du motif visible influencé par la présence d’une porte hors champ. Le déplacement seul met à jour les appuis utiles sans recalculer la géométrie.
- Ajout du [test des raccords](qa/SewerJointsTest.java) et du témoin reproductible de la graine 1 aux vérifications Encre. Le fichier technique conserve les portes en pointillés pour distinguer l’illustration produite par le banc de la scène en jeu.

---

## Historique · Laboratoire et Égouts · 16 décembre 2026

Code [7d7dbdaa](https://github.com/asticosse/shattered-pixel-dungeon/commit/7d7dbdaab9419d7eecfa268bf781e666becfe7b3) · [contrôle Android et Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49732553531) · dernier APK testé Encre alpha.36, code 973, révision 80b4dc62. Aucun nouvel APK produit.

- Ajout du [Laboratoire et rapport Android](LABORATOIRE_ANDROID.md), accessible depuis le titre puis le menu de pause. Mesures et rapport facultatif également disponibles en partie ordinaire.
- Rejeu du départ, zoom avec réalignement, vue sans commandes, protection contre un double lancement, retour dédié après une défaite ou une erreur de chargement.
- [Façades des Égouts](https://github.com/asticosse/shattered-pixel-dungeon/commit/2057235ddbc7b05c599b6a466194b994f987ff3f). Réserver la roue à une travée entière au-dessus de l’eau. Préserver les cartes, la logique et les autres régions.
- Compilation du code Android dans le contrôle Encre, sans assemblage d’APK.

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

- CI angles larges/résidence 55c043a5 validée, 3 angles larges sur 150 niveaux.
- Ajout de l'ouverture d'un virage isolé par tunnel ordinaire compatible des Égouts/Grottes, sans RNG ni remplacement de terrain spécial.
- Tests de voisinage exhaustifs et compteur organicPassageTurns, qualification CI à venir. Aucun APK.

---

## Lot angles organiques et résidence des reliefs — 15 décembre 2026

- CI des voûtes longues et 150 niveaux validée.
- Élargissement conditionnel des coins des Égouts à trois cellules, en conservant six cases de sol connectées et les protections d'occupation.
- Éviction des quatre atlas de relief inactifs à l'entrée d'une scène de jeu, conservation du cache actif et des textures partagées.
- Tests locaux et compteur organicWideCorners ; CI suivante à qualifier. Aucun APK.

---

## Lot voûtes longues et couverture 25 étages — 15 décembre 2026

- CI du correctif de génération d8ed9ad8 validée, replays identiques.
- Voûtes supérieures longues : 3 motifs, 7 indices nouveaux par atlas Égouts/Grottes ; 853 overlays améliorés sur 90 cartes.
- Matrice de génération étendue à tous les 25 étages pour six graines, exports complets, contrôles de classe et transitions de boss.
- Tests locaux de géométrie, alpha et régressions ; CI du nouveau lot à qualifier. Aucun APK.

---

## Lot reproductibilité — 15 décembre 2026

- CI des voûtes dc668575 validée.
- Première divergence localisée sur une case occupée, décalant la RNG d'herbe puis de pièges.
- Guide de départ déterministe via RNG indépendante dérivée de la graine du niveau ; tirage de hauteur consommé même si case occupée, herbe basse préservée.
- Contrôle strict des replays, conservation des artefacts en cas d'échec. Pas d'APK.

---

## Lot voûtes et diagnostic herbe — 15 décembre 2026

- CI du lot raccords d847ce9c validée.
- Reproduction de la divergence graine 1 dès le traitement herbe ; instrumentation ciblée, aucun changement RNG.
- Voûtes supérieures Égouts/Grottes sur murs épais, quatre indices libres réutilisés par atlas ; 90 cartes comparées localement.
- Tests de géométrie, alpha et régressions ; CI complète du nouveau lot à qualifier. Aucun APK.

---

## Lot raccords et reproductibilité — 15 décembre 2026

- CI du lot travées/cache 6bd57419 validée.
- Cité/Salles : 92 nouveaux modules de raccords secs, intégration dans le cache et le générateur, palette régionale et centre transparent.
- Tests de topologie et d'alpha ; 12 cartes comparées localement, pas d'APK.
- Banc de relectures graine 1 à processus indépendants et traces opt-in (portes, eau, herbe, pièges, décor, ordre des candidats), sans changer le RNG. Nouvelle CI à qualifier.

---

## Lot P0 post-alpha.35 — 15 décembre 2026

- P0 : variation déterministe des travées complètes de 2/3 cases dans les quatre régions hors Prison ; pas d'usage du RNG de gameplay.
- P0 : équivalence géométrique du cache et actualisation du snapshot sans recomposition pour les groupes de terrains visuellement identiques.
- Tests RED/GREEN isolés et intégration des deux nouveaux tests à Encre core.
- Aucun APK ni publication ; alpha.35/972 reste le dernier binaire testé.

---

## 15 décembre 2026 · Encre, après l’alpha.35

- [8221f7e8](https://github.com/asticosse/shattered-pixel-dungeon/commit/8221f7e8c435075a5002d78051118d0310c3fc5c) introduit huit motifs originaux, quatre familles de murs, les couronnes et raccords, les tabliers des gouffres natifs et les relevés locaux de trame. Les exclusions des murs personnalisés sont contrôlées indépendamment du terrain.
- [71272d10](https://github.com/asticosse/shattered-pixel-dungeon/commit/71272d100a68a1083216dd4d361619350f85fd5e) arrondit les rives, évite le double contour du moteur hors repères interactifs, précise le temps de composition et vérifie la présence de ponts natifs et du feu magique. [Résultats et reproduction](TESTS.md).
- Les deux contrôles Java ont réussi. La qualification physique du rendu et des performances reste ouverte. Version Android inchangée, aucun paquet ni déploiement.

---

## Qualification du lot post-alpha.35 · 15 décembre

[CI 49506487190](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190) réussie sur [f2c9de5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/f2c9de5c24489ef3fd66ac624c01257a5d20ec2e) : 84 cartes natives, 135 814 assertions, 11 cellules de pont et 11 coins organiques, 18 768 assertions ponts/bois, 1 266 cache/atlas, 1 024 configurations de coins, 203 contrôles moteur, 130 modules dans chaque atlas, génération et cmp réussis, 2 300 fichiers suivis. Artefact [16862082774](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190/artifacts/16862082774), SHA-256 ZIP `cf4e4eaf2179f2d46c8cf14dc1d3fd9b5206b08468e659d67a3ca17cd7145b0c`, récupéré et vérifié. RED initial sur cache absent ; correction de la jonction du bois puis adaptation de la vérification des sols spéciaux : sept EMPTY_SP avec passable=false/solid=false/avoid=false natifs sur graine 77777 étage 4, comportement préservé, cause précise non établie ; test vérifie l'identité des flags et exclut le bord de carte. Aucun APK produit depuis alpha.35 / 972.

## 15 décembre — corrections selon retour alpha.35

- Retour utilisateur enregistré : 34/45, priorité fidélité 2/5, profondeur/graphismes/fluidité 3/5.
- Cache de topologie partagé, atlas sol fusionné, eau peinte, bois à quatre variantes et premiers coins biseautés sûrs des Égouts.
- Qualification CI du lot à vérifier ; pas d'APK.

## Jalon alpha.35 qualifié · 15 décembre

[CI 49497535069](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069) réussie. APK Encre privé **0.1.0-alpha.35 / 972**, départ normal, [sources exactes 8b2c0895](https://github.com/asticosse/shattered-pixel-dungeon/tree/8b2c0895b95fa520c6410c3c4e23e933f6a7a2ab), artefact [16858666128](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069/artifacts/16858666128), 54 017 298 octets. SHA-256 APK `7ec7b5ffba14b68053899dc5730fb68cea6412e2e064c3f180159abbf1a2d02d`. Certificat permanent SHA-256 `d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b`, paquet fr.abyssguardians.game.indev.encre, Android API 36. ZIP récupéré et vérifié, APK et quatre ressources régionales présents, empreinte concordante. 1 688 cas topologiques, 18 759 assertions ponts, 203 contrôles moteur, 84 niveaux / 133 672 assertions / 11 cases de pont. Premier lancement signé échoué sur omission de Region.java, corrigé sans modifier la version. Aucun test sur téléphone ni publication OTA.

## 15 décembre — candidat 0.1.0-alpha.35 / 972

- 84 niveaux natifs qualifiés, 133 672 assertions, 11 cellules de pont.
- Les parois latérales passent sur une couche dédiée ; portes et bibliothèques préservées.
- Jalon Encre signé normal, version 972. Résultat de compilation à vérifier.

## 15 décembre — parois latérales

- Sept profils latéraux et arrière par biome, atlas agrandi à 768 × 1632.
- Diagnostic du premier échec de génération, distinction des obstacles ouvrables/recherchables/destructibles, sans modifier la génération.
- Jalon signé normal demandé ; résultats CI à vérifier avant livraison.

## 15 décembre — recette de génération

- Ponts qualifiés en CI : 18 759 assertions et 242 modules au total.
- Ajout de la tâche de génération réelle sur six graines, rapport des étages, PNJ et ponts ; résultat CI à vérifier.

## 15 décembre — ponts des Grottes

- Ponts d'os visuels sur les chemins existants, deux orientations et deux variantes ; aucune modification du terrain.
- Quatre cellules supplémentaires dans l'atlas existant ; contrôle des jonctions, des pièges et des repères.
- RED constaté ; qualification du nouveau SHA à vérifier.

## Qualification des reliefs · 15 décembre

- Qualification du lot [98287bc4](https://github.com/asticosse/shattered-pixel-dungeon/commit/98287bc43b8f2ecb82895ea24c6aa809e08fa531) : 1 674 cas, 238 modules dans deux atlas, 203 contrôles intégration, CI verte. Montage inspecté. Aucun APK.

## 15 décembre 2026 — variation et profondeur

- Deux familles de voûtes par biome, alternance stable sans RNG de gameplay, arches texturées.
- Parois descendant dans les gouffres selon les voisins praticables, quinze profils, sans changer les collisions.
- Premier lot qualifié, RED variation puis GREEN variation / RED paroi observés en CI ; test final et comparaison du montage à vérifier.
- Dernier APK inchangé, code 971.

## 15 décembre 2026 — reliefs pilotes

- Égouts et Grottes : façades texturées originales avec arches, racines, nervures et cristaux ; rives et corniches selon carte réelle.
- Reprise des indices du relief sans dévoiler les secrets ni remplacer les repères spéciaux. Les gouffres gardent leur topologie et leur danger natifs.
- Test RED constaté ; ajout des contrôles d'atlas et du montage de preuve en CI. Pas d'APK.

## 15 décembre 2026 — raccords et mémoire

- Les quatre sols régionaux se raccordent au bord de chaque motif 8 × 8, sans changer l'illustration source ni le centre du motif.
- Deux atlas générés, états éclairé et mémorisé distincts ; rendu de Prison inchangé.
- Test ciblé sur image synthétique réussi ; test réel et comparaison byte à byte des sorties ajoutés à la CI.
- CI des transitions réussie ; pas de nouvelle version Android. Volumes régionaux, relief des rives et génération multi-graines restent ouverts.

## 15 décembre 2026 — transitions

- Region : entrées visuelles et introduction à la première visite, indépendantes des paliers de butin.
- InterlevelScene : introduction Grottes à 7, pas de réintroduction à 11 ; annexes exclues du déclenchement narratif.
- FR : titre Grottes ; FR/EN : localisation du jardin de rancebaie harmonisée. Les autres traductions et la scénographie du boss du 10 restent à traiter.
- Test ciblé local 2 268 contrôles ; ajout au workflow Java, sans APK ni publication.

## Cinq régions · 15 décembre 2026

[8c61c68c](https://github.com/asticosse/shattered-pixel-dungeon/commit/8c61c68cda758fc75b4136df98cab0344fcb277c) · Une seule Prison, premières Grottes au 7, traitement de l’arène du 10, maintien de la quête du fabricant de baguettes dans la génération des étages 7–9. Quatre nouveaux sols et extension des éléments communs Encre. [contrôle Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49484838706) réussi. Aucun APK produit. Voir la [direction artistique](DIRECTION_ARTISTIQUE.md).

---

## Historique des lots antérieurs

## Profondeur et commandes · 15 décembre 2026

[ea4f7f03](https://github.com/asticosse/shattered-pixel-dungeon/tree/ea4f7f03df5aecedf553dae1dea18567e5ac245c) · Quatre états de corruption des façades et quatre motifs de veines au sol. Nouveaux médaillons du sac, de l’attente et de l’examen. Ancrage des barres de vie et dégâts suivant la hauteur des illustrations. Conservation des règles de visibilité et des commandes.

---

## Prison et code ouvert · 15 décembre 2026

[edcbdb95](https://github.com/asticosse/shattered-pixel-dungeon/tree/edcbdb9510dbe1b72cdf3052cb2bedcfcf7f8c1d) · Les angles de pierre prennent désormais en compte les voisins diagonaux. 47 formes de contour, trois tailles de travées, éclairage ambré fixe et surfaces de sol communes à la vue courante et à la mémoire. L’atlas relief passe de 1024 × 1280 à 1024 × 1792. Les commandes de la Prison reprennent les matériaux du sac. Introduction du manifeste de sources et des contrôles de crédits. Aucun changement de combat, de progression ou de génération des salles.

---

## Reprise Android · 15 décembre 2026

[b2dba40c](https://github.com/asticosse/shattered-pixel-dungeon/tree/b2dba40c919f0313c5bc6b4a4bef9be39e79f4fd) · Les apparences de 12 potions, 12 parchemins et 4 clés suivent désormais les mêmes indices dans les emplacements et au sol dans la Prison pilote. Introduction d’un atlas de parchemin, cuir et dorure pour le sac et les cases de l’inventaire natif. Ni conversion des sauvegardes ni modification des règles.

## Historique antérieur à la reprise

## M8 · 15 décembre 2026

[Prototype M8](../../prototypes/prison) · décor de Prison peint, grille de navigation invisible, atlas séparé de seize illustrations, geôlier, besace, coffre et herse. Cinq commandes utilisables. [Contrôle tactile](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49448017765). Aucun changement dans le client Android.

---

## M7.3 · 14 décembre 2026

[Sources du jalon](https://github.com/asticosse/shattered-pixel-dungeon/tree/fa7bbd13e9dce16f84692b35ca3f1ba3866cac6d) · 47 configurations de rive dont l’eau libre. Deux escaliers et trois cadres de porte. Séparation de la main du squelette et de la pose au sol, ancrages des huit poses corrigés dans les deux orientations. Remplacement de 28 apparences au sol. Bandeau bronze, jauges des ennemis, contraste du journal, correction des découpes de 21 à 50 unités et recentrage du portrait après changement d’apparence. Voir [couverture et limites](QUALIFICATION_M73.md).

---

## M7.2 · 14 décembre 2026

[M7.2 · 82d36160](https://github.com/asticosse/shattered-pixel-dungeon/tree/82d36160a48cbf41feb78f38fe5aac2188fccdf1) · Les travées suivent la longueur disponible en modules de trois, deux ou une case. Nouveau fond sous herbes et pièges, ombre au pied des façades, filets latéraux, franges sur l’eau. Huit poses réparties entre le Guerrier et le squelette standard. Portrait du Guerrier en médaillon. Aucun changement de difficulté, de signature ou de distribution.

## Consignes et canal Encre · 14 décembre 2026

Nouvelles règles permanentes et prompt de reprise. EncreChannel et AbyssUpdater isolent les préversions Encre. Build Android séparé, signature permanente exigée dans le workflow de test, aucune publication automatique. Choix du départ normal ou Prison à la compilation de test. Code 971 réservé, non livré.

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

Alpha.33 (970) publiée le 14/12/2026, source exacte 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2. [Release](https://github.com/asticosse/shattered-pixel-dungeon/releases/tag/v0.1.0-alpha.33) · [CI APK](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49281776037) : préflight, compilation, apksigner v2 et publication réussis. APK 46 340 278 octets, SHA256 409b7e7225637aa651486013483de132342378cdfd2c0afbd071dbf0b027b49c, certificat d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b. Archive CI 16747654586 et APK contrôlés indépendamment : ZIP intègre, manifeste package fr.abyssguardians.game.indev / code 970 / version 0.1.0-alpha.33-INDEV, certificat v1 concordant et 150 PNG HD dans le paquet, bannière FR et atlas récents présents. ItemCoverageContractTest : 364 assertions, 359 objets, 1302 sources Java scannées, 0 candidat littéral case 47 (accès dynamiques non prouvés absents). Retour général alpha.33 enregistré ; M6 ouverte.

Candidat alpha.33 (970), demandé explicitement le 14/12/2026 : livraison de test de la couverture M1–M4b avant harmonisation M6 ; M4c ajoute un contrat de 359 indices/UV et un relevé des accès littéraux à 47. Conservation des cellules réservées et accès dynamiques non prouvés absents ; test sur téléphone requis. Pas de changement de gameplay. La signature et l'identifiant restent inchangés. Statut de compilation à vérifier dans Actions.

M1 : cinq illustrations régionales originales provisoires, générateur et planches de revue étendus, aucun changement de gameplay. Commit 21307ff ; QA réussie et manifeste vérifié, planches inspectées, profondeur visuelle à renforcer. Aucun APK.

M2 : profils latéraux, cage suspendue et structures métalliques sur masques natifs, planches régionales et eaux. Commit 2ce0037 ; correction du test 11547bb et QA 49272218314 réussie. Planches examinées, manifeste inchangé. Aucun APK.

M3a : quatre atlas du titre redessinés (52 éléments provisoires), QA 49273381387 réussie à bf93aa9. M3b : 21 planches, inventaire 1 358 lignes et conservation exacte de l'identité et des historiques, QA 49274201644 réussie à 998ca3e. 171 chemins/16 dérivées. Aucun APK. M3c1/c2/c3 : 374 glyphes supplémentaires, six atlas décors, 98 badges, bannières FR/EN et huit matériaux UI. QA réussies à 4961d09 ; 172 chemins/10 dérivées. M3 couverture qualifiée, finition différée, M4 ouverte. Aucun APK.

Audit documentaire, remplacement des prompts, correction des règles de progression et plan M1 à M8. Version Gradle inchangée. Aucun nouveau binaire. [Sources et périmètre](AUDIT_2026_12_14.md) · [Plan actif](PLAN_DEVELOPPEMENT.md)


M4a (c6f9b66), QA 49279473077 réussie : 70 images, six atlas, 495 075 assertions, ZIP 16747893299 SHA256 11bb6d594cd4eb6709641b9fdc098ec2277db14165ed2d17768964c65880ce6f. M4b (2e3342b), QA 49280333949 réussie : 166 images (60 objets, 58 états combat, 48 flammes), quatre atlas, 1 038 557 assertions, ZIP 16748067760 SHA256 458c037103fe7b6b87d355ace4337bac65adbc00cf4c3709701141b6ca57a755. Compilation, génération, intégration et planches vérifiées ; 172 chemins, zéro alpha22_derivative, 8 exclusions techniques. Les 359 emplacements natifs nommés correspondent exactement à RelicInventoryArt, dimensions comprises ; 1 126 933 assertions. Case 47 occupée en amont mais non déclarée ni découpée dans ItemSpriteSheet ; conservée, usages indirects non démontrés. Aucun APK ni test sur téléphone.
M4 couverture du manifeste qualifiée ; clôture de la revue des usages indirects et des cellules réservées en M4c, puis M5 (régressions), M6 (harmonisation), M7 (candidat Android).

---

## Archives antérieures au 14 décembre 2026

Les consignes et les priorités ci-dessous décrivent leurs versions respectives. En cas de divergence, appliquer la section active en tête de document.

# Journal des versions

## 0.1.0-alpha.1 — 2026-12-11 — candidat source non compilé
- Identité Android, versionCode 934, icône et titre provisoires, générateur de bannière.
- Conservé : moteur, packages Java, crédits et localisation existante.
- Limites : français non forcé, services/prompts amont à traiter, licences ressources à auditer, aucun APK ni test sur appareil.
- Fichiers et détails : ORIGINE.md ; tests historiques : TESTS.md.
- Commit dérivé : non confirmé ; ZIP de modifications : AbyssGuardians_Jalon1_alpha1.zip.

## Documentation de continuité — 2026-12-11
- Création du plan, état, décisions, registre de tests et instructions de reprise.
- Aucun changement de code de jeu ou nouvelle version APK.

## 0.1.0-alpha.2 — 2026-12-12 (candidat non compilé Android)
- Fork et SHA de base confirmés ; création distante de branche refusée (403).
- Overlay cumulatif, workflow Android ciblé et documentation de continuité.
- PlacementRules : validation pure des trajets depuis tous les spawns, distinction occupation/obstruction et prévisualisation sans mutation ; 15 contrôles isolés Java.
- Aucune mécanique de défense accessible en jeu à ce stade.

## 0.1.0-alpha.3 — 2026-12-12
- Branche de développement créée après rétablissement des autorisations.
- WaveState : lancement manuel de trois vagues, apparitions confirmées, suivi des identifiants, HP, victoire/défaite, droit logique à récompense et snapshot validé.
- 26 contrôles de vagues et 15 contrôles de placement exécutés localement sous Java 11 (cible javac). Intégration jeu et sérialisation Bundle non réalisées.
- CI exécute aussi les contrôles WaveState. Build Android non validé localement.

## 0.1.0-alpha.4 — 2026-12-12
- Alpha.3 compilée via CI API 36 ; APK de test disponible dans Actions.
- Ajout WaveStateCodec v1, sauvegarde facultative dans Level Bundle, 24 contrôles complémentaires, inclusion en CI.
- Français par défaut sans écraser un choix existant. VersionCode 938. Pas de salle jouable ni de transaction durable de récompense à ce stade.

## 0.1.0-alpha.5 — 2026-12-12
- Concept de fin d'étage obligatoire validé par l'utilisateur ; prototype étage 1 : salle de sortie dédiée, levier, trois vagues automatiques, assaillants et verrou de descente. Soutien fixe temporaire, retry après échec, pas de butin/XP des assaillants. Tests de règles et CI. VersionCode 939.

## 0.1.0-alpha.6 — 2026-12-12
- Menu interactif du relais, budget local, sélection/confirmation de case, baliste et rune constructibles, ledger sérialisé. Suppression du soutien gratuit. 31 nouveaux contrôles autonomes, ajout en CI. VersionCode 940. Alpha.5 compilée avec succès ; alpha.6 à vérifier.


## 0.1.0-alpha.7
Économie exploratoire, fragments camp, réserve d'atelier, prototype pacte, menu Camp et mises à jour, support signature permanente. VersionCode 941.


## 0.1.0-alpha.7.1
Signature permanente obligatoire en CI, vérification certificat et publication de l'APK en préversion GitHub Releases, lien menu mis à jour. VersionCode 942. Aucun changement de gameplay.


## 0.1.0-alpha.7.2
Correctif format apksigner, empreinte publique épinglée, retry Maven limité, téléchargement et vérification APK depuis le menu Mises à jour Android, installation avec confirmation système. VersionCode 943.


## 0.1.0-alpha.8
Menu principal au démarrage, préparation visuelle des placements, confirmation, démontage partiellement remboursé, réparation relais et coût persistant, exclusion des assaillants des statistiques normales. Code 944.


## 0.1.0-alpha.9
Défenses des étages 1–4, protection anti-descente, récupération après chute, assaillants rapides et lourds, matériaux liés à l'étage. Code 945.


## 0.1.0-alpha.10
Camp à 3 bâtiments et 6 améliorations, migration du profil, trois pactes rares persistants, nouveau menu du camp. Code 946.


## 0.1.0-alpha.11
Premier arbre Bastion : 8 talents et deux spécialisations finales exclusives. Profil v3, bonus sauvegardés par partie, valeurs de construction et réparation dynamiques. VersionCode 947.


## 0.1.0-alpha.12
Arbre Éclaireur et effets exploration/mobilité, profil v4, menu de sélection des deux arbres. VersionCode 948.


## 0.1.0-alpha.13
Défense sans retry, coffre si pylône intact, poursuite des vagues si détruit, accès technique, grille et confirmation directe sur carte, aide fragments. Code 949.


## 0.1.0-alpha.14
Douze talents de classe enrichis d'effets propres à la défense. Description en jeu, compatibilité des points acquis. Code 950.


## 0.1.0-alpha.14.1
Désactivation physique des constructions et suppression immédiate du givre propre aux runes, sans supprimer les autres ralentissements. Code 951.


## 0.1.0-alpha.15
90 nouveaux effets de talents, 3 ennemis spécialisés, coffre près du pylône, exclusion du loot généré dans la salle, outils de test +20 fragments/+5 niveaux. Code 952.


## 0.1.0-alpha.16
Tir concentré, onde de givre, recharge sauvegardée, information des intentions, marqueur de charge. Code 953.


## 0.1.0-alpha.17
Améliorations individuelles et déplacement des tours, menu de gestion, valeurs des ordres par tour, migration ledger v4. Code 954.


## 0.1.0-alpha.18
Quatre angles d'apparition aléatoires, reset des fragments techniques, bobine électrique et amélioration. Code 955.


## 0.1.0-alpha.19
Gardien, talents d'armure T4, extension des salles à toutes les régions ordinaires, difficulté régionale, pactes configurables et champion maudit, indicateurs et visuels de constructions, correction origine des fragments. Code 956.


## 0.1.0-alpha.20
Vrais sprites HD des trois tours, variantes rang 2, terrain dédié, FX distincts, suppression du pictogramme superposé. VersionCode 957.


## 0.1.0-alpha.21
Sprites HD des sept assaillants et du pylône, animations distinctes et état du cristal. Code 958.


## 0.1.0-alpha.22 (959)
- Générateur de textures HD global, palette sobre, anti-crénelage local et accents de biome ; dérivés PNG au build Android/desktop, coordonnées logiques préservées.
- Atlas des tours, du pylône et des assaillants spécifiques préservés ; masques et polices intacts. Pas de superposition, ni de changement gameplay. Redessin individuel complet non réalisé.


## 0.1.0-alpha.23 (960)
- Redessin original de six atlas de héros et quatorze de créatures, à 3x ; silhouettes, matériaux, équipements et poses nouvelles, RGB d'origine non utilisé.
- Inventaire de couverture graphique TSV ; autres atlas alpha.22 encore provisoires.
- Conservation des indices d'animation, dimensions logiques, signature et gameplay.


## 0.1.0-alpha.24 (961)
- Premier atlas guerrier A+D, douze poses dessinées, 48x60, 21 slots, taille affichée +12 %.
- Désactivation du lot alpha.23 rejeté, ressources alpha.22 provisoires.
- Halos et particules d'ambiance dynamiques, adaptés aux cinq régions, budget fixe et FOV.
- Salle tower defense facultative : chantier distinct non implémenté.


## 0.1.0-alpha.25 (962)
- Héros agrandis à 165 % de l'échelle logique originale, y compris les cinq autres classes.
- Ambiances : halos additifs plus visibles, sources de sol, 12 sources et 60 motes maximum, couche après murs avant brouillard.
- Aucun changement gameplay ni nouvel atlas.


## Alpha.26 — salle Tower Defense facultative
Une salle spéciale indépendante à accès unique est générée sur les étages ordinaires éligibles (1–24 hors boss, branches et défis quotidiens). Les sorties natives reviennent ; progression libre à tous les états. Coordonnées internes persistées et distinctes de la sortie. Destruction du pylône : DEFEAT terminal, annulation des spawns, retrait des assaillants sans butin/XP, démontage des tours, aucun coffre. Victoire : un coffre unique, tirage provisoire 50% or, 1/6 arme, 1/6 armure, 1/6 bague, niveau du donjon. Si le joueur quitte l'étage en cours de défense, la rencontre reste enregistrée et reprend à son retour. Anciennes salles conservées pour lecture, états détruits migrés vers DEFEAT. Tests des règles et sérialisation adaptés ; CI et test Android à confirmer. Pas de RED local exécuté ni de revue indépendante. Aucun nouveau redessin, alpha.25 visuel conservé.


## Alpha.27 — mage et voleur A+D
Deux nouveaux atlas raster originaux (24 poses au total), robe bleu ardoise et bâton cristallin pour mage, cuir sombre et dagues pour voleur. Extraction manuelle par cellules, suppression fond chroma, palette 32 couleurs, transparence, 48×60 par pose, ancrage bas. Sources 256×128 vérifiées; atlas runtime 1024×512, huit rangs de tier et 21 slots, échelle 165% conservée. Mort des deux nouveaux héros: agenouillement puis chute, pas de retour à la pose debout. RED local sur copie du générateur alpha.26 : mage native 4x atlas; GREEN : 30 768 contrôles. Les variantes d'armures restent des changements de palette, certaines poses sont répétées (voleur manipule une clé dans le slot de lecture). 3 atlas gravés sur 145 remplacés; 142 dérivés provisoires, hors tours/assaillants/pylône spécifiques. Alpha.26 CI 49080034100 terminée avec succès, pas de validation sur téléphone. Aucun nouveau gameplay. Pas de sous-agent de revue; CI alpha.27 et validation visuelle à confirmer.

## Alpha.28 — arènes d’escalade et pièges portables
Décisions utilisateur : mode D, dégâts conservés en cas de victoire, mort en arène = éjection avec PV d'entrée, salle scellée, élite optionnelle, pièges inconnus ramassables/posables et barre de vie, choix avant la salle et bénédiction après succès.
Implémentation : WaveState mode arène distinct, codec 4; 3/5/7 ennemis puis champion unique, choix de l'autel à chaque palier, aucune vague automatique. Pylône invulnérable, pas de construction ni matériaux. Capture PV au premier pas dans la salle avant activation, porte murée pendant le défi, échec terminal et nettoyage des assaillants. Hero.die intercepte avant ankh/pacte. Restauration plafonnée à PV max actuel, 3 tours d'invulnérabilité, pas de remboursement des consommables; abandon par téléportation hors salle = échec sans restauration. Si case de sortie occupée, recherche d'une case sûre hors arène. Pas de rollback de l'inventaire, temps, états ou ressources. Coffre unique au palier choisi; élite : équipement +1 ou coffre du palier 3 et bénédiction majeure. Faveurs initiales : bouclier 6, hâte 8 tours ou qualité du butin +1 / or +25%. Bénédiction de sortie : adrénaline 10 tours, majeure 40 tours. Valeurs provisoires. Anciennes salles et codec conservés en lecture.
Pièges : un mécanisme aléatoire sur chaque étage ordinaire éligible, ramassable en sac, étiquettes aléatoires stables par partie, identification par pose ou parchemin, reconnaissance des types persistée. Pose adjacente libre, coût 1 tour, 4 maximum par étage, pas sur angles d'apparition. Acteurs alliés immobiles avec sprites des anciennes tours, barre de vie toujours visible, 8/6/7 PV, dégâts 2/1/1, portée 3/2/2, activation tous les 3 tours au plus, perte 1 PV à chaque activation, récupération sans régénérer les PV. Givre : Slow 2 tours; électrique : jusqu'à 2 cibles. Tous les héros peuvent les utiliser hors arène. Icône inventaire générique provisoire. Les anciennes extensions de talents de classe sont désactivées en arène et leurs descriptions retirées; anciens bonus du camp inactifs dans les nouvelles arènes mais menus/arbres et remboursement restent à refondre.
Prochaine étape : classe spécialisée « Fossoyeur de fer » / « Artificier déchu » (nom provisoire), arme initiale et pièges identifiés, deux spécialisations (sapeur contrôle / mécaniste durabilité), arbres et intégration des interfaces; audit des switches HeroClass avant ajout; refonte camp en préservant les fragments; remplacement visuel des héros en déchus. Aucun nouveau sprite héroïque dans ce lot.
Vérifications : nouvelles suites ArenaEscalationTest et TrapRulesTest intégrées à preflight. RED local non exécuté, CI et validation appareil à confirmer. Test moteur indispensable pour mort, ankh, DOT, sortie bloquée, téléportation, maintien des dégâts, reprise sauvegarde, pièges et interactions. Revue indépendante non réalisée.

## Alpha.29 — équilibrage des épreuves
Retour utilisateur : arène trop difficile, échec doit rendre seulement un tiers des PV d'entrée. Nouvelles vagues 2/3/4 puis 1 champion, 9 adversaires ordinaires au total contre 15 (-40%), limite de 2 assaillants actifs simultanément. Récompenses et faveurs conservées. Pas de soin entre vagues ; dégâts conservés en cas de victoire. Éjection après mort : max(1,min(PV max actuels, floor(PV entrée/3))), porte scellée et assaillants retirés, invulnérabilité de 3 tours inchangée. Les rencontres historiques non-arène gardent 3/5/7. Les sauvegardes alpha.28 d'une vague active peuvent finir le contingent déjà enregistré, puis utiliser le nouveau barème; validation conserve la borne historique. Nouveaux départs utilisent exclusivement 2/3/4/1. Saboteur d'anciennes tours retiré de la composition des nouvelles vagues ; chargeur et garde en troisième vague selon profondeur. Description du champion corrigée. Les mécanismes inconnus ne dévoilent plus leurs PV (identification par comparaison des durabilités supprimée).
Vérifications : ArenaEscalationTest enrichi avec 14 400 couples de PV, limite d'apparition, état terminal, sauvegarde et roster. CI alpha.28 confirmée réussie (49087182990). CI alpha.29 à vérifier; RED local non exécuté; test réel Android non effectué. Pas de modification artistique ni de nouvelle classe dans ce lot. Camp et Artificier restent prioritaires.
