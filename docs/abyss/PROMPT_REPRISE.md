# Prompts de reprise · Les Gardiens des Abysses

## 1. Reprise autonome à copier

Reprends Les Gardiens des Abysses dans https://github.com/asticosse/shattered-pixel-dungeon sur la branche abyss/develop. Lis au SHA distant courant les sections actives de docs/abyss/INSTRUCTIONS_PROJET.md, ETAT_PROJET.md, PLAN_DEVELOPPEMENT.md, GRAPHIC_COVERAGE.md et les dernières entrées de P0_P1_REPRISE.md. Consulte AUDIT_2026_12_14.md pour la référence 934b5bd. Compare les changements ultérieurs avant de choisir la première mission encore ouverte. Distingue la version installable du code en cours. Ne rejoue aucun lot déjà prouvé. Si un autre commit arrive, réconcilie les changements sans écraser le travail distant.

Traite toute régression bloquante démontrée, puis enchaîne les missions de couverture dans l’ordre du plan. M1 est techniquement qualifiée à 21307ff (QA 49270809669, manifeste 171 chemins/22 dérivées et planches inspectées). M2 techniquement qualifiée à 11547bb (QA 49272218314, planches sept régions et cinq eaux examinées, manifeste inchangé : 171 chemins/22 dérivées). Commencer M3 (titre et interfaces). Ne pas refaire les lots déjà prouvés sauf anomalie démontrée. Préserve l’arène facultative, la progression, les crédits, l’identité Android et les sauvegardes. Garde des effets discrets et la direction dark fantasy en pixel art haute résolution. Termine la couverture avant l’harmonisation. Aucun APK intermédiaire sans demande explicite. Regroupe les contrôles CI. À chaque fin de lot, donne le SHA vérifié, les liens vers les fichiers complets, les contrôles réellement passés, les limites, le delta du manifeste et la prochaine mission. Actualise les sections actives.

## 2. Mission graphique à copier après le prompt 1

Pour chaque ressource du lot, retrouve son consommateur, sa résolution native, les découpes et les états visibles. Vérifie le manifeste réel. Produis une première création originale pour les éléments visibles, explique chaque exclusion et conserve les masques techniques. Ajoute des contrôles sur les ressources réelles et des planches avant/après à échelle comparable. Préserve dimensions logiques, transparence, UV, animation et lisibilité. Détecte les ressources oubliées et les traitements de surface restants. Ne change ni règles de jeu ni équilibrage. Termine par un tableau des chemins, statut avant/après, preuve et reste à vérifier sur Android.

## 3. Mission de qualification à copier après le prompt 1

Identifie le SHA de l’APK réellement testé. Pour 3c85f6c, applique TEST_ALPHA32.md. Pour un candidat intégrant les évolutions suivantes, ajoute la matrice M5 du plan. Teste les transitions, la reprise après interruption, les dépenses et récompenses uniques. Pour chaque anomalie, consigne version, appareil, graine, profondeur, étapes, attendu, observé et preuve. Reproduis avant de corriger et ajoute un test de non-régression. Sans appareil, distingue contrôles automatisés et essais en attente. Ne valide aucun rendu visuel par le seul succès de la CI.

## 4. Mission de livraison au jalon autorisé

Relis SIGNATURE.md, ORIGINE.md et les workflows. Vérifie la dernière version réellement distribuée et le code installé. Choisis un code strictement supérieur, conserve l’identifiant et la clé de mise à jour. Contrôle les licences, la source exacte et la signature sans exposer de secret. Après validation des contrôles, produis un seul APK de test au jalon demandé. Fournis SHA Git, SHA-256 du fichier APK lui-même, lien de téléchargement, sources correspondantes, procédure de mise à jour sans désinstallation et recette ciblée. Annonce explicitement toute étape non exécutée.
