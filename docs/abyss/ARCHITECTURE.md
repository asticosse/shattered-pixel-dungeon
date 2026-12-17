# Architecture · Les Abysses V4

## Jalon privé Encre alpha.37 · 17 décembre 2026

`RegionalFloorArt` produit les cinq eaux, les décors de sol dans `arcade.png` et 405 variantes dans `bounce.png`. `RegionalRenderCache` prépare motifs et façades. `PrisonWash` associe champ de vision et exploration pour les travées puis utilise `Region.bounce` pour les reflets. `GameScene` charge l’eau de la région. `AmbientRules` limite la sélection à dix cases de rayon. `AmbientDecor` conserve les sources retenues et fait apparaître les nouvelles sur 350 ms.


## Grandes façades · 17 décembre 2026

RegionalRenderCache.indexGalleries regroupe deux ou trois travées entières sur quatre à six cases. Un octet par case conserve largeur et position. La grande façade et son pied sont affichés si toutes les cases concernées sont visibles et sans exclusion personnalisée. Sinon, le dessin antérieur reste actif. RegionalFloorArt ajoute 150 images à arcade.png, désormais de 832 × 1 920 pixels. Les 240 indices précédents sont conservés. Surcoût théorique RGBA8 sans mipmaps de 2,34 Mio, hors pilote et copies.


## Seuils et galeries · 17 décembre 2026

PrisonLayout.composeSideRuns alterne les modules doubles et triples selon la longueur disponible. RegionalFloorArt change de motif selon la largeur dans les Grottes, la Cité et les Salles démoniaques. Les 190 indices existants de arcade.png sont conservés dans un atlas de 512 × 1 920. RegionalRenderCache.architecturalFrame sélectionne 50 nouvelles variantes pour les approches de portes et les rives transversales sur sol sec visible.


## Parois et berges · 17 décembre 2026

RegionalFloorArt porte arcade.png à 384 × 2 048. Les 60 premières cases conservent leurs indices. Chaque région ajoute 18 angles de pilier et 8 combinaisons latérales de murs et de berges. RegionalRenderCache.architecturalFrame filtre la visibilité, les limites de ligne et les exclusions. PrisonWash réutilise la couche des arcades. SideRunArt peint les reliefs longs des Grottes, de la Cité et des Salles démoniaques à partir de la planche arcades.jpg.


## Arcades et soubassements · 17 décembre 2026

RegionalFloorArt produit arcade.png (384 × 640, 60 images de 64 px). Les piliers et la corniche sont dessinés avec leur soubassement avant découpe. RegionalRenderCache.arcade reprend la largeur et la position des arches existantes. PrisonWash ajoute une couche au terrain, partagée avec le cache de relief, réévaluée lors des changements de visibilité. Elle exige deux cellules visibles et écarte les murs personnalisés signalés par skipCells.


## Contours régionaux et reliefs · 17 décembre 2026

RegularPainter.shapeRooms intervient après les portes et avant l’eau, les herbes et les pièges. Douze classes ordinaires sont admissibles hors Égouts. Les deux côtés doivent être fermés et un passage intérieur doit rester libre. Les cellules occupées sont protégées. Les Égouts conservent le traitement SewerPainter. RegionalFloorArt dessine des bordures sur les 405 variantes d’ombrage en utilisant les sommets communs, sans couche de rendu supplémentaire.


## Sorties aléatoires et référence graphique · 17 décembre 2026

RegularLevel conserve les paramètres régionaux et accepte tout plan valide, quelles que soient ses proportions. LoopBuilder et FigureEightBuilder tirent leur angle initial sur 360° avec la graine du jeu. Suppression du recalage angulaire, du rejet des plans et du repli associés au nord. Le cadrage reste dans GameScene.


## Historique de la composition XIII · 17 décembre 2026

RegularLevel sélectionne LoopBuilder ou FigureEightBuilder et évalue les plans entiers avant peinture. Trois plans valides au plus peuvent être écartés. Au seizième essai, retour à une boucle libre. GameScene.worldZoom sert à CellSelector et au laboratoire. RegionalFloorArt produit room-shade.png (405 variantes). Region.shade utilise quatre sommets communs, avec portes secrètes traitées comme murs. PrisonWash applique la couche au terrain visible.


## Moulin et parois des Égouts · 17 décembre 2026

Dans RegionalFloorArt.java, paveSewers traite le quadrant Égouts avant la génération de sa version mémorisée. Les reliefs et l’eau gardent la source initiale. RegionalReliefArt.mill recompose les cadres 0 à 4 à partir de arcades.jpg. sideArcade projette les retours sur 130 à 135 et 173 à 182.


## Rives et galeries · 17 décembre 2026

RegionalFloorArt fabrique les textures. RegionalReliefArt.lowerGallery projette la maçonnerie de arcades.jpg dans les cadres 129, 131, 133, 135 et 168 à 172 après la composition des parois. RegionalGenerationCheck exporte dans grass-<graine>-<étage>.txt les cases herbeuses, leur visibilité et la présence de monstres ou de butin sur les niveaux de test.


## Forme des salles et perspective · 17 décembre 2026

SewerPainter.paintDoors appelle le peintre standard puis applique les contours avant eau, herbe et pièges. OrganicSewerShape.canProject vérifie une bande de 5 × 4 cases. SewerLevel compte les contreforts pour RegionalGenerationCheck. VaultArt et SideRunArt règlent le relief apparent dans les atlas existants.


## Égouts · 17 décembre 2026

Le générateur docs/abyss/art/RegionalFloorArt.java projette la maçonnerie de arcades.jpg sur les profils de VaultArt et LongVaultArt. Il produit les reliefs avant exécution. RegionalRenderCache sélectionne les cadres 167 et 183 pour les appuis visibles. Les rives occupées priment. Les contrôles se trouvent dans VaultArtTest, RegionalArchitectureTest et SewerJointsTest.

