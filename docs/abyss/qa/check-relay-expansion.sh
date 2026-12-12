#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/defense"
javac --release 11 -d "$out" "$src/FallRecovery.java" "$src/WaveRoster.java" "$src/WaveState.java" "$src/WaveStateCodec.java" "$src/ExitDefenseRules.java" "$src/ClassDefenseRules.java" "$root/docs/abyss/qa/RelayExpansionTest.java" "$root/docs/abyss/qa/ClassDefenseTest.java"
java -cp "$out" RelayExpansionTest

java -cp "$out" ClassDefenseTest
