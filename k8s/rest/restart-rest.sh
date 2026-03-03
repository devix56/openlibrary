#!/bin/bash

NAMESPACE="openlibrary"

# Database StatefulSets
db_statefulsets=("bookdb" "loandb" "userdb")

echo "Restarting database StatefulSets in namespace '$NAMESPACE'..."
for db in "${db_statefulsets[@]}"; do
  echo "Rolling restart for StatefulSet: $db"
  kubectl rollout restart statefulset/$db -n $NAMESPACE
done

# All deployments
service_deployments=("bookservice" "loanservice" "userservice" "openlib-core")
for app in "${service_deployments[@]}"; do
  echo "Rolling restart for Deployment: $app"
  kubectl rollout restart deployment/$app -n $NAMESPACE
done

echo "All restart commands issued. Kubernetes will recreate pods automatically."