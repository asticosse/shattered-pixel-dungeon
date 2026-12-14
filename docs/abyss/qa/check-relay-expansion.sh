#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/defense"
javac --release 11 -d "$out" "$src/FallRecovery.java" "$src/WaveRoster.java" "$src/WaveState.java" "$src/WaveStateCodec.java" "$src/ExitDefenseRules.java" "$src/ClassDefenseRules.java" "$src/CommandState.java" "$src/TowerRules.java" "$src/CornerSpawn.java" "$src/RegionDefenseRules.java" "$src/TowerArt.java" "$src/ActorArt.java" "$root/docs/abyss/qa/RelayExpansionTest.java" "$root/docs/abyss/qa/ArenaEscalationTest.java" "$src/ArenaLayout.java" "$root/docs/abyss/qa/ArenaLayoutTest.java" "$src/TrapRules.java" "$src/ArtificerRules.java" "$src/ArenaBlessings.java" "$root/docs/abyss/qa/ArenaBlessingsTest.java" "$root/docs/abyss/qa/ArenaVictoryTest.java" "$root/docs/abyss/qa/ArtificerRulesTest.java" "$root/docs/abyss/qa/TrapRulesTest.java" "$root/docs/abyss/qa/ClassDefenseTest.java" "$root/docs/abyss/qa/CommandStateTest.java" "$root/docs/abyss/qa/TowerRulesTest.java" "$root/docs/abyss/qa/CornerSpawnTest.java" "$root/docs/abyss/qa/RegionDefenseTest.java" "$root/docs/abyss/qa/TowerArtTest.java" "$root/docs/abyss/qa/ActorArtTest.java"
java -cp "$out" RelayExpansionTest
java -cp "$out" ArenaEscalationTest
java -cp "$out" ArenaLayoutTest
javac --release 11 -d "$out" "$src/../encounters/EncounterRules.java" "$src/../encounters/RareEventState.java" "$root/docs/abyss/qa/EncounterRulesTest.java" "$root/docs/abyss/qa/RareEventStateTest.java" "$root/docs/abyss/qa/RareEventTestAccessTest.java" "$src/../encounters/CryptTrapRules.java" "$root/docs/abyss/qa/CryptTrapRulesTest.java" "$src/../encounters/RunePlacement.java" "$root/docs/abyss/qa/RunePlacementTest.java" "$src/../events/MerchantStock.java" "$root/docs/abyss/qa/MerchantStockTest.java" "$src/../events/RiftRules.java" "$root/docs/abyss/qa/RiftRulesTest.java" "$src/../events/TreasureTrail.java" "$root/docs/abyss/qa/TreasureTrailTest.java"
java -cp "$out" EncounterRulesTest
java -cp "$out" RareEventStateTest
java -cp "$out" RareEventTestAccessTest
java -cp "$out" CryptTrapRulesTest
java -cp "$out" RunePlacementTest
java -cp "$out" MerchantStockTest
java -cp "$out" RiftRulesTest
java -cp "$out" TreasureTrailTest
java -cp "$out" TrapRulesTest
java -cp "$out" ArtificerRulesTest
java -cp "$out" ArenaBlessingsTest
java -cp "$out" ArenaVictoryTest

java -cp "$out" ClassDefenseTest

java -cp "$out" CommandStateTest

java -cp "$out" TowerRulesTest

java -cp "$out" CornerSpawnTest

java -cp "$out" RegionDefenseTest

java -cp "$out" TowerArtTest

java -cp "$out" ActorArtTest

javac --release 11 -d "$out" "$root/docs/abyss/art/AbyssArt.java" "$root/docs/abyss/qa/AbyssArtTest.java" "$root/docs/abyss/qa/TrapInventoryArtTest.java" "$root/docs/abyss/qa/OriginalSpriteArtTest.java" "$root/docs/abyss/qa/EngravedHeroesTest.java" "$root/docs/abyss/qa/ForgedHeroArtTest.java" "$root/docs/abyss/qa/FallenPaletteTest.java" "$root/docs/abyss/qa/CreatureArtTest.java" "$root/docs/abyss/qa/FallenArmorArtTest.java" "$root/docs/abyss/qa/EngravedArmorArtTest.java" "$root/docs/abyss/qa/RegionalTerrainArtTest.java" "$root/docs/abyss/qa/RelicInventoryArtTest.java" "$root/docs/abyss/qa/ArchitectureArtTest.java" "$root/docs/abyss/qa/SpecialRoomArtTest.java" "$root/docs/abyss/qa/FieldRelicArtTest.java" "$root/docs/abyss/qa/SceneRelicArtTest.java" "$root/docs/abyss/qa/RareEncounterArtTest.java" "$root/docs/abyss/qa/WildEncounterArtTest.java" "$root/docs/abyss/qa/CrystalEncounterArtTest.java" "$root/docs/abyss/qa/SummonArtTest.java" "$root/docs/abyss/qa/MineRaidersTest.java" "$root/docs/abyss/qa/InvocationArtTest.java" "$root/docs/abyss/qa/DepthCreatureTest.java" "$root/docs/abyss/qa/StatueArtTest.java" "$root/docs/abyss/qa/ArtificerPortraitTest.java" "$root/docs/abyss/qa/EnvironmentDetailTest.java" "$root/docs/abyss/qa/SewerPropsTest.java" "$root/docs/abyss/qa/BarricadeArtTest.java" "$root/docs/abyss/qa/AlchemyPotArtTest.java" "$root/docs/abyss/qa/SewerDrainArtTest.java" "$root/docs/abyss/qa/DoorFrontArtTest.java" "$root/docs/abyss/qa/DoorVariantArtTest.java" "$root/docs/abyss/qa/RegionalFinishArtTest.java" "$root/docs/abyss/qa/CompanionAndInterfaceArtTest.java" "$root/docs/abyss/qa/CombatGlyphArtTest.java" "$root/docs/abyss/qa/StatusTalentArtTest.java" "$root/docs/abyss/qa/HeroPortraitArtTest.java" "$root/docs/abyss/qa/EncounterShrineArtTest.java" "$root/docs/abyss/qa/RuneArtTest.java" "$root/docs/abyss/qa/EncounterArtInstallTest.java" "$root/docs/abyss/qa/MerchantArtTest.java" "$root/docs/abyss/qa/TreasureMarkerArtTest.java" "$root/docs/abyss/qa/RiftTerrainArtTest.java" "$root/docs/abyss/qa/RiftArtInstallTest.java"
java -Djava.awt.headless=true -cp "$out" AbyssArtTest
java -Djava.awt.headless=true -cp "$out" TrapInventoryArtTest "$root/core/src/main/assets"

