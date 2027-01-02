#!/usr/bin/env python3
"""Evidence-first UI exploration of the unmodified signed release; never claims hardware pass."""
import json, os, pathlib, re, struct, subprocess, sys, time, traceback
import xml.etree.ElementTree as ET
from ui_audit_selectors import (MANUAL_ENTRY, matching as search, is_visible as visible,
                                find_visible, scroll_gesture, manual_section_pattern,
                                incomplete_lab_names, find_accessible_action, SAFE_ACCOUNT_ACTIONS,
                                has_welcome_dialog, dismiss_scoped_intro)

PKG = "com.gel.iDoctor"
out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
lang = sys.argv[2]
mode = os.environ.get("AUDIT_SCOPE","full")
results = []
counter = 0
welcome_ok_observed = False
settings_accessible = False
def adb(*args, binary=False, timeout=35):
    return subprocess.check_output(["adb", *args], timeout=timeout, stderr=subprocess.PIPE,
        **({} if binary else {"text":True, "errors":"replace"}))
def tree():
    # UIAutomator can briefly produce an empty/stale dump while the first-run
    # dialog is attaching (observed API36 EL). Never parse it as valid UI.
    last_error = None
    for attempt in range(4):
        try:
            adb("shell","uiautomator","dump","/sdcard/gel-audit.xml")
            payload = adb("exec-out","cat","/sdcard/gel-audit.xml",binary=True)
            if not payload.lstrip().startswith(b"<?xml") and not payload.lstrip().startswith(b"<hierarchy"):
                raise ValueError("UIAutomator dump is not XML: "+repr(payload[:120]))
            return ET.fromstring(payload)
        except (subprocess.CalledProcessError, subprocess.TimeoutExpired,
                ET.ParseError, ValueError) as exc:
            last_error = exc
            print("UI_DUMP_RETRY attempt=%d error=%r" % (attempt+1, exc), flush=True)
            time.sleep(1)
    raise RuntimeError("UIAutomator dump unavailable after 4 attempts") from last_error
