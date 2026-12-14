#!/usr/bin/env bash
set -euo pipefail
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" android/src/main/java/com/shatteredpixel/shatteredpixeldungeon/android/EncreChannel.java docs/abyss/qa/EncreChannelTest.java
java -ea -cp "$out" com.shatteredpixel.shatteredpixeldungeon.android.EncreChannelTest
