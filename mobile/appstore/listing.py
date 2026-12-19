"""Fills the App Store listing of the app through the App Store Connect API.

Run by the "appstore" job of .github/workflows/mobile.yml (workflow_dispatch, input appstore_listing).
Needs ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8. Safe to run again: texts are overwritten,
screenshots of a display type are replaced. It never submits the app for review.
"""
import hashlib
import os
import sys
import time

import jwt
import requests

API = "https://api.appstoreconnect.apple.com/v1"
BUNDLE = "shop.stommarket24.app"
HERE = os.path.dirname(os.path.abspath(__file__))

DESCRIPTION = """Stommarket24 — интернет-магазин стоматологических материалов с доставкой по Армении и Грузии.

• Каталог оригинальных материалов: эндодонтия, композиты, адгезивы, отбеливание, слепочные материалы и другое.
• Поиск по названию и бренду, фильтры по категориям и брендам.
• Карточка товара с описанием, характеристиками и наличием.
• Корзина и оформление заказа за пару минут.
• Личный кабинет: история и статусы заказов, данные клиники.
• Корзина клиники: владелец приглашает врачей, все добавляют товары в общий заказ.
• AI-консультант: поможет подобрать материал и ответит про доставку и заказ.
• Четыре языка: русский, армянский, английский и грузинский.

Цены и наличие подтверждает менеджер по телефону."""

KEYWORDS = "стоматология,стоматологические материалы,композит,адгезив,эндодонтия,отбеливание,клиника,dental"
DESCRIPTION_EN = """Stommarket24 is an online store of original dental supplies with free delivery in Armenia and Georgia.

• Catalog of original materials: endodontics, composites, adhesives, whitening, impression materials and more.
• Search by name and brand, filters by category and brand.
• Product pages with description, specifications and stock.
• Cart and checkout in a couple of minutes, cash on delivery.
• Account: order history and status, clinic details.
• Clinic cart: the owner invites doctors, everyone adds products to one shared order.
• AI consultant: helps you pick a material and answers questions about delivery and ordering.
• Four languages: Russian, Armenian, English and Georgian.

Prices and availability are confirmed by our manager by phone."""
KEYWORDS_EN = "dental,dentist,dental supplies,composite,adhesive,endodontics,whitening,clinic,Georgia,Tbilisi"
PROMO_EN = "Original dental supplies for clinics with free delivery in Armenia and Georgia."
SUBTITLE_EN = "Dental supplies store"
WHATS_NEW = {"ru": "• Исправлено поле телефона при подтверждении номера: теперь оно не прячется под клавиатурой.\n• Для администраторов магазина: управление товарами, фото, ценами и заказами прямо в приложении.\n• Исправления и улучшения.",
             "en-US": "• Fixed the phone field in number confirmation: it no longer hides behind the keyboard.\n• For shop admins: manage products, photos, prices and orders right in the app.\n• Fixes and improvements."}
PROMO = "Оригинальные стоматологические материалы для клиник с доставкой по Армении и Грузии."
SUBTITLE = "Стоматологические материалы"
SITE = "https://stommarket24.shop/"
PRIVACY = "https://stommarket24.shop/privacy.html"
REVIEW_NOTES = (
    "The catalog and cart work without an account. To place an order, register in the app "
    "(Account tab -> Create account). The service is in test mode: the SMS verification code is shown "
    "on the screen, so no real phone is needed. Account deletion: Account tab -> Delete account."
)
SHOTS = {
    "APP_IPHONE_67": sorted(f for f in os.listdir(HERE) if f.startswith("iphone_")),
    "APP_IPAD_PRO_3GEN_129": sorted(f for f in os.listdir(HERE) if f.startswith("ipad_")),
}

problems = []


def token():
    now = int(time.time())
    return jwt.encode(
        {"iss": os.environ["ASC_ISSUER_ID"], "iat": now, "exp": now + 1100, "aud": "appstoreconnect-v1"},
        os.environ["ASC_KEY_P8"], algorithm="ES256", headers={"kid": os.environ["ASC_KEY_ID"]})


def call(method, path, body=None, ok=(200, 201, 204)):
    url = path if path.startswith("http") else API + path
    r = requests.request(method, url, json=body, headers={"Authorization": "Bearer " + token()}, timeout=60)
    if r.status_code not in ok:
        msg = f"{method} {path} -> {r.status_code}: {r.text[:600]}"
        print("PROBLEM", msg)
        problems.append(msg)
        return None
    return r.json() if r.content else {}


