# Lot P0/P1 après alpha.29 — développement sans APK intermédiaire
- Base : alpha.29, CI 49089630150 réussite.
- Camp : atelier converti en 1/2 pièges identifiés de départ, réserve de matériaux désactivée. Six nœuds du Bastion et trois du Gardien repurposés en précision, dégâts, PV et esquive généraux. Identifiants, prérequis, coûts, fragments, révision et fichiers du camp inchangés. Les anciennes fonctions de relais restent uniquement pour les sauvegardes historiques ; les nouvelles arènes n'utilisent pas ces bonus. Valeurs à équilibrer.
- Test CampModernizationTest ajouté, test local RED non exécuté (réseau du conteneur indisponible). CI dédiée aux tests isolés, sans construction ni publication d'APK.
- P0 restant : Artificier déchu complet (sélection, spécialisation, talents, capacités, sprites, sauvegarde et audit des badges/rankings).
- P1 restant : faveurs/bénédictions variées, pièges, héros déchus, autres héros, créatures et décors. Ne publier qu'après validation de tous les P0/P1.

## P0 — Artificier déchu : première intégration jouable (à valider)
Septième classe ajoutée en fin d'enum, 3 pièges identifiés de départ, massue, pureté et cartographie connues. Sapeur (+1 dégât de piège, portée/contrôle) et Mécaniste (blindage/cadence/récupération), 17 talents T1–T3, trois capacités d'armure (Reforge, Impulsion, Blindage runique) avec 3 talents T4 partagés et énergie héroïque. Armure, vestige, sélection, informations, badges cachés et portraits raccordés. Les sprites, portraits et icônes réutilisent provisoirement les références existantes : ne pas considérer la classe graphiquement achevée. Les coefficients sont provisoires. Nouvelles règles bornées et tests ArtificerRulesTest. Audit des appels non exhaustif, compilation et tests d'intégration à confirmer. 
Camp : CI 49091263152 verte, 38 nouveaux contrôles + anciennes suites. La compilation du moteur sans APK est ajoutée au workflow QA. Aucun numéro de version modifié, aucune publication intermédiaire.

## P1 — arènes et identification des pièges
- Six faveurs d'entrée, trois propositions déterministes par épreuve dont protection garantie. Choix de la faveur finale (hâte, adrénaline, bénédiction) et durée 10/12/14/16 tours, majeure 40 tours. Probabilité d'équipement : vague 2 = 1/3, vague 3 = 2/3, champion équipement = 100 %. Pas de restauration des PV en victoire. Identifiants historiques préservés.
- Six icônes de pièges dans l'atlas d'inventaire HD : trois mécanismes scellés (dessin pixel) et trois miniatures des sprites existants. Permutation par partie cohérente avec les noms; aucun emplacement d'origine réutilisé sans contrôle d'alpha. Tests sur atlas réel ajoutés.
- CI Artificier 49091627365 : suites isolées réussies, compilation bloquée par résolution Maven/Gradle. Cache Gradle ajouté au workflow QA, sans modifier les versions des dépendances ni publier un APK.
- Restent ouverts : compilation et essai réel de la classe, audit exhaustif, atlas dédié Artificier et autres héros, variantes d'armure, créatures et décors. Ne pas publier avant clôture.

## Lot suivant — Artificier spécifique et contrôles
- CI 49091990354 : succès complet du moteur, 111 contrôles Artificier, 317 faveurs, 514 pièges, 518 165 vérifications de l'atlas (essentiellement pixels), sans APK. Blocage des dépendances résolu pour ce run.
- Artificier : atlas propre généré à partir de dessins raster originaux par composants, 48×60, 21 slots et 8 variantes de rang, portrait de sélection propre (sprite agrandi provisoire, pas une illustration peinte finale). Aucun emprunt au voleur. Les pièces d'armure évoluent, certaines poses partagent les mêmes composants ; la qualité visuelle reste à vérifier en jeu.
- Impulsion : réinitialise au minimum la recharge d'un mécanisme, sans raccourcir un délai déjà plus long. Blindage et bouclier héroïque plafonnés à leur valeur cible (pas d'empilement infini). Capacités : validation de disponibilité du héros, armure équipée et capacité active. Statistiques effectives visibles sur le piège déployé.
- QA : génération complète des assets ajoutée à la compilation sans APK. Aucun numéro de version modifié. Reste à traiter : autres héros et variantes de rang existantes, créatures, décors, icônes de talents propres et audit runtime complet. 

