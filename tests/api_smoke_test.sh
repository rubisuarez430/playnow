#!/usr/bin/env bash
# =============================================================
# PlayNow - API integration test against a running server with the sample data.
#   BASE_URL=http://localhost:8082 ./tests/api_smoke_test.sh
# Requires curl and jq. Exits with an error at the first failed check.
# =============================================================
set -u
BASE_URL="${BASE_URL:-http://localhost:8082}"
PASS=0
FAIL=0

check() {  # check "<description>" <expected> <actual>
  if [ "$2" == "$3" ]; then
    PASS=$((PASS + 1)); printf '  \033[32mOK\033[0m   %s\n' "$1"
  else
    FAIL=$((FAIL + 1)); printf '  \033[31mFAIL\033[0m %s (expected %s, got %s)\n' "$1" "$2" "$3"
  fi
}

# request METHOD PATH [TOKEN] [JSON] -> prints the status code; body in /tmp/body.json
request() {
  local args=(-s -o /tmp/body.json -w '%{http_code}' -X "$1" "$BASE_URL$2")
  [ -n "${3:-}" ] && args+=(-H "Authorization: Bearer $3")
  [ -n "${4:-}" ] && args+=(-H 'Content-Type: application/json' -d "$4")
  curl "${args[@]}"
}

login() {
  curl -s -X POST "$BASE_URL/api/auth/login" -H 'Content-Type: application/json' \
       -d "{\"email\":\"$1\",\"password\":\"123456\"}" | jq -r '.token'
}

echo "PlayNow API test on $BASE_URL"

echo "-- System"
check "health is UP" 200 "$(request GET /api/health)"
check "database is UP" UP "$(jq -r .database /tmp/body.json)"
check "public stats" 200 "$(request GET /api/stats)"
check "security header nosniff" nosniff "$(curl -s -D - -o /dev/null "$BASE_URL/api/health" | tr -d '\r' | awk -F': ' 'tolower($1)=="x-content-type-options"{print $2}')"
check "API documentation page" 200 "$(curl -s -o /dev/null -w '%{http_code}' "$BASE_URL/docs/")"

echo "-- Authentication"
check "wrong password is 401" 401 "$(request POST /api/auth/login '' '{"email":"camila.vargas@correo.com","password":"bad"}')"
check "blocked user is 403" 403 "$(request POST /api/auth/login '' '{"email":"valentina.ortiz@correo.com","password":"123456"}')"
CLIENT=$(login andres.rojas@correo.com)
OTHER=$(login camila.vargas@correo.com)
ADMIN=$(login laura.mendoza@correo.com)
check "client token received" true "$([ ${#CLIENT} -gt 40 ] && echo true || echo false)"
check "me with token" 200 "$(request GET /api/auth/me "$CLIENT")"
check "me without token is 401" 401 "$(request GET /api/auth/me)"
check "tampered token is 401" 401 "$(request GET /api/auth/me "${CLIENT%?}x")"

echo "-- Access control"
check "public auction list" 200 "$(request GET /api/auctions)"
check "user list for a client is 403" 403 "$(request GET /api/users "$CLIENT")"
check "user list for the admin" 200 "$(request GET /api/users "$ADMIN")"
check "audit for a client is 403" 403 "$(request GET /api/audit "$CLIENT")"
check "audit without token is 401" 401 "$(request GET /api/audit)"
check "notifications of another user are 403" 403 "$(request GET /api/users/3/notifications "$CLIENT")"
check "own notifications" 200 "$(request GET /api/users/2/notifications "$CLIENT")"
check "client cannot block users" 403 "$(request PATCH /api/users/3/block "$CLIENT")"
check "bid without token is 401" 401 "$(request POST /api/auctions/1/bids '' '{"amount":999999}')"

echo "-- Business rules"
# An open auction where user 3 is neither the seller nor the highest bidder
AID=""
for id in $(curl -s "$BASE_URL/api/auctions" | jq -r '.[] | select(.open and .product.seller.userId != 3) | .auctionId'); do
  if [ "$(curl -s "$BASE_URL/api/auctions/$id/bids" | jq -r '.[0].user.userId // 0')" != "3" ]; then AID=$id; break; fi
done
MIN=$(curl -s "$BASE_URL/api/auctions/$AID" | jq -r .minimumBid)
check "bid below the minimum is 400" 400 "$(request POST /api/auctions/$AID/bids "$OTHER" "{\"amount\":1000}")"
check "valid bid is 201" 201 "$(request POST /api/auctions/$AID/bids "$OTHER" "{\"amount\":$MIN}")"
check "bid recorded for the token user" 3 "$(jq -r .user.userId /tmp/body.json)"
check "same user cannot outbid themselves" 400 "$(request POST /api/auctions/$AID/bids "$OTHER" "{\"amount\":99999999}")"

echo "-- Products and images"
check "publish product" 201 "$(request POST /api/products "$CLIENT" '{"name":"Guitarra acustica","description":"Guitarra con estuche incluido.","startingPrice":450000,"category":"art"}')"
PID=$(jq -r .productId /tmp/body.json)
check "seller is the token user" 2 "$(jq -r .seller.userId /tmp/body.json)"
check "another client cannot edit it" 403 "$(request PUT /api/products/$PID "$OTHER" '{"name":"Otro nombre","description":"Descripción cambiada.","startingPrice":450000}')"
printf '\x89PNG\r\n\x1a\n\0\0\0\rIHDR' > /tmp/test.png
check "upload PNG image" 200 "$(curl -s -o /tmp/body.json -w '%{http_code}' -H "Authorization: Bearer $CLIENT" -F image=@/tmp/test.png "$BASE_URL/api/products/$PID/image")"
check "image is public" 200 "$(curl -s -o /dev/null -w '%{http_code}' "$BASE_URL/api/products/$PID/image")"
echo 'not an image' > /tmp/fake.jpg
check "fake image is rejected" 400 "$(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $CLIENT" -F image=@/tmp/fake.jpg "$BASE_URL/api/products/$PID/image")"
check "logical delete" 204 "$(request DELETE /api/products/$PID "$CLIENT")"
check "deleted product is hidden" 404 "$(request GET /api/products/$PID)"
check "pagination header" 1 "$(curl -s "$BASE_URL/api/products?page=0&size=1" | jq length)"

echo "-- Administrator"
check "auction summary view" 200 "$(request GET /api/admin/auction-summary "$ADMIN")"
check "audit records the app user" 3 "$(curl -s -H "Authorization: Bearer $ADMIN" "$BASE_URL/api/audit?table=bids&limit=1" | jq -r '.[0].appUserId')"

echo "-- Login protection"
for i in 1 2 3 4 5; do request POST /api/auth/login '' '{"email":"diego.castro@correo.com","password":"bad"}' > /dev/null; done
check "6th attempt is locked (429)" 429 "$(request POST /api/auth/login '' '{"email":"diego.castro@correo.com","password":"123456"}')"

echo
echo "Passed: $PASS  Failed: $FAIL"
[ "$FAIL" -eq 0 ]
