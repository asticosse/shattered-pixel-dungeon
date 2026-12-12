#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/abyss/defense"
javac --release 11 -d "$out" "$src/WaveState.java" "$src/WaveStateCodec.java" "$root/docs/abyss/qa/WaveStateCodecTest.java"
java -cp "$out" WaveStateCodecTest