## Identité visuelle de l'Artificier
- CI 49094246295 : compilation + génération complètes réussies, 146 textures de remplacement, 10 455 vérifications de l'atlas dédié et 113 contrôles de règles Artificier. Pas de publication.
- 26 icônes spécifiques : 20 talents, énergie héroïque, deux spécialisations et trois capacités d'armure. Nouveau véritable atlas logique 96×80 / HD 192×160, sans aliases des icônes des anciennes classes. Deux nouveaux sprites d'inventaire pour l'armure de forge et le vestige; contrôle des emplacements libres et préservation de l'atlas existant. Palette froide/bronze. Validation technique à confirmer ; rendu appareil et cohérence esthétique à vérifier. Le portrait reste une illustration provisoire agrandie du sprite.

## Lot graphique — les sept classes disposent d'une première identité propre
- CI 49094539636 : 10 808 contrôles ressources Artificier, 516 132 atlas d'inventaire, compilation et génération réussies.
- 36 nouvelles poses raster (chasseresse, duelliste, clerc) dessinées par composants pixel, palettes et armes distinctes ; 48×60, 12 poses par classe, mapping 21 slots / 8 rangs. Les PNG et le script reproductible draw_fallen.py sont versionnés. Ce lot est une première passe : finesse des matériaux inférieure aux dessins gravés du guerrier/mage/voleur, certains mouvements et rangs restent provisoires. Ne pas considérer le chantier héros/armures clôturé. Pas de nouveau portrait de ces trois classes.
- Assombrissement sélectif du guerrier/mage/voleur : ombres et tons moyens, refroidissement des matériaux et protection des hautes lumières. Retouche des dessins existants, pas de nouveau redessin. Alpha, tailles et géométrie préservées, les tests bornent l'intensité de l'effet. Artificier déjà traité en palette sombre.
- L'affiche conceptuelle générée par erreur n'est pas un asset et ne constitue pas un bilan de livraison. Aucune alpha.30 ni APK intermédiaire. CI de ce lot à vérifier. Restent : qualité visuelle homogène, vraies variantes d'armure, créatures, environnements, contrôles d'intégration.

## Lot créatures — première région
- CI 49099764524 : 61 536 contrôles des six atlas héros, 103 898 contrôles de palette, génération 147 textures et compilation réussies.
- Sept atlas d'ennemis des égouts : rat, gnoll, crabe, serpent, gelée, essaim, Goo ; 136 emplacements d'animation redessinés par géométrie raster pixel, comprenant quatre variantes (rat albinos, gnoll farceur, grand crabe, gelée caustique). Conception distincte par espèce, palettes sombres, hachures et reflets localisés. 4x physique, UV logiques inchangés. Les emplacements non explicitement traités gardent le rendu dérivé antérieur. Certaines morts utilisent l'écrasement du dessin propre ; aucune modification des stats/animations Java. Le Goo conserve ses effets spéciaux natifs.
- Tests de dimensions, slots, variantes, déterminisme et absence de modification des emplacements non traités. Pas de validation visuelle indépendante, le style reste une première passe. Aucun APK intermédiaire. Armures, autres régions et boss, environnement et tests runtime restent ouverts.

## Lot armures — trois héros raster
- Chasseresse, duelliste, clerc : formes d'équipement dessinées selon le torse, les épaules et la taille pour chaque pose. Tissu cousu, cuir, mailles, écailles, plaques et armure de classe gravée. Le rang 7 réservé garde une variation, pas de nouveau niveau d'équipement. Le masque alpha du dessin d'origine reste strictement inchangé. 8 rangs × 12 poses × 3 classes. Variantes intégrées dans les atlas existants, pas d'icône superposée en jeu. Guerrier/mage/voleur nécessitent encore un travail spécifique par pose. Artificier a déjà des pièces ajoutées par rang.
- Tests : différence de forme, masque alpha, montage dans l'atlas. Compilation/CI à vérifier, contrôle esthétique Android restant. Pas d'APK intermédiaire.

