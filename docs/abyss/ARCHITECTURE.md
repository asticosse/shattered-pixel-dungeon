# Architecture · Les Abysses V4

## Forme des salles et perspective · 17 décembre 2026

SewerPainter.paintDoors appelle le peintre standard puis applique les contours avant eau, herbe et pièges. OrganicSewerShape.canProject vérifie une bande de 5 × 4 cases. SewerLevel compte les contreforts pour RegionalGenerationCheck. VaultArt et SideRunArt règlent le relief apparent dans les atlas existants.


## Égouts · 17 décembre 2026

Le générateur docs/abyss/art/RegionalFloorArt.java projette la maçonnerie de arcades.jpg sur les profils de VaultArt et LongVaultArt. Il produit les reliefs avant exécution. RegionalRenderCache sélectionne les cadres 167 et 183 pour les appuis visibles. Les rives occupées priment. Les contrôles se trouvent dans VaultArtTest, RegionalArchitectureTest et SewerJointsTest.

