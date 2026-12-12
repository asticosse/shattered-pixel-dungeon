#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" \
  "$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/defense/PlacementRules.java" \
  "$root/docs/abyss/qa/PlacementRulesTest.java"
java -cp "$out" PlacementRulesTest
