# Reprise Android · 15 décembre 2026

Le [différentiel entre le code 971 et la fin de M8](https://github.com/asticosse/shattered-pixel-dungeon/compare/fa7bbd13e9dce16f84692b35ca3f1ba3866cac6d...8ba7b9cd5c229f6479bfaf02f5469921ef839873) ne contient aucune modification de core, android ou SPD-classes. La régression perçue vient du passage à une démo web indépendante. La priorité redevient le jeu complet.

## Comparaison des options

| Critère | Refonte progressive du jeu actuel | Réécriture complète et indépendante |
|---|---|---|
| Fidélité graphique | Remplacer le dessin et la caméra par étapes. Valider chaque couche dans la vraie Prison. | Liberté de projection et de composition. Les mêmes besoins de dessin et d’animation subsistent. |
| Exploration | Réutiliser la génération, les collisions et la visibilité comme références de tests. | Réimplémenter et tester les boucles, secrets, transitions, pièges, sauvegardes courantes et règles de combat. |
| Android | Conserver les essais sur Redmi, l’identifiant et la chaîne de signature. | Requalifier le client, le cycle de vie, les performances et les mises à jour. |
| Diffusion | Examiner les obligations GPL et les licences des ressources. | Pour une base propriétaire, tracer l’origine de chaque fichier et éviter toute reprise incompatible. |
| Estimation | Coût mesurable par écran dans une version existante. | Durée non chiffrée, aucun benchmark comparatif disponible. |

## Points de couplage vérifiés

- [RegularLevel](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/RegularLevel.java) construit les étages. [PrisonLevel](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/PrisonLevel.java) y ajoute les effets locaux. Tester les mêmes graines avant et après modification.
- [Hero](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java) et [TrapDevice](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/defense/TrapDevice.java) interrogent directement Dungeon.level. Réécrire le jeu implique de revalider la portée et les interactions.
- [GameScene](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/GameScene.java) assemble le terrain, les acteurs et l’interface. [PrisonWash](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/tiles/PrisonWash.java) installe déjà des couches dédiées. Cette frontière permet d’essayer un autre rendu sans changer les règles.
- [Inventaire](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndBag.java) et [objets](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/ItemSprite.java) ont reçu le premier lot natif [b2dba40c](https://github.com/asticosse/shattered-pixel-dungeon/tree/b2dba40c919f0313c5bc6b4a4bef9be39e79f4fd). Le [nouvel atlas](../../core/src/main/assets/abyss/v4/bag.jpg) a été généré à partir de la planche VI/X du dossier V4, puis encodé en JPEG de 768 × 768. Registre à contrôler avant diffusion.

## Critère de décision

Mesurer un trajet reproductible au zoom usuel et maximal sur Redmi Note 12. Vérifier la concordance du toucher avec la case, la visibilité des passages, la lisibilité des personnages au contact et les temps de trame en déplacement. Comparer les captures aux planches XIII et VI/X. Si le moteur empêche ces objectifs après essai du nouveau rendu, documenter le blocage avant une migration. Une exigence de diffusion propriétaire justifierait de réexaminer immédiatement le choix du socle.

Références de distribution à contrôler avant publication · [dépôt amont](https://github.com/00-Evan/shattered-pixel-dungeon), [GPLv3, sections 4 à 6](https://opensource.org/license/gpl-3.0). La quantité de modifications ne suffit pas à libérer une œuvre dérivée de ses obligations.
