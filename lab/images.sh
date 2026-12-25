#!/usr/bin/env bash
# Builds the two services and pushes them to the lab registry.
# Usage: lab/images.sh [tag]
set -euo pipefail
cd "$(dirname "$0")/.."
TAG=${1:-1.0.0}
mvn -B -q package -DskipTests
for app in parcel-api notify-service; do
  docker build --build-arg APP="$app" -t "localhost:5001/$app:$TAG" .
  docker push "localhost:5001/$app:$TAG"
done
