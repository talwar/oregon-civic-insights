#!/usr/bin/env bash
# ============================================================
# Deploy Oregon Civic Insights to OpenShift / Kubernetes.
# INTENTIONALLY VULNERABLE — DEMO USE ONLY.
# ============================================================
# Prereq: you are logged in (`oc login ...`) and have updated the
# image references in the 10/20/30 manifests to your registry.
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Applying namespace..."
oc apply -f "${DIR}/00-namespace.yaml"

echo "Applying java-records-api..."
oc apply -f "${DIR}/10-java-records-api.yaml"

echo "Applying python-insights-api..."
oc apply -f "${DIR}/20-python-insights-api.yaml"

echo "Applying node-reporting-service..."
oc apply -f "${DIR}/30-node-reporting-service.yaml"

echo ""
echo "Done. Check rollout status:"
echo "  oc get pods -n civic-insights"
echo "  oc get routes -n civic-insights"
