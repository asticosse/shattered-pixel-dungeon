# M4a — acteurs et reliques restants (provisoire)

| Ressource | Consommateur / frames natives | Décision |
|---|---|---|
| amulet.png | AmuletScene, 32×32 | amulette gravée à quatre facettes ; ne pas confondre avec ItemSpriteSheet.AMULET |
| avatars.png | SurfaceScene.Avatar, 24×32, HeroClass.ordinal() | 6 héros depuis les poses originales du projet + Artificier (7e case jusque-là vide), toutes les autres cases préservées |
| guardian.png | EarthGuardianSprite, 12×15, 16 frames (idle, marche, attaque, mort) | golem de pierre et phases de fragmentation |
| pylon.png | PylonSprite, 10×20, trois états ; Pylon.spriteClass=PylonSprite | conserver le pylône du boss mécanique. Différent d'AbyssPylonSprite (ActorArt.ATLAS). |
| vault_boss_elemental.png | VaultBossElementalSprite, 31×30, c=16×form.ordinal(), c+0..13 | 42 images FIRE/FROST/SHOCK, pose, attaque, dissipation ; UNSTABLE actuellement inutilisé, cellules non déclarées préservées |
| vault_tokens_door.png | VaultTokenDoorSprite, 16×16, frame 0 | porte scellée redessinée |

Six des dix dérivées M4 remplacées par une première création. 70 images actives et les cellules hors périmètre contrôlées. Préserve UV, index, rythme des animations, règles, tints, alpha hors frames actives. Les silhouettes actives sont originales ; le rendu en mouvement et la cohérence artistique restent à vérifier à M6/M7. Attendu manifeste 172 chemins/4 dérivées ; M4b : item_icons, fireball-short, fireball-tall, text_icons. Puis revue des 359 objets, usages directs, huit exclusions et ressources non utilisées. Aucun APK.
