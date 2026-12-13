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
