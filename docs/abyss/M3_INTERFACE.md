# M3b — traçabilité des interfaces (provisoire)

La revue exporte les 20 atlas du périmètre M3 + l'Artificier, avec original et généré à taille logique, agrandissement du généré, et cells.tsv pour chaque cellule des atlas d'états, talents, héros, badges, historiques et Artificier. Les identifiants sont lus dans les consommateurs Java, y compris les variantes dynamiques de HEROIC_ENERGY et les 27 sorts sans fond. Les cellules non référencées dans les déclarations examinées ne sont pas déclarées inutilisées sans recherche d'autres usages. Une cellule déclarée vide est signalée, pas masquée.

Décisions :
- abyss_banners : lettre-titre française déjà originale, préserver les pixels exactement.
- change_icons : ChangeIcons.java précise que les visuels historiques doivent rester ceux des anciennes versions ; préserver les pixels exactement.
- arcs1 et arcs2 : répétition SkinnedBlock (Archs.java), géométrie/contraste et raccords à contrôler.
- badges : indices explicites Badge.image, niveaux bronze/argent/or/platine/diamant ; symboles sémantiques et couleurs à préserver.
- banners : BannerSprites.java utilise les deux rectangles de boss vaincu et game over ; les quatre rectangles de titre upstream ne sont plus sélectionnés. Les deux textes anglais restent à localiser pour le français sans retirer les autres langues.
- locked_badge : état verrouillé distinct.
- surface : SurfaceScene.java, cadre 88×125, trois nuages (88,0,49,20 ; 88,20,49,22 ; 88,42,50,18), quatre herbes 16×14 à x=88+16n,y=60, tombe 16×22 à x=88,y=74.
- chrome, status_pane, menu_pane, toolbar, boss_hp : traitement de surface, non redessins complets.
- talent_button, menu_button, radial_menu : traitement de surface, états pressés et couleurs à vérifier.
- buffs, large_buffs, hero_icons, talent_icons : statut par cellule ; les glyphes restant en relief ne sont pas considérés comme redessinés.

Le manifeste doit conserver 171 chemins ; 18 → 16 alpha22_derivative par conservation motivée de deux ressources (pas deux redessins). M3 reste ouverte : traiter les surfaces et glyphes identifiés, les états, teintes et français, puis vérifier sur appareil. Aucun changement de gameplay. QA à vérifier.
