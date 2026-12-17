"""Publishes a new App Store version: creates version VERSION (if needed), attaches the newest processed build,
fills the Russian and English texts and What's New, and submits it for App Review (released automatically after approval).
Run by the "appstore" job with input release=true. Needs ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8, VERSION."""
import os
import sys

import listing as L

VERSION = os.environ["VERSION"]
APP = L.APP

v = L.call("GET", f"/apps/{APP}/appStoreVersions?filter[versionString]={VERSION}&filter[platform]=IOS")["data"]
if v:
    ver = v[0]
else:
    ver = L.call("POST", "/appStoreVersions", {"data": {"type": "appStoreVersions",
                 "attributes": {"platform": "IOS", "versionString": VERSION, "releaseType": "AFTER_APPROVAL"},
                 "relationships": {"app": {"data": {"type": "apps", "id": APP}}}}})["data"]
print("version", VERSION, ver["id"], ver["attributes"]["appStoreState"])
L.VER = ver["id"]
L.version = ver
L.step("version texts", L.version_texts)
L.step("english listing, what's new", L.english)
L.step("build", L.build)
if L.problems:
    print("\n".join(L.problems)); sys.exit(1)

if ver["attributes"]["appStoreState"] in ("WAITING_FOR_REVIEW", "IN_REVIEW", "READY_FOR_SALE"):
    print("already", ver["attributes"]["appStoreState"]); sys.exit(0)
sub = L.call("POST", "/reviewSubmissions", {"data": {"type": "reviewSubmissions", "attributes": {"platform": "IOS"},
             "relationships": {"app": {"data": {"type": "apps", "id": APP}}}}}, ok=(201, 409))
if not sub:
    subs = L.call("GET", f"/reviewSubmissions?filter[app]={APP}&filter[state]=READY_FOR_REVIEW")["data"]
    sub = {"data": subs[0]}
sid = sub["data"]["id"]
L.call("POST", "/reviewSubmissionItems", {"data": {"type": "reviewSubmissionItems",
       "relationships": {"reviewSubmission": {"data": {"type": "reviewSubmissions", "id": sid}},
                         "appStoreVersion": {"data": {"type": "appStoreVersions", "id": ver["id"]}}}}}, ok=(201, 409))
L.call("PATCH", f"/reviewSubmissions/{sid}", {"data": {"type": "reviewSubmissions", "id": sid, "attributes": {"submitted": True}}})
print("\n".join(["Problems:"] + L.problems) if L.problems else f"Version {VERSION} submitted for App Review")
sys.exit(1 if L.problems else 0)
