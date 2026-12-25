#!/usr/bin/env bash
# Packages a clean Lumen release archive (dist/lumen-<VERSION>.zip) with top-level lumen/ directory
# compatible with downstream consumers (e.g. PIT's tools/update-lumen.sh).
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
ver="$(grep '^LUMEN_VERSION=' "$root/gradle.properties" | cut -d= -f2)"
out_dir="$root/dist"
mkdir -p "$out_dir"
out_zip="$out_dir/lumen-${ver}.zip"
rm -f "$out_zip"

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
stage="$tmp/lumen"
mkdir -p "$stage"

for item in \
  README.md CHANGELOG.md gradle.properties build.gradle.kts settings.gradle.kts \
  gradlew gradlew.bat gradle licenses tokens tools \
  lumen-tokens lumen-theme-compose lumen-theme-views lumen-money lumen-web catalog; do
  if [ -e "$root/$item" ]; then
    cp -R "$root/$item" "$stage/$item"
  fi
done

find "$stage" -type d \( -name build -o -name .gradle -o -name __pycache__ \) -prune -exec rm -rf {} +
(cd "$tmp" && zip -qr "$out_zip" lumen)
echo "Packaged $out_zip ($(du -h "$out_zip" | cut -f1))"
