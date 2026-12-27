#!/bin/sh
# Builds the jar with the game's own JDK. "./build.sh test" also runs the checks.
set -e
cd "$(dirname "$0")"
GAME=../..
JDK="$GAME/jre_linux/bin"
CHATTER=$(ls -d ../Combat*Chatter*/jars/CombatChatter.jar 2>/dev/null | tail -1)
[ -n "$CHATTER" ] || { echo "Combat Chatter must be installed to compile (not to play)." >&2; exit 1; }
LUNALIB=$(ls -d ../LunaLib*/jars/LunaLib.jar 2>/dev/null | tail -1)
[ -n "$LUNALIB" ] || { echo "LunaLib must be installed to compile (not to play)." >&2; exit 1; }
CP="$GAME/starfarer.api.jar:$GAME/lwjgl.jar:$GAME/lwjgl_util.jar:$GAME/log4j-1.2.9.jar:$GAME/json.jar:$CHATTER:$LUNALIB"
OUT=$(mktemp -d); trap 'rm -rf "$OUT"' EXIT
mkdir -p jars "$OUT/main" "$OUT/test"
"$JDK/javac" -Xlint:all,-classfile,-options --release 17 -encoding UTF-8 -cp "$CP" -d "$OUT/main" $(find src -name '*.java')
"$JDK/jar" --create --date=2026-01-01T00:00:00Z --file jars/NortiaOfficerAgency.jar -C "$OUT/main" .
echo "Built jars/NortiaOfficerAgency.jar"
if [ "$1" = test ]; then
	"$JDK/javac" --release 17 -cp "$OUT/main" -d "$OUT/test" $(find test -name '*.java')
	"$JDK/java" -cp "$OUT/main:$OUT/test" noa.OrderTest
	python3 -I test/check_data.py
fi
