#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/progression"
javac --release 11 -d "$out" "$src/CampState.java" "$src/BastionTalents.java" "$src/ScoutTalents.java" "$src/GuardianTalents.java" "$src/PactRules.java" "$root/docs/abyss/qa/CampExpansionTest.java" "$root/docs/abyss/qa/BastionTest.java" "$root/docs/abyss/qa/ScoutTest.java" "$root/docs/abyss/qa/GuardianTest.java" "$root/docs/abyss/qa/CampModernizationTest.java"
java -cp "$out" CampExpansionTest

java -cp "$out" BastionTest

java -cp "$out" ScoutTest

java -cp "$out" GuardianTest

java -cp "$out" CampModernizationTest
