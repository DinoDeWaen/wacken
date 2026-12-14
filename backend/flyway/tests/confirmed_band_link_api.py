"""Authenticated PostgREST contract for acknowledged per-band links."""
import base64
import concurrent.futures
import hashlib
import hmac
import json
import os
import time
import urllib.error
import urllib.request
import uuid

base = os.environ["WACKEN_RATING_API"]
secret = "rating-state-http-fixture-secret-never-use-outside-tests"
owner = "11111111-1111-1111-1111-111111111111"
outsider = "33333333-3333-3333-3333-333333333333"


def token(user):
    def encode(value):
        return base64.urlsafe_b64encode(json.dumps(value, separators=(",", ":")).encode()).rstrip(b"=")
    data = encode({"alg": "HS256", "typ": "JWT"}) + b"." + encode(
        {"role": "authenticated", "sub": user, "exp": int(time.time()) + 300})
    signature = hmac.new(secret.encode(), data, hashlib.sha256).digest()
    return (data + b"." + base64.urlsafe_b64encode(signature).rstrip(b"=")).decode()


def request(path, user=owner, payload=None, method=None):
    headers = {"Authorization": "Bearer " + token(user), "Content-Type": "application/json"}
    req = urllib.request.Request(base + path, headers=headers,
        data=json.dumps(payload).encode() if payload is not None else None, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            data = response.read()
            return response.status, json.loads(data) if data else None
    except urllib.error.HTTPError as error:
        return error.code, json.load(error)


payload = {"p_operation_id": str(uuid.uuid4()), "p_festival_id": "link-http-active",
    "p_source_band_name": "Imported HTTP", "p_uploaded_display_name": "Imported spelling",
    "p_target_band_name": "Canonical HTTP"}
for _ in range(60):
    status, body = request("/rpc/confirm_festival_band_link", payload=payload)
    if status == 200:
        break
    if status == 400 and body.get("code") == "22023":
        raise AssertionError((status, body))
    time.sleep(0.1)
else:
    raise AssertionError((status, body))
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    replays = list(pool.map(lambda _: request("/rpc/confirm_festival_band_link", payload=payload), range(4)))
assert all(reply == (200, body) for reply in replays), replays
assert body["status"] == "CONFIRMED" and body["target_band_name"] == "Canonical HTTP", body
status, lineup = request("/festival_lineup_entries?select=band_id,uploaded_display_name&festival_id=eq.link-http-active")
assert status == 200 and lineup == [{"band_id": "link-http-target", "uploaded_display_name": "Imported spelling"}], (status, lineup)
status, links = request("/confirmed_band_link_operations?select=operation_id,source_band_id,target_band_id&festival_id=eq.link-http-active")
assert status == 200 and len(links) == 1 and links[0]["target_band_id"] == "link-http-target", (status, links)
changed = dict(payload, p_uploaded_display_name="changed")
status, error = request("/rpc/confirm_festival_band_link", payload=changed)
assert status == 400 and error.get("code") == "22023", (status, error)
status, error = request("/rpc/confirm_festival_band_link", user=outsider, payload=dict(payload, p_operation_id=str(uuid.uuid4())))
assert status == 403, (status, error)
status, _ = request("/confirmed_band_link_operations?select=operation_id", user=outsider)
assert status == 200 and _ == [], (status, _)
print("Real PostgREST band-link API: authenticated atomic write, concurrent replay, durable receipt, payload mismatch and member isolation passed.")
