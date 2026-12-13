#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out="$(mktemp -d)"; trap 'rm -rf "$out"' EXIT
if command -v "${JAVAC:-javac}" >/dev/null; then
  compiler=("${JAVAC:-javac}")
else
  compiler=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi
"${compiler[@]}" -encoding UTF-8 -d "$out" app/src/main/java/io/xingliu/player/{Source,Catalog}.java tests/{SourceTest,CatalogTest}.java
java -cp "$out" io.xingliu.player.SourceTest
java -cp "$out" io.xingliu.player.CatalogTest
