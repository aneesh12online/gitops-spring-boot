#!/usr/bin/env bash
# A namespace the AppProject does not allow
set -euo pipefail
cd "${CONFIG_DIR:-$(dirname "$0")/../../gitops-spring-boot-config}"
sed -i 's/namespace: parcel-dev/namespace: kube-system/' envs/dev/notify-service/kustomization.yaml
git commit -am "drill: wrong-namespace" && git push lab HEAD:main
