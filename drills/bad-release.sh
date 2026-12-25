#!/usr/bin/env bash
# A release that fails one request in two (canary drill)
set -euo pipefail
cd "${CONFIG_DIR:-$(dirname "$0")/../../gitops-spring-boot-config}"
sed -i '/PARCEL_FAULTS_ERRORRATE/{n;s/"0"/"0.5"/;}' rollouts/rollout.yaml
git commit -am "drill: bad-release" && git push lab HEAD:main
