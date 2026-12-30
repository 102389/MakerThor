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

# CMake also copies these files, but Kotlin can run before CMake on clean builds.
# Use the ARM64 archive and SHA-512 pinned in this source tree.
read -r repo version digest < <(python3 - "$dest/source/cpmfile.json" <<'PY'
import json, sys
with open(sys.argv[1]) as f:
    sdl = json.load(f)["sdl3-ci"]
print(sdl["repo"], sdl["version"], sdl["hashes"]["android-aarch64"])
PY
)
archive="SDL3-android-aarch64-$version.tar.zst"
curl --fail --location --silent --show-error --retry 3 \
  "https://github.com/$repo/releases/download/$version/$archive" -o "$dest/$archive"
echo "$digest  $dest/$archive" | sha512sum -c -
sdl="$dest/source/externals/generated/sdl"
mkdir -p "$sdl"
tar --zstd -xf "$dest/$archive" -C "$sdl" ./java
for cls in SDL SDLAudioManager; do
  test -s "$sdl/java/org/libsdl/app/$cls.java" || { echo "Missing $cls.java" >&2; exit 1; }
done
