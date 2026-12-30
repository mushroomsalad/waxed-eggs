#!/bin/bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
DEPS="${WAX_DEPS:-$ROOT/deps}"
JAVA="${JAVA_HOME:?Set JAVA_HOME to your JDK 25}/bin"
CP="$DEPS/game.jar:$DEPS/lib/*:$(find "$DEPS/META-INF/libraries" -name '*.jar' | paste -sd:)"
mkdir -p "$ROOT/test/out" "$ROOT/test/run/mods"
"$JAVA/javac" --release 25 -proc:none -cp "$CP:$ROOT/out" -d "$ROOT/test/out" $(find "$ROOT/test/src" -name '*.java')
cp "$ROOT/dist/salad-waxed-eggs-0.1.0-beta.4+26.4.1.jar" "$ROOT/test/run/mods/"
"$JAVA/jar" cf "$ROOT/test/run/mods/wax-check.jar" -C "$ROOT/test/out" . -C "$ROOT/test/res" .
cd "$ROOT/test/run"
timeout 120 "$JAVA/java" -Djava.awt.headless=true -XX:ActiveProcessorCount=3 -Xmx1400m -cp "$CP" net.fabricmc.loader.impl.launch.knot.KnotServer > "$ROOT/test/run.log" 2>&1
