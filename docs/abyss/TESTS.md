# TESTS · Les Abysses V4

## Jalon privé Encre alpha.37 · 17 décembre 2026

Encre 0.1.0-alpha.37, code 974, démarrage standard. [Sources d288d362](https://github.com/asticosse/shattered-pixel-dungeon/tree/d288d362f49c55b9dbae3db9982bacd7dbc83f65) · [Contrôles Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665978) · [APK signé](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665865). SHA-256 de l’APK `f7e0a075c447de822f40f0bf4ef5bc7f2b1fba91e0a5db837e6cb347ef4c5e12`. Aucune diffusion publique ni OTA. Installation, fluidité et fidélité artistique à vérifier sur téléphone.

Les 203 contrôles d’intégration et 577 855 assertions sur 150 niveaux passent. Deux relectures indépendantes concordent sur les phases et la carte 1-1. Les 150 cartes et 150 relevés de végétation sont identiques à 3f3b3a5e. Sur 120 étages ordinaires, 34 sorties au nord, 30 à l’est, 33 au sud et 23 à l’ouest. Cette distribution décrit cet échantillon.

Contrôles ciblés réussis. RegionalArchitectureTest compte 2 568 290 assertions, RegionalCacheEquivalenceTest 623 522, AmbientRulesTest 5 255 et RegionalSideRunTest 44 244. Un motif empiétait sur une bordure de petite carte. Le dégagement supplémentaire a corrigé ce cas.

Relecture locale des cartes exportées avec visibilité totale sans exclusions. Sur 132 des 150 cartes, 549 façades éligibles. Masquage successif des segments pour contrôler la continuité après exploration et le retrait sur les cases cachées. 81 motifs de neuf cases complets, respectivement 7, 4, 48, 10 et 12 par région. Ces décomptes hors moteur ne prédisent pas la fréquence en partie.

APK contrôlé avec apksigner et aapt. ZIP et SHA-256 vérifiés à réception. Certificat v2 relu et 15 textures régionales comparées pixel à pixel avec la génération locale, toutes identiques. Les images reconstituées ne valident ni le brouillard en mouvement ni les performances GPU.


## Grandes façades · 17 décembre 2026

[Code 3f3b3a5e](https://github.com/asticosse/shattered-pixel-dungeon/tree/3f3b3a5e3b062bbcddddfbd7b0030228abaec93d) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50091071111). Grandes façades des cinq régions. Les 150 cartes et 150 relevés de végétation sont identiques à 73634bff. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Contrôles locaux réussis. RegionalArchitectureTest compte 2 368 444 assertions, RegionalSideRunTest 44 244 et RegionalCacheEquivalenceTest 623 097. Le comptage hors moteur à pleine visibilité sans exclusions relève 549 façades possibles sur 132 cartes, dont 117 étages ordinaires. Largeurs de 4, 5 et 6 cases respectivement 241, 209 et 99. Par région, 96, 25, 207, 86 et 135. Ces chiffres ne prédisent pas combien seront visibles en partie.


## Seuils et galeries · 17 décembre 2026

[Code 73634bff](https://github.com/asticosse/shattered-pixel-dungeon/tree/73634bff0077b4335b6223acdcac0cd008a2e4d3) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50081844641). Seuils, chenaux et galeries. Les 150 cartes et 150 relevés de végétation sont identiques à 69331e84. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Contrôles locaux réussis. RegionalArchitectureTest compte 1 883 644 assertions, SideRunArtTest 588 700, RegionalSideRunTest 44 244 et RegionalCacheEquivalenceTest 622 707. Sur les cartes en pleine visibilité, sans exclusions personnalisées, 1 764 cases d’approche et 1 144 bordures transversales sont sélectionnées. Hors Prison, parmi les paires de modules latéraux contigus de même orientation, 1 042 sur 2 471 ont la même largeur, contre 1 616 sur 2 673 avant. Cette mesure ne quantifie pas la fidélité graphique.


## Parois et berges · 17 décembre 2026

[Code 69331e84](https://github.com/asticosse/shattered-pixel-dungeon/tree/69331e84e4c2921962a44ec9c837777182bd0cd8) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50079233128). Parois longues, angles et berges. Les 150 cartes et 150 relevés de végétation sont identiques à ee4aefd7. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Contrôles locaux réussis. RegionalArchitectureTest compte 1 831 754 assertions, SideRunArtTest 588 700 et RegionalCacheEquivalenceTest 622 277. Sur les cartes en pleine visibilité, sans exclusions personnalisées, 15 755 cases reçoivent une variante latérale dont 2 563 de berge et 2 766 de retour de pilier. Ce comptage ne mesure pas la fluidité sur téléphone.


## Arcades et soubassements · 17 décembre 2026

[Code ee4aefd7](https://github.com/asticosse/shattered-pixel-dungeon/tree/ee4aefd7bd37d4ed429fa8e87b34da912e74a0ed) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50065989208). Arcades et pieds de pilier dans les cinq régions. Les 150 cartes et 150 relevés de végétation sont identiques à e3977a51. Génération testée avec 577 855 assertions. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalArchitectureTest a réussi localement avec 1 733 434 assertions après correction d’un interstice. RegionalCacheEquivalenceTest a réussi avec 622 147 assertions. En pleine visibilité, sans exclusions personnalisées, contrôle hors moteur de 7 641 paires façade et sol réparties sur les 150 cartes (1 127, 283, 3 268, 1 041, 1 922). Ces nombres mesurent les colonnes de terrain éligibles et ne comptent pas des voûtes distinctes.


## Contours régionaux et reliefs · 17 décembre 2026

[Code e3977a51](https://github.com/asticosse/shattered-pixel-dungeon/tree/e3977a5152da39db0c78b2e9fb5fdd0b65e13e6b) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50060065295). Sur 150 étages générés, 577 855 assertions. Par rapport à 4e9c377d, 71 des 120 cartes ordinaires diffèrent et les 30 cartes de boss sont identiques. La nouvelle découpe touche 25 cases de Prison, 151 des Grottes, 36 de la Cité et 31 des Salles démoniaques. Les Égouts conservent leur découpe. Sorties principales inchangées en nombre par direction (34 nord, 30 est, 33 sud, 23 ouest). Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalArchitectureTest a réussi localement avec 1 660 473 assertions. Vérification des coutures et de l’opacité centrale limitée à 52/255 pour les 36 pixels centraux des 405 variantes. Le test de génération compte les cellules ajoutées par la nouvelle passe hors Égouts et vérifie que les niveaux protégés ne sont pas modifiés par cette passe.


## Sorties aléatoires et référence graphique · 17 décembre 2026

[Code 4e9c377d](https://github.com/asticosse/shattered-pixel-dungeon/commit/4e9c377d2f824e2d1339258f4e99985b5688a155) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50007660204). Sur 150 étages générés, 577 850 assertions. Sorties principales des 120 étages ordinaires par rapport à l’entrée, 34 au nord, 30 à l’est, 33 au sud et 23 à l’ouest. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalGenerationCheck utilise les transitions principales de 120 étages ordinaires sur six graines. Les diagonales exactes sont attribuées au secteur suivant dans le sens horaire. Le test détecte une direction absente ou représentant au moins la moitié des sorties de cet échantillon. Aucune répartition imposée en partie.


## Historique de la composition XIII · 17 décembre 2026

[Code a7d9b275](https://github.com/asticosse/shattered-pixel-dungeon/commit/a7d9b275818c799af758e0ac8f8f5c737d3246ef) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50005242003). Sur 150 étages générés, 117 des 120 étages ordinaires ont une sortie principalement au nord contre 32 auparavant. Aucun APK produit. Dernier essai Android alpha.36, code 973.

RegionalGenerationCheck, 573 181 assertions. Graines 1, 17, 42, 1001, 17923 et 77777 sur 25 profondeurs. Comparaison des exports à ce46e32c hors 30 cartes de boss. Le gain vertical vers le nord dépasse le décalage horizontal sur 21/24 cartes des Égouts, 6/6 de Prison, 42/42 des Grottes, 24/24 de la Cité et 24/24 des Salles démoniaques. Cartes plus hautes que larges, 77 puis 117. Les deux critères sont comptés séparément. Le témoin historique qa/sewer-ce46e32c.txt conserve les contrôles de raccords. Cadrage, fluidité et brouillard sur téléphone à vérifier.


## Moulin et parois des Égouts · 17 décembre 2026

[ce46e32c](https://github.com/asticosse/shattered-pixel-dungeon/commit/ce46e32cade16efe6bb4bffc3e76880708e6f84f) · Test initial en échec sur les lanternes et la clarté du sol. Après correction, 1 619 957 assertions d’architecture, 588 700 sur les parois latérales et 14 073 sur les raccords. Comparaison pixel par pixel avec b52bcf6e, 21 cadres de relief modifiés, alpha identique. Autres quadrants du sol inchangés. Luma moyenne du sol éclairé des Égouts de 137,1 à 97,8 sur 255. Contrôle hors moteur. Le [contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50001647348) a réussi avec 570 100 assertions. Les 150 cartes et les 150 relevés de végétation sont identiques à b52bcf6e. Aucun APK produit.


## Rives et galeries · 17 décembre 2026

[b52bcf6e](https://github.com/asticosse/shattered-pixel-dungeon/commit/b52bcf6e477ad6c71a5d31fdc5677a5b69edbe75) · Avant correction, le cadre 129 ne présente aucun pixel de vert supérieur à 23 dans la bande testée. Les tests de relief passent sur les six cadres avant et les quatre rives simples. Java local, 1 356 774 assertions d’architecture, 588 700 sur les parois latérales et 14 073 sur les raccords. Comparatif hors moteur à 96 px par case, sans acteurs ni brouillard. Le [contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49997022940) a réussi avec 570 100 assertions, 150 cartes identiques à c23ffbb2 et deux relectures concordantes. Textures d’eau et de relief identiques entre génération locale et distante. Aucun APK produit. Sur les 44 écarts antérieurs hors Égouts, les 19 cases passées en herbe basse portent un tas de butin. Parmi les 25 passées en herbe haute, deux portent du butin et bloquent la vue, graine 17 aux étages 8 (40,38) et 22 (18,26). Vérifier en jeu. Le lien causal avec le placement du butin reste à confirmer.


## Forme des salles et perspective · 17 décembre 2026

[c23ffbb2](https://github.com/asticosse/shattered-pixel-dungeon/commit/c23ffbb2f6b6d47482b72accac85b036f502175a) · Comparaison des 150 exports avec 75d9fc5c. Sur 24 cartes des Égouts, 43 angles dont 6 larges et 3 contreforts, contre 11 angles dont 3 larges auparavant. Sur les 126 autres cartes, seuls 44 changements de hauteur d’herbe sur 16 cartes, susceptibles de modifier la vue. Cause non confirmée. Les deux séries antérieures vérifiées concordent avec 75d9fc5c hors des Égouts. Aucun changement de terrain autre que GRASS et HIGH_GRASS après l’étage 4. Le banc de 14 073 contrôles des raccords passe aussi sur la nouvelle carte 1/1. Tests locaux de géométrie, 26 086 assertions sur les voûtes et 588 700 sur les parois latérales. Sommet répété détecté sur le cadre 79 à x=21 avant correction. Le [contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49990030273) a réussi avec 570 100 assertions sur 150 niveaux et deux relectures concordantes du premier étage de la graine 1. Aucun APK assemblé.


## Égouts · 17 décembre 2026

[75d9fc5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/75d9fc5c302f5d44aaf1a87a7bb2d9225081d5f4) · Le premier passage sur 6fa402c0 dépassait la limite des appuis. Échec reproduit dans RegionalArchitectureTest, puis corrigé sans modifier cette limite. Sur la zone x ≥ 22, 6 ≤ y < 20 du cadre 167, 46 puis 310 pixels avec alpha > 28. Java 21 local, 1 356 764 assertions d’architecture, 25 894 de voûtes, 13 078 de voûtes longues et 14 073 de raccords sur la graine 1. Les autres sorties de RegionalFloorArt restent identiques. Comparaison hors moteur, sans personnages ni brouillard. Aucun essai Android. Le [contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49988742904) a réussi, avec 570 025 assertions sur 150 niveaux et les deux relectures indépendantes. Aucun APK assemblé.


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

| Contrôle | Résultat et limites |
|---|---|
| [Intégration et génération](../../.github/workflows/encre-core.yml) | Compilation des classes Java et Android de débogage, 203 contrôles d’intégration et 570 025 assertions sur 150 niveaux. Les 150 cartes exportées sont identiques octet pour octet à celles de 538c24a3. Les relectures A et B concordent. |
| [Créatures](qa/SewerCreaturesTest.java) | 44 388 assertions. Vérification des bords, de la présence et de la distinction des poses, de l’appui au sol et des deux pelages. Le banc initial a détecté des doublons, dont les trois poses d’attaque du serpent. |
| [Appuis](qa/check-sewer-taps.py) et [ancrage](qa/check-ink-actors.py) | 68 cas de sélection simulés aux zooms 2, 4, 6 et 9. Un acteur invisible interceptait un appui voisin. Contrôles des cibles visibles, des coffres masqués et des pièges secrets. Pieds, ombre et retournement du Guerrier vérifiés par calcul. [54 cas](qa/check-overhead.py) pour les indicateurs. |
| [Refuge](qa/check-refuge.py) | 6 019 assertions avec les fenêtres du jeu et les opérations sur profil en mémoire. Surfaces, texte et rendu simulés. Cinq tailles et trois échelles. Les tests couvrent les confirmations périmées, l’annulation, le double appui, le maximum, le solde insuffisant et les deux scénarios de retrait des fragments de test. |
| [Bâtiments](qa/V4RefugeUpgradeTest.java) et [états](qa/V4VisualStateTest.java) | 248 153 et 568 assertions respectivement. Les 27 combinaisons de bâtiments restent disponibles. Les deux images du Refuge générées à distance correspondent aux fichiers locaux. |
| [Barre mobile](qa/check-toolbar-layout.py) | Avant correction, 126 configurations sur 1 512 avec chevauchement ou débordement à marges nulles. Après correction, aucun échec sur 9 072 configurations incluant ce groupe. Largeurs de 135 à 260, trois dispositions, deux sens, permutation activée ou désactivée, deux pages et trois jeux de marges. |
| [Inventaire](qa/check-bag.py) et [raccords](qa/SewerWitness.java) | 4 096 vérifications de l’inventaire et des objets. Les 14 073 assertions sur les raccords des Égouts passent avec la graine 1. |

La simulation des fenêtres ne mesure ni les polices réelles, ni la précision du toucher sur téléphone. Comparer les contrôles du [parcours de test](LABORATOIRE_ANDROID.md) aux observations sur appareil au jalon.

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

Code [538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49744132796) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

### Raccords, visibilité et génération

- Avant correction, deux grilles identiques dès quatre cases. Les pixels de contact de la voûte 16 et de la façade 0 différaient. Une première alternance dépendait d’une porte non visible en (3, 2) pour les murs visibles en (4, 2) et (5, 2) sur une carte de largeur 10. Les trois cas ont été reproduits puis corrigés.
- Le [test des raccords](qa/SewerJointsTest.java) exécute 14 073 assertions avec la graine 1. Longueurs de 1 à 42, seuils normaux, ouverts, verrouillés et secrets, retour diagonal, bords de ligne, masques, pont, piège caché, rive, variations de visibilité et comparaison du redessin partiel avec le redessin intégral. Le brouillard et les objets cachés restent à contrôler sur appareil.
- [Contrôles des pixels](qa/RegionalArchitectureTest.java) réussis. 1 356 119 assertions sur les quatre textures. Texture des Égouts de 768 × 2 208, 184 cases occupées. SHA-256 local et distant `23132519d19a423132d6fa70d19274a9003b43656b5f70e56f038cc17d5f2a94`. Les sept autres sorties du générateur correspondent octet par octet au lot 1.
- Le [comparatif technique](qa/SewerWitness.java) reconstruit les extraits (7, 17) de 6 × 3 cases et (18, 7) de 6 × 4 cases sur la carte générée, à 96 px par case, tout éclairé. Les 218 pixels qui diffèrent entre témoin local et distant sont tous dans les libellés de porte ajoutés par le banc. Aucun écart sur les textures du jeu. La case située sous la moitié gauche de la roue conserve sa rive 52 et son couronnement 141.
- Contrôles locaux du relief, du rendu des personnages, des barres, des commandes et du Laboratoire réussis. Le contrôle distant compile Java et les classes Android de débogage. 203 contrôles d’intégration et 570 025 assertions sur 150 niveaux. Les 150 cartes exportées sont identiques octet par octet à celles de l’[exécution précédente](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49732553531). Les deux relectures de la graine 1 sont identiques au témoin.

### Lot 3 · silhouette du Guerrier, mesure hors moteur

Comparer [alpha.36](https://github.com/asticosse/shattered-pixel-dungeon/blob/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/CharSprite.java) et [0c282bb1](https://github.com/asticosse/shattered-pixel-dungeon/blob/0c282bb1edb01ddfe5c58651e1e1b9f2f2748bb8/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/CharSprite.java). La texture `actors.png` est identique dans les deux versions et dans le code actuel, objet Git `28aa77980b9ea6aadb5da8c13c73235eb72293db`. Mesurer le rectangle des pixels d’alpha au moins 8 sur 255 dans chaque pose selon [le contrôle des acteurs](qa/check-ink-actors.py). Pour une case de 16 unités et une image logique haute de 15, multiplier chaque dimension source par `15 × coefficient × largeur de case / (190 × 16)`. Le pivot est à 96 dans chaque bande de 192. Unité du tableau en pixels, largeur × hauteur, arrondi au dixième.

| Pose | Source | Alpha.36 · 96 px | Actuel · 96 px | Actuel · 64 px |
|---|---|---|---|---|
| Repos | 99 × 176 | 70,3 × 125,1 | 51,6 × 91,7 | 34,4 × 61,1 |
| Marche | 146 × 158 | 103,7 × 112,3 | 76,1 × 82,3 | 50,7 × 54,9 |
| Attaque | 183 × 160 | 130,0 × 113,7 | 95,4 × 83,4 | 63,6 × 55,6 |
| Action | 145 × 117 | 103,0 × 83,1 | 75,6 × 61,0 | 50,4 × 40,6 |

Au repos sur 96 px, les marges actuelles sont de 21,9 et 22,5 px. En marche elles sont de 8,9 et 11,0 px. La pose d’attaque atteint 3,6 px au-delà de la case côté cible, contre 22,3 px sur l’alpha.36, à cause de son asymétrie sur le pivot. Le miroir échange les côtés. Le changement de zoom seul conserve ces proportions. Les chiffres décrivent la projection isolée à échelle du sprite égale à 1, sans caméra ni interpolation du moteur. Ils ne mesurent ni le passage utile en jeu ni la zone tactile. Le contrôle des barres et du texte flottant passe 54 cas. Vérifier le contact au sol, les occlusions et les petites cibles sur Android avant toute décision de cadrage.

---

## Historique · Laboratoire et Égouts · 16 décembre 2026

Code [7d7dbdaa](https://github.com/asticosse/shattered-pixel-dungeon/commit/7d7dbdaab9419d7eecfa268bf781e666becfe7b3) · [contrôle Android et Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49732553531) · dernier APK testé Encre alpha.36, code 973, révision 80b4dc62. Aucun nouvel APK produit.

- Avant correction, le cas synthétique 9 × 5 donnait [3, 4, 3, 4, -1]. Après correction, [3, 4, 9, 10, -1]. Le [test de façade](qa/SewerFacadeTest.java) couvre les longueurs 1 à 42, les limites de ligne, l’eau, les portes et le cache.
- Les cartes exportées par les exécutions [49563468627](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49563468627) et [49732553531](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49732553531) ont été comparées octet par octet. Les 150 cartes correspondent. Témoin 1, étage 1, 30 × 46, SHA-256 du fichier de terrain `2168f848f6c574ccc14ba0f489f98a47cd49278dec5be90a8960129a4ab2dfcc`. Deux relectures concordent. Les trois façades sont vérifiées dans la dernière exécution.
- [Mesure et notes](qa/LabReportTest.java). Pause, durée, seuil strict, percentiles, maximum, erreur sans message, omission des notes absentes. [Contrôle des sources](qa/check-laboratory.py). Manifeste de test, séparation, reprise après défaite et partage en lecture seule.
- Contrôles locaux sur la sélection du projet, 19 programmes Java et 4 scripts Python. La compilation Android des classes de débogage a réussi, avec 203 contrôles d’intégration et 570 025 assertions sur les 150 niveaux générés. La recette tactile, la qualité des captures et la préservation des données réelles restent à observer selon le [protocole](LABORATOIRE_ANDROID.md).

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

CI 49525752511 réussie, ZIP vérifié et matrice 150 lignes. RED OrganicPassageTest : missing passage turn predicate (réflexion) ; GREEN 11065 assertions sur 256 configurations × 8 variantes de sol, terrains spéciaux et bornes. Régression OrganicWideCornerTest : 366956 assertions. Test isolé Java 21, intégration complète par CI suivante. Nouveau compteur organicPassageTurns, pas encore de mesure native. Aucun test appareil.

---

## Lot angles organiques et résidence des reliefs — 15 décembre 2026

CI 49524292742 entièrement réussie. ZIP vérifié : 150 lignes de génération, replays phases/map identiques. Nouveau RED OrganicWideCornerTest : missing wide corner predicate ; GREEN 366 956 assertions sur 4 orientations et 512 combinaisons de sol, terrains interdits, bornes et connectivité. RED RegionalReliefResidencyTest : missing relief residency policy ; GREEN 11 016 assertions sur 216 suites de trois régions, conservation atlas actif/partagés. Tests isolés Java 21. Les nouveaux compteurs de génération et l'intégration GL restent à qualifier. Aucun test appareil.

---

## Lot voûtes longues et couverture 25 étages — 15 décembre 2026

CI 49520165817 complète réussie, replays strictement identiques vérifiés sur ZIP. Nouveau RED RegionalLongVaultTest : n=4 frame=111 ; GREEN 46 704 assertions. RED LongVaultArtTest : missing long vault row ; GREEN 22 294 assertions sur extension locale des atlas d8ed9ad8. Régressions isolées 128+2 564 301+621 952+8 706 assertions. 90 cartes natives comparées : 853 nouveaux indices 160..166 remplacent exclusivement 111. Matrice complète 150 niveaux et générateur complet à qualifier par CI ; pas d'Android. Tests boss vérifient classe et transitions initiales, pas la victoire.

---

## Lot reproductibilité — 15 décembre 2026

RED vérifié localement : exécution `python3 docs/abyss/qa/check-generation-replay.py <exports dc668575>` retourne 1 sur phases.txt et map-1-1.txt. Comparaison exacte, présence des cinq phases et validation taille/seed de chaque carte. La CI précédente était seulement diagnostique ; la nouvelle échoue si les replays divergent et archive les traces même en échec. GREEN intégration non confirmé avant nouvelle CI. Nouveau log de position du guide et type d'occupation de l'herbe. Aucun test Android.

---

## Lot voûtes et diagnostic herbe — 15 décembre 2026

CI 49517248301 entièrement réussie. Archive téléchargée, SHA-256 vérifié ; replay-A/B diverge après grass, pas après doors/water, mêmes listes de candidats pièges. Nouveau lot RED RegionalVaultTest (manque upper vault SEWERS mask=0), GREEN 128 ; RED VaultArtTest (missing or rectangular upper wall 16), GREEN 8 462 sur extension locale des atlas d847ce9c. Régressions isolées : rythme 2 564 301, cache 621 952, raccords compacts 8 706. Comparaison 90 cartes natives : 2 563 overlays ajoutés exclusivement sur murs, aucun autre changement. CI du nouveau lot reconstruit les atlas et vérifie intégration. Traces opt-in supplémentaires ne changent ni nombre ni ordre des tirages ; pas de correction de génération revendiquée.

---

## Lot raccords et reproductibilité — 15 décembre 2026

6bd57419 : CI 49515517238 entièrement réussie. Comparaison ZIP 16867405007 et 16863908349 : 90 cartes natives identiques octet pour octet ; aucune preuve de reproductibilité à SHA identique. Lot suivant : RED RegionalCompactRimTest (CITY/1 manque) puis GREEN 8 706 assertions ; RED CompactRimArtTest (dimensions anciennes) puis GREEN 168 460 assertions sur extension locale des deux atlas qualifiés, ancien atlas conservé ; régressions rythme 2 564 301 et cache 621 952 passantes. 12 cartes natives recomposées, 2 644 nouveaux indices, cartes et overlays identiques. Générateur complet et intégration Gradle du nouveau lot non exécutés localement. Encre core compile les atlas et le code, puis lance replay-A et replay-B dans des JVM distinctes et archive map-1-1, phases, trace. La différence de replay est diagnostique, pas masquée ni présentée comme une réussite de déterminisme. Aucune mesure appareil.

---

## Lot P0 post-alpha.35 — 15 décembre 2026

Lot base `28ec5807` : RegionalBayRhythmTest échoue avant correctif (rythme de largeur fixe) puis passe 2 564 301 assertions, dont 12 341 longs segments présentant tous des largeurs mixtes et une alternance non stricte. RegionalCacheEquivalenceTest échoue avant correctif (reconstruction sur EMPTY -> EMPTY_DECO) puis passe 621 952 assertions. Exécutés en Java 21 isolé avec classes de terrain et rendu ; pas de compilation Gradle locale complète. Recomposition hors moteur sur les 90 cartes de l'artefact 16863908349 (SHA-256 595bea1e93e9c53d76532eefa57bcfa002f67bcb556d56bd74e6ccd2df9ef7c9) : 160 815 cellules, 4 434 indices de façade changés, terrain et overlays inchangés. CI Encre core à vérifier. Pas de mesure de FPS, ni test Android.

---

## Rendu régional et mesures de trame · 15 décembre 2026

[Sources 71272d10](https://github.com/asticosse/shattered-pixel-dungeon/tree/71272d100a68a1083216dd4d361619350f85fd5e) · [Contrôle Java réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49510975593) · [Artefact 16863908349](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49510975593/artifacts/16863908349) · [Table des niveaux](qa/cartes-71272d10/generated-levels.txt) · [Couverture](qa/cartes-71272d10/volumes.txt)

La compilation du cœur, les comparaisons binaires des textures, les 203 contrôles d’intégration et l’inventaire des 2 305 fichiers suivis ont réussi au SHA testé. L’archive CI a été téléchargée et vérifiée. Son SHA-256 est `595bea1e93e9c53d76532eefa57bcfa002f67bcb556d56bd74e6ccd2df9ef7c9`. Les cinq PNG de textures exportés par la CI sont identiques aux sorties locales. La génération directe et la génération Gradle donnent les mêmes huit PNG. Aucun APK produit.

| Vérification | Résultat |
|---|---|
| Génération du moteur | 96 niveaux, 335 288 assertions, 9 routes nécessitant la recherche étendue |
| Volumes régionaux | 1 038 assertions, 7 490 couronnes et 4 513 jonctions diagonales sur les 90 cartes contrôlées hors Prison |
| Relief sur les gouffres | 11 cases de chemin ordinaire et 22 de sol spécial, dont 12 dans ChasmBridgeRoom |
| Architecture | 1 270 948 assertions sur les formes, raccords et masques, 4 409 pixels de bord au maximum pour 9 216 pixels par case dans le contrôle des contours |
| Ponts et bois | 18 768 assertions de topologie et de conservation du terrain |
| Cache et mesures | 1 266 contrôles du cache et des sols, 1 000 paires d’invalidations, 300 intervalles simulés, pause et reprise |
| Forme des salles | 1 024 configurations de coin, 11 coins biseautés dans la génération des Égouts |

Les tests locaux ont d’abord reproduit les défauts de façade près du sol spécial, d’absence de tablier, de perte de bande peinte et de recouvrement des statues. Le premier arrondi de canal dépassait le plafond de couverture, avec 4 676 pixels pour un seuil strict de 4 608. La courbe a été ajustée et le seuil conservé. La vérification finale porte sur les dimensions et les indices de production.

### Ce que vérifie le banc

Les six graines 1, 17, 42, 1001, 17923 et 77777 servent à générer les cartes sans écran. Chaque séquence couvre les étages 1 à 14, puis 16 et 21. Les 96 niveaux incluent six Prisons. Le banc exporte 90 terrains régionaux hors Prison. Le contrôle des trajets se limite à la connectivité structurelle sur les niveaux ordinaires. La recherche autorise les obstacles ouvrables, puis, si nécessaire, les passages secrets, barricades et bibliothèques. Elle ne simule ni inventaire, ni clés, ni combat.

Sur la graine 77777 au quatrième étage, les sept cases 743 à 749 sont couvertes par EternalFire. La [salle de feu magique](../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/rooms/special/MagicalFireRoom.java) désactive le passage sur ces cases. Le [test de génération](../../core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/tiles/RegionalGenerationCheck.java) vérifie la présence de l’effet et les indicateurs natifs. La peinture ne leur ouvre aucun accès.

En comparant les exports de la [première exécution](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49509993028) et de la dernière, 89 cartes sur 90 sont identiques octet par octet. Une différence concerne la graine 1 à l’étage 1, hors des quatre extraits. Les exports [8221f7e8](qa/cartes-71272d10/avant-8221f7e8-1-1.txt) et [71272d10](qa/cartes-71272d10/map-1-1.txt) divergent sur 24 cellules, dont 14 changements de décoration du sol, 2 de mur, 2 d’herbe et 6 changements de présence de piège. Trois pièges par carte, à des positions différentes. Les révisions testées diffèrent. Cause non confirmée. Répéter à SHA constant avant attribution à une phase de génération.

### Reproduire les extraits

Depuis la racine du dépôt, avec JDK 21 et les [cartes témoins](qa/cartes-71272d10), exécuter les commandes suivantes. Pour le montage antérieur, compiler le même [outil](qa/RegionalMapProof.java) avec les sources et les atlas du commit e484345d. Pour cette ancienne révision, ne lancer que les extraits des Égouts et des Grottes. Le décor de la Cité et des Salles démoniaques se limitait alors à leurs sols régionaux.

```bash
set -eu
source_dir=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
mkdir -p controle/classes
javac -encoding UTF-8 -d controle/classes "$source_dir"/levels/Terrain.java "$source_dir"/abyss/defense/TowerArt.java "$source_dir"/tiles/{PrisonLayout,Region,RegionalRenderCache}.java docs/abyss/qa/RegionalMapProof.java
java -Djava.awt.headless=true docs/abyss/art/RegionalFloorArt.java core/src/main/assets controle/atlas
render_region() {
    java -Djava.awt.headless=true -cp controle/classes com.shatteredpixel.shatteredpixeldungeon.tiles.RegionalMapProof controle/atlas "docs/abyss/qa/cartes-71272d10/map-$1.txt" "$2" "$3" 10 6 72 "controle/$1.png"
}
render_region 42-4 7 22
render_region 77777-12 21 10
render_region 17-16 0 32
render_region 77777-21 2 12
```

Le montage recombine les couches peintes selon les coordonnées absolues, sans caméra, acteurs, éléments natifs, interface, brouillard ni rendu OpenGL. Le fond sombre comprend les emplacements sans matériau peint. Les deux ponts de la graine 77777 existaient avant la modification. Les anciens tabliers natifs manquent donc dans la vue de gauche. Les extraits sont choisis pour montrer les motifs, sans prétention de représentativité statistique.

### Protocole Redmi Note 12 au prochain jalon

1. Sur une partie neuve Encre, conserver le zoom utilisateur, noter le niveau et le nombre de cases visibles en largeur et en hauteur. Relever les mêmes zones nettes et mémorisées, à l’arrêt, en marche, en combat, puis après un retour d’arrière-plan.
2. Filtrer localement le journal avec `adb logcat -s EncreFrame:I`. Mesurer plusieurs fenêtres de 300 intervalles comparables par scénario. La pause clôt la fenêtre. La reprise exclut l’intervalle d’inactivité. Aucun envoi réseau ajouté.
3. Relever `p50_us`, `p95_us`, `max_us`, `over33ms` et `n`. Ce sont les intervalles entre débuts de dessin de scène. Les champs `checks`, `rebuilds` et `changes` comptent les vérifications, les reconstructions du relief et les changements de cellules par couche. `composition_us` cumule le temps écoulé dans la préparation des couches, hors dessin GPU. Le test d’horloge utilise des temps simulés. Aucune conclusion de fluidité ne découle de ce test, ni du débit de la vidéo alpha.35.
4. Contrôler particulièrement les portes de profil, statues, alchimie, bords de canaux, feux magiques, traversées de ponts dans les deux orientations, retours de brouillard, étage 6 et transition 6 vers 7. Comparer les étages 16 et 21 aux planches V et XIII en mouvement. Préserver la zone tactile au centre des cases.

---

## Qualification du lot post-alpha.35 · 15 décembre

[CI 49506487190](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190) réussie sur [f2c9de5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/f2c9de5c24489ef3fd66ac624c01257a5d20ec2e) : 84 cartes natives, 135 814 assertions, 11 cellules de pont et 11 coins organiques, 18 768 assertions ponts/bois, 1 266 cache/atlas, 1 024 configurations de coins, 203 contrôles moteur, 130 modules dans chaque atlas, génération et cmp réussis, 2 300 fichiers suivis. Artefact [16862082774](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190/artifacts/16862082774), SHA-256 ZIP `cf4e4eaf2179f2d46c8cf14dc1d3fd9b5206b08468e659d67a3ca17cd7145b0c`, récupéré et vérifié. RED initial sur cache absent ; correction de la jonction du bois puis adaptation de la vérification des sols spéciaux : sept EMPTY_SP avec passable=false/solid=false/avoid=false natifs sur graine 77777 étage 4, comportement préservé, cause précise non établie ; test vérifie l'identité des flags et exclut le bord de carte. Aucun APK produit depuis alpha.35 / 972.

## Recette alpha.35 et contrôles du lot suivant

Retour du joueur Alpha.35 / 972, 15 décembre : installation 5, démarrage 5, graphismes Égouts 3, lisibilité des passages 5, profondeur 3, acteurs 4, interface 4, fluidité 3, fidélité 2. Total 34/45, moyenne 3,78/5. Vidéo 97,92 s, 1080 × 2400 ; observations : bois historique très géométrique (2/30/38/46 s), corridors droits, grandes zones noires selon le zoom, catalogue natif rouge (15 s), profondeur faible malgré murs lisibles. Ne pas déduire le FPS du débit vidéo. La mise à jour et le départ normal sont validés par le joueur. Priorités P0 : fidélité V/XIII et fluidité ; préserver les notes 5/5 et 4/5. RED du cache constaté sur 49505449897. Tests : 200 invalidations sans mutation pour chaque région testée, remplacement/mutation de carte, indices mémoire/lumière, 1 024 masques de coins, repères protégés, atlas combiné identique aux deux sources, eau raccordable, joints bois et génération de 84 cartes. GREEN à vérifier. Aucun diagnostic FPS instrumenté sur Redmi.

## Jalon alpha.35 qualifié · 15 décembre

[CI 49497535069](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069) réussie. APK Encre privé **0.1.0-alpha.35 / 972**, départ normal, [sources exactes 8b2c0895](https://github.com/asticosse/shattered-pixel-dungeon/tree/8b2c0895b95fa520c6410c3c4e23e933f6a7a2ab), artefact [16858666128](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069/artifacts/16858666128), 54 017 298 octets. SHA-256 APK `7ec7b5ffba14b68053899dc5730fb68cea6412e2e064c3f180159abbf1a2d02d`. Certificat permanent SHA-256 `d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b`, paquet fr.abyssguardians.game.indev.encre, Android API 36. ZIP récupéré et vérifié, APK et quatre ressources régionales présents, empreinte concordante. 1 688 cas topologiques, 18 759 assertions ponts, 203 contrôles moteur, 84 niveaux / 133 672 assertions / 11 cases de pont. Premier lancement signé échoué sur omission de Region.java, corrigé sans modifier la version. Aucun test sur téléphone ni publication OTA.

## Qualification avant candidat alpha.35

[CI 49496979621](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49496979621) réussie sur ae8a9396 : 84 cartes réelles, 133 672 assertions, 11 cellules de pont, 1 682 cas topologiques et 18 759 assertions ponts, 203 contrôles moteur, 256 modules. Huit trajets requièrent les obstacles ouvrables/recherchables/destructibles supplémentaires ; accès structurel validé sans preuve des clés/consommables. Contrôle supplémentaire prévu dans le workflow signé : sélection de la couche des parois, conservation des repères, tests de génération native, 4 ressources régionales dans le ZIP Android, identité du certificat et code de version 972. Résultats du nouveau SHA à vérifier ; essais sur appareil et combats de boss restent à réaliser.

## Parois et génération · 15 décembre

[CI 49493378931](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49493378931) échec génération seed 1 floor 1, no structural route. Nouvelle recette compare trajet initial et trajet avec obstacles recherchables/destructibles ; journalise les différences, ne prouve pas disponibilité des consommables. RED [49496782758](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49496782758) : missing side/rear wall for 1. Ajout de huit masques (sept visibles) et contrôle des portes secrètes, 256 modules au total, contrôle PNG. CI suivante à vérifier.

## Génération réelle · 15 décembre

[CI 49492934664](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49492934664) réussie sur [221c503f](https://github.com/asticosse/shattered-pixel-dungeon/commit/221c503f621cdac80a71817c3728b94aa0340aea) : 18 759 assertions ponts, 119 modules Égouts et 123 Grottes, 203 contrôles d'intégration, compilation/génération/cmp validés. Artefact 16857010363. Nouveau banc headless : six graines, 14 étages, accès structurel à la sortie en autorisant l'ouverture des portes verrouillées (ne démontre pas la disponibilité des clés), présence des quêtes, état initial du boss 10, intégrité des cartes et indices de relief. Résultats à vérifier. Aucun combat ni affichage testé.

## Ponts des Grottes · 15 décembre

RED [49492722611](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49492722611) constaté : méthode de sélection absente. RegionalBridgeTest vérifie 625 combinaisons cardinales, états des pièges, repères, absence dans les Égouts, continuité d'un chemin et déterminisme, sans modifier la carte. RegionalReliefProof vérifie 119 modules Égouts et 123 Grottes, jonctions identiques entre variantes et transparence du centre. GREEN et compilation complète à vérifier sur la CI suivante. Aucun APK.

## Qualification des reliefs · 15 décembre

[98287bc4](https://github.com/asticosse/shattered-pixel-dungeon/commit/98287bc43b8f2ecb82895ea24c6aa809e08fa531), [CI 49491376771](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49491376771) réussie : 1 674 cas de topologie/variation/parois, 119 cellules par atlas, couverture maximale des rives 4 409/9 216 pixels (47,84 %), 203 contrôles d'intégration, génération identique octet par octet, 2 294 fichiers suivis. Artefact [16856142385](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49491376771/artifacts/16856142385), ZIP testé, trois fichiers, SHA-256 1356990b8bd6a09e589a4176d786c9cccd70aa7d0219b67ce214c6e78d26b8e6. Montage récupéré et inspecté : variation visible et parois sous le chemin, mais formes encore régulières, faces latérales peu développées et perspective loin de V/XIII. Ne pas considérer le rendu définitif. Aucun essai Android ou de niveau généré.

## Variation et profondeur · 15 décembre

[CI 49490550506](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49490550506) réussie : 1 655 cas topologiques, 98 cellules par atlas, couverture maximale des rives 4 409/9 216, 203 contrôles d'intégration, compilation/génération/cmp et inventaire 2 294 fichiers. Artefact 16855497341, ZIP intègre, 3 fichiers, SHA-256 795933477c25e5b1589acf2406ae1906d4e8c8b7ba14c2dc276c40761e82e1c5. RED variation [49490959345](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49490959345) : long facade repeats a single motif. [49491138113](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49491138113) : 1 657 cas topologie et variation réussis, RED missing vertical cliff face for mask 1. Nouveau lot : 16 masques de gouffres + non-enroulement des lignes, 119 cellules occupées par atlas, variation des façades, transparence résiduelle du vide et contrôle des limites. GREEN final à vérifier. Pas d'APK.

## Reliefs régionaux · 15 décembre

CI précédente [49489378990](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49489378990) réussie. RED [49490055826](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49490055826) constaté : AssertionError Regional relief is not implemented. [RegionalReliefTest](qa/RegionalReliefTest.java) vérifie travées 1..47, équivalence des portes secrètes, rives et corniches sur tous les voisinages, limites des lignes et conservation des repères natifs. [RegionalReliefProof](qa/RegionalReliefProof.java) vérifie 98 cellules non vides par atlas, centres transparents et différence entre biomes ; montage statique avec fond d'eau simulé. Le workflow compare les sorties directes et Gradle puis exporte les images de contrôle. GREEN topologie [CI 49490372527](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49490372527) : 1 655 cas réussis ; génération des images réussie mais échec du contrôle de couverture sur la rive 23. Rayon ramené à 24 px, largeur du raccord à 13 px pour laisser strictement plus de la moitié de chaque case libre de relief, test inchangé sur ce seuil. La nouvelle CI doit confirmer le correctif et la compilation. Pas de test Android ni de génération multi-graines dans ce lot.

## Raccords et mémoire · 15 décembre

Transitions : [CI 49488354871](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49488354871) réussie sur 4b46d372 : 2 268 contrôles d'entrée/première visite, tests isolés, compilation core, génération, intégration et inventaire (2 290 fichiers). Nouveau lot : [RegionalFloorArtTest](qa/RegionalFloorArtTest.java) local avec image synthétique 1024 × 1024, somme des écarts absolus RGB entre bords opposés 192 384 → 0, mémoire 0 ; centre intact, quadrants séparés, opacité conservée, mémoire moins lumineuse et moins saturée. La [CI 49489103970](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49489103970) confirme l'écart RGB de l'image réelle 168 444 → 0, mémoire 0 ; échec de génération Gradle sur Project.exec. Tâche Exec séparée et chemins d'assets corrigés ; la CI suivante doit vérifier les comparaisons binaires des deux PNG et la compilation. Le contrôle n'évalue pas la beauté du raccord, la mémoire GPU, le filtrage des textures ou les captures en jeu. Aucun APK produit.

## Transitions régionales · 15 décembre

Reproduction locale sous Java 21 de l'ancienne condition : manque l'introduction à 7, la déclenche à 11. [RegionEntryTest](qa/RegionEntryTest.java) : 2 268 contrôles passés sur Region.java avec un substitut de PrisonLayout inutilisé par le test ; 27 profondeurs × 3 branches × (1 test d'entrée + 27 historiques de progression). Le workflow encre-core compile ce test avec les vraies dépendances et la compilation core. Résultat CI du nouveau commit à vérifier séparément. Ce test n'exécute pas InterlevelScene, les générations de cartes, ni Android. Aucun APK produit.

## Cinq régions · 15 décembre 2026

Code [8c61c68c](https://github.com/asticosse/shattered-pixel-dungeon/commit/8c61c68cda758fc75b4136df98cab0344fcb277c), [contrôle Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49484838706) réussi. Tests Java isolés, compilation du cœur, intégration et vérification des sources. En local, 4 773 696 cas de visibilité et de terrain, routage des 25 étages principaux, une affectation Prison, exclusion des annexes testées, 64 cases distinctes par quadrant, 125 cases de relief occupées. [Planche de contrôle](art/regions.jpg). Ces contrôles ne parcourent pas les niveaux générés. Recette Android à réaliser selon la [direction artistique](DIRECTION_ARTISTIQUE.md).

---

## Historique des lots antérieurs

## Profondeur et commandes · 15 décembre 2026

[Contrôle de la révision ea4f7f03](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49478698402) réussi. Compilation core, génération et intégration validées. Les contrôles incluent les 4 773 696 cas terrain et visibilité, les profondeurs 6 à 9, l’équivalence des secrets, les 125 cellules utilisées du relief, les 16 cas de la barre, les 54 cas géométriques des indications et les six tests de distribution. Le manifeste a inventorié 2 284 fichiers à cette révision. La reproduction locale des deux atlas a donné les mêmes octets. L’essai des interactions et la mesure de performance sur téléphone restent à réaliser lors du prochain jalon. [Méthode](PRISON_PROFONDEUR.md).

---

## Prison et code ouvert · 15 décembre 2026

[Contrôle du code edcbdb95](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49476891259) réussi. Compilation Java core, génération et intégration, 4 773 696 cas terrain et visibilité, 256 voisinages de rives, 256 voisinages des murs, portes et pièges secrets. Les 16 contours initiaux ont été portés à 47, vide inclus. Vérification des objets, des acteurs et des jauges. Les six tests de distribution sont passés et le manifeste de cette révision contient 2 276 fichiers suivis. Il ne valide pas les droits de diffusion.

Vérifications locales complémentaires sous Java 21

- `python3 docs/abyss/qa/check-toolbar.py` depuis la racine · 16 cas de dimensions et comportement avec moteur simulé.
- `java -Djava.awt.headless=true docs/abyss/art/PrisonInk.java core/src/main/assets /tmp/ink` · régénération locale identique octet par octet pour relief.png et memory.jpg.
- [Composition technique](qa/Prison-contours.jpg) obtenue avec PrisonProof.java et les ressources du lot. Eau unie et ombres simulées, sans les couches d’occultation du moteur. Ce rendu permet de vérifier les raccords et ne remplace pas un essai du jeu Android.

Prochain contrôle sur téléphone · angles de salle irrégulière, seuils et mémoire après retour dans la pièce, lisibilité des éléments de la barre en état bloqué, fluidité et concordance du toucher. Aucun nouvel APK produit.

---

## Reprise Android · 15 décembre 2026

[Contrôle Java et intégration](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49475713738) réussi sur [b2dba40c](https://github.com/asticosse/shattered-pixel-dungeon/tree/b2dba40c919f0313c5bc6b4a4bef9be39e79f4fd). Avant correction, l’icône 55 restait native dans un emplacement actif. Après correction, test isolé de la méthode de sélection sur 512 indices et 8 combinaisons de scène, emplacement et tas. 4 096 résultats conformes. Les contrôles existants de terrain, acteurs, jauges et objets ont également réussi. À vérifier sur téléphone au prochain jalon, stockage des objets, raccourcis, curseurs de sélection, lisibilité des états inconnus et maudits, titres longs et onglets. Aucune validation visuelle sur appareil de ces modifications.

## Historique antérieur à la reprise

## M8 · 15 décembre 2026

[Contrôle tactile](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49448017765) réussi sur 51b1f939. Contrôle Chrome avec écran tactile émulé de 360 × 800 à densité 3, capture de 1080 × 2400. Test de la besace, des cinq actions, du combat, de la clef, du coffre, de la victoire, du redémarrage, de la défaite et de l’aide. Fichier autonome local identique octet par octet à celui exécuté en CI. Parcours également contrôlé hors navigateur avec render.cjs. La vidéo reproduit les actions par le code Canvas à horloge simulée. Elle ne mesure pas la fluidité réelle du téléphone.

---

## M7.3 · 14 décembre 2026

[Contrôle Java du lot](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49365488664) puis [Compilation Android et signature](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49365732464) du code [fa7bbd13](https://github.com/asticosse/shattered-pixel-dungeon/tree/fa7bbd13e9dce16f84692b35ca3f1ba3866cac6d) avec les corrections de jauges. Les contrôles préalables, la compilation et la signature ont réussi. Contrôle indépendant après téléchargement de l’artefact, empreinte SHA-256 conforme, signature v2 et contenu vérifiés, sept textures V4 identiques aux sources.

- PrisonLayoutTest · 4 773 696 cas terrain et visibilité, 47 largeurs de mur, secrets, 32 masques cardinaux, 256 voisinages de rive donnant 47 formes, cinq seuils. Avant extension, seulement 16 formes.
- PrisonRelicsTest · 28 apparences distinctes et bordures transparentes, 12 teintes. Contrôle local complémentaire des indices sur 2 048 combinaisons par extraction de la méthode.
- check-ink-actors.py · test isolé des rectangles et appuis des deux orientations, rendu simulé. Le mélange de pixels des poses adjacentes est corrigé au seuil alpha 8 sur 255.
- check-ink-bars.py · échec reproduit à 21 unités, correction vérifiée de 21 à 50. Vérification locale du contraste théorique du journal sur fond blanc atténué, minimum 4,94 pour 1.
- Restent ouverts le rendu moteur sur appareil, les transitions sous le brouillard, la fluidité et le cycle complet d’installation N vers N+1.

---

## M7.2 · 14 décembre 2026

[Contrôle Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49356487622) sur 82d36160a48cbf41feb78f38fe5aac2188fccdf1. Compilation core, génération artistique et abyssIntegrationCheck réussis. Aucun APK. PrisonLayoutTest exécuté avec assertions en local et en CI. Les 4 773 696 cas correspondent à 1 128 colonnes cumulées × 23 lignes × 46 terrains × 4 états de visibilité. Contrôle séparé de tous les segments de largeurs 1 à 47, des portes secrètes, du passage entre lignes et des 32 combinaisons de bords.

La [planche](qa/PrisonProof.png) utilise PrisonLayout et les textures du dépôt. Pour reproduire depuis la racine avec le JDK, compiler PrisonProof.java avec les sources du test du workflow puis lancer `java -cp /tmp/c com.shatteredpixel.shatteredpixeldungeon.tiles.PrisonProof core/src/main/assets /tmp/proof.png`. L’image publiée dans le dépôt est indexée sur 256 couleurs. Elle ne mesure ni les performances ni les superpositions dans le moteur.

Prochain test sur Redmi Note 12 · nouvelle partie, étage 6, zoom normal et maximal, orientation des deux acteurs en déplacement et au contact, portrait sous dégâts et en déguisement, dévoilement des pièges, portes et retour dans une salle visitée. Vérifier la lisibilité et les raccords sur les deux zooms.

## Consignes et canal Encre · 14 décembre 2026

17 assertions Java isolées réussies sur les tags de préversion, les noms de fichier, le format SHA-256, le code croissant et les identifiants. YAML chargé et syntaxe Bash contrôlée. Pas de compilation Android, de publication ou de validation réseau, signature permanente et installation N vers N+1 à qualifier au prochain cycle de test. Les 203 contrôles M7.1 concernent uniquement a78af3f.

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

Alpha.33 (970) publiée le 14/12/2026, source exacte 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2. [Release](https://github.com/asticosse/shattered-pixel-dungeon/releases/tag/v0.1.0-alpha.33) · [CI APK](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49281776037) : préflight, compilation, apksigner v2 et publication réussis. APK 46 340 278 octets, SHA256 409b7e7225637aa651486013483de132342378cdfd2c0afbd071dbf0b027b49c, certificat d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b. Archive CI 16747654586 et APK contrôlés indépendamment : ZIP intègre, manifeste package fr.abyssguardians.game.indev / code 970 / version 0.1.0-alpha.33-INDEV, certificat v1 concordant et 150 PNG HD dans le paquet, bannière FR et atlas récents présents. ItemCoverageContractTest : 364 assertions, 359 objets, 1302 sources Java scannées, 0 candidat littéral case 47 (accès dynamiques non prouvés absents). Retour général enregistré ci-dessus ; cas détaillés et validation artistique encore ouverts.

Alpha.33 : ajout d'ItemCoverageContractTest à la barrière de publication, et exécution des huit scripts graphiques récents auparavant séparés ; résultats à consigner après CI.

M1 (21307ff) : RegionalSplashArtTest sur cinq JPG natifs, déterminisme indépendant de la source, opacité, dimensions, recadrages 180/225/300 px, manifeste et planches ArtReview. [QA 49270809669](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49270809669) réussie : 1 800 075 assertions M1, compilation core, génération et intégration réussies, planches exportées. Archive 16742801090 vérifiée SHA256 620c48839e7e1b45fd327fe40215ae29923d9bd281368e525e5b6562b131d83e ; 171 chemins, 22 dérivés, 5 authored_regional_splash. Job APK ignoré. Aucun essai Android.

M2 (2ce0037) : RegionalStructureArtTest sur sept atlas et cinq eaux natifs, 21 profils latéraux, alpha et cellules hors périmètre, raccords et découpage, échantillons de bord d'eau. [QA 49271957616](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49271957616) échouée après réussite de 14 560 956 assertions M2 : ancien test RegionalTerrainArtTest ne reproduisait pas l'étape M2. Étape ajoutée au calcul attendu sans relâcher les assertions ; QA corrigée [49272218314](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49272218314) réussie à 11547bb : 14 560 956 assertions M2, 16 543 705 assertions terrains, compilation core, génération, intégration et planches. ZIP 16743326147 vérifié (SHA256 670368be1c8ca39d954546721d293f1025025c44e4addbe9bed243ef6cfe1cb5). Job APK ignoré. Pas d'essai Android.

M3a (bf93aa9), [QA 49273381387](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49273381387) réussie : 920 547 assertions, 52 compositions originales des quatre atlas du titre, compilation core, génération, intégration et planches. ZIP 16743733324 vérifié (SHA256 8fce1d7de63668aea3c847d41f208a26223c146751f86dafa04a15f41da42323) ; 171 chemins/18 dérivées. Composition et profondeur à harmoniser en M6. [Détails](M3_TITLE.md).

M3b (998ca3e), [QA 49274201644](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49274201644) réussie : maintien pixel à pixel de la lettre-titre française et des icônes historiques, compilation, intégration et 21 planches. ZIP 16744198235 vérifié (SHA256 57eb800aa76c1044c27ff1140f9a3899c612c1d85ad3f72f6458768d56943fcc). Manifeste 171 chemins/16 dérivées ; 1 358 lignes de revue, dont 374 cellules en relief seul, 56 redessinées (états et talents), 26 Artificier, 277 historiques conservées, 510 non référencées dans les consommateurs examinés, 3 sentinelles transparentes. Aucune cellule déclarée visible vide ni sentinelle opaque. Les 103 lignes dérivées comprennent 98 badges et 5 atlas entiers ; 8 passes de surface et 1 titre conservé. Pas d'APK ni d'essai Android. [Détails](M3_INTERFACE.md).

M3c1 (dc99ba9) : [QA 49276986668](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49276986668) réussie, 3 548 942 assertions / 430 glyphes déclarés ; 374 nouveaux dessins, 56 précédents conservés, 0 cellule relief_only. ZIP 16745393253, SHA256 aa0ab914128c39bd3641efed6f24c8e8637f55f9b673d9814efce828fc4d5200 vérifié. 171 chemins/16 dérivées.

M3c2 (d929f75, correctif 1309f52) : six atlas, 98 badges, décors, bannières FR/EN. QA 49277893848 échouée (lettre L absente), corrigée [QA 49277982236](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49277982236) réussie, 4 260 604 assertions. ZIP 16747911174, SHA256 1cdd93654f9fce8d7d39df46f59c7f4a1f03b6e6bfa1148c75e9c47e8b328322 vérifié. 172 chemins/10 dérivées ; nouvelle bannière FR.

M3c3 (4961d09) : huit matériaux UI, géométrie native et couleurs sémantiques conservées, statut ui_material_native_geometry. [QA 49278420370](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49278420370) réussie, 5 178 496 assertions ; ZIP 16748600974 SHA256 de22e65896bd37ca91eab06d3805a8b9b8afcea6248469ad574251a8bc707c9e vérifié. 172 chemins/10 dérivées. 22 planches UI, 1 359 lignes, 528 glyphes/badges authored, 26 Artificier, 277 historiques conservés, 510 non référencés dans les consommateurs examinés, 3 sentinelles, 8 matériaux, 5 décors, 1 titre conservé et 1 bannière localisée. Tous les lots ont passé compilation core, génération, intégration et planches. Aucun APK ni essai Android. Les planches examinées montrent des détails secondaires petits, une profondeur graphique encore faible, deux fonds radiaux plus sombres que les autres ; harmonisation M6 et contrôle des états/teintes/textes sur Android à faire.

QA 49263963116 réussie sur 934b5bd. Étapes et empreinte du ZIP vérifiées, 171 chemins distincts. Aucune compilation locale ni recette Android supplémentaire. [Sources et périmètre](AUDIT_2026_12_14.md) · [Plan actif](PLAN_DEVELOPPEMENT.md)


M4a (c6f9b66), QA 49279473077 réussie : 70 images, six atlas, 495 075 assertions, ZIP 16747893299 SHA256 11bb6d594cd4eb6709641b9fdc098ec2277db14165ed2d17768964c65880ce6f. M4b (2e3342b), QA 49280333949 réussie : 166 images (60 objets, 58 états combat, 48 flammes), quatre atlas, 1 038 557 assertions, ZIP 16748067760 SHA256 458c037103fe7b6b87d355ace4337bac65adbc00cf4c3709701141b6ca57a755. Compilation, génération, intégration et planches vérifiées ; 172 chemins, zéro alpha22_derivative, 8 exclusions techniques. Les 359 emplacements natifs nommés correspondent exactement à RelicInventoryArt, dimensions comprises ; 1 126 933 assertions. Case 47 occupée en amont mais non déclarée ni découpée dans ItemSpriteSheet ; conservée, usages indirects non démontrés. Aucun APK ni test sur téléphone.
M4 couverture du manifeste qualifiée ; clôture de la revue des usages indirects et des cellules réservées en M4c, puis M5 (régressions), M6 (harmonisation), M7 (candidat Android).

---

## Archives antérieures au 14 décembre 2026

Les consignes et les priorités ci-dessous décrivent leurs versions respectives. En cas de divergence, appliquer la section active en tête de document.

# Registre des tests

## Jalon 1 (preuves historiques du ZIP `verification/results.txt`)
| Test | Résultat historique | Portée |
|---|---|---|
| Routage BannerSprites | 6/6 PASS | Java sur doublures, pas LibGDX réel |
| XML manifeste/icône | PASS | Analyse statique |
| PNG/frames/régénération | PASS | Contrôle isolé |
| Constantes Gradle | PASS | Statique uniquement |
| Compilation Gradle amont | NON EXÉCUTÉ | SDK/réseau indisponibles |
| Compilation Gradle dérivée | NON EXÉCUTÉ | SDK/réseau indisponibles |
| Installation/démarrage Android | NON EXÉCUTÉ | Appareil requis |
| Français/rotation/coexistence | NON EXÉCUTÉ | Appareil requis |
| Nouvelle partie et reprise | NON EXÉCUTÉ | Appareil requis |

## Procédure de compilation et retour
Depuis la racine du dépôt Windows, PowerShell ; Android SDK et JDK compatibles déjà configurés :
```powershell
$sha = (git rev-parse HEAD).Trim()
git status --short
java -version
.\gradlew.bat --version
.\gradlew.bat :android:assembleDebug --stacktrace --console=plain 2>&1 | Tee-Object -FilePath "build-abyss-$($sha.Substring(0,8)).log"
if ($LASTEXITCODE -ne 0) { throw 'Échec compilation' }
$apk = Get-Item .\android\build\outputs\apk\debug\android-debug.apk
Get-FileHash $apk.FullName -Algorithm SHA256
adb devices
adb install -r $apk.FullName
adb shell pm path fr.abyssguardians.game.indev
```
Faire un essai : menu et crédits, français, nouvelle partie, combat, fermer puis reprendre, rotation. En cas de plantage, `adb logcat -d -t 1500 > abyss-logcat.txt`. Transmettre seulement les logs expurgés de données personnelles ; ne jamais effacer les sauvegardes de l'application originale. Si l'installation échoue pour signature, ne pas désinstaller sans sauvegarde/accord.

## Format pour tout nouveau résultat
ID ; version/SHA ; appareil et Android ; scénario ; résultat attendu ; résultat observé ; PASS/FAIL/NON EXÉCUTÉ ; preuve/log ; anomalie ; prochaine action. Réserver PASS aux tests exécutés et lus. Les futurs tests de défense couvriront tours gratuits, trajectoires, reprise mid-wave, victoire/défaite et récompense unique ; ceux du refuge couvriront abandon, mort/résurrection, arrêt brutal et répétition de crédit.

## Alpha.2 (2026-12-12)
- PlacementRules : 15/15 contrôles Java autonomes (javac --release 11, JDK 21), exécutés par `bash docs/abyss/qa/check-placement.sh`. Échec initial : classe absente ; puis correction d'un appel de test après modification de la signature ; exécution finale réussie. Pas de Gradle/LibGDX réel.
- CI : fichier préparé, aucune exécution confirmée. Compilation Android, signature et installation : NON EXÉCUTÉES.
- Cas à ajouter à l'intégration : ennemis déjà présents, occupation mobile, placement hors salle, budget, temps, sauvegarde et reprise.

## Alpha.3 — contrôles Java 2026-12-12
- `bash docs/abyss/qa/check-wave.sh` : 26/26, code de sortie 0. Test compilé d'abord sans classe (échec attendu de symbole manquant), puis avec implémentation.
- `bash docs/abyss/qa/check-placement.sh` : 15/15, code de sortie 0.
- Cas : départ manuel, spawn unique/tick, identifiants actifs, reprise snapshot, trois vagues, victoire, défaite, réparation, récompense logique unique et rejet des snapshots incohérents.
- Non testé : moteur complet, persistance Bundle, transaction de récompense, APK, téléphone ; ne pas assimiler snapshot mémoire à sauvegarde réelle.
- CI run 48948682095 (commit 2684a4dc9a481669afc0d48c00c48b226398f260) : preflight Java réussi ; SDK en échec avant Gradle, `sdkmanager: command not found`, code 127. Correction : installation explicite des command-line tools via android-actions/setup-android v4.0.4 épinglée, journalisation du chemin/version. Nouvelle compilation à vérifier.
- CI run 48948807806 (commit 978d8258502c41055ce60bf56a2970a6a03e0082) : tests Java et installation des outils SDK réussis ; `Warning: Failed to find package 'platforms;android-37'`. Gradle non lancé. Repli de test explicite vers API 36 par `-PabyssAndroidSdk=36`, valeur par défaut conservée à 37 ; nouvelle CI à vérifier.

## Alpha.4 (2026-12-12)
- Alpha.3, run 48948973218 : toutes les étapes CI réussies, APK et diagnostics archivés, source 22e514417624bdd3099509ad0c2866b9c5522539. API 36 uniquement. Aucun test téléphone.
- check-wave-codec.sh : RED (fichier de production absent, javac sortie 2), GREEN 24/24 (sortie 0). Vérification des quatre phases, IDs, marqueur d'apparition, état récompense et rejet données malformées. check-wave.sh 26/26, check-placement.sh 15/15, sorties 0. SHA Git des trois fichiers codec/test/script contrôlés.
- Level utilise Bundle facultatif ; test réel de sauvegarde/reprise et compatibilité ancien niveau NON EXÉCUTÉS, classe compilée seulement si CI réussit. Français par défaut à confirmer sur une installation neuve non francophone et choix de langue sauvegardé.

## Alpha.5
- CI alpha.4 48958747629 : toutes les étapes réussies. Installation déclarée fonctionnelle par l'utilisateur, version exacte non communiquée.
- ExitDefenseRules : RED classe absente ; GREEN 21/21 via javac --release 11 (sourcepath isolé), empreintes des fichiers vérifiées. Couvre étage prototype, anciennes sauvegardes, phases, trois vagues, défaite et réactivation. Test moteur NON EXÉCUTÉ.
- QA manuelle : nouvelle partie normale (pas ancienne/daily), trouver la sortie, tenter la descente avant levier, activer en touchant le relais rouge, vérifier apparition depuis deux socles, trois vagues auto, accès final. Fermer en pleine vague puis reprendre, perdre et relancer, quitter/remonter/revenir, vérifier qu'une partie existante reste inchangée. Tests multi-graines et contournements par chutes à faire. Ne pas désinstaller l'APK précédent sans sauvegarde en cas de signature différente.

## Alpha.6
- Alpha.5 : CI 48964327363 terminée avec succès, APK 16612506761. Pas de test téléphone défense communiqué.
- DefenseBudgetTest : RED (classe absente, javac sortie 1), GREEN (31/31, sortie 0, Java 11). Contrôle coûts, budget, doublons, absence de mutation prévisualisation, serialization, données corrompues. Hash Git des fichiers testés vérifié lors du transfert. CI alpha.6 vérifier 117 contrôles (15+26+24+21+31).
- QA : nouvelle partie normale, toucher relais, construire baliste puis rune sur cases visibles valides, annuler sans coût/tour, vérifier refus case occupée, bord, spawns, escalier ; budget 8→3→0, tentative supplémentaire refusée. Lancer, vérifier tirs et ralentissement, reprendre après fermeture en vague, conserver budget/constructions ; perdre puis relancer, sans recharge. Tester ancienne sauvegarde alpha.5. Tous ces scénarios moteur/téléphone NON EXÉCUTÉS. Contournement par chute non corrigé.


## Alpha.7
Alpha.6 compilation complète confirmée. ProgressionTest ajouté à CI; résultat à consulter. Tests réels requis : matériaux hors sac, duplication après fermeture, ancienne sauvegarde v1, fragment et achat camp sur plusieurs runs, reprise de pacte, mort avec ankh, mise à jour même clé sans désinstallation. Aucun de ces essais moteur exécuté ici. Signature permanente non vérifiée faute de secrets.


## Alpha.8
À tester : démarrage sans partie et avec partie, retour au menu après mort, sélection Jouer seule ouvre choix héros, installation depuis alpha.7.2 conserve sauvegarde et camp. Pulsation cases valides et portée, annulation sans coût, reconstruction/démontage et sauvegarde ledger v1/v2/v3, réparation active, impossibilité en victoire/défaite, pas de statistiques de kill pour assaillants. Tests de budget augmentés. Vérifier résultat CI avant livraison.


## Alpha.9
Vérifier sur Android : nouveaux étages 2–4 et boss 5; escaliers scellés, montée possible, retour même état; saut refusé avant victoire, chute forcée en cas de fin lévitation et de piège, pas de blocage scheduler, blessure et position sûre; après victoire, chute vers salle secrète intacte. Tester sauvegarde en vague mixte puis reprise, budget et camp, échantillon de graines. Contrôles Java de composition et récupération de case, pas simulation moteur.


## Alpha.10
Vérifier sur téléphone : migration ancien camp, achat chaque niveau, refus fonds insuffisants, sauvegarde et fermeture, bonus uniquement nouveaux runs, restauration sauvegarde ancienne, pactes actifs après reprise, priorité ankh, absence de bonus en quotidienne. Tests isolés CampExpansionTest 71 contrôles ; revue auteur sans sous-agent.


## Alpha.11
BastionTest : coûts, prérequis, exclusivité, migration, bonus, balance partagée. Tester sur Android : navigation Camp, achat et refus, effet sur nouvelle partie et absence d'effet rétroactif, reprise des talents, baliste portée/dégâts, rune durée/rayon, réparation, quotidienne sans bonus. Vérifier affichage sur petit écran. Revue auteur, pas d'agent indépendant ni TDD RED vérifié localement.


## Alpha.12
Vérifier achats partagés, exclusivité, migration v3, snapshot, recherche volontaire/passive avec voleur et talent Wide Search, détection des pièges, vitesse avec pacte fardeau, esquive Stone, sauvegarde/reprise, quotidiennes. Tests ScoutTest isolés, revue auteur. Pas de test RED local.


## Alpha.13
Tester destruction à chaque vague, sauvegarde/reprise, absence de tirs et ralentissement nouveau, ciblage héros, escalier jusqu'à dernière élimination, coffre unique, ancien format, grille (annulation/zoom/tap différent/tap identique), bouton test et absence en quotidienne, génération des fragments. Pas de test mobile à ce stade.


## Alpha.14
Tester les six classes avec points 0/1/2, absence de bonus classe étrangère, cumul Bastion, précision des descriptions, héros en mêlée et à distance, pylône détruit, sauvegarde ancienne. ClassDefenseTest isolé (42 contrôles). Test moteur sur appareil requis.


## Alpha.14.1
Vérifier destruction du pylône avec balistes bloquantes, rune active, ralentissement normal et sauvegarde/reprise. Les anciens Slow pré-migration ne sont pas distinguables.


## Alpha.15
Vérifier sur Android : les six classes et les sous-classes, descriptions, effets par point et conditions, anciens talents, tier 4 inchangé. Tester saboteur près/loin des tours, bélier préparation/sauvegarde, protecteur près/loin, coffre adjacent ou repli, nouvelle génération des salles, +20 fragments répétés et reprise, +5 niveaux et plafond, points de talents attribués, daily sans bouton. Tests isolés étendus pour roster et crédits de test. Aucune revue indépendante.


## Alpha.16
Vérifier sur téléphone : choix cible/double toucher, changement cible, annulation, zéro cible, obstacle, sabotage, protecteur, rayon de givre, coût tour, recharge exacte sur quatre ticks actifs et sauvegarde/reprise, destruction pylône, dernier ennemi éliminé par ordre, descriptions et marqueur charge. Tests isolés CommandStateTest. Pas de revue indépendante.


## Alpha.17
Tester ancien ledger, upgrade et fonds insuffisants, sauvegarde et reprise, déplacement 2 cases avec chemins, annulation et destination invalide, déplacement pendant vague, démontage et remboursement partiel, statistiques par tour, sabotage, tir concentré et onde avec tours de niveaux différents. Tests isolés ledger et TowerRules. Revue auteur, pas de test Android.


## Alpha.18
Tester 4 angles sur nouvelle et ancienne salle, coins occupés, aucun blocage, reprise de vague, reset avec fragments naturels et achats, confirmation/annulation, réouverture camp, ancienne partie inchangée, bobine et upgrade/déplacement/sabotage/destruction. Tests Java CornerSpawnTest, ScoutTest, TowerRulesTest, DefenseBudgetTest.


## Alpha.19
Tester Gardien : achat/exclusivité/reset/snapshot, cumul et anciennes sauvegardes. T4 : descriptions et effets selon armure. Génération étages 6–24, boss inchangés, sauvegarde/reprise, quatre angles, chutes, coffre. Pactes : refus et préférence sauvegardée, taux ~15%, ankh prioritaire, champion final Horde. Indicateurs : FOV, position, charge, héros/pylône, zoom, performance, distinction des tours. Tests isolés GuardianTest, RegionDefenseTest, CampExpansionTest ; couverture T4 vérifiée par extraction de l'enum, pas de test de moteur Android. Revue auteur, pas de sous-agent ; RED local non exécuté.


## Alpha.20
TowerArtTest : indices, rangs, collisions, bornes. Tester sur appareil la disparition de l'ancienne statue, rendu à différents zooms, rune sous les personnages, construction/upgrade/déplacement/démontage/destruction, FX, FOV, reprise d'une partie de la même alpha. Vérification du PNG et CI ; revue auteur sans agent indépendant.


## Alpha.21
ActorArtTest : indices, bornes, seuils état pylône. Tester sur Android : silhouette et animation de chaque ennemi, attaque et fin d'animation, mort, champion, givre, zoom et visibilité, pylône intact/fissuré/réparé/détruit. Pas de sous-agent.


## Alpha.22
AbyssArtTest : 83 contrôles Java locaux (RED compilation classe absente, GREEN 83/83), couverture de sélection de dossiers, taille, alpha, déterminisme, plafonnement et fichiers source inchangés. Compilation APK et suite complète à vérifier via CI. Android : six héros, animations, monstres/boss, cinq biomes et transitions, tiles et eau, icônes/objets, fenêtres, HUD, FX, zoom, redimensionnement, pause/reprise et mémoire. Pas de test visuel réel dans le conteneur.

Résultat CI 49014030039 : 1219/1219 contrôles isolés, générateur 145 textures, BUILD SUCCESSFUL, signature permanente et publication vérifiées. Un essai local du générateur sur l'atlas rat.png (256×64 → 512×128) confirme les dimensions, mais pas le rendu moteur. Test visuel et mesure GPU sur appareil à faire. Source 2aaf03bb46365e7f0a72744ad053ebaeea9d7a15.


## Alpha.23
OriginalSpriteArtTest vérifie indépendance RGB, dimensions, occupation, animation et distinction des classes. Tests isolés à exécuter en CI ; pas de RED local observé ni de test moteur/Android. Vérifier six héros et variantes d'armures, lecture, attaque, déplacement et mort ; monstres, variantes rares, boss Goo, animations, zoom et absence de débordement entre cases. Vérifier que les atlas non redessinés restent correctement classés.

CI 49017226478 : RED, ancien fixture 4x4 `sprites/rat.png` désormais sélectionné comme atlas original, rejeté car frame 16x15. Fixture de dérivation renommé items.png et nouveau test d'intégration génération/manifest sur véritable format héros. Relancer CI.


## Alpha.24
Tests locaux isolés : atlas 40623 contrôles (dont pixels de bord), règles ambiance 4008 vérifications ; génération intégrée et compile Android à confirmer CI. Tester guerrier au repos, marche, attaque, lecture et chute, changement d'armure, zoom, avatar, visibilité et performance des halos/particules par région. Pas de test appareil ni de revue indépendante.


### Vérification CI alpha.24
Run 49024333533, jobs 150793177940 et 150793954419 : succès. OriginalSpriteArtTest 40 626 vérifications (dont pixels de bord), AmbientRulesTest 4 008 vérifications, autres suites préflight réussies. 145 textures générées : 1 atlas original gravé + 144 dérivés alpha.22. BUILD SUCCESSFUL ; signature permanente APK v2 vérifiée ; publication de v0.1.0-alpha.24 confirmée. Source 5dfcc56a5fec391dc7a7e415dae11d5ab638a01b. https://github.com/asticosse/shattered-pixel-dungeon/releases/tag/v0.1.0-alpha.24. Test visuel Android non exécuté ; planche des autres sujets reste référence artistique et n'est pas intégrée.


## Alpha.25
RED local observé : test strong flicker bound/determinism échoue avec règles alpha.24. GREEN : 4029 contrôles de sélection, intensité, limites, FOV, fallback et échelle. CI Android à vérifier. Tester sur appareil la taille et l'ancrage en marche, attaque et saut, les sols secs et les zones d'eau, les cinq biomes, la lisibilité et les performances. Pas de reproduction sur appareil ni de revue indépendante.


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
