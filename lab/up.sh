#!/usr/bin/env bash
# Creates the lab: a kind cluster, a local registry, a Git server (Gitea)
# and Argo CD. Safe to read from top to bottom; each block is one step.
set -euo pipefail
cd "$(dirname "$0")"

ARGOCD_VERSION=${ARGOCD_VERSION:-v3.6.7}
ARGOCD_MANIFEST=${ARGOCD_MANIFEST:-https://raw.githubusercontent.com/argoproj/argo-cd/$ARGOCD_VERSION/manifests/install.yaml}
CONFIG_DIR=${CONFIG_DIR:-../../gitops-spring-boot-config}
KIND_CONFIG=${KIND_CONFIG:-kind.yaml}
GIT_PASSWORD=parcel-lab-pw1   # a lab password, never use it elsewhere

echo "1. Registry"
docker inspect kind-registry >/dev/null 2>&1 ||
  docker run -d --restart=always -p 127.0.0.1:5001:5000 --name kind-registry registry:2

echo "2. Cluster"
kind create cluster --config "$KIND_CONFIG" --wait 120s
docker network connect kind kind-registry 2>/dev/null || true
for node in $(kind get nodes --name gitops); do
  docker exec "$node" mkdir -p /etc/containerd/certs.d/localhost:5001
  echo '[host."http://kind-registry:5000"]' |
    docker exec -i "$node" cp /dev/stdin /etc/containerd/certs.d/localhost:5001/hosts.toml
done

echo "3. Git server"
docker run -d --name gitea --network kind -p 127.0.0.1:3000:3000 \
  -e GITEA__security__INSTALL_LOCK=true \
  -e GITEA__server__ROOT_URL=http://gitea:3000/ gitea/gitea:1.24
until curl -fs http://localhost:3000/api/healthz >/dev/null; do sleep 2; done
docker exec -u git gitea gitea admin user create --admin --username parcel \
  --password "$GIT_PASSWORD" --email parcel@example.org --must-change-password=false
curl -fsS -u "parcel:$GIT_PASSWORD" -H 'Content-Type: application/json' \
  -d '{"name":"parcel-config","private":false,"default_branch":"main"}' \
  http://localhost:3000/api/v1/user/repos >/dev/null
git -C "$CONFIG_DIR" remote remove lab 2>/dev/null || true
git -C "$CONFIG_DIR" remote add lab "http://parcel:$GIT_PASSWORD@localhost:3000/parcel/parcel-config.git"
git -C "$CONFIG_DIR" push lab HEAD:main

if [ -n "${AFTER_CLUSTER:-}" ]; then "$AFTER_CLUSTER"; fi

echo "4. Argo CD"
kubectl create namespace argocd
kubectl apply -n argocd --server-side --force-conflicts -f "$ARGOCD_MANIFEST"
kubectl -n argocd rollout status deploy/argocd-repo-server --timeout 300s
kubectl -n argocd rollout status deploy/argocd-server --timeout 300s

echo
echo "Done. Admin password:"
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath='{.data.password}' | base64 -d
echo
echo "Next: kubectl -n argocd port-forward svc/argocd-server 8443:443"