def tap(n):
    print("UI_TAP "+json.dumps({"text":n.get("text",""),"id":n.get("resource-id",""),"bounds":n.get("bounds","")},ensure_ascii=False),flush=True)
    b=list(map(int,re.findall(r"\d+",n.get("bounds",""))))
    adb("shell","input","tap",str((b[0]+b[2])//2),str((b[1]+b[3])//2))
    time.sleep(.6)
def swipe(up=True, snapshot=None):
    if snapshot is None:
        snapshot=tree()
    gesture=scroll_gesture(snapshot, up)
    if gesture is None:
        b=adb("exec-out","screencap","-p",binary=True)
        w,h=struct.unpack(">II",b[16:24])
        y1,y2=(.72,.32) if up else (.32,.72)
        gesture=(w//2,int(h*y1),w//2,int(h*y2))
    print("UI_SCROLL "+json.dumps({"gesture":gesture,"up":up}),flush=True)
    adb("shell","input","swipe",*(str(v) for v in gesture),"250")
def find(predicate, scrolls=0):
    previous=None
    for attempt in range(scrolls+1):
        t=tree()
        found = find_visible(t, predicate)
        if found is not None: return found
        signature=ET.tostring(t)
        if signature==previous: break
        previous=signature
        if attempt < scrolls: swipe(snapshot=t)
    return None
def textmatch(pattern):
    return lambda n: bool(search(pattern,n.get("text",""),re.I))
def rid(name): return lambda n:n.get("resource-id","").endswith("/"+name)
def save(label):
    global counter
    counter+=1
    folder=out/("%03d-"%counter+re.sub(r"[^a-zA-Z0-9_-]","_",label))
    folder.mkdir()
    try:
        t=tree()
        (folder/"ui.xml").write_bytes(ET.tostring(t,encoding="utf-8"))
        (folder/"screen.png").write_bytes(adb("exec-out","screencap","-p",binary=True))
        (folder/"texts.txt").write_text("\n".join(n.get("text","") for n in t.iter("node")),encoding="utf-8")
        print("UI_TEXT "+label+" "+json.dumps([n.get("text","") for n in t.iter("node") if n.get("text")],ensure_ascii=False)[:6000],flush=True)
    except Exception as e: (folder/"capture-error.txt").write_text(str(e))
    (folder/"activities.txt").write_text(adb("shell","dumpsys","activity","activities"))
    return folder
def record(name,status,detail="",folder=None):
    results.append(dict(name=name,status=status,detail=detail,evidence=str(folder.relative_to(out)) if folder else ""))
    (out/"coverage.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))
    print(json.dumps(results[-1],ensure_ascii=False),flush=True)
def dismiss_intro():
    global welcome_ok_observed
    stable = 0
    for attempt in range(12):
        t = tree()
        nodes = [n for n in t.iter("node") if visible(n)]
        denied = next((n for n in nodes if n.get("resource-id","").endswith("/permission_deny_button")),None)
        if denied is not None:
            tap(denied); stable=0; continue
        evidence = []
        handled = dismiss_scoped_intro(t, tree, tap,
                lambda: adb("shell","input","keyevent","4"),
                lambda root: swipe(snapshot=root), lambda label: evidence.append(save(label)))
        if handled is not None:
            modal, clicked = handled
            if modal == "welcome" and clicked:
                welcome_ok_observed = True
                record("welcome-ok","CLICKED_AND_DISMISSED",folder=evidence[-1])
            elif modal == "widget-offer":
                record("widget-offer","LATER_CLICKED_AND_DISMISSED" if clicked
                       else "LEGACY_CLIPPED_CANCELLED_NOT_VERIFIED", folder=evidence[-1])
            stable=0; continue
        later = next((n for n in nodes if search(r"^(Not now|Όχι τώρα|Later|Αργότερα)$",n.get("text",""),re.I)),None)
        if later is not None:
            tap(later); stable=0; continue
        android = next((n for n in nodes if search(r"MY ANDROID DEVICE|Η ANDROID ΣΥΣΚΕΥΗ ΜΟΥ",n.get("text",""),re.I)),None)
        if android is not None:
            tap(android); stable=0; continue
        # Wait for delayed first-run permission dialogs before declaring home ready.
        if any(n.get("resource-id","").endswith(("/btnLangEN","/btnLangGR","/scrollRoot")) or search(r"Manual Labs|Εργαστήρια",n.get("text",""),re.I) for n in nodes):
            stable += 1
            if stable >= 2: return
        else: stable=0
        time.sleep(1)
def home():
    adb("shell","am","force-stop",PKG)
    adb("shell","am","start","-W","-n",PKG+"/com.gel.cleaner.MainActivity")
    time.sleep(1)
    dismiss_intro()
    for _ in range(3): swipe(False)
def select_language():
    home()
    save("before-language")
    n=find(rid("btnLangGR" if lang=="el" else "btnLangEN"),3)
    if n is None: raise RuntimeError("Language selector unavailable")
    tap(n); time.sleep(1); dismiss_intro()
    record("language-"+lang,"UI_OPENED",folder=save("language-"+lang))
def manual():
    home()
    n=find(rid("btnDiagnostics"),12)
    if n is None: raise RuntimeError("Diagnostics entry missing")
    tap(n)
    n=find(textmatch(MANUAL_ENTRY),8)
    if n is None: raise RuntimeError("Manual labs entry missing")
    tap(n); time.sleep(.8); dismiss_intro()
def safe_interaction():
    # Only explicit non-destructive controls. Never choose good/bad hardware answers,
    # send mail, place calls, buy, consume a trial, grant account access or delete data.
    n=find(textmatch(r"^(START|START TEST|BEGIN TEST|RUN CHECK|RUN TEST|ΕΝΑΡΞΗ|ΕΝΑΡΞΗ ΕΛΕΓΧΟΥ|ΞΕΚΙΝΑ|Έναρξη|Έναρξη ελέγχου)$"))
    if n is not None: tap(n); return True
    return False
def outcome(folder):
    text=(folder/"texts.txt").read_text() if (folder/"texts.txt").exists() else ""
    if search(r"Sign in with Google|Σύνδεση.*Google|Subscribe|Συνδρομ|GEL PRO.*Access|PRO required",text,re.I):
        return "ACCESS_OR_ACCOUNT_GATE"
    if search(r"permission|δικαίω|Usage access|πρόσβαση χρήσης|Allow.*GEL|Να επιτρέπεται",text,re.I):
        return "PERMISSION_OR_SETTINGS_GATE"
    if search(r"ολοκληρώθηκε|finished|completed",text,re.I):
        return "COMPLETION_TEXT_OBSERVED_NOT_HARDWARE_VERIFIED"
    return "UI_OPENED_REQUIRES_INTERACTION_OR_REVIEW"


def store_screens():
    """Capture genuine release UI only; never run labs, purchase, or claim QA."""
    import hashlib
    evidence = []
    def capture(name, required):
        t = tree()
        if find_visible(t, required) is None:
            raise RuntimeError("Expected visible screen missing: " + name)
        nodes = [n for n in t.iter("node") if visible(n)]
        if not any(n.get("package") == PKG for n in nodes):
            raise RuntimeError("Not the signed app: " + name)
        if any(n.get("package") not in (PKG, "com.android.systemui", "", None) for n in nodes):
            raise RuntimeError("Unexpected external UI: " + name)
        if any("@" in n.get("text", "") for n in nodes):
            raise RuntimeError("Possible personal data: " + name)
        png = adb("exec-out", "screencap", "-p", binary=True)
        if png[:8] != b"\x89PNG\r\n\x1a\n" or png[12:16] != b"IHDR":
            raise RuntimeError("Invalid native screenshot")
        width, height, depth, colour = struct.unpack(">IIBB", png[16:26])
        if (width, height) != (1080, 1920) or depth != 8 or colour not in (2, 6):
            raise RuntimeError("Unexpected capture format: " + name)
        digest = hashlib.sha256(png).hexdigest()
        if any(item["sha256"] == digest for item in evidence):
            raise RuntimeError("Duplicate screenshot: " + name)
        (out / (name + ".png")).write_bytes(png)
        evidence.append({"screen": name, "language": lang, "width": width,
                         "height": height, "png_color_type": colour,
                         "sha256": digest, "source_commit": os.environ.get("GITHUB_SHA", ""),
                         "source": "native adb screencap; no resize or graphic alteration"})
        (out / "screens.json").write_text(json.dumps(evidence, indent=2))
    def require(predicate, scrolls=0):
        n = find(predicate, scrolls)
        if n is None:
            raise RuntimeError("Required screenshot control not found")
        return n

    select_language()
    home()
    require(rid("btnDiagnostics"), 12)
    capture("01-android-tools", rid("btnDiagnostics"))
    manual()
    section = textmatch(manual_section_pattern(1, 5))
    require(section, 16)
    capture("02-manual-labs", section)
    tap(require(section))
    lab_one = textmatch(r"^(?:🔒\s*)?(?:PRO\s*)?1\.")
    require(lab_one, 12)
    capture("03-hardware-lab-menu", lab_one)
    manual()
    section = textmatch(manual_section_pattern(14, 17))
    tap(require(section, 16))
    lab_fourteen = textmatch(r"^(?:🔒\s*)?(?:PRO\s*)?14\.")
    require(lab_fourteen, 12)
    capture("04-battery-charging-lab-menu", lab_fourteen)
    print("STORE_SCREENS_CAPTURED=" + str(len(evidence)), flush=True)

if mode == "store_screens":
    # Separate evidence from QA. No normal audit acceptance criteria are changed.
    store_screens()
    sys.exit(0)


try:
    adb("logcat","-b","all","-c")
    adb("shell","settings","put","system","accelerometer_rotation","0")
    adb("shell","settings","put","system","user_rotation","0")
    # Explicitly exercise the first-run dialog even when prior onboarding has
    # saved "do not show again". Otherwise a missing popup looks like failure.
    if os.environ.get("AUDIT_REQUIRE_WELCOME_OK") == "1":
        adb("shell","am","force-stop",PKG)
        adb("shell","am","start","-W","-n",PKG+"/com.gel.cleaner.MainActivity",
            "--ez","force_welcome","true")
        time.sleep(1)
        dismiss_intro()
        if not welcome_ok_observed:
            record("welcome-ok","FORCED_DIALOG_NOT_VERIFIED",
                   folder=save("welcome-forced-unverified"))
    select_language()
    if mode != "labs_only":
        # Inventory home at every scroll position.
        home()
        for page in range(6 if mode == "full" else 0):
            save("home-page-"+str(page)); swipe()
        targets=["btnPhoneInfoInternal","btnPhoneInfoPeripherals","btnCpuRamLive","btnInternetSpeedTest",
                 "btnCleanAll","btnBrowserCache","btnAppCache","btnAppManager","btnGuidedOptimizer","btnDiagnostics","btnDonate"]
        if mode == "menus_only": targets=[]
        for target in targets:
            try:
                home(); n=find(rid(target),12)
                if n is None: record(target,"NOT_FOUND"); continue
                tap(n); time.sleep(2)
                folder=save(target)
                record(target,outcome(folder),folder=folder)
                adb("shell","input","keyevent","4")
            except Exception as e: record(target,"HARNESS_OR_UI_ERROR",str(e),save(target+"-error"))
        # Toolbar: inspect settings/contact/overflow without sending any message.
        home()
        for label,pattern in [("contact",r"^Contact$"),("overflow",r"More options|Περισσότερες επιλογές")]:
            home()
            n=find(lambda n: bool(search(pattern,(n.get("text","")+" "+n.get("content-desc","")).strip(),re.I)))
            if n is not None:
                tap(n); record(label,"UI_OPENED",folder=save(label))
                if label == "overflow":
                    account=find(textmatch(r"^(PRO account|Λογαριασμός PRO)$"))
                    if account is not None:
                        tap(account); record("account","UI_OPENED",folder=save("account"))
                        # Strict allowlist: NEVER tap Sign out or Delete account.
                        # Their dismissal behavior is not guaranteed across versions.
                        for action in SAFE_ACCOUNT_ACTIONS:
                            control=find(textmatch(action),4)
                            if control is None: continue
                            tap(control); time.sleep(2)
                            record("account-"+action,"UI_ACTION_REVIEW",folder=save("account-"+action))
                            cancel=find(textmatch(r"^(CANCEL|ΑΚΥΡΟ)$"))
                            if cancel is not None: tap(cancel)
                        record("account-sensitive-controls","NOT_ACTIVATED_BY_POLICY")
                adb("shell","input","keyevent","4")
            else: record(label,"NO_ACCESSIBLE_LABEL")
        # Validate the accessible Settings label, not the legacy unnamed icon.
        home()
        toolbar=find(rid("gelToolbar"))
        if toolbar is None:
            record("settings","TOOLBAR_NOT_FOUND",folder=save("settings-toolbar-missing"))
        else:
            label="Ρυθμίσεις" if lang=="el" else "Settings"
            control=find_accessible_action(toolbar,label)
            if control is None:
                record("settings","ACCESSIBILITY_LABEL_MISSING",folder=save("settings-accessibility-failure"))
            else:
                tap(control)
                n=find(textmatch(r"^(Save|Αποθήκευση)$"),2)
                if n is None:
                    record("settings","ACCESSIBLE_BUT_PANEL_NOT_OPEN",
                           folder=save("settings-panel-not-open"))
                else:
                    settings_accessible=True
                    record("settings","ACCESSIBLE_ACTION_OPENED",folder=save("settings"))
                    tap(n)
                    record("settings-save","ACTION_EXECUTED",folder=save("settings-save"))
    sections=[(1,5),(6,9),(10,13),(14,17),(18,20),(21,24),(25,29)]
    for number in (range(1,30) if mode != "menus_only" else []):
        try:
            manual()
            lo,hi=next((a,b) for a,b in sections if a<=number<=b)
            header=find(textmatch(manual_section_pattern(lo,hi)),16)
            if header is None:
                record("lab-%02d"%number,"SECTION_NOT_FOUND",folder=save("lab-%02d-section"%number)); continue
            tap(header)
            button=find(textmatch(r"^(?:🔒\s*)?(?:PRO\s*)?"+str(number)+r"\."),12)
            if button is None:
                record("lab-%02d"%number,"LAB_NOT_FOUND",folder=save("lab-%02d-missing"%number)); continue
            tap(button)
            time.sleep(2)
            save("lab-%02d-open"%number)
            safe_interaction()
            time.sleep(3)
            folder=save("lab-%02d-result"%number)
            record("lab-%02d"%number,outcome(folder),"Physical measurements not validated by emulator.",folder)
            # Capture lower results without choosing any subjective hardware answers.
            swipe(); save("lab-%02d-lower"%number)
            adb("shell","input","keyevent","4")
        except Exception as e: record("lab-%02d"%number,"HARNESS_OR_UI_ERROR",str(e),save("lab-%02d-error"%number))
    # Reopen after force stop, rotate, and check offline rendering.
    home(); adb("shell","settings","put","system","user_rotation","1")
    time.sleep(2); record("landscape","UI_OPENED",folder=save("landscape"))
    adb("shell","settings","put","system","user_rotation","0")
    adb("shell","svc","wifi","disable"); adb("shell","svc","data","disable")
    home(); record("offline-relaunch","UI_OPENED",folder=save("offline-relaunch"))
except Exception:
    # Preserve the original failure and its stack trace in CI logs and artifacts.
    failure = traceback.format_exc()
    print("UI_AUDIT_EXCEPTION="+failure, flush=True)
    (out/"audit-exception.txt").write_text(failure, encoding="utf-8")
    raise
finally:
    try: save("final-state")
    except Exception: pass
    try: (out/"logcat.txt").write_text(adb("logcat","-b","all","-d","-v","threadtime"))
    except Exception: pass
    (out/"coverage.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))
    (out/"README.txt").write_text("UI evidence only. OPENED is not diagnostic correctness. No purchases, trial consumption, account deletion, phone calls, messages or subjective hardware answers. Hardware, Google/Play transactions and inaccessible flows remain unverified. Review screenshots and logs.\n")
    crash=(out/"logcat.txt").read_text() if (out/"logcat.txt").exists() else ""
    crashed = "Process: "+PKG+"," in crash
    print("APP_CRASH_LOG_PRESENT="+str(crashed),flush=True)
    incomplete = incomplete_lab_names(results) if mode != "menus_only" else []
    print("QA_INCOMPLETE_LABS="+json.dumps(incomplete),flush=True)
    print("QA_WELCOME_OK_VERIFIED="+str(welcome_ok_observed),flush=True)
    print("QA_ACCESSIBLE_SETTINGS_VERIFIED="+str(settings_accessible),flush=True)
    if crashed: sys.exit(2)
    if incomplete: sys.exit(3)
    if any(x["status"] == "LEGACY_CLIPPED_CANCELLED_NOT_VERIFIED" for x in results): sys.exit(6)
    if os.environ.get("AUDIT_REQUIRE_WELCOME_OK") == "1" and not welcome_ok_observed:
        sys.exit(4)
    if os.environ.get("AUDIT_REQUIRE_ACCESSIBLE_SETTINGS") == "1" and not settings_accessible:
        sys.exit(5)
