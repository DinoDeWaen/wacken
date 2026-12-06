"""Current v2 HTTP/concurrency contracts for the disposable upgraded database."""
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


def token(user):
    def encode(value):
        return base64.urlsafe_b64encode(json.dumps(value, separators=(",", ":")).encode()).rstrip(b"=")
    data = encode({"alg": "HS256", "typ": "JWT"}) + b"." + encode(
        {"role": "authenticated", "sub": user, "exp": int(time.time()) + 300})
    return (data + b"." + base64.urlsafe_b64encode(hmac.new(secret.encode(), data, hashlib.sha256).digest()).rstrip(b"=")).decode()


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


friend="22222222-2222-2222-2222-222222222222"
outsider="33333333-3333-3333-3333-333333333333"
group="00000000-0000-0000-0000-000000000001"
band="review-http-band"
equal="review-http-equal"
def rpc(name,payload=None,user=owner):
    return request("/rpc/"+name,user,{} if payload is None else payload)
def opinions(user=owner):
    status,rows=rpc("read_band_opinions_v2",user=user)
    assert status==200,(status,rows)
    return {r["band_id"]:r for r in rows}
def proposals(user=owner):
    status,rows=rpc("list_band_opinion_proposals_v2",user=user)
    assert status==200,(status,rows)
    return rows
def edit(value,revision,target=band):
    return {"p_operation_id":str(uuid.uuid4()),"p_band_id":target,"p_rating":value,
        "p_expected_revision":revision,"p_recorded_at":"2026-12-05T20:00:00Z"}
def item(row):
    return {"proposal_id":row["proposal_id"],"expected_opinion_revision":row["expected_opinion_revision"],
        "assessment_revision":row["assessment_revision"],"decision":"ACCEPT"}
def observe(case, **metrics):
    def encoded(value):
        return str(value).lower() if isinstance(value, bool) else str(value)
    print("WACKEN_BDD|"+case+"|"+"|".join(key+"="+encoded(value) for key,value in metrics.items()))
# Poll a no-effect validation failure until the notified schema is available.
for attempt in range(60):
    status,body=rpc("decide_band_opinion_proposals_v2",{"p_operation_id":str(uuid.uuid4()),"p_items":[]})
    if status==400 and body.get("code")=="22023":break
    time.sleep(0.1)
else:raise AssertionError((status,body))
first=edit(3,-1)
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    replies=list(pool.map(lambda _:rpc("set_band_opinion_v2",first),range(4)))
assert all(status==200 and body==replies[0][1] for status,body in replies),replies
assert opinions()[band]["rating"]==3 and opinions()[band]["revision"]==0
assert opinions()[band]["source_kind"]=="DIRECT" and opinions()[band]["source_festival_id"] is None
assert rpc("set_band_opinion_v2",edit(3,0))[1]["applied_revision"]==1
assert rpc("set_band_opinion_v2",first)==replies[0] and opinions()[band]["revision"]==1
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    jobs=[pool.submit(rpc,"set_band_opinion_v2",edit(v,1)) for v in (2,4)]
    race=[job.result() for job in jobs]
assert sorted(body["status"] for status,body in race if status==200)==["APPLIED","CONFLICT"],race
assert rpc("set_band_opinion_v2",edit(3,2))[1]["status"]=="APPLIED"
assert rpc("set_band_opinion_v2",edit(4,-1,equal))[1]["status"]=="APPLIED"
status,created=rpc("create_festival_from_bands",{"p_request_id":str(uuid.uuid4()),"p_group_id":group,
    "p_festival_id":"review-http-active","p_festival_name":"HTTP Review","p_band_names":["Review HTTP Band","Review HTTP Equal"]})
assert status==200 and {r["band_name"]:r["rating"] for r in created["planning_ratings"]}=={"Review HTTP Band":3,"Review HTTP Equal":4},(status,created)
status,body=request("/festival_planning_ratings?festival_id=eq.review-http-active&band_id=eq."+band+"&user_id=eq."+owner,payload={"rating":5},method="PATCH")
assert status in (200,204),(status,body)
for target,value,user in [(band,4,owner),(equal,5,owner),(band,2,friend)]:
    assert rpc("save_festival_after_rating",{"p_operation_id":str(uuid.uuid4()),"p_festival_id":"review-http-active",
        "p_band_id":target,"p_rating":value,"p_recorded_at":"2026-12-05T20:01:00Z"},user)[0]==200
