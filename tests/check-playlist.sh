#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"; trap 'rm -rf "$out"' EXIT
"${JAVAC:-javac}" -encoding UTF-8 -d "$out" app/src/main/java/io/xingliu/player/Source.java tests/SourceTest.java
java -cp "$out" io.xingliu.player.SourceTest
