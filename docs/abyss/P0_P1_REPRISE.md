# Lot P0/P1 après alpha.29 — développement sans APK intermédiaire
- Base : alpha.29, CI 49089630150 réussite.
- Camp : atelier converti en 1/2 pièges identifiés de départ, réserve de matériaux désactivée. Six nœuds du Bastion et trois du Gardien repurposés en précision, dégâts, PV et esquive généraux. Identifiants, prérequis, coûts, fragments, révision et fichiers du camp inchangés. Les anciennes fonctions de relais restent uniquement pour les sauvegardes historiques ; les nouvelles arènes n'utilisent pas ces bonus. Valeurs à équilibrer.
- Test CampModernizationTest ajouté, test local RED non exécuté (réseau du conteneur indisponible). CI dédiée aux tests isolés, sans construction ni publication d'APK.
- P0 restant : Artificier déchu complet (sélection, spécialisation, talents, capacités, sprites, sauvegarde et audit des badges/rankings).
- P1 restant : faveurs/bénédictions variées, pièges, héros déchus, autres héros, créatures et décors. Ne publier qu'après validation de tous les P0/P1.

## P0 — Artificier déchu : première intégration jouable (à valider)
Septième classe ajoutée en fin d'enum, 3 pièges identifiés de départ, massue, pureté et cartographie connues. Sapeur (+1 dégât de piège, portée/contrôle) et Mécaniste (blindage/cadence/récupération), 17 talents T1–T3, trois capacités d'armure (Reforge, Impulsion, Blindage runique) avec 3 talents T4 partagés et énergie héroïque. Armure, vestige, sélection, informations, badges cachés et portraits raccordés. Les sprites, portraits et icônes réutilisent provisoirement les références existantes : ne pas considérer la classe graphiquement achevée. Les coefficients sont provisoires. Nouvelles règles bornées et tests ArtificerRulesTest. Audit des appels non exhaustif, compilation et tests d'intégration à confirmer. 
Camp : CI 49091263152 verte, 38 nouveaux contrôles + anciennes suites. La compilation du moteur sans APK est ajoutée au workflow QA. Aucun numéro de version modifié, aucune publication intermédiaire.
