#!/usr/bin/env bash
# Sealed Secrets and SOPS encrypt with keys that exist only in your lab, so
# the encrypted files in the config repo must be made again for you.
# Needs: kubectl, kubeseal, sops, age-keygen. Run after the Sealed Secrets
# controller is installed.
set -euo pipefail
CONFIG_DIR=$(cd "${CONFIG_DIR:-$(dirname "$0")/../../gitops-spring-boot-config}" && pwd)
KEY=${AGE_KEY:-$HOME/.config/sops/age/parcel-lab.txt}

for env in dev staging prod; do
  kubectl create secret generic parcel-db -n "parcel-$env" \
    --from-literal=username=parcel --from-literal=password="lab-only-$env" \
    --dry-run=client -o yaml |
    kubeseal --controller-namespace kube-system --format yaml \
      > "$CONFIG_DIR/envs/$env/postgres/parcel-db-sealed.yaml"
  list="$CONFIG_DIR/envs/$env/postgres/kustomization.yaml"
  grep -q parcel-db-sealed "$list" || sed -i '/^resources:/a\  - parcel-db-sealed.yaml' "$list"
done

mkdir -p "$(dirname "$KEY")"
[ -f "$KEY" ] || age-keygen -o "$KEY"
public=$(age-keygen -y "$KEY")
sed -i -E "s/(age: ).*/\1$public/" "$CONFIG_DIR/.sops.yaml"
kubectl create secret generic parcel-db --from-literal=username=parcel \
  --from-literal=password=lab-only-flux --dry-run=client -o yaml \
  > "$CONFIG_DIR/flux/postgres/parcel-db.enc.yaml"
(cd "$CONFIG_DIR" && sops encrypt -i flux/postgres/parcel-db.enc.yaml)

git -C "$CONFIG_DIR" add -A
git -C "$CONFIG_DIR" commit -m "Encrypt secrets for this lab"
git -C "$CONFIG_DIR" push lab HEAD:main
echo "For Flux: kubectl -n flux-system create secret generic sops-age --from-file=age.agekey=$KEY"
