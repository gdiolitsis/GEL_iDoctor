#!/usr/bin/env python3
"""Non-destructive Apple-mode Android UI evidence audit.

Runs on the same disposable AVD as full_ui_audit.sh. Never buys, signs in,
opens customer files, exports, claims Apple hardware health or diagnoses iOS.
"""
import json
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from ui_audit_selectors import (find_visible, is_visible, scroll_gesture, matching,
                                dismiss_scoped_intro, apple_lab_numbers,
                                find_bidirectional, apple_home_mode,
                                collect_apple_lab_inventory)

PKG = "com.gel.iDoctor"
OUT = pathlib.Path(sys.argv[1]) / "apple"
OUT.mkdir(parents=True, exist_ok=True)
LANG = sys.argv[2]
checks = []
snap = 0
lab_entry_snapshot = None

def adb(*args, binary=False):
    return subprocess.check_output(["adb", *args], timeout=45, stderr=subprocess.PIPE,
                                   **({} if binary else {"text": True, "errors": "replace"}))

def dump():
    adb("shell", "uiautomator", "dump", "/sdcard/gel-apple-qa.xml")
    return ET.fromstring(adb("exec-out", "cat", "/sdcard/gel-apple-qa.xml", binary=True))

def tap(node):
    coords = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
    if len(coords) != 4: raise AssertionError("Missing tap bounds")
    adb("shell", "input", "tap", str((coords[0]+coords[2])//2),
        str((coords[1]+coords[3])//2))
    time.sleep(.7)

def by_id(suffix):
    return lambda n: n.get("resource-id", "").endswith("/" + suffix)

def by_text(expr):
    return lambda n: bool(matching(expr, n.get("text", ""), re.I))

def find(predicate, pages=0):
    return find_bidirectional(dump, swipe_page, predicate, pages)

def must(predicate, msg, pages=0):
    obj = find(predicate, pages)
    if obj is None: raise AssertionError(msg)
    return obj

def screenshot(name):
    global snap, lab_entry_snapshot
    snap += 1
    base = OUT / ("%03d-" % snap + re.sub("[^a-z0-9_-]", "_", name.lower()))
    t = dump()
    if name == "apple-labs":
        lab_entry_snapshot = t
    base.with_suffix(".xml").write_bytes(ET.tostring(t, encoding="utf-8"))
    base.with_suffix(".png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))
    return base.name

def check(label, fn):
    try:
        result = fn()
        evidence = screenshot(label)
        checks.append(dict(name=label, status="PASS", detail=str(result or ""), evidence=evidence))
    except Exception as exc:
        try: evidence = screenshot(label + "-failure")
        except Exception: evidence = ""
        checks.append(dict(name=label, status="FAIL", detail=str(exc), evidence=evidence))
        raise
    finally:
        (OUT/"coverage.json").write_text(json.dumps(checks, ensure_ascii=False, indent=2))

def swipe_page(root, up=True):
    coords = scroll_gesture(root, up)
    if coords is None:
        return False
    adb("shell", "input", "swipe", *(str(v) for v in coords), "280")
    time.sleep(.4)
    return True


def dismiss_apple_intro():
    # Keep the platform chooser untouched: Apple entry owns that decision.
    stable = 0
    for _ in range(12):
        handled = dismiss_scoped_intro(dump(), dump, tap,
                lambda: adb("shell", "input", "keyevent", "4"),
                swipe_page, screenshot)
        if handled is not None:
            if handled == ("widget-offer", False):
                raise AssertionError("Widget offer Later clipped; cancelled, not verified")
            stable = 0
        else:
            stable += 1
            if stable >= 2:
                return
        time.sleep(1)
    raise AssertionError("Apple onboarding did not settle")


def start_home():
    adb("shell", "svc", "wifi", "enable")
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "am", "start", "-W", "-n", PKG + "/com.gel.cleaner.MainActivity")
    time.sleep(1.2)
    dismiss_apple_intro()

def enter_apple():
    start_home()
    scroll_to_top()
    # Find either the declaration or the platform switch, without first
    # consuming the whole Android list looking for an Apple-only control.
    control = find(lambda n: by_id("btnAppleDeviceDeclaration")(n)
                   or by_id("btnReturnAndroid")(n), 10)
    current_mode = apple_home_mode(dump())
    if current_mode == "apple":
        # The switch may already say Return to Android while declaration
        # is above the viewport. Never toggle out of verified Apple mode.
        pass
    elif current_mode == "android" and control is not None and by_id("btnReturnAndroid")(control):
        tap(control)
    elif control is None:
        # A clean install may be showing the first-run platform chooser.
        choice = must(by_text(r"OTHER APPLE DEVICE|ΑΛΛΗ ΣΥΣΚΕΥΗ APPLE"),
                      "No Apple mode switch / onboarding option", 2)
        tap(choice)
    else:
        raise AssertionError("Platform mode could not be verified before switching")
    dismiss_apple_intro()
    # Android 11 retained the bottom scroll offset after recreate on BOTH
    # locales in run #35. The Apple declaration is near the top of scrollRoot.
    scroll_to_top()
    must(by_id("btnAppleDeviceDeclaration"),
         "Apple declaration is unreachable after switching platform", 10)
    return "Apple mode entered; actual declaration visible"

def pick(model, family="iphone"):
    tap(must(by_id("btnAppleDeviceDeclaration"), "Missing Apple declare control", 10))
    family_pattern = r"iPHONE$" if family=="iphone" else r"iPAD$"
    tap(must(by_text(family_pattern), "Apple family button missing: " + family, 3))
    must(by_text(r"^(?:Select Apple Model|Επιλέξτε μοντέλο Apple)$"), "Family button did not open model picker")
    tap(must(by_text("^"+re.escape(model)+"$"), "Model cannot be selected: "+model, 12))
    declaration = must(by_id("btnAppleDeviceDeclaration"),
                       "Model selection did not return to Apple home", 10)
    if model not in declaration.get("text",""):
        raise AssertionError("Model selection not saved: " + model)
    return "Selected " + model

def open_details(control, heading, required=None):
    tap(must(by_id(control), "Detail screen entry not available: "+control, 10))
    try:
        activity = adb("shell","dumpsys","activity","activities")
        if heading not in activity:
            raise AssertionError("Expected detail Activity not opened: "+heading)
        if required:
            target = "headerSystem" if "Internal" in heading else "headerBiometrics"
            tap(must(by_id(target), "Detail section not reachable: "+target, 12))
            must(by_text(".*"+re.escape(required)+".*"),
                 "Model reference value missing: "+required, 6)
        return heading + " available"
    finally:
        adb("shell","input","keyevent","4")
        time.sleep(.7)

def labs():
    tap(must(by_id("btnAppleInfoContinue"), "Apple Labs entry unavailable", 10))
    time.sleep(.9)
    # Dismiss the documented, non-destructive first-launch panic import guide.
    guide = find(by_text(r"PANIC LOGS.*(?:Import Guide|Οδηγός Εισαγωγής)"))
    if guide is not None:
        tap(must(by_text(r"^OK$"),"Apple panic guide OK missing", 8))
    # The lab heading may have scrolled out of the accessibility tree after
    # dismissing the import guide. Verify the actual foreground Activity and
    # the first lab control, not an off-screen heading.
    activities = adb("shell", "dumpsys", "activity", "activities")
    if "IPhoneLabsActivity" not in activities:
        raise AssertionError("iPhone Labs Activity is not foreground")
    must(by_text(r"^LAB\s*1\s*-"), "LAB 1 control missing after opening Apple Labs", 3)
    return "Apple Labs Activity and LAB 1 visible"

def scroll_to_top():
    # Start at top even if the import guide or prior inspection scrolled the list.
    previous = None
    for _ in range(16):
        root = dump()
        state = ET.tostring(root)
        if state == previous or not swipe_page(root, False):
            break
        previous = state
    else:
        raise AssertionError("Apple lab list did not reach top")

def verify_six_buttons():
    # The preceding apple-labs check has a real captured entry viewport.
    # Retain it and every newly observed set while scrolling in both directions.
    captures = []
    def evidence(root):
        path = OUT / ("inventory-%02d.xml" % (len(captures) + 1))
        path.write_bytes(ET.tostring(root, encoding="utf-8"))
        captures.append(path.name)
    seen = collect_apple_lab_inventory(lab_entry_snapshot, dump, swipe_page, evidence)
    if seen != set(range(1,7)):
        raise AssertionError("Expected exactly LAB 1–6, observed " + str(sorted(seen)))
    return "Exact six-lab inventory verified; evidence: " + ", ".join(captures)


def relocated_troubleshooting():
    pick("iPhone 17")
    tap(must(by_id("btnAppleTroubleshooting"), "Relocated Apple guidance entry missing", 10))
    must(by_text(r"^(Apple documentation|Βιβλιογραφία Apple).*iPhone 17$"),
         "Selected iPhone 17 guidance menu missing", 5)
    must(by_text(r"^1[.] (Full official Apple manual|Γενικό επίσημο εγχειρίδιο Apple)"),
         "Official manual option missing", 5)
    screenshot("relocated-apple-manual-menu")
    tap(must(by_text(r"^2[.] (Official troubleshooting|Επίσημο troubleshooting)"),
             "Symptom guidance option missing", 5))
    must(by_text(r"^(What happened to your iPhone 17|Τι παρουσίασε το iPhone 17)"),
         "Selected-iPhone symptom entry missing", 4)
    must(lambda n: n.get("class") == "android.widget.EditText",
         "Free-text symptom field missing", 4)
    return "Relocated selected-model manual menu and symptom input opened; no external link or customer report"


def demo_only():
    # Reopen main to reset scroll position after visiting all six labs.
    adb("shell","input","keyevent","4")
    start_home()
    tap(must(by_id("btnAppleInfoContinue"),"Cannot reopen Apple Labs",10))
    guide=find(by_text(r"PANIC LOGS.*(?:Import Guide|Οδηγός Εισαγωγής)"))
    if guide is not None: tap(must(by_text(r"^OK$"),"Guide OK unreachable",8))
    scroll_to_top()
    tap(must(by_text(r"DEMO MODE"), "Apple demonstration button unreachable", 2))
    time.sleep(1.4)
    # The demonstration must not crash, and must not count as a real import.
    activities=adb("shell","dumpsys","activity","activities")
    if "IPhoneLabsActivity" not in activities:
        raise AssertionError("Demo exited Apple Labs unexpectedly")
    return "Demo opened; customer-report isolation separately tested by source contract"

try:
    check("enter-apple-mode", enter_apple)
    for model in ("iPhone Duo","iPhone 18 Pro","iPhone 18 Pro Max",
                  "iPhone 17","iPhone 17 Pro","iPhone 17 Pro Max",
                  "iPhone Air","iPhone 17e","iPhone 16e"):
        check("select-"+model,lambda m=model:pick(m))
        if model=="iPhone Duo":
            check("duo-internal", lambda:open_details("btnPhoneInfoInternal",
                    "AppleDeviceInfoInternalActivity","iPhone Duo"))
            check("duo-touch-id",lambda:open_details("btnPhoneInfoPeripherals",
                    "AppleDeviceInfoPeripheralsActivity","Touch ID"))
        if model=="iPhone 18 Pro":
            check("18-pro-internal",lambda:open_details("btnPhoneInfoInternal",
                    "AppleDeviceInfoInternalActivity","iPhone 18 Pro"))
    check("relocated-apple-troubleshooting", relocated_troubleshooting)
    start_home()
    check("select-ipad",lambda:pick("iPad Pro 11 (M4)","ipad"))
    check("apple-labs", labs)
    check("six-apple-labs",verify_six_buttons)
    check("apple-demo-ui",demo_only)
finally:
    (OUT/"coverage.json").write_text(json.dumps(checks, ensure_ascii=False, indent=2))
    try: (OUT/"logcat.txt").write_text(adb("logcat","-b","all","-d","-v","threadtime"))
    except Exception: pass
    failures=[x["name"] for x in checks if x["status"]=="FAIL"]
    print("APPLE_UI_QA_FAILURES="+json.dumps(failures),flush=True)
    if failures: sys.exit(3)

