# M4 — Audit de couverture au SHA 2e3342b

Retour utilisateur du 14/12/2026 sur alpha.33 (970, 6a2dde1) : 8/8 validés — mise à jour sans désinstallation, démarrage/nouvelle partie, lisibilité des sept héros et ennemis, qualité murs/sols/portes/objets, lisibilité interfaces/talents, fonctionnement arènes/événements, fluidité générale, bannière de défaite. Aucun défaut rapporté. Modèle appareil, mesures mémoire et cas rares détaillés non renseignés. Validation fonctionnelle déclarative, pas validation artistique définitive.

Alpha.33 (970) publiée le 14/12/2026, source exacte 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2. [Release](https://github.com/asticosse/shattered-pixel-dungeon/releases/tag/v0.1.0-alpha.33) · [CI APK](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49281776037) : préflight, compilation, apksigner v2 et publication réussis. APK 46 340 278 octets, SHA256 409b7e7225637aa651486013483de132342378cdfd2c0afbd071dbf0b027b49c, certificat d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b. Archive CI 16747654586 et APK contrôlés indépendamment : ZIP intègre, manifeste package fr.abyssguardians.game.indev / code 970 / version 0.1.0-alpha.33-INDEV, certificat v1 concordant et 150 PNG HD dans le paquet, bannière FR et atlas récents présents. ItemCoverageContractTest : 364 assertions, 359 objets, 1302 sources Java scannées, 0 candidat littéral case 47 (accès dynamiques non prouvés absents). Aucun test réel Android ni validation esthétique ; M6 reste ouverte.

M4a (c6f9b66), QA 49279473077 réussie : 70 images, six atlas, 495 075 assertions, ZIP 16747893299 SHA256 11bb6d594cd4eb6709641b9fdc098ec2277db14165ed2d17768964c65880ce6f. M4b (2e3342b), QA 49280333949 réussie : 166 images (60 objets, 58 états combat, 48 flammes), quatre atlas, 1 038 557 assertions, ZIP 16748067760 SHA256 458c037103fe7b6b87d355ace4337bac65adbc00cf4c3709701141b6ca57a755. Compilation, génération, intégration et planches vérifiées ; 172 chemins, zéro alpha22_derivative, 8 exclusions techniques. Les 359 emplacements natifs nommés correspondent exactement à RelicInventoryArt, dimensions comprises ; 1 126 933 assertions. Case 47 occupée en amont mais non déclarée ni découpée dans ItemSpriteSheet ; conservée, usages indirects non démontrés. Aucun APK ni test sur téléphone.

## Exclusions techniques motivées

| Ressource | Motif de conservation |
|---|---|
| environment/occlusion_shadows.png | Masque d'occlusion, préserver l'alpha et les raccords. |
| environment/visual_grid.png | Grille de superposition technique, préserver les cellules et la géométrie. |
| environment/wall_blocking.png | Masque visuel de blocage des murs, ne pas modifier la logique de masquage. |
| interfaces/shadow.png | Masque d'ombre, préserver le canal alpha. |
| fonts/pixel_font.png | Atlas de police, conserver métriques et découpes pour la lisibilité. |
| gdx/cursor_controller.png | Curseur d'entrée manette, préserver point de référence et dimensions. |
| gdx/cursor_mouse.png | Curseur souris, conserver son point de référence. |
| gdx/textfield.png | Surface de saisie native, préserver la géométrie. |

## Décisions et limites
- PylonSprite utilise le pylône d'origine du boss mécanique : redessiné sur les trois états natifs, distinct d'AbyssPylonSprite.
- Case 47 : CONTAINERS+15, non nommée, sans assignItemRect. Le contrôle RelicInventoryArtTest signale [47] comme seule case amont occupée restante. Conservée, sans conclure à l'absence de tout accès indirect.
- Comparaison directe des déclarations et des boucles d'ItemSpriteSheet avec la table de RelicInventoryArt : 359/359 indices, aucun écart de taille, aucun indice supplémentaire. Les huit cases du fork sont séparées (503–510).
- 6 fichiers art_source ; 3 existing_abyss_art (acteurs, coffre champion, pièges/tours) conservés, non confondus avec les exclusions. 2 ressources conservées pour identité/historique. 12 regional_material_pass et 8 ui_material_native_geometry : leur géométrie est préservée, finition à M6.
- La revue exhaustive des accès directs et indirects aux cases réservées et des animations secondaires reste ouverte M4c ; ne pas supprimer une ressource sur simple absence de déclaration. Aucun test visuel en jeu. Les planches montrent encore des contrastes, des proportions et des styles de glyphes à harmoniser.

## Preuves
- [M4a](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49279473077), [M4b](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49280333949).
- [Générateur](https://github.com/asticosse/shattered-pixel-dungeon/blob/2e3342bc7aa890b12084d9396c0f25fd37197c6d/docs/abyss/art/AbyssArt.java) ; [déclarations d'objets](https://github.com/asticosse/shattered-pixel-dungeon/blob/2e3342bc7aa890b12084d9396c0f25fd37197c6d/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSpriteSheet.java).

## M4c — contrat de couverture avant alpha.33
Le nouveau test compare les déclarations, dimensions natives et table de dessin. Il relève les accès littéraux potentiels à 47 dans les sources Java ; il ne prétend pas résoudre les accès dynamiques. MissileSprite réutilise ItemSprite.view(item) et ItemSpriteSheet.film : les projectiles basés sur les objets profitent du même atlas. Les cellules réservées restent conservées. Revue visuelle des animations sur appareil et harmonisation M6 ouvertes.

M4c : ItemCoverageContractTest (alpha.33) : 364 assertions, 359 objets, 1 302 fichiers Java scannés, zéro candidat littéral case 47. Conservation motivée de la case et des masques ; les accès dynamiques restent non démontrés. Le retour général 8/8 autorise M6 sans suppression spéculative.
