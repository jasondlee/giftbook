#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

output_dir="distribution/store_screenshots"
./gradlew :composeApp:generateStoreScreenshots -PgenerateStoreScreenshots=true --rerun-tasks

if [[ ! -d "$output_dir" ]]; then
    echo "No screenshots produced. Add a @Preview annotated with @StoreScreenshot first."
    exit 1
fi

count=$(find "$output_dir" -type f -name '*.png' | wc -l | tr -d ' ')
if [[ "$count" == "0" ]]; then
    echo "No screenshots produced. Add a @Preview annotated with @StoreScreenshot first."
    exit 1
fi

echo "Generated $count screenshot(s) under $output_dir/"
