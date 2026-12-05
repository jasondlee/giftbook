#!/usr/bin/env bash
set -euo pipefail

project_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
version_file="$project_dir/iosApp/Configuration/Config.xcconfig"
current_version="$(sed -n 's/^APP_VERSION_NAME=//p' "$version_file")"
current_code="$(sed -n 's/^APP_VERSION_CODE=//p' "$version_file")"

if [[ -n "${1:-}" ]]; then
    next_version="$1"
    if [[ ! "$next_version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        echo "Version must use three numeric parts, for example 1.2.3." >&2
        exit 2
    fi
else
    IFS='.' read -r major minor patch <<< "$current_version"
    patch="${patch:-0}"
    next_version="${major}.${minor}.$((patch + 1))"
fi

next_code=$((current_code + 1))
temp_file="$(mktemp)"
awk -F= -v version="$next_version" -v code="$next_code" '
    $1 == "APP_VERSION_NAME" { print $1 "=" version; next }
    $1 == "APP_VERSION_CODE" { print $1 "=" code; next }
    { print }
' "$version_file" > "$temp_file"
mv "$temp_file" "$version_file"

echo "Updated APP_VERSION_NAME=$next_version APP_VERSION_CODE=$next_code"
