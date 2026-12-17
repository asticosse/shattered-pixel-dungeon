# PLAN DEVELOPPEMENT · Les Abysses V4

## Jalon privé Encre alpha.37 · 17 décembre 2026

Sur Redmi Note 12, installer l’alpha.37 sur l’alpha.36 sans désinstallation. Commencer une partie neuve au zoom initial. Vérifier les seuils et grandes arches en aller-retour, les rives, les effets et la lisibilité des salles face à XIII. Mesurer 90 s sans vidéo. Contrôler aussi les régions via le Laboratoire, son isolement et le Refuge sans réinitialiser le profil. Dernier essai du joueur confirmé sur alpha.36, code 973.


## Grandes façades · 17 décembre 2026

Vérifier en priorité la stabilité des grandes façades au bord du champ de vision. Contrôler le passage entre les petites arches et le décor complet, puis développer la profondeur des grandes salles dans les angles. Garder les sorties aléatoires. Au jalon Android, mesurer la fluidité et la mémoire graphique. Objets, personnages et animations restent différés.


## Seuils et galeries · 17 décembre 2026

Reprendre les grands volumes des salles et la profondeur des façades. Surveiller les raccords aux intersections et la répétition des doubles arches sur quatre cases. Garder les sorties aléatoires. Au jalon Android, contrôler la lecture des portes natives, les occultations et la fluidité. Objets, personnages et animations restent différés.


## Parois et berges · 17 décembre 2026

Réduire la répétition des alcôves sur les longues parois et traiter les transitions aux portes et aux extrémités de chenaux. Garder les sorties aléatoires. Au jalon Android, vérifier les occultations en mouvement et la mémoire graphique. Objets, personnages et animations restent différés.


## Arcades et soubassements · 17 décembre 2026

Poursuivre les retours latéraux et les angles des grandes salles. Examiner les transitions avec les berges et les seuils en gardant les sorties aléatoires. Au jalon Android, mesurer le coût de la couche supplémentaire et contrôler les occultations en mouvement. Objets, personnages et animations restent différés.


## Contours régionaux et reliefs · 17 décembre 2026

Raccorder les pieds de mur aux retours des voûtes sur plusieurs cases. Priorité aux seuils, aux couloirs étroits et aux grandes salles de la Cité. Vérifier la lisibilité en mouvement sur Android au prochain jalon. Objets, personnages et animations restent différés.


## Sorties aléatoires et référence graphique · 17 décembre 2026

La planche XIII guide l’ambiance, les proportions, la profondeur et la continuité des décors. Chaque étage peut avoir un plan original et une sortie dans toute direction. Une sortie en bas à gauche est un résultat valide. Garder le cadrage portrait indépendant de la génération. Travailler les contours des salles et les grands volumes des cinq régions. Vérifier les raccords et la lisibilité des passages en arrivant de plusieurs côtés. Objets, animations et personnages restent différés.


## Historique de la composition XIII · 17 décembre 2026