def step(name, fn):
    print("==", name)
    try:
        fn()
    except Exception as e:  # keep going, report at the end
        print("PROBLEM", name, e)
        problems.append(f"{name}: {e}")


app = call("GET", f"/apps?filter[bundleId]={BUNDLE}")["data"][0]
APP = app["id"]
version = call("GET", f"/apps/{APP}/appStoreVersions?filter[platform]=IOS&limit=5")["data"][0]
VER = version["id"]
print("app", APP, "version", VER, version["attributes"]["versionString"], version["attributes"]["appStoreState"])


def version_texts():
    locs = call("GET", f"/appStoreVersions/{VER}/appStoreVersionLocalizations")["data"]
    loc = next((l for l in locs if l["attributes"]["locale"] == "ru"), locs[0])
    call("PATCH", f"/appStoreVersionLocalizations/{loc['id']}", {"data": {
        "type": "appStoreVersionLocalizations", "id": loc["id"], "attributes": {
            "description": DESCRIPTION, "keywords": KEYWORDS, "promotionalText": PROMO,
            "supportUrl": SITE, "marketingUrl": SITE}}})
    globals()["LOC"] = loc["id"]


def app_info():
    info = call("GET", f"/apps/{APP}/appInfos")["data"][0]
    iid = info["id"]
    locs = call("GET", f"/appInfos/{iid}/appInfoLocalizations")["data"]
    loc = next((l for l in locs if l["attributes"]["locale"] == "ru"), locs[0])
    call("PATCH", f"/appInfoLocalizations/{loc['id']}", {"data": {
        "type": "appInfoLocalizations", "id": loc["id"], "attributes": {
            "subtitle": SUBTITLE, "privacyPolicyUrl": PRIVACY}}})
    call("PATCH", f"/appInfos/{iid}", {"data": {"type": "appInfos", "id": iid, "relationships": {
        "primaryCategory": {"data": {"type": "appCategories", "id": "SHOPPING"}},
        "secondaryCategory": {"data": None}}}})
    age = call("GET", f"/appInfos/{iid}/ageRatingDeclaration")
    if age:
        a = age["data"]
        # Nothing objectionable in a shop of dental materials: every question is "none" / "no".
        # The API does not say which questions are yes/no and which are none/mild/frequent: try both.
        for k, v in a["attributes"].items():
            if "override" in k.lower() or k in ("kidsAgeBand", "gracRatingClassificationNumber", "developerAgeRatingInfoUrl"):
                continue
            for val in ("NONE", False):
                r = requests.patch(f"{API}/ageRatingDeclarations/{a['id']}", headers={"Authorization": "Bearer " + token()},
                                   json={"data": {"type": "ageRatingDeclarations", "id": a["id"], "attributes": {k: val}}}, timeout=60)
                if r.ok:
                    break
            else:
                problems.append(f"age rating {k}: {r.status_code} {r.text[:200]}")


