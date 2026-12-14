# M6e — Revue artistique transversale (ouverte)

## Décision active — 14/12/2026 : audit avant refonte intégrale

Demande utilisateur : poursuivre l'analyse de la cohésion, puis effectuer une refonte totale définitive selon de nouvelles consignes à recevoir. La direction artistique M6 demeure provisoire ; ne pas engager de nouvelle création, retouche de production, changement de gameplay ou compilation APK à ce stade. Ne pas traiter les choix historiques de palette ou de style comme une validation de la future refonte. Le prochain chantier artistique commence après réception des nouvelles consignes. Alpha.33 reste la référence fonctionnelle validée 8/8.

Audit M6e sur le code graphique 5e3de6f (documentation 202a018), complété par le commit exclusivement QA 6420114. [QA 49297833054](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49297833054) réussie : tests isolés, compilation core, génération et intégration ; 50 textures exactes supplémentaires et 1 176 cellules de héros comparées à alpha.33 (SHA 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2). Archive 16757720278, SHA256 3c5070e377155d1f5f73668a6bb1f67e74e60cefdeac00c01d356facc7cc929a, intégrité ZIP vérifiée, 291 entrées. 815 cellules héros modifiées, toutes non vides et alpha strictement identique ; 657 cellules ennemis également sans écart alpha. 50 textures complémentaires de dimensions identiques, 48 modifiées en pixels visibles, seule arches du titre avec 856 pixels d'alpha différents (à examiner dans les animations, pas preuve de défaut). Aucun changement de production ni APK. Bilan détaillé : [AUDIT_COHESION_M6E.md](AUDIT_COHESION_M6E.md). Revue d'atlas et montages hors moteur, pas validation Android ni inspection individuelle exhaustive de toutes les poses.

**Suite :** conserver l'état actuel et les contrats d'atlas comme référence technique ; ne reprendre la refonte artistique qu'après les nouvelles consignes. M7 et M8 différés. Ne pas appliquer l'ancien ordre de retouches de M6e à la place du nouveau brief.

Référence exacte alpha.33 : 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2. Candidat source : 5e3de6f6fccbfe530d18afb4daade70e40d262b1. M6a–d2 qualifiés techniquement, aucune validation artistique définitive. Rapport [QA](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49294009677), archive 16755605478.

## État de revue
- [x] Comparatifs exacts 32 ennemis, 45 atlas secondaires, inventaire, 28 UI/FX ; planches synthétiques examinées.
- [x] 657 frames ennemis modifiées sans écart alpha ; 364/368 cases inventaire modifiées. Case 47 réservée, conserver les autres cases inchangées tant qu'aucun besoin n'est démontré.
- [x] Contrat des 118 glyphes, indices et UV ; symboles de familles proches encore à distinguer si nécessaire. Le test de diversité ne garantit pas chaque glyphe unique.
- [x] Radiaux : différence intérieur/extérieur volontaire, confirmée par RadialMenu.java.
- [ ] Étendre le comparatif exact alpha.33 aux sept terrains, cinq eaux, cinq scènes régionales, portes, décors et rencontres, environnement de fissure ; examiner raccords, contraste, profondeur et identité.
- [ ] Comparer les sept portraits et les atlas des héros (poses, états, variantes d'armure), contrôler la taille native et les transitions.
- [ ] Examiner toutes les planches à taille native et agrandie ; consigner les défauts établis et ne corriger que ceux compatibles avec le moteur, le gameplay et les masques historiques. Les formes restent parfois géométriques et les finitions discrètes.
- [ ] Refaire les contrôles de génération, couverture, intégration et compilation après corrections. Revue en jeu, fluidité et lisibilité réelle restent à valider sur Android au jalon M7.

Ne pas confondre comparaison d'atlas et capture en jeu. Ne pas déclarer les textures définitives. Aucun APK intermédiaire sans demande explicite. M7 : qualification groupée, signature et mise à jour OTA ; M8 Classique HD après.
