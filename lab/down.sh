#!/usr/bin/env bash
set -u
kind delete cluster --name gitops
docker rm -f gitea kind-registry
