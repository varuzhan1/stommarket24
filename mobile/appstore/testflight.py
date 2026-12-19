"""Hands a freshly uploaded build to TestFlight testers through the App Store Connect API.

Run by the "testflight" job of .github/workflows/mobile.yml right after the upload.
Waits until Apple finishes processing build BUILD_NUMBER, fills the beta test information
(app description, what to test, beta review notes), adds the build to every beta group
and submits it for Beta App Review (needed once per version for external testers / the public link).
Needs ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8, BUILD_NUMBER. Safe to run again.
"""
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from listing import call, problems, APP  # noqa: E402  (shares the API helpers)

BUILD_NUMBER = os.environ["BUILD_NUMBER"]
CONTACT = {"contactFirstName": "Varuzhan", "contactLastName": "Gasparyan",
           "contactPhone": "+37498756766", "contactEmail": "varuzhan.gasparyan@icloud.com"}
PUBLIC_GROUPS = ["Публичная ссылка", "Публичная ссылка 2"]
FEEDBACK_EMAIL = "varuzhan.gasparyan@icloud.com"
BETA_DESCRIPTION = (
    "Stommarket24 — магазин стоматологических материалов для клиник Армении и Грузии. "
    "Это бета-версия: сервис работает в тестовом режиме, часть функций ещё дорабатывается. "
    "Каталог, корзина и оформление заказа работают; цены подтверждает менеджер по телефону.")
WHATS_NEW = (
    "Бета-версия для тестирования. Проверьте: каталог и поиск, карточку товара, корзину, "
    "оформление заказа, регистрацию и вход, личный кабинет, удаление аккаунта. "
    "SMS пока не отправляются: код подтверждения показывается прямо на экране. "
    "Замечания отправляйте через TestFlight: сделайте снимок экрана или «Отправить отзыв».")
REVIEW_NOTES = (
    "This is a beta of an online store of dental supplies for clinics in Armenia and Georgia. "
    "No login is needed to browse the catalog and use the cart. To test ordering, create an account in the app "
    "(Account tab -> Create account) with any name, e-mail and phone: the service is in test mode, "
    "so no SMS is sent and the verification code is shown on the screen. Orders are free (cash on delivery, "
    "no in-app payments). Account deletion: Account tab -> Delete account.")


def wait_for_build():
    for _ in range(60):  # up to ~30 minutes
        data = call("GET", f"/builds?filter[app]={APP}&filter[version]={BUILD_NUMBER}&limit=1")
        if data and data["data"]:
            b = data["data"][0]
            state = b["attributes"]["processingState"]
            print("build", BUILD_NUMBER, state)
            if state == "VALID":
                return b["id"]
            if state in ("FAILED", "INVALID"):
                sys.exit(f"Build {BUILD_NUMBER} is {state}")
        time.sleep(30)
    sys.exit(f"Build {BUILD_NUMBER} did not finish processing in time")


def upsert(list_path, create_type, attrs, rel_name, rel_type, rel_id, locale=None):
    """Update the first item of list_path (matching locale), or create one."""
    items = (call("GET", list_path) or {}).get("data", [])
    if locale:
        items = [i for i in items if i["attributes"].get("locale") == locale]
    if items:
        call("PATCH", f"/{create_type}/{items[0]['id']}",
             {"data": {"type": create_type, "id": items[0]["id"], "attributes": attrs}})
    else:
        a = dict(attrs, **({"locale": locale} if locale else {}))
        call("POST", f"/{create_type}", {"data": {"type": create_type, "attributes": a,
                                                  "relationships": {rel_name: {"data": {"type": rel_type, "id": rel_id}}}}})


def main():
    build = wait_for_build()
    for loc in ("ru", "en-US"):
        upsert(f"/apps/{APP}/betaAppLocalizations", "betaAppLocalizations",
               {"description": BETA_DESCRIPTION, "feedbackEmail": FEEDBACK_EMAIL,
                "privacyPolicyUrl": "https://stommarket24.shop/privacy.html"},
               "app", "apps", APP, locale=loc)
        upsert(f"/builds/{build}/betaBuildLocalizations", "betaBuildLocalizations",
               {"whatsNew": WHATS_NEW}, "build", "builds", build, locale=loc)
    detail = call("GET", f"/apps/{APP}/betaAppReviewDetail")
    if detail:
        call("PATCH", f"/betaAppReviewDetails/{APP}", {"data": {"type": "betaAppReviewDetails", "id": APP,
             "attributes": dict(CONTACT, demoAccountRequired=False, notes=REVIEW_NOTES)}})
    groups = (call("GET", f"/apps/{APP}/betaGroups") or {}).get("data", [])
    names = {g["attributes"]["name"] for g in groups}
    for name in PUBLIC_GROUPS:  # one public link per group; a second one for testing on another phone
        if name not in names:
            call("POST", "/betaGroups", {"data": {"type": "betaGroups",
                 "attributes": {"name": name, "publicLinkEnabled": True, "publicLinkLimitEnabled": False,
                                "feedbackEnabled": True},
                 "relationships": {"app": {"data": {"type": "apps", "id": APP}}}}})
    groups = (call("GET", f"/apps/{APP}/betaGroups") or {}).get("data", [])
    for g in groups:
        print("group", g["attributes"]["name"], "internal" if g["attributes"]["isInternalGroup"] else "external",
              g["attributes"].get("publicLink") or "")
        call("POST", f"/betaGroups/{g['id']}/relationships/builds",
             {"data": [{"type": "builds", "id": build}]},
             ok=(200, 201, 204, 409) + ((422,) if g["attributes"]["isInternalGroup"] else ()))
    if any(not g["attributes"]["isInternalGroup"] for g in groups):
        before = len(problems)
        call("POST", "/betaAppReviewSubmissions",
             {"data": {"type": "betaAppReviewSubmissions",
                       "relationships": {"build": {"data": {"type": "builds", "id": build}}}}}, ok=(200, 201, 409))
        if len(problems) > before and "ANOTHER_BUILD_IN_REVIEW" in problems[-1]:
            problems.pop()  # an older build of this version is still in beta review: Apple allows one at a time
            print("NOTE: another build is still in beta review; run again after it is approved to submit this one")
    if problems:
        print("\n".join(["Problems:"] + problems))
        sys.exit(1)
    print("Build", BUILD_NUMBER, "is in TestFlight and submitted for beta review")


main()