[Code a7d9b275](https://github.com/asticosse/shattered-pixel-dungeon/commit/a7d9b275818c799af758e0ac8f8f5c737d3246ef) · [Contrôle réussi](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50005242003). Sur 150 étages générés, 117 des 120 étages ordinaires ont une sortie principalement au nord contre 32 auparavant. Aucun APK produit. Dernier essai Android alpha.36, code 973.

Priorité à la composition des cinq régions selon XIII. Reprendre les contours jouables et les grands volumes à l’échelle des étages, puis vérifier la perspective et les occultations en mouvement. Graine 1, étage 1, la sortie reste en bas à gauche. Différer objets, animations et personnages. Comparer les étages 1, 6, 11, 16 et 21 de la graine 1 à XIII. Maintenir les contrôles de circulation, de portes et de visibilité sur les six graines. Revoir séparément les arènes de boss.


## Moulin et parois des Égouts · 17 décembre 2026

Priorité aux grands décors. Sur la graine 1, étage 2, rompre la répétition des grilles par de grandes arches et des racines suspendues, puis comparer les seuils en mouvement à XIII. Vérifier la lisibilité du sol sous les acteurs et le brouillard avant extension.


## Rives et galeries · 17 décembre 2026

Raccorder les extrémités des galeries aux retours verticaux et rompre les répétitions de pierre au bord des canaux. Comparer à XIII et V sur la graine 1, étage 2, secteur (23,22). Vérifier sur Android le mouvement, les seuils et le masquage avant extension.


## Forme des salles et perspective · 17 décembre 2026

Poursuivre la courbure des rives et les raccords entre les parois latérales et les façades sur la graine 1, étage 2, secteur (23,22). Contrôler la visibilité et les déplacements en jeu avant de généraliser aux autres régions. Comparer le placement des objets et des monstres avant et après la génération de l’herbe pour expliquer les écarts hors région.


## Égouts · 17 décembre 2026

Sur la graine 1, comparer les profils de voûte contigus au-dessus du seuil (11,18) puis le raccord roue et rive (19,9). Réduire la répétition des crêtes et vérifier le mouvement sur Android avant extension aux autres régions.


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

- [x] Lot 3. Distinguer les poses du rat et du serpent, préserver l’appui au sol, exclure les cibles masquées et vérifier les indicateurs et les petites cibles.
- [x] Lot 4. Accès direct à l’îlot, progression des trois bâtiments, confirmations protégées et contrôle des largeurs des raccourcis.
- [ ] Lot 4. Réunir le portrait, la santé et l’étage. Dessiner les cinq commandes de XIII en préservant les raccourcis et les actions contextuelles. Rejouer les tests des deux pages, de la barre inversée et des marges.
- [ ] Au jalon, vérifier sur téléphone les deux passages des Égouts dans les deux sens, un combat, les cibles, les gestes du Refuge et la lisibilité des commandes. Suivre la [recette Android](LABORATOIRE_ANDROID.md) avec le rapport et les mesures séparées des captures.
- [ ] Attendre le retour visuel du pilote avant de décliner le traitement dans les autres régions.

---

## Historique · Raccords des Égouts et proportions · 16 décembre 2026

Code [538c24a3](https://github.com/asticosse/shattered-pixel-dungeon/commit/538c24a382efbc15a31ef10b6d543c9d93ec01bf) · [Contrôle Java et Android](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49744132796) réussi sans assembler d’APK. Le dernier essai sur téléphone reste [Encre alpha.36, code 973](https://github.com/asticosse/shattered-pixel-dungeon/tree/80b4dc6277fe2c3fb5a4273fda2fbe89081a154e).

1. **Égouts, code intégré.** Conserver la règle des roues du lot 1 et les raccords du lot 2. Contrôler les deux seuils de la graine 1 sur téléphone, dont le passage diagonal. Contrôler les zones visibles, visitées, cartographiées et inconnues dans le moteur.
2. **Personnages, en cours.** La comparaison à taille de case fixe est faite hors moteur. La pose de marche tient dans une case à 1,10. Le bras s’étend légèrement côté cible lors de l’attaque. Examiner ce mouvement des deux côtés d’une porte. Ajouter rat, serpent, coffre et piège identifié. Maintenir les zones de toucher et les repères de santé. Aucun changement de zoom décidé.
3. **Commandes et Refuge.** Vérifier les cinq commandes avec les textes français, la lisibilité de l’îlot à l’ouverture, les prix et les états d’achat. Tester la réouverture et le double appui sans modifier le profil principal.
4. **Jalon privé.** Regrouper les essais du [parcours Android](LABORATOIRE_ANDROID.md) avec le parcours normal, la mise à jour sans désinstallation et la mesure de 90 secondes. Ne généraliser les changements visuels qu’après retour du joueur. Conserver la Prison au sixième étage.

---

## Historique · Laboratoire et Égouts · 16 décembre 2026

Code [7d7dbdaa](https://github.com/asticosse/shattered-pixel-dungeon/commit/7d7dbdaab9419d7eecfa268bf781e666becfe7b3) · [contrôle Android et Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49732553531) · dernier APK testé Encre alpha.36, code 973, révision 80b4dc62. Aucun nouvel APK produit.

1. Réalisé côté code. Bouton Laboratoire et bilan sur Android, correction des roues et contrôle de la graine 1. Voir [Laboratoire et rapport Android](LABORATOIRE_ANDROID.md).
2. En cours. Varier les appuis des travées sèches sur plusieurs cases. Vérifier les corniches, les angles, la rive et le seuil en mouvement et dans les quatre états de visibilité. Maintenir la porte secrète indiscernable.
3. Reprendre le cadrage du Guerrier, les petites cibles, les commandes puis le Refuge. Garder les cinq régions et la Prison limitée au sixième étage.
4. Regrouper les essais sur un APK privé signé au prochain jalon pertinent. Refaire la recette du Laboratoire et la partie standard sur le téléphone. Demander les notes et les captures comme deux preuves distinctes.

---

## Références originales récupérées — 15 décembre 2026

Le ZIP exact Abysses_V4.zip (42 598 538 octets) a été récupéré et ouvert. Les neuf planches originales et trois documents sont identifiés par [le manifeste](references/manifest.json). [Procédure permanente](references/README.md) et `check-reference.py` : intégrité du ZIP et des douze membres, test positif et refus d'une archive absente/altérée observés localement. Les fichiers d'origine restent privés dans la bibliothèque, le dépôt étant public. Chaque session doit rouvrir les planches pertinentes avant production visuelle. Ne pas substituer des aperçus d'atlas. Comparaison réelle XIII / Alpha.36 à 01:05 : héros disproportionné, raccords de portes et parois discontinus, profondeur insuffisante. Premier ajustement du dessin spécial Guerrier (1,50 → 1,10, -26,7 %, ancrages inchangés), test de proportions ajouté au contrôle existant ; CI et rendu téléphone à qualifier. Aucun APK. La composition de salle demeure le P0.1 ; menu et sélection validés ne sont pas à refaire. Ne pas considérer les objectifs Alpha.37 comme acquis.

---

## Retour Alpha.36 — priorité à la fidélité visuelle (15 décembre 2026)

[Recette utilisateur et audit vidéo](RECETTE_ALPHA36.md) : installation et menu/sélection 5/5, environnements et profondeur 3/5, continuité/acteurs/interfaces 2/5, fluidité 4/5, fidélité 1/5. La validation technique ne vaut pas validation artistique. Cette décision de reprise remplace les anciennes priorités de simple multiplication des textures. P0 : retrouver les planches V4 originales, produire une scène témoin Égouts cohérente au niveau salle/couloir, traiter raccords portes/parois/eau et profondeur, harmoniser échelle des acteurs/objets et interfaces/refuge. Garder la grille logique, les règles de jeu, le menu et le canal signé. Étendre aux cinq régions seulement après preuve visuelle ; Prison un seul étage. Pas de nouvelle palette arbitraire, pas de refonte de gameplay, pas d'APK intermédiaire. Les références illustrées n'ont pas été retrouvées lors de cette recette : comparaison directe à effectuer avant de présenter un rendu comme fidèle. Aucun test appareil des régions tardives dans la vidéo échantillonnée. Objectifs de sortie proposés détaillés dans la recette.

---

## Jalon demandé alpha.36 / 973 — 15 décembre 2026

Candidat privé Encre, départ standard. Le code cumulatif a2b5857 est qualifié par [CI 49553166272](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49553166272) : compilation core, génération, tests d'intégration, 531463 assertions synthétiques du sanctuaire, 531460 sur ressources générées, 73729 rectangles, 98344 voûtes compactes, 606478 assertions des 100 poses et sept médaillons, relectures indépendantes identiques. La livraison demandée incrémente le code à 973 et la version à alpha.36 ; préflight APK renforcé sur 16 PNG emballés, dimensions des atlas critiques, intégrité ZIP, certificat et paquet inchangés. Validation de la compilation signée et du binaire en attente ; aucun APK ne doit être annoncé disponible avant vérification. Pas de release publique ni OTA sans autorisation. Recette : mise à jour alpha.35 sans désinstallation, menu/refuge, nouvelle partie, Égouts/Grottes, Cité/Salles, boss, lisibilité, fluidité et fidélité aux planches. La qualité picturale définitive n'est pas acquise.

---

## Lot fluidité — agrégation des mises à jour de tuiles — 15 décembre 2026

- PrisonWash accumule les limites des cellules modifiées sur le thread de rendu, puis appelle Tilemap.updateMapCell au plus deux fois par composition, au lieu d'un appel synchronisé par cellule. Les deux coins produisent exactement le même rectangle de mise à jour et les mêmes sommets GPU que l'union cellule par cellule. Aucun changement de FOV, carte, cache de topologie ni cadence d'invalidation. Pas de nouvelle allocation par composition.
- RED/GREEN local : 73 729 assertions sur 24 576 configurations pseudo-aléatoires (largeurs 1..64, hauteurs 1..32), rectangle vide, cellule unique et passage de ligne. Le gain de FPS n'est pas mesuré ; l'optimisation ne supprime pas le parcours des cellules ni les mises à jour GPU.
- CI cumulative requise ; aucun APK. La prochaine passe doit traiter les décors iconiques des autres régions et les portraits/reliques, puis qualifier visuellement le candidat en jeu.

---

## Lot architecture de Yog-Dzewa et résidence des textures — 15 décembre 2026

Base 420dd75 qualifiée : [CI 49551958577](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49551958577) réussie. Logs : 128 assertions de voûtes, 71 736 de composition longue et 98 344 d'art des voûtes compactes ; compilation réussie. APK ignoré.

- Sanctuaire de Yog : atlas dédié Encre à l'échelle de la salle native 9×8, 72 cellules et 3 états de sortie alternatifs. Deux frises organiques continues sur 3×6 cases, nervures modelées, hachures, lumière intégrée et intensité bornée ; chemin central, rangées extrêmes, alpha et signaux natifs conservés. Les parois personnalisées, la géométrie, les règles et les sauvegardes restent inchangées. Ce premier décor n'agrandit pas le sprite ni le hitbox de Yog. Le mode historique conserve son atlas.
- Texture logique 144×144, HD 576×576. Atlas dédié libéré hors de l'étage final après destruction de l'ancienne scène : au plus 1,27 Mio RGBA8 théorique, sans mipmaps (hors bitmap logique et structures). Pas de mesure de FPS disponible.
- RED/GREEN du composant autonome Java : 531 463 assertions sur atlas synthétiques, transparence, intégrité des cellules réservées, états et axe central inchangés, différence visible, déterminisme et non-mutation de la source. Raccord moteur et preuve sur PNG générés inclus dans la prochaine CI, non exécutés localement. Pas de test Android ni APK. Reste à étendre les compositions iconiques à d'autres régions/boss, améliorer les portraits et reliques restantes, comparer aux planches originales et qualifier les performances appareil.

---

## Lot voûtes continues Cité/Salles — 15 décembre 2026

Base b1098f2 : [CI 49550313777](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49550313777) réussie, APK volontairement ignoré. Nouveau lot : les quatre régions bénéficient maintenant de voûtes hautes à l'échelle de plusieurs cases. Cité et Salles reçoivent chacune 11 profils (120..130), dont trois motifs sur 2 ou 3 cases, silhouettes et nervures propres. Raccords RGBA exacts, atlas 768×1632, 0,5625 Mio RGBA8 théorique supplémentaire par atlas sans mipmaps. Les anciens profils et indices 0..119 sont conservés, 131..135 réservés. La composition des voûtes utilise la topologie native avant conversion d'indices, sans modifier la carte, les collisions ou les règles. Tests de topologie étendus aux régions compactes et contrôle des atlas générés adapté. Test RED/GREEN du composant graphique extrait localement : 98 344 assertions sur entrée synthétique. Qualification CI complète, rendu appareil et évaluation picturale encore ouverts ; aucun APK intermédiaire. Les compositions monumentales de boss, les décors spécifiques aux salles, les portraits et le reste du bestiaire demeurent prioritaires.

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

P0 couverture et reproductibilité validées sur 150 niveaux et replay graine 1. P0 contours : 3 angles larges seulement sur le dernier échantillon, effet global limité. Nouveau lot ouvertures de virages isolés, qualifier fréquence et intégration ; pour un gain significatif, prochaine étape silhouettes continues à plus grande échelle et variation des passages. P0 mémoire : politique compilée, mesure Android et transitions encore à tester. P1 UI/sols spéciaux, P2 acteurs/refuge. Pas d'APK intermédiaire.

---

## Lot angles organiques et résidence des reliefs — 15 décembre 2026

P0 matrice 25 étages × six graines validée (génération, pas combat). P0 contours : coins larges en L dans les seules salles ordinaires autorisées des Égouts, sans RNG ni suppression d'objet ; mesurer organicWideCorners sur nouvelle CI. P0 mémoire : ne conserver qu'un atlas de relief régional à l'entrée d'une nouvelle scène de jeu ; garder les assets partagés et Prison ; vérifier en contexte Android. P0 visuel : continuer les formes organiques et passerelles, puis P1 UI et P2 acteurs/refuge. Pas d'APK intermédiaire.

---

## Lot voûtes longues et couverture 25 étages — 15 décembre 2026

P0 reproductibilité : scénario graine 1 validé en deux JVM. P0 couverture : matrice 25 étages × six graines intégrée au banc ; vérifier 150 niveaux et export de la Prison, ne pas confondre génération et combat de boss. P0 visuel : modules longs voûtes intégrés, prochaines priorités angles et silhouettes organiques, puis mémoire/mesures téléphone. P1 UI et sols spéciaux, P2 acteurs/refuge. Pas d'APK intermédiaire.

---

## Lot reproductibilité — 15 décembre 2026

P0 reproductibilité : divergence localisée et correctif candidat appliqué ; qualification stricte en deux JVM sur graine 1. Les seeds historiques peuvent donner des positions différentes, mais les règles de jeu restent inchangées. Étendre ensuite la matrice aux 25 étages et aux états de progression du guide. P0 visuel : voûtes qualifiées techniquement par dc668575 ; variation à grande échelle et formes organiques restent ouvertes. P0 mémoire/mesures téléphone, P1 UI/sols spéciaux et P2 acteurs/refuge inchangés. Pas d'APK intermédiaire.

---

## Lot voûtes et diagnostic herbe — 15 décembre 2026

P0 voûtes hautes ajoutées sur épaisseur de mur existante, sans croissance atlas. Priorité suivante : alternance de crêtes à grande échelle, liaison des volumes et tracés moins orthogonaux. Diagnostic graine 1 reproduit ; traces renforcées du masque/ordre/occupation/tirages herbe, cause à établir. P0 mémoire : vérifier cycle de vie textures et coût réel sur appareil. P1 interfaces et sols spéciaux restent ouverts. Pas d'APK intermédiaire.

---

## Lot raccords et reproductibilité — 15 décembre 2026

P0 continuité visuelle : raccords secs Cité/Salles implémentés ; étendre ensuite les volumes organiques des Égouts/Grottes, angles, variation de hauteur réelle, puis sols spéciaux de quête et passerelles sans masquer les repères. P0 reproductibilité : 90 exports identiques sur les deux CI antérieures ; replay A/B et traces opt-in ajoutés, résultats à vérifier. P0 fluidité : nouveau coût atlas compact RGBA8 théorique +1 769 472 octets (1,6875 Mio) par atlas sans mipmaps ; mesurer sur Redmi. P1 interfaces puis P2 acteurs/refuge. Pas de paquet intermédiaire.

---

## Lot P0 post-alpha.35 — 15 décembre 2026

P0 rythme des façades et équivalence du cache : implémentés, tests isolés passants, qualification distante à vérifier. P0 restant : silhouettes organiques continues et variation de hauteur réelle, angles rentrants/sortants, raccords entre couches, profondeur ; profiler sur appareil. P0 reproductibilité : tracer paintDoors/paintWater/paintGrass/paintTraps/decorate dans deux JVM indépendantes pour la graine 1 au premier étage ; cause non établie. P1 : cinq biomes et interfaces. Ne pas produire d'APK intermédiaire.

---

## Priorités après [71272d10](https://github.com/asticosse/shattered-pixel-dungeon/tree/71272d100a68a1083216dd4d361619350f85fd5e) · 15 décembre 2026

| Priorité | Objectif | Critère de contrôle |
|---|---|---|
| P0 | Améliorer la silhouette V/XIII des Égouts et des Grottes | Varier les longues enfilades d’arches, prolonger les courbes jusqu’aux angles rentrants et réduire le quadrillage sur les [mêmes cartes](qa/cartes-71272d10) sans masquer une case centrale. |
| P0 | Mesurer la fluidité réelle | Comparer les intervalles médians et au 95e centile, les longues trames et les reconstructions sur Redmi à zoom constant, en marche et en combat. [Protocole](TESTS.md). |
| P0 de qualification | Isoler la variation de la graine 1 | Deux lancements indépendants du même commit, comparaison avant et après pose des pièges. Conserver les exports bruts. |
| P1 | Approfondir les régions 16–20 et 21–25 | Les premières façades sont intégrées. Vérifier les sols spéciaux, les décors de quête, les boss et les jonctions entre seuils et parois. |
| P1 | Harmoniser les interfaces historiques | Remplacer les panneaux rouges du catalogue et des réglages tout en maintenant leurs zones tactiles et le contraste des libellés. |

Maintenir le principe d’un APK réservé à un vrai jalon d’essai ou à une demande explicite. L’alpha.35 reste la dernière installation. Les objectifs de validation artistique et de fluidité ne sont pas acquis.

---

## Qualification du lot post-alpha.35 · 15 décembre

[CI 49506487190](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190) réussie sur [f2c9de5c](https://github.com/asticosse/shattered-pixel-dungeon/commit/f2c9de5c24489ef3fd66ac624c01257a5d20ec2e) : 84 cartes natives, 135 814 assertions, 11 cellules de pont et 11 coins organiques, 18 768 assertions ponts/bois, 1 266 cache/atlas, 1 024 configurations de coins, 203 contrôles moteur, 130 modules dans chaque atlas, génération et cmp réussis, 2 300 fichiers suivis. Artefact [16862082774](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49506487190/artifacts/16862082774), SHA-256 ZIP `cf4e4eaf2179f2d46c8cf14dc1d3fd9b5206b08468e659d67a3ca17cd7145b0c`, récupéré et vérifié. RED initial sur cache absent ; correction de la jonction du bois puis adaptation de la vérification des sols spéciaux : sept EMPTY_SP avec passable=false/solid=false/avoid=false natifs sur graine 77777 étage 4, comportement préservé, cause précise non établie ; test vérifie l'identité des flags et exclut le bord de carte. Aucun APK produit depuis alpha.35 / 972.

Le montage hors moteur montre des matériaux plus homogènes et une eau plus sombre, mais les façades restent de petites formes répétées, les silhouettes essentiellement quadrillées. 11 coins sur 24 étages ordinaires des Égouts (six graines) : premier changement de géométrie, pas une refonte globale. Priorité P0 suivante : remplacer les surplombs rectangulaires historiques, les couronnes et joints par des volumes continus et courbes ; produire une comparaison sur vraie carte générée (sans prétendre qu'il s'agit d'une capture moteur), traiter les murs adjacents aux sols spéciaux et les ponts de gouffres natifs. Puis traitement Cité/Salles démoniaques et habillage des interfaces historiques. Ne pas augmenter le zoom par défaut sans mesure du champ utile ; conserver le réglage de l'utilisateur. Fluidité 3/5 : instrumenter les temps de trame et les reconstructions, ne pas déduire le FPS d'une vidéo d'enregistrement. Le cache réduit les recompositions mais les mesures Redmi restent ouvertes.

## Priorités post alpha.35

Retour du joueur Alpha.35 / 972, 15 décembre : installation 5, démarrage 5, graphismes Égouts 3, lisibilité des passages 5, profondeur 3, acteurs 4, interface 4, fluidité 3, fidélité 2. Total 34/45, moyenne 3,78/5. Vidéo 97,92 s, 1080 × 2400 ; observations : bois historique très géométrique (2/30/38/46 s), corridors droits, grandes zones noires selon le zoom, catalogue natif rouge (15 s), profondeur faible malgré murs lisibles. Ne pas déduire le FPS du débit vidéo. La mise à jour et le départ normal sont validés par le joueur. Priorités P0 : fidélité V/XIII et fluidité ; préserver les notes 5/5 et 4/5. Qualifier le nouveau cache, atlas combiné, bois/eau, coins sur les cartes réelles. Puis traiter les coupes architecturales, silhouettes à grande échelle et les cadres du catalogue ; conserver la lisibilité et éviter une nouvelle régression de fluidité. Poursuivre les autres biomes après consolidation. Jalon uniquement lorsque les changements sont suffisamment significatifs.

## Jalon alpha.35 qualifié · 15 décembre

Jalon alpha.35 / 972 compilé et signé. Prochaine recette : départ normal, rendu et occultation Égouts/Grottes, passage 5→6→7, recherche des secrets, ponts et quêtes, fluidité et HUD sur Redmi. Poursuivre Cité et Salles démoniaques, composition organique et volumes illustrés, puis acteurs et refuge. Le rendu actuel reste très éloigné de V/XIII en perspective et irrégularité.

## Jalon alpha.35 demandé

[CI 49496979621](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49496979621) réussie sur ae8a9396 : 84 cartes réelles, 133 672 assertions, 11 cellules de pont, 1 682 cas topologiques et 18 759 assertions ponts, 203 contrôles moteur, 256 modules. Huit trajets requièrent les obstacles ouvrables/recherchables/destructibles supplémentaires ; accès structurel validé sans preuve des clés/consommables. Produire l'APK privé à départ normal ; qualification sur Redmi : Égouts, Prison unique à 6, Grottes dès 7, lecture des murs et des ponts, brouillard, pièges, portes et fluidité. Poursuivre Cité/Salles démoniaques et volumes plus organiques après ce contrôle. Aucune diffusion publique.

## Jalon demandé · 15 décembre

Qualifier la recette native, les parois latérales et les nouveaux atlas. Après succès, produire une version privée Encre à départ normal, code supérieur à 971, sans publication GitHub. Les autres régions et la fidélité aux planches restent des chantiers ; ce jalon est destiné à mesurer le rendu réel, la caméra, la lecture des interactions et la performance avant généralisation.

## Génération réelle · 15 décembre

Ponts qualifiés sur 221c503f. La nouvelle recette headless doit vérifier les 84 cartes réellement générées, routage et descente structurelle hors boss, PNJ des quêtes, relief et fréquence des ponts. Corriger les erreurs reproductibles de cette recette avant d'élargir la direction graphique ; elle ne joue pas les combats ou la navigation tactile.

## Ponts des Grottes · 15 décembre

Qualifier les quatre modules de pont sur la CI et le montage. Puis poursuivre la recette des cartes réelles multi-graines, les parois latérales et les silhouettes organiques. Ne pas élargir les ponts au terrain spécial ou aux gouffres eux-mêmes ; le chemin doit déjà être accessible. Tester en jeu avant une généralisation aux autres biomes.

## Qualification des reliefs · 15 décembre

Lot Égouts/Grottes techniquement qualifié sur [98287bc4](https://github.com/asticosse/shattered-pixel-dungeon/commit/98287bc43b8f2ecb82895ea24c6aa809e08fa531). Reste P0 : rendre les silhouettes et les chemins irréguliers sans modifier arbitrairement les règles, vérifier l'occultation réelle, les graines et les transitions, différencier les premières Grottes du cœur, puis développer les véritables ponts visuels sur chemins existants. La comparaison montre que les arcs, bien que texturés et variés, n'atteignent pas la richesse des planches. Ne pas se contenter d'une nouvelle passe colorimétrique.

## Variation et profondeur · 15 décembre

Premiers reliefs qualifiés, comparaison au montage statique : arcs répétitifs, chemins encore trop carrés. Le nouveau lot complète les variantes, les parois dans les gouffres et le dessin texturé des arcs. Vérifier les atlas et le montage avant généralisation. Restent prioritaires : génération réelle multi-graines, projection et occultation au contact des parois, composition irrégulière des chemins, ponts d'os exclusivement sur les chemins existants, différence premières/profondes Grottes. Puis Cité et Salles démoniaques, acteurs, HUD, reliques et refuge selon les planches. Aucun APK intermédiaire.

## Reliefs · 15 décembre

1. Vérifier la CI du lot Égouts/Grottes et inspecter encre-reliefs (montage hors moteur).
2. Compléter les parois latérales et internes, les volumes suspendus, la variation des silhouettes, les ponts d'os exclusivement sur les cellules praticables existantes. Ne pas étendre le pilote à la Cité et aux Salles démoniaques avant contrôle.
3. Vérifier les niveaux réels sur plusieurs graines, les transitions et quêtes, le boss du 10. Préparer ensuite un jalon Android normal avec héros et HUD, selon XIII et V. Ne pas déclarer la conformité aux planches d'après les seuls atlas.

## Raccords · 15 décembre

Routage des introductions qualifié par [CI](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49488354871). Contrôler le raccord des sols régionaux et les états de mémoire du nouveau lot. Ensuite créer les véritables volumes régionaux (Égouts, puis premières Grottes), préserver les masques secrets, les portes et les passages, et qualifier la génération réelle avant le jalon Android. Ne pas traiter les nouveaux sols seuls comme une conformité artistique.

## Lot transitions · 15 décembre

Le routage des introductions et des fondus suit désormais les frontières visuelles ; vérifier en CI puis lors du trajet normal. Continuer les volumes des Égouts et des premières Grottes, et ajouter une recette de génération/descente multi-graines : connectivité, descente unique hors boss, quête du faiseur de baguettes avant 10, deux phases du boss, sortie vers 11, forgeron. Aucun changement de rythme ou d'équilibrage autorisé par le correctif des introductions.

## Cinq régions · 15 décembre 2026

Suivre la [direction artistique](DIRECTION_ARTISTIQUE.md) en priorité sur les lots historiques.

1. Poursuivre les Égouts dès le départ normal et les premières Grottes. Produire murs, rives, arches, ponts et raccords latéraux dédiés. Traiter les textes de région et les reliquats du boss du 10. Vérifier la génération sur plusieurs graines, les quêtes et la descente.
2. Comparer les cinq régions à XIII et V dans le moteur. Compléter le bandeau, les cinq commandes et les silhouettes de VI à VIII. Tester une salle avec les reliques XI et les pièges XII en mouvement. Développer les deux états du refuge IX.
3. Regrouper les essais sur Redmi dans un vrai jalon Encre, départ standard. Conserver le canal de mise à jour et les sources correspondantes. Ne pas déclencher le démarrage rapide Prison pour une évaluation globale.

---

## Historique des lots antérieurs

## Profondeur et commandes · 15 décembre 2026

1. Poursuivre la géométrie des murs latéraux et l’occultation dans le moteur, contrôler le raccord des sols sur onze cases et ajuster l’éclairage au contact des cages. Ne modifier ni les secrets ni les accès.
2. Compléter les poses du Chevalier et ses équipements selon VI. Enrichir les cinq commandes de XIII en préservant les raccourcis personnalisés, la gestion des objets et les zones tactiles existantes.
3. Réunir les prochains changements dans un jalon Android de test. Vérifier les silhouettes voisines, le combat, le brouillard, la mémoire graphique et la fluidité sur Redmi. Conserver le canal Encre, prévoir un code supérieur à 971 pour la prochaine distribution autorisée.

---

## Prison et code ouvert · 15 décembre 2026

1. Poursuivre la Prison générée. Vérifier la jonction des moulures avec le haut des murs et le masquage pendant la marche, varier les travées et mesurer l’impact de l’atlas sur la mémoire graphique. Le raccord des sols sur onze cases reste à examiner sur appareil.
2. Redessiner les pictogrammes de la barre selon XIII, tester la disposition des boutons et la lisibilité des états inactifs. Revoir la présence du Chevalier, les cycles de marche et les variations d’équipement selon VI et X.
3. Avant généralisation, vérifier sur téléphone les salles à plusieurs sorties, le toucher, les secrets et les transitions de brouillard. Prochain APK seulement au jalon de test ou sur demande. Préparer l’inventaire du commit exact de compilation et examiner les droits de chaque famille graphique avant toute diffusion.

---

## Reprise Android · 15 décembre 2026

1. Retrouver la composition de la planche XIII dans les salles générées. Isoler l’affichage du terrain, traiter murs latéraux, occultation, raccords et lumière. Garder la grille logique, les passages et les secrets. Mesurer le toucher et la caméra sur un trajet réel.
2. Compléter le Chevalier VI et ses poses, les ennemis et la barre inférieure. Vérifier la lisibilité de l’inventaire natif, terminer onglets, équipements et catégories selon X.
3. Réunir les essais dans une prochaine version de test signée, code supérieur à 971. Comparer captures et temps de trame au Redmi avant généralisation. La réécriture complète reste à arbitrer selon [ces critères](REPRISE_971.md).

## Historique antérieur à la reprise

## M8 · 15 décembre 2026

1. Comparer les proportions et la lisibilité de M8 à la planche XIII et recueillir l’avis du joueur. Conserver une caméra à échelle stable et cinq actions basses.
2. Extraire un ensemble de murs courbes, seuils et dalles peints raccordables. Construire deux salles communicantes à partir des composants, avec masque de circulation et occultation synchronisés. Vérifier les contacts et les trajectoires. Le décor unique de M8 ne permet pas la génération du labyrinthe.
3. Compléter les cycles de marche et de combat par des poses dessinées, restaurer le Chevalier selon VI, puis relier le rendu au modèle de jeu Android existant sans importer l’équilibrage simplifié. Vérifier le brouillard, les secrets et la descente unique. Préserver le canal de mise à jour Encre et réserver le prochain APK à un vrai jalon ou à une demande.

---

## M7.3 · 14 décembre 2026

1. Qualifier [la Prison sur téléphone](QUALIFICATION_M73.md) avant de dupliquer la méthode dans les autres régions. En cas de chevauchement, capturer le zoom, l’action et l’orientation. Priorité au clair-obscur, à la lisibilité et à la continuité des matières.
2. M7.4 · Reprendre les cinq commandes du bas et les objets restants. Traiter les murs latéraux, les coins secs et la végétation haute, puis les équipements visibles et les mouvements propres à chaque action. Conserver les indices de porte, d’identification et de piège.
3. Prototyper les salles irrégulières et la corruption osseuse par profondeur sur des plans déterministes. Prouver la connexité des chemins obligatoires et la descente unique avant activation.
4. Qualifier la mise à jour N vers N+1 sur un prochain jalon autorisé. Reporter la généralisation des régions, du bestiaire, des classes et de l’inventaire après le contrôle visuel.

---

## M7.2 · 14 décembre 2026

1. M7.3 · Travailler les angles rentrants et sortants des rives avec les voisins diagonaux, les murs latéraux, les seuils et les escaliers. Contrôler le rendu sous les herbes, les pièges, la mémoire et le brouillard.
2. Harmoniser le bandeau XIII, les objets, le journal et les barres ennemies. Traiter les actions restantes du Guerrier, les équipements, les retournements et les impacts. Vérifier les ancrages au zoom maximal et le changement de déguisement.
3. Prochain jalon d’essai seulement lorsque suffisamment d’éléments visibles sont regroupés ou sur demande. Qualifier la signature Encre, l’installation séparée, la fidélité aux illustrations et la fluidité. Réserver la mise à jour en jeu à une paire de versions signées et autorisées à la diffusion.
4. Puis régions, classes, inventaire, bestiaire, boss, camp et préparation des droits. Aucun travail de migration de sauvegardes historiques.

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

Retour utilisateur du 14/12/2026 sur alpha.33 (970, 6a2dde1) : 8/8 validés — mise à jour sans désinstallation, démarrage/nouvelle partie, lisibilité des sept héros et ennemis, qualité murs/sols/portes/objets, lisibilité interfaces/talents, fonctionnement arènes/événements, fluidité générale, bannière de défaite. Aucun défaut rapporté. Modèle appareil, mesures mémoire et cas rares détaillés non renseignés. Validation fonctionnelle déclarative, pas validation artistique définitive.

Jalon alpha.33 (970) validé 8/8 par le joueur. M6a, M6b et M6c1/c2 qualifiées ; M6c3 ouverte ; [charte et sous-lots M6](M6_HARMONISATION.md).

[Audit et preuves](AUDIT_2026_12_14.md) · [État courant](ETAT_PROJET.md) · [Prompts](PROMPT_REPRISE.md)

**Ordre proposé** — M1 techniquement qualifiée à 21307ff ; textures provisoires et niveau de détail à améliorer à M6. M2 techniquement qualifiée à 11547bb (QA 49272218314). M3a (52 éléments du titre, QA 49273381387) et M3b (21 planches et inventaire des cellules, QA 49274201644) qualifiées ; M3c1/c2/c3 également qualifiées à 4961d09 (QA 49278420370). M4a/b qualifiées à 2e3342b (QA 49279473077/49280333949), 172 chemins/0 dérivées. M4c : contrat et scan littéral réussis, réserver les usages dynamiques non démontrés ; M5 retour général 8/8, cas approfondis ouverts. M6 engagée. Un défaut reproductible bloquant la progression, la restauration ou la mise à jour passe avant les travaux graphiques. Couverture, harmonisation puis validation Android sont trois étapes distinctes. Les missions de test automatisé avancent avec chaque lot.

| Mission | Travaux | Critère de passage |
|---|---|---|
| M1 · Écrans régionaux (QA réussie, provisoire) | Créer les cinq illustrations originales sewers, prison, caves, city, halls dans splashes. Relever les recadrages utilisés. Étendre ArtReview aux cinq écrans et aux sept portraits. | Cinq entrées dérivées remplacées avec preuve visuelle. À périmètre inchangé, 27 − 5 = 22 dérivées. Dimensions, cadrage, génération déterministe et sources intactes vérifiés. |
| M2 · Décors (techniquement qualifiée, provisoire) | Traiter les portes latérales, la cage suspendue et les structures métalliques. Examiner les raccords des sept terrains et cinq eaux. | Planche par région et état applicable, dont fermé, ouvert, verrouillé et cristal. Masques, superpositions, collisions et transitions préservés. |
| M3 · Interface et titre (couverture qualifiée, provisoire) | 52 décors titre, 430 glyphes déclarés, 98 badges, six atlas décors, bannière FR/EN, huit matériaux UI, identité et historiques conservés. | 1 359 lignes de revue, zéro relief_only, QA réussie. Contraste, état des boutons, sélection, français et teintes à vérifier en jeu lors de M6/M7. |
| M4 · Objets, acteurs et effets (M4a/b qualifiées) | 236 images actives dans dix atlas ; 359 emplacements natifs vérifiés ; huit exclusions motivées. M4c : tracer les usages indirects de 47, cellules réservées, animations/familiers/projectiles et ressources existantes sans détruire les sources. | Manifeste 172 chemins/0 dérivées ; M4c doit documenter les exceptions et les usages non confirmés. Aucun changement de gameplay. |
| M5 · Régressions | Préparer dès maintenant les tests ci-dessous. Exécuter les contrôles automatisés par lot et préparer la recette du prochain candidat. | Aucun blocage connu sans traitement. Résultats reliés au SHA et au type de test. |
| M6 · Harmonisation Abysses | Après inventaire complet, comparer les cinq régions et les familles ensemble. Unifier silhouettes, échelle, palette, contrastes et matériaux. | Charte et planches comparables, effets minimes, héros déchus lisibles, écarts résiduels documentés. |
| M7 · Candidat Android | Au jalon groupé, vérifier signature, code version, sources et mise à jour. Exécuter M5 sur téléphone et vérifier cadrages, chargement, fluidité et mémoire sur le même appareil. | APK identifié par SHA et empreinte, recette consignée. Validation artistique réservée au joueur. |
| M8 · Suite proposée | Après validation Abysses, étudier un mode Classique HD indépendant et réversible. Réexaminer ensuite la progression du camp, le coût des talents et la difficulté sur des parties documentées. | Ordre à confirmer. Prototype isolé, mêmes règles et sauvegardes. Aucun lancement parallèle de la seconde direction graphique. |

## M5 · Recette du prochain candidat intégrant les changements post-alpha.32

| Scénario | Résultat attendu |
|---|---|
| Étages ordinaires, boss, branche annexe, daily et replay | Une seule salle Abysses par étage admissible, aucune sur les cas exclus. Vérifier les quatre tirages par tests déterministes. La sortie reste accessible. |
| Arène ignorée, victoire, défaite, reprise pendant une vague | Aucun verrou de descente. Dégâts conservés en victoire, défaite hors de la salle scellée avec le tiers des PV d’entrée, minimum 1. Récompense unique. |
| Sanctuaire, crypte, pacte | Tester 4 à 6 pierres, erreur puis reprise, cycles des pièges, avantage Artificier, refus et acceptation du pacte. Aucun coût ou gain en double. |
| Marchand spectral | Fermer et rouvrir, sauvegarder, tester expiration et achat. Stock stable, une transaction au plus, débit unique. |
| Fissure | Entrer en branche 2, relancer le jeu, revenir avec gardien vivant puis tester une autre partie avec victoire. Retour au bon étage et à la position mémorisée, aucune duplication. |
| Trésor oublié | Suivre stèle, parchemin, cache. Quitter entre étapes, bloquer une destination, vérifier accessibilité et unicité de la récompense. |
| Événements et coffres | Par le menu de test, couvrir les quatre rares et quatre légendaires. Vérifier séparément le déclenchement naturel, les coffres ordinaires, le champion et le retour. |
| Artificier et camp | Déployer, récupérer et redéployer en conservant la durabilité. Contrôler les fragments après mort définitive, résurrection, abandon et interruption. Vérifier la persistance des achats. |
| Affichage et mise à jour | Comparer les sept portraits, les cinq régions, portes, objets et menus sur téléphone. Mettre à jour sans désinstaller, vérifier lancement, camp et nouvelle partie. |

Pour chaque ligne, consigner SHA, version, appareil ou environnement, graine si pertinente, attendu, observé et verdict (réussi, échec, non exécuté). Pour l’ancien APK seul, suivre [la recette alpha.32](TEST_ALPHA32.md).


---

## Archives antérieures au 14 décembre 2026

Les consignes et les priorités ci-dessous décrivent leurs versions respectives. En cas de divergence, appliquer la section active en tête de document.

# Plan de développement — v1 — 11/12/2026

Priorités : P0 = empêche le jalon de fonctionner ou risque sauvegarde/données ; P1 = indispensable au contenu prévu ; P2 = confort/polish. Les numéros ci-dessous sont des cibles, pas des versions livrées. Ne pas attendre la refonte artistique pour obtenir un APK jouable.

| Jalon | Chantier | Critères de passage |
|---|---|---|
| 0.1.x Socle (P0) | 01 Dépôt personnel et SHA vérifié ; 02 compilation amont/dérivée et APK debug ; 03 démarrage FR, icône/titre, sauvegarde et reprise ; 04 désactivation des services/prompts amont, audit réseau et crédits ; 05 compilation CI manuelle si possible | APK signé debug, installé et démarré ; partie jouable et sauvegardée ; coexistence avec Shattered ; logs, SHA APK, source correspondante. |
| 0.2.x Relais (P0/P1) | 06 salle de sortie obligatoire et graine QA ; 07 état d'événement sérialisable (préparation, active, victoire, défaite) ; 08 relais/ennemis et 3 vagues dans Actor ; 09 baliste/rune, prévisualisation gratuite, budget, réparation, chemin accessible ; 10 récompense unique ; 11 tests interruption/échec/victoire | Deux stratégies viables, victoire déverrouille la descente ; échec géré sans softlock, mort normale, sauvegarde/restauration des positions/HP/timers/vagues, validation du chemin et récompense une seule fois. |
| 0.3.x Refuge (P0/P1) | 12 identifiant unique de run, résultats et profil permanent distinct ; 13 attribution transactionnelle et idempotente, objectifs anti-farm ; 14 écran refuge et premier achat ; 15 première bifurcation Bastion complète ; 16 test résurrection/abandon/fermeture forcée | Première récompense perceptible à la prochaine partie ; aucun double crédit sur rejouage du résultat ; profil restauré correctement ; au moins deux choix aux effets mesurables. |
| 0.4.x Visuel (P1) | 17 direction pixel art ; 18 atlas de la salle et trois états relais, baliste/rune/FX ; 19 placement tactile, motifs de portée/danger, aperçu hors doigt ; 20 test captures réelles en portrait/paysage | Lisibilité sans dépendre de la couleur, pas de régression de gameplay ; captures téléphone ; crédit/licence/provenance des ressources. |
| 0.5.x Maîtrises (P1) | 21 dessiner avant implémentation la cible 24 nœuds (8/arbre), 2 branches et 2 fins/arbre ; coûts/prérequis/effets/décisions ; 22 implémenter par branches ; 23 tester progression et arbitrages, talents hors défense, interaction talents de classe | 3 arbres, 24 nœuds au total, prérequis, caps et spécialisations exclusives ; sauvegardes et choix de run ; tests équilibrage sans inflation de stats. |
| 0.6–0.9.x Contenu (P1/P2) | 24 variantes de salles et ennemis, économie et difficulté ; 25 progression et contenu du refuge ; 26 refonte progressive des biomes ; 27 performances et UX ; 28 migrations et tests de non-régression | Plusieurs runs réels, variabilité et équilibre ; aucune régression majeure sur appareils testés ; suivi de bugs par priorité. |
| 1.0 RC puis 1.0 | 29 audit code/sauvegardes/perfs/licences ; 30 build de distribution et signature durable ; 31 publication code source correspondant, notes et guide ; 32 campagne de validation | Zéro bug bloquant connu ; tests d'installation/mise à jour, sauvegarde et parcours de jeu ; sources/attributions prêtes ; publication seulement sur décision de l'utilisateur. |

## Interfaces techniques à approfondir avant codage
- Actor.java : ordonnancement par temps et priorité, act/spend. Pas de second scheduler.
- SpecialRoom.java : génération et unique porte mémorisée ; première salle avec deux points de spawn internes, pas deux portes réelles. Graine QA à déterminer et enregistrer par test.
- WandOfWarding.java (Ward) : modèle d'allié immobile NPC, Ballistica, ajout via GameScene, bundle. Créer des entités dédiées sans modifier la baguette originale.
- Dungeon.java : saveGame/saveLevel/saveAll et fail/win ; lire également Hero.die, fenêtre résurrection, abandon et suppressions de sauvegardes avant branchement de la progression. Ne pas considérer fail seul comme transaction complète.
- Talent.java : conserver les talents de classe ; créer un catalogue permanent distinct et un instantané de maîtrise à chaque nouvelle expédition, pas de modification rétroactive d'une expédition en cours.
- CharSprite.java : rendu, animations, callbacks ; aucune règle de gameplay ne doit dépendre d'un temps de rendu.

## Hypothèses réversibles du prototype (à équilibrer)
Relais 30 HP, budget 8, 3/5/7 ennemis, baliste coût 5/dégâts 4/portée 4, rune coût 3/rayon 1/ralentissement 50 %, construction et réparation 1 tour. Privilégier la cible relais, attaquer le héros lorsqu'il bloque. Vérifier les chemins depuis les deux spawns. Les valeurs sont des hypothèses et non des résultats de playtest. Définir les règles de fréquence de tir, coût de réparation, apparition, gains, pause/hors salle et récompense avant de coder. Décision utilisateur du 12/12/2026 : la défense est désormais obligatoire à la sortie de chaque étage normal ; le prototype est limité à l'étage 1 des nouvelles parties. Étages de boss et passages alternatifs à traiter explicitement. L'échec ne doit jamais provoquer un verrou irrécupérable.

## Rythme de livraison
- Branche `abyss/develop` pour le développement et branche `abyss/main` (ou `main` personnel) pour les versions validées ; branche de chantier `feature/...` si utile. Nommage final à confirmer dans le dépôt. Pas de push amont. Commits de changements cohérents ; tags `v0.1.0-alpha.1`, etc., seulement sur un commit identifié. VersionCode monotone sans descendre sous le plancher amont.
- Une conversation = un chantier cohérent ou une correction prioritaire ; en fin de session mettre à jour ETAT_PROJET, TESTS, CHANGELOG, DECISIONS. CI manuelle aux jalons, résultats et SHA de l'APK enregistrés. Pour éviter les coûts/minutes, pas de CI sur chaque commit. GitHub Actions : préparer `workflow_dispatch`, cache Gradle, installation SDK explicitement vérifiée, logs, checksum et artefact ; ne pas déclencher avant disponibilité du dépôt et outils.
- Les versions jouables sont distinguées des candidats non compilés. Priorité P0 si régression. L'utilisateur garde le contrôle de toute publication. La branche de test ne change pas d'identifiant ni de certificat sans migration explicite.

## Nouveau cycle de jeu validé le 12/12/2026
Exploration normale → trouver salle des escaliers → préparer défenses → actionner le levier → trois vagues successives → victoire ouvre les escaliers → étage suivant. Défaite : règle définitive à arbitrer ; prototype retry au levier. Avant généralisation : tests de génération, anti-contournement des chutes et trappes, progression, gestion des boss et sauvegardes. Retirer le soutien fixe une fois les vraies tours implémentées.


## Exigences utilisateur alpha.7
Livrer APK compilé à chaque alpha. Mise à jour depuis le jeu sans perte de données (signature stable, téléchargement vérifié, confirmation système). Ressources de construction issues de l'exploration, préparation de sortie. Ressources dématérialisées de camp persistantes, améliorations bâtiments et talents. Événements rares ~15% sur mort, survie optionnelle avec handicap durable (pacte avec boss à chaque étage proposé). Prototype initial limité; compléter choix, événements, persistance transactionnelle, test des cas ankh/abandon/force close. Conserver progression exploration → levier → défense → escaliers.


## Priorités révisées alpha.14.1 — 12/12/2026
La destruction du pylône ne termine plus la rencontre et n'autorise plus de retry. Les tours cessent de tirer, deviennent traversables et leur givre spécifique est annulé ; tous les ennemis des trois vagues doivent être éliminés. Coffre uniquement si pylône intact. Prototype étages 1–4, boss préservés. Accès technique au menu pause avant la première vague uniquement. Placement : quadrillage persistant, premier toucher prévisualisation, deuxième toucher même case validation. P0 : essais Android sur victoire/destruction/reprise et affichage tactile. P1 : rendre le tour par tour tactique par intentions ennemies lisibles, ordres actifs des tours avec coût/temps de recharge, ennemis spécialisés (saboteurs, protecteurs, chargeurs). Ces trois idées restent des propositions, non validées. P1 : poursuivre refonte des six arbres de classe, déjà 12 effets supplémentaires, puis Gardien permanent. P1 : choix des pactes, amélioration des tours, extension aux autres régions après tests. P2 : graphismes. Chaque alpha doit être compilée, signée et publiée.


## Priorités alpha.16
Alpha.14.1 validée par l'utilisateur sur téléphone. Alpha.15 : 102 talents classe/sous-classe couverts, 6 types d'ennemis, accès technique +5 niveaux / +20 fragments, loot hors salle, coffre adjacent prioritaire. Alpha.16 : commandes tir concentré et onde de givre, recharge partagée sauvegardée, intentions descriptives et alerte de charge. À vérifier sur Android avant d'affiner les valeurs. Prochains lots : amélioration individuelle des tours et déplacement, intentions visuelles persistantes sans révéler les ennemis cachés, arbre permanent Gardien et effets des talents d'armure, puis extension progressive aux autres régions. Reprendre le choix des pactes et les événements rares. Les coûts et la recharge sont provisoires. Ne pas considérer les tests Java comme des essais du moteur Android. Maintenir APK signé et compatibilité des sauvegardes.


## Priorités alpha.17
Alpha.16 : ordres tactiques et intentions descriptives livrés. Alpha.17 : gestion individuelle des tours, amélioration niveau 2, déplacement limité à deux cases, validation de connectivité et migration ledger v4. L'utilisateur annonce tester cette version. Priorité P0 : retours de test et corrections du placement, déplacements et ordres cumulés, vérification des sauvegardes. Prochains développements : nouvelle catégorie de tour et intentions visuelles persistantes, Gardien permanent, talents d'armure, extension progressive aux autres régions. Les valeurs d'équilibrage restent provisoires ; aucun test sur téléphone n'a été exécuté par l'assistant. L'aperçu du déplacement indique une enveloppe géométrique de portée, et non une prédiction exacte de ligne de tir.


## Priorités alpha.18
Alpha.17 validée par l'utilisateur, 10/10 contrôles sur téléphone. Alpha.18 : quatre angles pseudo-aléatoires, réinitialisation des crédits de test (fragments naturels préservés, confirmation de remboursement global des achats si nécessaire), nouvelle bobine électrique et sauvegarde des niveaux. Priorité P0 : tester les quatre angles et les sauvegardes antérieures, la réinitialisation sur un profil mixte, les dégâts et le déplacement de la bobine. P1 : compléter l'arbre permanent Gardien et les talents d'armure ; intentions visuelles persistantes et extension aux autres régions. P2 : choix des pactes et refonte graphique. Le sprite de bobine est provisoire. Ne pas considérer les tests isolés comme une validation sur téléphone.


## Version de test globale alpha.19
Tous les chantiers majeurs ont reçu un lot d'avancement : Gardien, T4, régions, pactes, lisibilité et visuels. P0 : tester sur appareil l'ensemble du cycle sur différentes régions, sauvegardes, puissance des talents, performance et visibilité. Encore partiels : choix interactif à la mort avec reprise transactionnelle, boss supplémentaires, refonte graphique générale, prédiction exacte des déplacements, équilibre multi-région et refonte intégrale des arbres de classe (les effets ont été ajoutés aux talents existants). Conserver une seule release signée pour cette intervention.


## Direction artistique alpha.20
Refonte par assets réels : trois tours initiales et FX, puis pylône et sept assaillants, héros, décor des égouts, interface HUD et menus, inventaire et autres régions. Les nouvelles images ne doivent pas être appliquées par-dessus des sprites génériques. La compatibilité avec les anciennes parties n'est plus un critère bloquant en alpha, mais préserver camp permanent et mise à jour. Autres chantiers : équilibre des cinq régions, pacte interactif, intentions précises, événements.


## Alpha.21
Pylône et sept assaillants redessinés. Prochains lots : héros (six classes, équipements visibles), tuiles des égouts et effets de décor, HUD et menus, inventaire et autres régions. Conserver des assets natifs, pas de pictogrammes sur des sprites génériques.


## Alpha.22
Harmonisation globale via ressources dérivées générées automatiquement au build. Priorité P0 : vérifier sur téléphone le rendu à toutes les échelles, le poids APK et la mémoire GPU, les coutures des atlas, les icônes et les animations. P1 : compléter les vrais redessins individuels (héros, monstres, objets, décors, UI) selon les captures et retours, puis reprendre les chantiers gameplay. Pas de modification des règles ou du camp dans ce lot.


## Alpha.23 — exigence de redessin intégral
Ne plus comptabiliser un filtre/résolution comme redessin. Lot 1 : six héros et quatorze atlas de créatures. Lots suivants : tous les autres sprites (boss, PNJ, animaux, invocations), objets (chaque cellule et icône), tuiles des cinq régions et spéciales, menus/HUD/talents, illustrations et FX. Utiliser l'inventaire TSV généré à chaque build ; chaque asset doit être classé original, dérivé provisoire ou exclu technique justifié. Contrôler variantes, animations, identité visuelle et lisibilité réelle. Une version test signée à chaque lot, pas de changement de gameplay.


## Nouvelle priorité — décision utilisateur 12/12/2026
[Défense facultative et nouvelle direction artistique](OPTIONAL_DEFENSE_ART_BRIEF.md) remplace les exigences antérieures de défense obligatoire de sortie et de style alpha.23. P0 : salle distincte, descente libre, échec terminal et nettoyage des assaillants, récompense unique. P1 : choix visuel sur quatre directions avant production des assets. Ne pas poursuivre les silhouettes génériques alpha.23.


## Alpha.24 — direction A + D choisie
Priorité P0 fonctionnelle : salle de défense facultative (non traitée dans ce lot). P1 artistique : premier atlas guerrier de dessin gravé en pixels HD, palette D, 12 poses à 48x60 ; remplacer progressivement tous les autres sprites, notamment armures par tier, monstres et boss, objets, décors et interfaces. Ne pas réutiliser les silhouettes génériques alpha.23. Ajouter FX d'ambiance plafonnés, vérifier sur téléphone et conserver inventaire de couverture. Voir ALPHA24_PLAN.md.


## Alpha.25
P0 : corriger retour visuel alpha.24 (héros 1,65, ambiances renforcées et fallback sols). Vérifier chevauchements, zoom, lisibilité et performance Android. P0 fonctionnel non traité : défense facultative. P1 : cinq autres héros, armures originales, créatures, objets, tuiles, UI et FX A+D.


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


M6a : QA 49287199277 réussie à c19d8c5, 1 800 075 assertions illustrations, 450 020 perspective/matière, 920 547 titre ; compilation core, génération et planches. ZIP 16750639096, SHA256 066d866392356951cd2938b3b6afad7ed5b5f35c59f97b0c1dfa24ec25183088 vérifié. M6b première passe : QA 49287740124 réussie à d997d38, 61 463 assertions matériaux, 14 560 956 structures, 16 543 705 terrains, 6 068 883 architecture ; compilation core, génération et planches réussies. ZIP 16750399479, SHA256 1b83d70d3191229a3ed0407490dbd76e19ac9d165a595be5170123644ce9bc5c vérifié. Manifeste inchangé : 172 chemins, zéro alpha22_derivative. Comparatifs alpha.33/M6a et M6a/M6b inspectés : profondeur et cohérence améliorées, compositions encore géométriques, textures de murs avec raccords hérités ; accessoires/rencontres et revue en situation restent ouverts. Aucun APK produit, aucun test Android de M6. Alpha.33 (8/8 utilisateur) demeure le dernier binaire qualifié sur appareil au niveau général.
Ancien point de reprise dépassé : voir M6e en tête du document.