with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
    archives=list(pool.map(lambda _:rpc("archive_festival_v2",{"p_festival_id":"review-http-active"}),range(3)))
assert all(status==200 and body==archives[0][1] for status,body in archives),archives
assert archives[0][1]["initialization_count"]==1 and archives[0][1]["proposal_count"]==2,archives
assert opinions()[band]["rating"]==3 and opinions(friend)[band]["rating"]==2 and proposals(friend)==[]
status,old=rpc("archive_festival",{"p_festival_id":"review-http-active"})
assert status>=400 and "Update the app" in old["message"],(status,old)
reviewed=proposals();assert len(reviewed)==2,reviewed
pending_before=proposals()
archive_retry=rpc("archive_festival_v2",{"p_festival_id":"review-http-active"})
observe("archive_retry",same_receipt=archive_retry==archives[0],same_pending=proposals()==pending_before,copies=len(archives))
payload={"p_operation_id":str(uuid.uuid4()),"p_items":[item(row) for row in reviewed]}
assert rpc("set_band_opinion_v2",edit(1,opinions()[band]["revision"]))[1]["status"]=="APPLIED"
with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
    decisions=list(pool.map(lambda _:rpc("decide_band_opinion_proposals_v2",payload),range(3)))
assert all(status==200 and body==decisions[0][1] for status,body in decisions),decisions
assert sorted(r["status"] for r in decisions[0][1]["results"])==["APPLIED","CONFLICT"],decisions
assert opinions()[band]["rating"]==1 and opinions()[equal]["rating"]==5
observe("bulk_retry",applied=sum(r["status"]=="APPLIED" for r in decisions[0][1]["results"]),
    conflicts=sum(r["status"]=="CONFLICT" for r in decisions[0][1]["results"]),same_receipt=all(reply==decisions[0] for reply in decisions))
before=opinions()
assert rpc("decide_band_opinion_proposals_v2",dict(payload,p_items=list(reversed(payload["p_items"]))))[0]==400
assert opinions()==before and rpc("decide_band_opinion_proposals_v2",payload,friend)[0]==400
status,foreign=rpc("decide_band_opinion_proposals_v2",{"p_operation_id":str(uuid.uuid4()),"p_items":[item(reviewed[0])]},friend)
assert status==200 and foreign["results"][0]["conflict_reason"]=="PROPOSAL_UNAVAILABLE",(status,foreign)
assert opinions(friend)[band]["rating"]==2
for name,args in [("read_band_opinions_v2",{}),("set_band_opinion_v2",edit(5,-1)),
        ("decide_band_opinion_proposals_v2",{"p_operation_id":str(uuid.uuid4()),"p_items":[item(reviewed[0])]})]:
    assert rpc(name,args,outsider)[0]==403,(name,args)
observe("member_scope",owner=opinions()[band]["rating"],friend=opinions(friend)[band]["rating"],
    outsider=rpc("read_band_opinions_v2",user=outsider)[0])
# Distinct, shape-valid IDs ensure this tests the size guard rather than duplicates.
bound_id=str(uuid.uuid4())
before_opinions,before_proposals=opinions(),proposals()
bound_items=[dict(item(reviewed[0]),proposal_id=str(uuid.uuid4())) for _ in range(201)]
status,body=rpc("decide_band_opinion_proposals_v2",{"p_operation_id":bound_id,"p_items":bound_items})
assert status==400 and body["code"]=="22023",(status,body)
receipt_status,receipts=request("/band_opinion_operations?operation_id=eq."+bound_id)
assert receipt_status==200 and receipts==[],(receipt_status,receipts)
assert opinions()==before_opinions and proposals()==before_proposals
observe("batch_bound",status=status,unchanged=opinions()==before_opinions and proposals()==before_proposals,receipt_absent=receipts==[])
def correct(target,value):
    status,source=rpc("review_archived_rating_v2",{"p_festival_id":"review-http-active","p_band_id":target,"p_kind":"AFTER"})
    assert status==200,(status,source)
    command={"p_operation_id":str(uuid.uuid4()),"p_festival_id":"review-http-active","p_band_id":target,"p_kind":"AFTER",
        "p_expected_rating":source["rating"],"p_expected_revision":source["revision"],"p_new_rating":value}
    reply=rpc("correct_archived_rating_v2",command)
    assert reply[0]==200 and rpc("correct_archived_rating_v2",command)==reply,reply
    assert rpc("correct_archived_rating",command)[0]>=400
