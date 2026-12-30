#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
dest="${1:-work}"
if [[ -e "$dest" ]]; then
  echo "Choose a new output directory. $dest already exists." >&2
  exit 1
fi
mkdir -p "$dest"
zip="$dest/base.zip"
cat source.zip.part00 source.zip.part01 > "$zip"
echo "e9d96996073e7a9b8db1e6f7df76eb3c070134eb03efb9485fd1a8464e449831  $zip" | sha256sum -c -
unzip -q "$zip" -d "$dest"
a=src/android/app/src/main/java/org/yuzu/yuzu_emu/activities
cp maker/MakerThor.java maker/MakerMode.java "$dest/source/$a/"
cp maker/MakerModeTest.java MakerThor.patch "$dest/"
cp README.md "$dest/START-HERE.md"
