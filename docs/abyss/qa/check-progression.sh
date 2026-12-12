#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss"
javac --release 11 -d "$out" "$src/defense/DefenseBudget.java" "$src/progression/PactRules.java" "$src/progression/CampState.java" "$src/progression/BastionTalents.java" "$src/progression/ScoutTalents.java" "$src/progression/GuardianTalents.java" "$root/docs/abyss/qa/ProgressionTest.java"
java -cp "$out" ProgressionTest
