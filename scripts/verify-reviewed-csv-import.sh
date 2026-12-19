#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/test-container-images.sh"
prepare_test_images
TEST_DB="wacken-reviewed-csv-$$"
TEST_API="$TEST_DB-api"
cleanup() {
  docker rm -f "$TEST_API" "$TEST_DB" >/dev/null 2>&1 || true
  docker network rm "$TEST_DB" >/dev/null 2>&1 || true
}
trap cleanup EXIT
docker network create "$TEST_DB" >/dev/null
docker run -d --name "$TEST_DB" --network "$TEST_DB" -e POSTGRES_PASSWORD=csv-local-only "$WACKEN_TEST_DB_IMAGE" >/dev/null
for attempt in {1..60}; do
  if docker exec "$TEST_DB" pg_isready -h 127.0.0.1 -U postgres >/dev/null 2>&1; then break; fi
  if [[ "$attempt" == 60 ]]; then docker logs "$TEST_DB"; exit 1; fi
  sleep 1
done
docker cp "$ROOT_DIR/backend/flyway/sql" "$TEST_DB:/tmp/wacken-migrations"
docker cp "$ROOT_DIR/backend/flyway/tests/local_auth.sql" "$TEST_DB:/tmp/local_auth.sql"
docker cp "$ROOT_DIR/backend/flyway/tests/reviewed_csv_import.sql" "$TEST_DB:/tmp/reviewed_csv_import.sql"
docker exec "$TEST_DB" bash -c 'set -e; for migration in /tmp/wacken-migrations/V*.sql; do psql -X -v ON_ERROR_STOP=1 -U postgres -f "$migration" >/dev/null; done; psql -X -v ON_ERROR_STOP=1 -U supabase_admin -d postgres -f /tmp/local_auth.sql >/dev/null; psql -X -v ON_ERROR_STOP=1 -U postgres -f /tmp/reviewed_csv_import.sql'
docker exec "$TEST_DB" psql -X -v ON_ERROR_STOP=1 -U postgres -c \
  "INSERT INTO auth.users(id,email) VALUES ('11111111-1111-1111-1111-111111111111','csv-member@example.invalid');" >/dev/null
TEST_SECRET="local-reviewed-csv-integration-secret-never-use-outside-tests"
docker run -d --name "$TEST_API" --network "$TEST_DB" -p 127.0.0.1::3000 \
  -e "PGRST_DB_URI=postgres://postgres:csv-local-only@$TEST_DB:5432/postgres" \
  -e PGRST_DB_SCHEMAS=public -e PGRST_DB_ANON_ROLE=anon -e "PGRST_JWT_SECRET=$TEST_SECRET" \
  "$WACKEN_TEST_API_IMAGE" >/dev/null
TEST_PORT="$(docker port "$TEST_API" 3000/tcp | cut -d: -f2)"
export WACKEN_REVIEWED_CSV_API="http://127.0.0.1:$TEST_PORT"
for attempt in {1..30}; do
  if curl -fsS "$WACKEN_REVIEWED_CSV_API/" >/dev/null 2>&1; then break; fi
  if [[ "$attempt" == 30 ]]; then docker logs "$TEST_API"; exit 1; fi
  sleep 1
done
export WACKEN_REVIEWED_CSV_TOKEN="$(python3 -c 'import base64,hashlib,hmac,json,sys,time; enc=lambda x:base64.urlsafe_b64encode(json.dumps(x,separators=(",",":")).encode()).rstrip(b"="); p=enc({"alg":"HS256","typ":"JWT"})+b"."+enc({"role":"authenticated","sub":"11111111-1111-1111-1111-111111111111","exp":int(time.time())+3600}); print((p+b"."+base64.urlsafe_b64encode(hmac.new(sys.argv[1].encode(),p,hashlib.sha256).digest()).rstrip(b"=")).decode())' "$TEST_SECRET")"
cd "$ROOT_DIR"
./gradlew :app:testDebugUnitTest --tests be.wacken.planner.ReviewedCsvPostgrestIntegrationTest --no-daemon
python3 -c 'import sys,xml.etree.ElementTree as ET; s=ET.parse(sys.argv[1]).getroot(); assert s.get("tests")=="1" and all(s.get(k,"0")=="0" for k in ("failures","errors","skipped")),s.attrib' \
  app/build/test-results/testDebugUnitTest/TEST-be.wacken.planner.ReviewedCsvPostgrestIntegrationTest.xml
echo 'Reviewed CSV import PostgreSQL/PostgREST gate passed.'
