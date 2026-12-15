#!/usr/bin/env bash
# DevConnect Lab 01 - API check script (equivalent to the Postman collection).
# Usage:  ./run-checks.sh        (app must be running; start with an EMPTY database)
# Output: PASS/FAIL per request on screen, full responses saved to check-results.txt

BASE="${BASE_URL:-http://localhost:8080}"
OUT="check-results.txt"
PASS=0; FAIL=0; LAST_BODY=""
: > "$OUT"

req() {   # req "name" expected_status METHOD path [json-body]
  local name="$1" expected="$2" method="$3" path="$4" body="$5" resp status
  if [ -n "$body" ]; then
    resp=$(curl -s -w '\n%{http_code}' -X "$method" "$BASE$path" -H 'Content-Type: application/json' -d "$body")
  else
    resp=$(curl -s -w '\n%{http_code}' -X "$method" "$BASE$path")
  fi
  status=$(echo "$resp" | tail -n1)
  LAST_BODY=$(echo "$resp" | sed '$d')
  if [ "$status" = "$expected" ]; then PASS=$((PASS+1)); echo "PASS  [$status] $name"
  else FAIL=$((FAIL+1)); echo "FAIL  [got $status, expected $expected] $name"; fi
  { echo "=== $name  ($method $path)  -> $status"; [ -n "$body" ] && echo "request: $body"; echo "$LAST_BODY"; echo; } >> "$OUT"
}

has() {   # has "description" "text that must appear in the last response"
  if echo "$LAST_BODY" | grep -qF -- "$2"; then PASS=$((PASS+1)); echo "PASS        $1"
  else FAIL=$((FAIL+1)); echo "FAIL        $1 (missing: $2)"; fi
}

idof() { echo "$LAST_BODY" | grep -o "\"$1\":[0-9]*" | head -1 | cut -d: -f2; }

dev() {  # dev name email phone extra-json-fields
  echo "{\"name\":\"$1\",\"email\":\"$2\",\"phoneNumber\":\"$3\",\"bio\":\"Backend dev\",\"city\":\"Bengaluru\",\"linkedInUrl\":\"https://linkedin.com/in/$4\",\"githubUrl\":\"https://github.com/$4\",\"yearsOfExperience\":3.5,\"skillIds\":[1,2]}"
}

echo "--- DEVELOPERS ---"
req "D1  create developer A" 201 POST /api/v1/developers "$(dev 'Asha Rao' asha@example.com 9000000001 asha-rao)"
DEV1=$(idof developerId)
req "D2  create developer B" 201 POST /api/v1/developers "$(dev 'Ravi Kumar' ravi@example.com 9000000002 ravi-kumar)"
DEV2=$(idof developerId)
req "D3  duplicate email -> conflict" 409 POST /api/v1/developers "$(dev 'Someone' asha@example.com 9000000099 someone)"
req "D4  list developers" 200 GET /api/v1/developers
req "D5  get developer by id" 200 GET /api/v1/developers/$DEV1
req "D6  unknown developer id" 404 GET /api/v1/developers/999999
req "D7  PUT full update" 200 PUT /api/v1/developers/$DEV1 \
 '{"name":"Asha Rao","email":"asha@example.com","phoneNumber":"9000000001","bio":"Full-stack dev (PUT)","city":"Mysuru","linkedInUrl":"https://linkedin.com/in/asha-rao","githubUrl":"https://github.com/asha-rao","yearsOfExperience":5.0,"skillIds":[1,3]}'
has "PUT changed the city" '"city":"Mysuru"'
req "D8  PATCH only bio" 200 PATCH /api/v1/developers/$DEV1 '{"bio":"Patched bio only"}'
has "PATCH changed the bio" '"bio":"Patched bio only"'
has "PATCH left city unchanged" '"city":"Mysuru"'
has "PATCH left email unchanged" '"email":"asha@example.com"'
has "PATCH left skills unchanged" '"name":"React"'
req "D9  PATCH skillIds [] clears skills" 200 PATCH /api/v1/developers/$DEV1 '{"skillIds":[]}'
has "skills now empty" '"skills":[]'
req "D10 PATCH restore skills" 200 PATCH /api/v1/developers/$DEV1 '{"skillIds":[1,2]}'
req "D11 PATCH email of another dev -> conflict" 409 PATCH /api/v1/developers/$DEV1 '{"email":"ravi@example.com"}'
req "D12 search matching skill (java)" 200 GET "/api/v1/developers/search?skill=java"
has "search result contains Asha" 'Asha Rao'
req "D13 search non-matching skill" 204 GET "/api/v1/developers/search?skill=Cobol"
req "D14 create with unknown skill id" 404 POST /api/v1/developers \
 '{"name":"Zed","email":"zed@example.com","phoneNumber":"9000000003","bio":"x","skillIds":[9999]}'

echo "--- PROJECTS ---"
req "P1  create project" 201 POST /api/v1/projects "{\"title\":\"DevConnect API\",\"description\":\"Lab project\",\"status\":\"OPEN\",\"ownerId\":$DEV1}"
PROJ=$(idof projectId)
req "P2  duplicate title same owner -> conflict" 409 POST /api/v1/projects "{\"title\":\"devconnect api\",\"description\":\"dup\",\"ownerId\":$DEV1}"
req "P3  unknown owner" 404 POST /api/v1/projects '{"title":"X","description":"Y","ownerId":999999}'
req "P4  list projects" 200 GET /api/v1/projects
req "P5  get project by id" 200 GET /api/v1/projects/$PROJ
req "P6  unknown project id" 404 GET /api/v1/projects/999999
req "P7  PUT full update" 200 PUT /api/v1/projects/$PROJ "{\"title\":\"DevConnect API v2\",\"description\":\"Replaced\",\"status\":\"IN_PROGRESS\",\"ownerId\":$DEV1}"
has "PUT changed the title" '"title":"DevConnect API v2"'
req "P8  PATCH only status" 200 PATCH /api/v1/projects/$PROJ '{"status":"COMPLETED"}'
has "PATCH changed the status" '"status":"COMPLETED"'
has "PATCH left title unchanged" '"title":"DevConnect API v2"'
has "PATCH left description unchanged" '"description":"Replaced"'
req "P9  PATCH change owner to developer B" 200 PATCH /api/v1/projects/$PROJ "{\"ownerId\":$DEV2}"
req "P10 search projects by matching skill" 200 GET "/api/v1/projects/search?skill=Java"
req "P11 search projects by non-matching skill" 204 GET "/api/v1/projects/search?skill=Cobol"
req "P12 projects by developer id (member after owner change)" 200 GET /api/v1/projects/developer/$DEV1
req "P13 projects by unknown developer" 404 GET /api/v1/projects/developer/999999

echo
echo "RESULT: $PASS passed, $FAIL failed.  Full responses: $OUT"
[ "$FAIL" -eq 0 ]