def english():
    """English listing (Georgia's App Store searches in English) and the What's New texts of the version."""
    locs = call("GET", f"/appStoreVersions/{VER}/appStoreVersionLocalizations")["data"]
    have = {l["attributes"]["locale"]: l["id"] for l in locs}
    en = {"description": DESCRIPTION_EN, "keywords": KEYWORDS_EN, "promotionalText": PROMO_EN, "supportUrl": SITE, "marketingUrl": SITE}
    if "en-US" in have:
        call("PATCH", f"/appStoreVersionLocalizations/{have['en-US']}", {"data": {"type": "appStoreVersionLocalizations", "id": have["en-US"], "attributes": en}})
    else:
        r = call("POST", "/appStoreVersionLocalizations", {"data": {"type": "appStoreVersionLocalizations", "attributes": dict(en, locale="en-US"),
                 "relationships": {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": VER}}}}})
        if r: have["en-US"] = r["data"]["id"]
    for loc, lid in have.items():
        if version["attributes"]["versionString"] != "1.0" and loc in WHATS_NEW:
            call("PATCH", f"/appStoreVersionLocalizations/{lid}", {"data": {"type": "appStoreVersionLocalizations", "id": lid, "attributes": {"whatsNew": WHATS_NEW[loc]}}})
    info = call("GET", f"/apps/{APP}/appInfos")["data"]
    info = next((i for i in info if i["attributes"].get("state") not in ("READY_FOR_DISTRIBUTION", "READY_FOR_SALE")), info[0])
    ilocs = {l["attributes"]["locale"]: l["id"] for l in call("GET", f"/appInfos/{info['id']}/appInfoLocalizations")["data"]}
    attrs = {"name": "Stommarket24", "subtitle": SUBTITLE_EN, "privacyPolicyUrl": PRIVACY}
    if "en-US" in ilocs:
        call("PATCH", f"/appInfoLocalizations/{ilocs['en-US']}", {"data": {"type": "appInfoLocalizations", "id": ilocs["en-US"], "attributes": attrs}})
    else:
        call("POST", "/appInfoLocalizations", {"data": {"type": "appInfoLocalizations", "attributes": dict(attrs, locale="en-US"),
             "relationships": {"appInfo": {"data": {"type": "appInfos", "id": info["id"]}}}}})


def build():
    builds = call("GET", f"/builds?filter[app]={APP}&filter[processingState]=VALID&sort=-uploadedDate&limit=1")["data"]
    if not builds:
        raise RuntimeError("no processed build")
    print("build", builds[0]["attributes"]["version"])
    call("PATCH", f"/appStoreVersions/{VER}/relationships/build",
         {"data": {"type": "builds", "id": builds[0]["id"]}})


def review_details():
    attrs = {"contactFirstName": "Varuzhan", "contactLastName": "Gasparyan",
             "contactPhone": "+37498756766", "contactEmail": "varuzhan.gasparyan@icloud.com",
             "demoAccountRequired": False, "notes": REVIEW_NOTES}
    cur = call("GET", f"/appStoreVersions/{VER}/appStoreReviewDetail", ok=(200,))
    if cur and cur.get("data"):
        rid = cur["data"]["id"]
        call("PATCH", f"/appStoreReviewDetails/{rid}", {"data": {
            "type": "appStoreReviewDetails", "id": rid, "attributes": attrs}})
    else:
        call("POST", "/appStoreReviewDetails", {"data": {"type": "appStoreReviewDetails", "attributes": attrs,
             "relationships": {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": VER}}}}})


def screenshots():
    sets = call("GET", f"/appStoreVersionLocalizations/{LOC}/appScreenshotSets")["data"]
    for kind, files in SHOTS.items():
        s = next((x for x in sets if x["attributes"]["screenshotDisplayType"] == kind), None)
        if s is None:
            s = call("POST", "/appScreenshotSets", {"data": {"type": "appScreenshotSets",
                     "attributes": {"screenshotDisplayType": kind},
                     "relationships": {"appStoreVersionLocalization": {
                         "data": {"type": "appStoreVersionLocalizations", "id": LOC}}}}})["data"]
        for old in call("GET", f"/appScreenshotSets/{s['id']}/appScreenshots")["data"]:
            call("DELETE", f"/appScreenshots/{old['id']}")
        for f in files:
            data = open(os.path.join(HERE, f), "rb").read()
            shot = call("POST", "/appScreenshots", {"data": {"type": "appScreenshots",
                        "attributes": {"fileName": f, "fileSize": len(data)},
                        "relationships": {"appScreenshotSet": {"data": {"type": "appScreenshotSets", "id": s["id"]}}}}})
            if not shot:
                continue
            shot = shot["data"]
            for op in shot["attributes"]["uploadOperations"]:
                part = data[op["offset"]:op["offset"] + op["length"]]
                h = {x["name"]: x["value"] for x in op["requestHeaders"]}
                r = requests.request(op["method"], op["url"], data=part, headers=h, timeout=120)
                r.raise_for_status()
            call("PATCH", f"/appScreenshots/{shot['id']}", {"data": {"type": "appScreenshots", "id": shot["id"],
                 "attributes": {"uploaded": True, "sourceFileChecksum": hashlib.md5(data).hexdigest()}}})
            print("uploaded", kind, f)



if __name__ == "__main__":
    step("version texts", version_texts)
    step("english listing, what's new", english)
    if os.environ.get("ONLY_EN") == "1":
        sys.exit(1 if problems else 0)
    step("app info, category, age rating", app_info)
    if os.environ.get("ONLY_INFO") != "1":
        step("build", build)
        step("review details", review_details)
        if "LOC" in globals():
            step("screenshots", screenshots)

    print("\nDONE with", len(problems), "problem(s)")
    for p in problems:
        print(" -", p)
    sys.exit(1 if problems else 0)
