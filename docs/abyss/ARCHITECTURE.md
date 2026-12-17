# Architecture · Les Abysses V4

## Rives et galeries · 17 décembre 2026

RegionalFloorArt fabrique les textures. RegionalReliefArt.lowerGallery projette la maçonnerie de arcades.jpg dans les cadres 129, 131, 133, 135 et 168 à 172 après la composition des parois. RegionalGenerationCheck exporte dans grass-<graine>-<étage>.txt les cases herbeuses, leur visibilité et la présence de monstres ou de butin sur les niveaux de test.


## Forme des salles et perspective · 17 décembre 2026

SewerPainter.paintDoors appelle le peintre standard puis applique les contours avant eau, herbe et pièges. OrganicSewerShape.canProject vérifie une bande de 5 × 4 cases. SewerLevel compte les contreforts pour RegionalGenerationCheck. VaultArt et SideRunArt règlent le relief apparent dans les atlas existants.


## Égouts · 17 décembre 2026

Le générateur docs/abyss/art/RegionalFloorArt.java projette la maçonnerie de arcades.jpg sur les profils de VaultArt et LongVaultArt. Il produit les reliefs avant exécution. RegionalRenderCache sélectionne les cadres 167 et 183 pour les appuis visibles. Les rives occupées priment. Les contrôles se trouvent dans VaultArtTest, RegionalArchitectureTest et SewerJointsTest.

