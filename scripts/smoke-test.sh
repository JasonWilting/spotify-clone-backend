#!/usr/bin/env bash
set -euo pipefail
base_url=${1:-http://127.0.0.1:18080}
cookies=$(mktemp)
trap 'rm -f "$cookies"' EXIT
email="ci-$(date +%s)-${RANDOM}@example.com"

curl --fail --silent --show-error "$base_url/actuator/health" | jq -e '.status == "UP"' > /dev/null
curl --fail --silent --show-error -c "$cookies" \
  -H 'Content-Type: application/json' \
  --data "{\"username\":\"CI listener\",\"email\":\"$email\",\"password\":\"CiPassword123\"}" \
  "$base_url/api/auth/register" | jq -e --arg email "$email" '.email == $email' > /dev/null
playlist=$(curl --fail --silent --show-error -b "$cookies" \
  -H 'Content-Type: application/json' --data '{"name":"CI SQL Server playlist"}' \
  "$base_url/api/playlists")
playlist_id=$(printf '%s' "$playlist" | jq -er '.id')

# A fresh login must still see the stored playlist.
curl --fail --silent --show-error -b "$cookies" -X POST "$base_url/api/auth/logout" > /dev/null
curl --fail --silent --show-error -c "$cookies" \
  -H 'Content-Type: application/json' \
  --data "{\"email\":\"$email\",\"password\":\"CiPassword123\"}" \
  "$base_url/api/auth/login" > /dev/null
curl --fail --silent --show-error -b "$cookies" "$base_url/api/playlists" \
  | jq -e --argjson id "$playlist_id" 'any(.[]; .id == $id and .name == "CI SQL Server playlist")' > /dev/null
echo 'SQL Server API smoke test passed.'
