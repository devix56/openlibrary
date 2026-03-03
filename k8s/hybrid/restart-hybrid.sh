NAMESPACE="openlibrary"

# 1. Restart Kafka
kafka_deployment="kafka"
echo "Rolling restart for Kafka Deployment: $kafka_deployment"
kubectl rollout restart deployment/$kafka_deployment -n $NAMESPACE

# 2. Restart dbs
echo "Restarting database StatefulSets in namespace '$NAMESPACE'..."
for db in "${db_statefulsets[@]}"; do
  echo "Rolling restart for StatefulSet: $db"
  kubectl rollout restart statefulset/$db -n $NAMESPACE
done

# 3. Restart services
service_deployments=("bookservice" "loanservice" "userservice" "openlib-core")
for app in "${service_deployments[@]}"; do
  echo "Rolling restart for Deployment: $app"
  kubectl rollout restart deployment/$app -n $NAMESPACE
done

echo "All restart commands issued. Kubernetes will recreate pods automatically."