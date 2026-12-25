#!/usr/bin/env bash
# An image tag that does not exist
set -euo pipefail
cd "${CONFIG_DIR:-$(dirname "$0")/../../gitops-spring-boot-config}"
./ci/set-tag.sh dev notify-service 9.9.9
git commit -am "drill: missing-tag" && git push lab HEAD:main
