# M6b2 / M6c1 — Accessoires, rencontres et personnages

Base : alpha.33 validée 8/8 ; M6a et M6b première passe qualifiées. Ce lot conserve les coordonnées, le moteur, la progression et les dimensions. Pas de nouveau binaire.

M6b2 : 7 barricades et 7 chaudrons, deux tonneaux, deux drains, matériaux et détails localisés de ferrures et bois ; les trois états de découpe des accessoires restent produits par le même sprite. 6 autels, 12 runes, 2 poses marchand et 3 indices du trésor harmonisés ; conserver tracés, couleurs d'activation, silhouettes et délimitations. Matériaux de la fissure ajustés sans modifier son masque, ses escaliers ni les raccords. Les tapis et salles natives utilisent déjà les matériaux M6b précédents ; aucun changement de leurs symboles protégés.

M6c1 : scène architecturale de sélection commune aux 7 héros (marges sombres, pas de FX), couleurs de métal et gravures d'armures des héros, armure Artificier, matériaux de l'inventaire et détails des coffres, anneaux et armures. Les 359 rectangles natifs, poses et tailles des 7 héros restent les mêmes. Les couleurs de gemmes et états demeurent distinctes. Les ennemis, compagnons et finitions individuelles des objets restent à traiter dans M6c2. M6d/e ensuite.

Contrôles existants conservés, nouveau test EncounterHarmonyTest pour les 23 images de rencontre, six paires de runes et marges portrait. Qualification et revue des planches à vérifier. Les seuils de contraste sont indicatifs ; le rendu réel sur Android reste à valider.

QA 49289558774 : échec du nouveau contrôle de distinction chromatique de la rune 2 (indice base zéro). Correction : teinte verte active plus saturée (#B7D58D), tracé inchangé, test maintenu sans assouplissement.
