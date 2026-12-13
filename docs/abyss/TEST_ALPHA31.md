# Alpha.31 — essai Android

Cette préversion intermédiaire teste les changements cumulés depuis alpha.30 ; elle ne constitue pas la fin de la couverture ni de l'harmonisation artistique.

## Installation
- Télécharger l'APK signé depuis la préversion GitHub, seulement après réussite de la publication.
- Identifiant d'application inchangé, code 968, certificat permanent obligatoire. Nouvelle partie recommandée comme lors des essais précédents.
- SDK de compilation/cible 36 (repli CI déjà établi), Android minimal API 21. Ne pas désinstaller l'ancienne version uniquement pour contourner une erreur de signature : relever l'erreur.

## Tests prioritaires
- Démarrage, menu et nouvelle partie, idéalement avec plusieurs classes.
- Marche sur 10 cases, virages, déplacement automatique, sprint : sensation moins accélérée, absence de saccades, de glissement ou de poses bloquées ; coût en tours inchangé.
- Combats, attaque/mort, progression des étages, collisions et lisibilité des décors.
- Apparence des nouveaux ennemis, PNJ, invocations et statues selon leurs armures ; vérifier cadrage, contraste, animation et absence de sprite parasite.
- Coffres aléatoires : fréquence ponctuelle, champion distinct de celui d'arène, équipement et potion de soin ; vérifier si rencontré, sans exiger d'obtenir toutes les variantes.
- Artificier : pièges, arènes : progression des vagues, récompenses ; régression par rapport à alpha.30.
- Fluidité, stabilité après 15 minutes de jeu, effets d'ambiance toujours discrets.

## Retour attendu
Pour chaque contrôle : OK / KO / non rencontré ; classe, étage, action, capture ou vidéo si défaut visuel. Pour la marche : trop lente / bonne / trop rapide. La suite de la couverture puis la passe stylistique globale restent à faire.

## Limites
Familiers, variantes résiduelles, accessoires, artefacts/projectiles, interfaces, portraits et FX non exhaustivement redessinés ; aucune texture définitive. Les tests de pixels ne valident pas la qualité du rendu en jeu. Compilation et publication doivent être confirmées sur le workflow correspondant au commit alpha.31 ; pas de validation sur téléphone avant retour utilisateur.

## Retour utilisateur alpha.31 — 13 décembre 2026
- CI 49150575718 : compilation signée et publication réussies. Test utilisateur : 11 contrôles OK sur 12, dont déplacement avec réserve de vitesse ; aucun KO déclaré. Validés : démarrage, vitesse/naturel (animation améliorée mais translation trop lente), fluidité des animations, lisibilité des environnements, apparence héros/ennemis et objets/équipements, événements de coffres, sprite du champion, arènes, discrétion des effets d'ambiance et stabilité générale. Pièges de l'Artificier non testés, pas de validation présumée.
- Correction demandée : rétablir strictement la durée native du déplacement (100 ms/case au réglage normal, contre 150 ms en alpha.31), sans modifier les cadences d'animation réduites déjà appréciées (12 i/s en course, 18 en sprint x1,5, contre 20/30 initialement). HeroMotionRules.stepDuration renvoie désormais l'intervalle de base sans multiplicateur, y compris les intervalles globaux modifiés ou instantanés ; aucun changement de gameplay. Test RED local observé (0,15 != 0,10), GREEN Java cible 11 : 9 contrôles réussis, cadence inchangée. CI intégrée et sensation en jeu à confirmer sur une prochaine préversion. Pas d'APK intermédiaire pour ce correctif seul.
- Directive artistique maintenue : couverture complète d'abord, retouches globales ensuite. Ne pas rouvrir les lots validés pour des retouches isolées avant la passe d'harmonisation, sauf régression.