## Lot prison et armures gravées
- CI 49100905049 : 829 944 contrôles armures, 588 271 créatures, compilation réussie.
- Guerrier, mage et voleur : motifs d'armures intégrés aux poses raster, centres de torse repérés manuellement par pose, protection des hautes lumières et de l'alpha. Tissu, cuir, mailles, écailles, plaques et emblèmes distincts. Les sept héros ont maintenant une première série de variantes ; finition et validation esthétique encore ouvertes.
- Prison : squelette standard, voleur/bandit, DM-100 et variante de coffre, gardien, nécromancien/spectral, Tengu. 127 emplacements supplémentaires, 263 cumulés sur 13 atlas. Le squelette de coffre (géométrie de frame 12x16 différente) reste dérivé, de même que les emplacements non répertoriés. Aucun changement de comportement des ennemis, effets natifs conservés. Animations raster programmées, certaines transitions de mort simplifiées. Test de couverture des emplacements et conservation du reste de l'atlas.
- CI à confirmer, aucun APK intermédiaire. Restent les autres régions, variantes spécifiques manquantes, environnements, contrôles d'intégration et finition visuelle.

## Ambiance minimale et correctif prison
- CI 49101760663 : échec du test thief terminal pose differs (slot 12 d'attaque comparé à tort à la pose de mort). Le test cible désormais la vraie dernière pose de mort (9 pour voleur, 13 pour squelette) ; pose de retour d'attaque du voleur distinguée, arme du squelette maintenue dans le cadre. Nouvelle validation nécessaire.
- Retour utilisateur : effets d'ambiance trop importants. 4 sources maximum au lieu de 12 (3 principales + 1 sol), 1 particule par source au lieu de 5, taille .8, alpha max .28/.12, déplacement réduit et ralenti. Halo 10/12 pixels au lieu de 23/27, sol 7 au lieu de 15. Alpha nominal .13 au lieu de .73, oscillation lente bornée .09–.17. Effets de combat, visibilité, taille du héros et logique de jeu inchangés. Valeurs provisoires à vérifier sur appareil. Aucun APK intermédiaire.

## Lot cavernes
- Six atlas supplémentaires : chauve-souris, brute et brute blindée, quatre couleurs de chaman, araignée, DM-200/201 et coffre, DM-300 normal et surchargé. 133 emplacements d'animation redessinés ; total 396 sur 19 atlas. Distinction des couleurs de magie et du boss surchargé, animations natives et effets de combat inchangés. Le DM-300 réutilise ses images d'état lors de sa mort comme dans le moteur amont. Les autres variantes et créatures spécifiques (notamment fongiques) restent à auditer et redessiner.
- Rendu raster programmé, première passe, aucune revue esthétique indépendante ni validation sur Android. Tests d'intégrité étendus aux nouveaux atlas ; aucune publication APK.

## Lot cité naine
- CI 49104171072 : 396 emplacements créatures, 1 401 114 vérifications d'intégrité et 4 224 contrôles d'ambiance, compilation réussie.
- Six atlas supplémentaires : goule, moine, sorcier, golem, cinq types d'élémentaires (dont nouveau-né et chaos), roi nain. 142 emplacements, total 538 sur 25 atlas. Positions de chute/réanimation, coups de pied, incantation et destruction distinctes. Les couleurs signalant les types d'élémentaires sont préservées. Première passe raster programmée, effets de combat et règles inchangés. Variantes non répertoriées restent dérivées ; pas d'APK intermédiaire. Contrôles et rendu Android à confirmer.

## Lot salles démoniaques
- Sept atlas supplémentaires : succube, œil, scorpion, déchireur, générateur de démons, Yog et six poings de Yog. 119 emplacements, total 657 sur 32 atlas. Couleurs des six poings différenciées, œil en charge visuellement distinct, pose de saut du déchireur et pulsation du générateur conservées. Pas de changement des comportements, effets de combat et avertissements natifs préservés.
- Première passe des cinq régions principales, pas couverture exhaustive des variantes, salles spéciales et créatures ajoutées par l'amont. Graphismes raster programmés à contrôler en jeu, pas de revue esthétique indépendante. Tests de couverture et d'intégrité étendus. Reste notamment la refonte des environnements, variantes spéciales et tests P0. Aucun APK intermédiaire.

## Lot environnements — première passe des cinq régions
- CI 49105797465 : 657 emplacements de créatures, 2 355 740 vérifications d'intégrité et compilation réussie ; aucune publication.
- Cinq atlas de terrain et cinq textures d'eau traités à 4x physique, UV logiques inchangés. Nouvelle géométrie des matières dans les sols ordinaires (briques humides, dalles, fractures de roche, pavés gravés, basalte), reliefs localisés sur les zones opaques homogènes des murs et matières spéciales, ondulations discrètes intégrées à la texture d'eau. Contraste borné (+/-24 par canal maximum, murs +/-12, eau +/-8). Aucun effet dynamique nouveau. Ambiance alpha .13, 4 sources/4 particules inchangée.
- Tuiles non ciblées (portes, escaliers, gouffres, raccords eau, statues, etc.) gardent la texture dérivée précédente à 4x ; masques de visibilité exclus. Bord de 4 pixels physiques conservé strictement, transitions progressives. Pas un redessin exhaustif des décors, objets ou salles spéciales. Atlases miniers spéciaux et custom tiles restent à traiter. Les matières sont calculées au build, sans charge de calcul graphique supplémentaire par frame; consommation GPU potentiellement supérieure du fait du 4x, à mesurer.
- Tests : taille, alpha, contraste, bords, tuiles protégées, déterminisme, génération et statut du manifeste. Pas de test Android ni de revue esthétique indépendante ; CI à confirmer. Aucun APK intermédiaire.

## P0 — intégration moteur et sauvegardes
- Nouvelle tâche Gradle :core:abyssIntegrationCheck. Tests sur les vrais objets du moteur, arbres des sept classes, six combinaisons Artificier (deux sous-classes × trois capacités), sérialisation/désérialisation des héros et talents avec Bundle JSON compressé, pièges inconnus/connus et déployés, état du levier et vague active, défaite terminale. Pas de backend GL, de combat réel, de boucle d'acteurs ni de test Android. Les contrôles de scènes, placement tactile, mort réelle, transitions de niveau restent ouverts. CI à confirmer.

## Lot mines spéciales
- CI 49107555616 réussie : 14 883 284 contrôles terrain (10 textures), 193 contrôles d'intégration moteur/Bundle compressé, compilation réussie.
- Ajout des deux atlas miniers cristal et gnoll au traitement 4x, relief distinct des sols ordinaires seulement. Minerais, autres tuiles, raccords et alpha protégés. Tests étendus à 12 textures. Pas de modification de l'ambiance dynamique. CI et rendu Android à confirmer. Aucun APK intermédiaire.

## Événements rares des coffres (nouvelle demande)
- CI 49108197875 précédente réussie. Première implémentation : 6 % par ouverture de coffre ordinaire admissible, maximum 3 par partie, 1 par région, 3 étages d'écart. Tirage déterministe indépendant du RNG de combat, masque persistant du héros. Exclusions : premier étage, boss, branches, défis quotidiens, coffres verrouillés/cristal, hantés, objets uniques/clefs/journal, salles spéciales et arènes actives.
- Parmi événements : 25 % mimic (contenu d'origine récupérable à sa mort, pas de coup gratuit) ; 25 % choix d'offrande (or/ration/renoncer, butin initial conservé) ; 30 % téléportation vers salle ordinaire vide et accessible du même étage, champion indépendant utilisant sprite Champion existant, équipement + potion de soin à sa mort, fuite possible, coffre initial intact ; 20 % cache d'or. Si placement impossible ou PV < tiers, remplacement par cache. Aucun changement de terrain ou verrouillage. Le choix peut être fermé sans bonus, pas de duplication. Aucune nouvelle salle dédiée générée dans cette première version.
- Tests de distribution, plafonds, persistance du masque et équipement de l'élite. CI à vérifier, tests réels de combat, interface, téléportation et ouverture de coffre indispensables. Propositions non implémentées : coffre à pacte (coût annoncé), carte de cache secrète, sanctuaire temporaire. Pas d'APK intermédiaire.