established=opinions()[equal]["established_at"]
correct(equal,4)
assert opinions()[equal]["rating"]==4 and opinions()[equal]["established_at"]==established
correct(band,5)
assert opinions()[band]["rating"]==1 and opinions()[band]["source_kind"]=="DIRECT"
fresh=next(row for row in proposals() if row["band_id"]==band)
accept={"p_operation_id":str(uuid.uuid4()),"p_items":[item(fresh)]}
direct=edit(2,opinions()[band]["revision"])
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    a=pool.submit(rpc,"decide_band_opinion_proposals_v2",accept)
    d=pool.submit(rpc,"set_band_opinion_v2",direct)
    accepted,edited=a.result(),d.result()
assert accepted[0]==200 and edited[0]==200,(accepted,edited)
assert sum([accepted[1]["results"][0]["status"]=="APPLIED",edited[1]["status"]=="APPLIED"])==1,(accepted,edited)
assert opinions()[band]["rating"]==(5 if accepted[1]["results"][0]["status"]=="APPLIED" else 2)
after=opinions()
assert rpc("decide_band_opinion_proposals_v2",accept)==accepted and rpc("set_band_opinion_v2",direct)==edited and opinions()==after
observe("concurrent_review",winners=sum([accepted[1]["results"][0]["status"]=="APPLIED",edited[1]["status"]=="APPLIED"]),
    replay_safe=rpc("decide_band_opinion_proposals_v2",accept)==accepted and rpc("set_band_opinion_v2",direct)==edited,
    coherent=opinions()==after)
status,planning=request("/festival_planning_ratings?select=rating&festival_id=eq.review-http-active&band_id=eq."+band+"&user_id=eq."+owner)
assert status==200 and planning==[{"rating":5}],(status,planning)
status,assessment=request("/festival_after_ratings?select=rating&festival_id=eq.review-http-active&band_id=eq."+band)
assert status==200 and assessment==[{"rating":5}],(status,assessment)
# Source correction and direct edit serialize without overwriting the winner.
status,source=rpc("review_archived_rating_v2",{"p_festival_id":"review-http-active","p_band_id":equal,"p_kind":"AFTER"})
assert status==200,(status,source)
correction={"p_operation_id":str(uuid.uuid4()),"p_festival_id":"review-http-active","p_band_id":equal,"p_kind":"AFTER",
    "p_expected_rating":source["rating"],"p_expected_revision":source["revision"],"p_new_rating":5}
direct=edit(2,opinions()[equal]["revision"],equal)
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
    c=pool.submit(rpc,"correct_archived_rating_v2",correction)
    d=pool.submit(rpc,"set_band_opinion_v2",direct)
    corrected,edited=c.result(),d.result()
assert corrected[0]==200 and edited[0]==200,(corrected,edited)
assert opinions()[equal]["rating"]==(2 if edited[1]["status"]=="APPLIED" else 5),(corrected,edited,opinions()[equal])
after=opinions()
assert rpc("correct_archived_rating_v2",correction)==corrected and rpc("set_band_opinion_v2",direct)==edited and opinions()==after
assert rpc("archive_festival_v2",{"p_festival_id":"review-http-active"},outsider)[0]==403
assert rpc("correct_archived_rating_v2",correction,outsider)[0]==403
observe("concurrent_correction",replay_safe=rpc("correct_archived_rating_v2",correction)==corrected and rpc("set_band_opinion_v2",direct)==edited,
    coherent=opinions()==after,owner_only=all(row["user_id"]==friend for row in opinions(friend).values()))
print("Current v2 HTTP policy passed: direct replay/revisions/races, independent roles, atomic archive, mixed bulk/replay, member denial, source correction and accept-vs-direct conflict.")
