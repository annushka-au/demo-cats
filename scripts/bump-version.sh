#!/usr/bin/env bash
# Bumps the demo's version number.
#
# Usage: ./scripts/bump-version.sh [major|minor|patch]
# Defaults to "patch" if no argument is given.
#
# Updates two files to the same value:
#   - VERSION                                     (repo root, human-readable source of truth)
#   - backend/src/main/resources/version.txt       (packaged into the jar, read at runtime
#                                                    and shown in the footer of every page)
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION_FILE="$ROOT_DIR/VERSION"
RESOURCE_FILE="$ROOT_DIR/backend/src/main/resources/version.txt"

PART="${1:-patch}"

if [[ ! -f "$VERSION_FILE" ]]; then
  echo "1.0.0" > "$VERSION_FILE"
fi

current="$(cat "$VERSION_FILE")"
IFS='.' read -r major minor patch <<< "$current"

case "$PART" in
  major) major=$((major + 1)); minor=0; patch=0 ;;
  minor) minor=$((minor + 1)); patch=0 ;;
  patch) patch=$((patch + 1)) ;;
  *)
    echo "Usage: $0 [major|minor|patch]" >&2
    exit 1
    ;;
esac

new_version="$major.$minor.$patch"
echo "$new_version" > "$VERSION_FILE"
echo "$new_version" > "$RESOURCE_FILE"

echo "Bumped version: $current -> $new_version"
echo "Rebuild the backend image for the new version to take effect: docker compose up --build -d backend"
