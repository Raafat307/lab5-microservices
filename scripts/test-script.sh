#!/usr/bin/env bash

set -e

variant=${1:-${VARIANT}}
deployment=${2:-${DEPLOYMENT_NAME}}
namespace=${3:-${NAMESPACE}}
keycloak_url=${KEYCLOAK_URL:-http://localhost:8090}
client_id=${CLIENT_ID:-rsoi-client}
client_secret=${CLIENT_SECRET:-}
username=${TEST_USERNAME:-testuser}
password=${TEST_PASSWORD:-password}

[[ -z $namespace ]] && namespace="default"

path=$(dirname "$0")

timed() {
  end=$(date +%s)
  dt=$(($end - $1))
  dd=$(($dt / 86400))
  dt2=$(($dt - 86400 * $dd))
  dh=$(($dt2 / 3600))
  dt3=$(($dt2 - 3600 * $dh))
  dm=$(($dt3 / 60))
  ds=$(($dt3 - 60 * $dm))
  LC_NUMERIC=C printf "\nTotal runtime: %02d min %02d seconds\n" "$dm" "$ds"
}

get_token() {
  echo "=== Getting access token from Keycloak ==="
  TOKEN_RESPONSE=$(curl -s -X POST "${keycloak_url}/realms/rsoi-lab5/protocol/openid-connect/token" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "client_id=${client_id}" \
    -d "client_secret=${client_secret}" \
    -d "username=${username}" \
    -d "password=${password}" \
    -d "grant_type=password" \
    -d "scope=openid profile email")

  ACCESS_TOKEN=$(echo "$TOKEN_RESPONSE" | jq -r '.access_token')

  if [[ -z "$ACCESS_TOKEN" || "$ACCESS_TOKEN" == "null" ]]; then
    echo "❌ Failed to obtain token. Response: $TOKEN_RESPONSE" >&2
    exit 1
  fi
  echo "✅ Token obtained successfully."
}

success() {
  newman run \
    --delay-request=100 \
    --folder=success \
    --env-var "access_token=${ACCESS_TOKEN}" \
    --export-environment "$variant"/postman/environment.json \
    --environment "$variant"/postman/environment.json \
    "$variant"/postman/collection.json
}

step() {
  local step=$1

  # تحديد الإجراء: إيقاف للخطوات الفردية (1، 3)، تشغيل للزوجية (2، 4)
  if [[ $((step % 2)) -eq 0 ]]; then
    action="start"
    printf "=== Step %d: starting %s ===\n" "$step" "$deployment"
    docker compose start "$deployment" || true
    # انتظار الخدمة لتصبح جاهزة
    sleep 15
  else
    action="stop"
    printf "=== Step %d: stopping %s ===\n" "$step" "$deployment"
    docker compose stop "$deployment" || true
    sleep 2
  fi

  newman run \
    --delay-request=100 \
    --folder=step"$step" \
    --env-var "access_token=${ACCESS_TOKEN}" \
    --export-environment "$variant"/postman/environment.json \
    --environment "$variant"/postman/environment.json \
    "$variant"/postman/collection.json

  printf "=== Step %d completed ===\n" "$step"
}

start=$(date +%s)
trap 'timed $start' EXIT

printf "=== Start test scenario ===\n"

get_token
success
step 1
step 2
step 3
step 4