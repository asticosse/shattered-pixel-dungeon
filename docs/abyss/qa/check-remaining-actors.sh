#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" "$root/docs/abyss/art/AbyssArt.java" "$root/docs/abyss/qa/RemainingActorArtTest.java"
java -Djava.awt.headless=true -cp "$out" RemainingActorArtTest "$root/core/src/main/assets"
