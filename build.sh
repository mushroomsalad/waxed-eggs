#!/bin/bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
DEPS="${WAX_DEPS:-$ROOT/deps}"
JAVA="${JAVA_HOME:?Set JAVA_HOME to your JDK 25}/bin"
CP="$DEPS/game.jar:$DEPS/lib/*:$(find "$DEPS/META-INF/libraries" -name '*.jar' | paste -sd:)"
mkdir -p "$ROOT/out" "$ROOT/dist"
"$JAVA/javac" --release 25 -proc:none -cp "$CP" -d "$ROOT/out" $(find "$ROOT/src" -name '*.java')
"$JAVA/jar" --create --file "$ROOT/dist/salad-waxed-eggs-0.1.0-beta.4+26.4.1.jar" --date=2026-12-30T00:00:00Z -C "$ROOT/out" . -C "$ROOT/res" .
sha256sum "$ROOT/dist/"*.jar
