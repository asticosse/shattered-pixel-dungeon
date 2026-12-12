#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/progression"
javac --release 11 -d "$out" "$src/CampState.java" "$src/BastionTalents.java" "$src/PactRules.java" "$root/docs/abyss/qa/CampExpansionTest.java" "$root/docs/abyss/qa/BastionTest.java"
java -cp "$out" CampExpansionTest

java -cp "$out" BastionTest
