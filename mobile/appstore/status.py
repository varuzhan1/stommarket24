"""Prints the review status of the app: App Store versions, TestFlight builds and beta review, public links.
Run by the "status" job of .github/workflows/mobile.yml (workflow_dispatch, input status). Read-only."""
from listing import call, APP

for v in call("GET", f"/apps/{APP}/appStoreVersions?limit=5")["data"]:
    print("APPSTORE", v["attributes"]["versionString"], v["attributes"]["appStoreState"])
for b in call("GET", f"/builds?filter[app]={APP}&sort=-uploadedDate&limit=4&include=preReleaseVersion,buildBetaDetail")["data"]:
    sub = call("GET", f"/builds/{b['id']}/betaAppReviewSubmission", ok=(200, 404)) or {}
    state = (sub.get("data") or {}).get("attributes", {}).get("betaReviewState", "-")
    det = call("GET", f"/builds/{b['id']}/buildBetaDetail") or {}
    ext = det.get("data", {}).get("attributes", {}).get("externalBuildState", "?")
    print("BUILD", b["attributes"]["version"], b["attributes"]["processingState"], "beta review:", state, "external:", ext)
for g in call("GET", f"/apps/{APP}/betaGroups")["data"]:
    print("GROUP", g["attributes"]["name"], g["attributes"].get("publicLink") or "")
