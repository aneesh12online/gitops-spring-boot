#!/usr/bin/env bash
# A YAML error in an environment folder
set -euo pipefail
cd "${CONFIG_DIR:-$(dirname "$0")/../../gitops-spring-boot-config}"
printf '  bad: [\\n' >> envs/dev/notify-service/kustomization.yaml
git commit -am "drill: broken-yaml" && git push lab HEAD:main