java -Djava.awt.headless=true -cp "$out" OriginalSpriteArtTest "$root/core/src/main/assets/abyss_source/warrior_poses.png" integration
java -Djava.awt.headless=true -cp "$out" EngravedHeroesTest "$root/core/src/main/assets/abyss_source"
java -Djava.awt.headless=true -cp "$out" ForgedHeroArtTest
java -Djava.awt.headless=true -cp "$out" FallenPaletteTest "$root/core/src/main/assets/abyss_source"
java -Djava.awt.headless=true -cp "$out" CreatureArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" FallenArmorArtTest "$root/core/src/main/assets/abyss_source"
java -Djava.awt.headless=true -cp "$out" EngravedArmorArtTest "$root/core/src/main/assets/abyss_source"
java -Djava.awt.headless=true -cp "$out" RegionalTerrainArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" RelicInventoryArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" ArchitectureArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" SpecialRoomArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" FieldRelicArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" SceneRelicArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" RareEncounterArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" WildEncounterArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" CrystalEncounterArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" SummonArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" MineRaidersTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" InvocationArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" DepthCreatureTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" StatueArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" ArtificerPortraitTest
java -Djava.awt.headless=true -cp "$out" EnvironmentDetailTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" SewerPropsTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" BarricadeArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" AlchemyPotArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" SewerDrainArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" DoorFrontArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" DoorVariantArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" RegionalFinishArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" CompanionAndInterfaceArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" CombatGlyphArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" StatusTalentArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" HeroPortraitArtTest "$root/core/src/main/assets"
(cd "$out" && java -Djava.awt.headless=true -cp "$out" EncounterShrineArtTest)
(cd "$out" && java -Djava.awt.headless=true -cp "$out" RuneArtTest)
java -Djava.awt.headless=true -cp "$out" EncounterArtInstallTest
(cd "$out" && java -Djava.awt.headless=true -cp "$out" MerchantArtTest)
(cd "$out" && java -Djava.awt.headless=true -cp "$out" TreasureMarkerArtTest)
java -Djava.awt.headless=true -cp "$out" RiftTerrainArtTest "$root/core/src/main/assets"
java -Djava.awt.headless=true -cp "$out" RiftArtInstallTest "$root/core/src/main/assets"
javac --release 11 -d "$out" "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/art/AmbientRules.java" "$root/docs/abyss/qa/AmbientRulesTest.java"
java -cp "$out" AmbientRulesTest

javac --release 11 -d "$out" "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/events/ChestEventRules.java" "$root/docs/abyss/qa/ChestEventRulesTest.java"
java -cp "$out" ChestEventRulesTest

javac --release 11 -d "$out" "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/art/HeroMotionRules.java" "$root/docs/abyss/qa/HeroMotionRulesTest.java"
java -cp "$out" HeroMotionRulesTest

javac --release 11 -d "$out" "$root/docs/abyss/qa/ChestChampionArtTest.java"
java -Djava.awt.headless=true -cp "$out" ChestChampionArtTest "$root/core/src/main/assets" "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"

# Release gate: source/UV contract plus the recent graphic test scripts.
javac --release 11 -cp "$out" -d "$out" "$root/docs/abyss/qa/ItemCoverageContractTest.java"
java -Djava.awt.headless=true -cp "$out" ItemCoverageContractTest "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
# The QA-only workflow already runs every check script. Avoid duplicate work there.
if [[ "${GITHUB_WORKFLOW:-}" != "Abyss - contrôles sans publication" ]]; then
  for check in interface-decoration panel-material regional-splash regional-structure remaining-actors remaining-effects retained-interface title-scenery; do
    bash "$root/docs/abyss/qa/check-$check.sh"
  done
fi
