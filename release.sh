#!/bin/sh
# Publishes the version in mod_info.json. The release goes up before main is pushed, because
# pushing the .version file to main is what tells players that there is an update.
set -e
cd "$(dirname "$0")"
REPO=kritzerenkrieg/nortia-officer-agency
export GH_TOKEN=$(gh auth token -u kritzerenkrieg)
VERSION=$(sed -n 's/.*"version":"\([^"]*\)".*/\1/p' mod_info.json)
grep -q '"noa_contactAfterDays":30,' data/config/settings.json || { echo "Set noa_contactAfterDays to 30 first (D1)." >&2; exit 1; }
[ "$(head -1 changelog.txt)" = "Version $VERSION" ] || { echo "Add Version $VERSION to the top of changelog.txt first." >&2; exit 1; }
[ "$(git branch --show-current)" = main ] || { echo "Switch to main first." >&2; exit 1; }
./build.sh test
[ -z "$(git status --porcelain)" ] || { echo "Commit your changes first (the build may have updated the jar)." >&2; exit 1; }
OUT=$(mktemp -d); trap 'rm -rf "$OUT"' EXIT
git archive --format=zip --prefix="Nortia Officer Agency/" -o "$OUT/NortiaOfficerAgency.zip" HEAD
awk '/^Version /{n++} n==1 && !/^Version /' changelog.txt > "$OUT/notes.txt"
git tag "v$VERSION"
git push origin "v$VERSION"
gh release create "v$VERSION" "$OUT/NortiaOfficerAgency.zip" --repo "$REPO" --title "v$VERSION" --notes-file "$OUT/notes.txt"
git push origin main
