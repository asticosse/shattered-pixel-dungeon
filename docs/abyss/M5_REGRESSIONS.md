# M5 — Registre de qualification préparatoire

Retour utilisateur du 14/12/2026 sur alpha.33 (970, 6a2dde1) : 8/8 validés — mise à jour sans désinstallation, démarrage/nouvelle partie, lisibilité des sept héros et ennemis, qualité murs/sols/portes/objets, lisibilité interfaces/talents, fonctionnement arènes/événements, fluidité générale, bannière de défaite. Aucun défaut rapporté. Modèle appareil, mesures mémoire et cas rares détaillés non renseignés. Validation fonctionnelle déclarative, pas validation artistique définitive.

Alpha.33 (970) publiée le 14/12/2026, source exacte 6a2dde1aeec8ea1bef87b6923727829cde5ba2a2. [Release](https://github.com/asticosse/shattered-pixel-dungeon/releases/tag/v0.1.0-alpha.33) · [CI APK](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49281776037) : préflight, compilation, apksigner v2 et publication réussis. APK 46 340 278 octets, SHA256 409b7e7225637aa651486013483de132342378cdfd2c0afbd071dbf0b027b49c, certificat d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b. Archive CI 16747654586 et APK contrôlés indépendamment : ZIP intègre, manifeste package fr.abyssguardians.game.indev / code 970 / version 0.1.0-alpha.33-INDEV, certificat v1 concordant et 150 PNG HD dans le paquet, bannière FR et atlas récents présents. ItemCoverageContractTest : 364 assertions, 359 objets, 1302 sources Java scannées, 0 candidat littéral case 47 (accès dynamiques non prouvés absents). Aucun test réel Android ni validation esthétique ; M6 reste ouverte.

Référence de code : 2e3342bc7aa890b12084d9396c0f25fd37197c6d. [QA 49280333949](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49280333949) réussie. Ces résultats sont des contrôles Java et d'intégration, pas des essais sur téléphone.

| Scénario | Preuve automatisée de cette QA | Recette Android |
|---|---|---|
| Étages / cas exclus | EncounterRulesTest 49 158 assertions | Non exécutée |
| Arène | ArenaLayoutTest 553 201, 6 400 arènes ; ArenaVictoryTest 4 112 ; ArenaEscalationTest 14 831 | Non exécutée |
| Sanctuaire / crypte / pacte | RunePlacementTest 41 472 ; CryptTrapRulesTest 2 401 ; règles générales EncounterRulesTest | Non exécutée |
| Marchand spectral | MerchantStockTest 18 435 | Non exécutée |
| Fissure | RiftRulesTest 344 257, 4 096 agencements | Non exécutée |
| Trésor oublié | TreasureTrailTest 4 612 | Non exécutée |
| Événements et coffres | RareEventStateTest 1 000 493 ; RareEventTestAccessTest 51 ; ChestEventRulesTest 220 540 | Non exécutée |
| Artificier et camp | TrapRulesTest 520 ; ArtificerRulesTest 113 ; camp expansion 83 ; progression 130 | Non exécutée |
| Affichage et mise à jour | Compilation core, génération, intégration et planches réussies ; pas de binaire | Non exécutée |

Pour chaque recette : SHA APK, versionCode, modèle/appareil, version Android, graine/profondeur, étapes, résultat attendu, résultat observé, preuve, verdict, action corrective. Tester la mise à jour sans désinstallation seulement avec la signature et la versionCode vérifiées au jalon M7. Aucun verdict appareil avant exécution réelle.

Le retour global alpha.33 ne renseigne pas séparément les scénarios ci-dessus (fréquence naturelle, persistance, duplication, graines, appareil). Garder ces cas en recette détaillée ; aucune régression signalée dans les huit contrôles généraux.
