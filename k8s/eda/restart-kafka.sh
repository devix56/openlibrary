#!/bin/bash

NAMESPACE="openlibrary"

kafka_deployment="kafka"
echo "Rolling restart for Kafka Deployment: $kafka_deployment"
kubectl rollout restart deployment/$kafka_deployment -n $NAMESPACE