# M5 — Registre de qualification préparatoire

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
