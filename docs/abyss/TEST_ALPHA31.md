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
