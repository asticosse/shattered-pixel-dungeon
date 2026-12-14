# M6b2 / M6c1 — Accessoires, rencontres et personnages

Base : alpha.33 validée 8/8 ; M6a et M6b première passe qualifiées. Ce lot conserve les coordonnées, le moteur, la progression et les dimensions. Pas de nouveau binaire.

M6b2 : 7 barricades et 7 chaudrons, deux tonneaux, deux drains, matériaux et détails localisés de ferrures et bois ; les trois états de découpe des accessoires restent produits par le même sprite. 6 autels, 12 runes, 2 poses marchand et 3 indices du trésor harmonisés ; conserver tracés, couleurs d'activation, silhouettes et délimitations. Matériaux de la fissure ajustés sans modifier son masque, ses escaliers ni les raccords. Les tapis et salles natives utilisent déjà les matériaux M6b précédents ; aucun changement de leurs symboles protégés.

M6c1 : scène architecturale de sélection commune aux 7 héros (marges sombres, pas de FX), couleurs de métal et gravures d'armures des héros, armure Artificier, matériaux de l'inventaire et détails des coffres, anneaux et armures. Les 359 rectangles natifs, poses et tailles des 7 héros restent les mêmes. Les couleurs de gemmes et états demeurent distinctes. Les ennemis, compagnons et finitions individuelles des objets restent à traiter dans M6c2. M6d/e ensuite.

Contrôles existants conservés, nouveau test EncounterHarmonyTest pour les 23 images de rencontre, six paires de runes et marges portrait. Qualification et revue des planches à vérifier. Les seuils de contraste sont indicatifs ; le rendu réel sur Android reste à valider.

QA 49289558774 : échec du nouveau contrôle de distinction chromatique de la rune 2 (indice base zéro). Correction : teinte verte active plus saturée (#B7D58D), tracé inchangé, test maintenu sans assouplissement.

M6b2/M6c1 : f4c018b puis f71d4f1. QA 49289558774 a échoué sur la distinction chromatique de la troisième rune ; teinte active corrigée #B7D58D, tracé conservé, test inchangé. [QA 49289772369](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49289772369) réussie : EncounterHarmonyTest 598 384, EngravedHeroesTest 61 536, ForgedHeroArtTest 10 808, HeroPortraitArtTest 2 160 037, RelicInventoryArtTest 1 126 933 assertions. ZIP 16752146833 SHA256 e9205c05eb68799618851da4c93efceaaf8c582aaaf8e6a53e276a9be1bf89e8 vérifié. 18 variantes d'accessoires, 23 images de rencontre, 7 portraits au décor architectural commun, armures et détails objets ; 359 UV inchangés. Les sept portraits comparés visuellement : cohérence accrue, silhouettes conservées, rendu encore géométrique.
