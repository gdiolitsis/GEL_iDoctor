"""Pure selectors for Android UI XML; no device or account access."""
import re
import unicodedata
import xml.etree.ElementTree as ET

MANUAL_ENTRY = r"^GEL (?:Android Manual Tests|Χειροκίνητα Tests Android)$"

def normalize(text):
    return "".join(c for c in unicodedata.normalize("NFD", text) if not unicodedata.combining(c))

def matching(pattern, text, flags=0):
    return re.search(normalize(pattern), normalize(text), flags)

def is_visible(node):
    b = list(map(int, re.findall(r"\d+", node.get("bounds",""))))
    return len(b) == 4 and b[2] > b[0] and b[3] > b[1]

def find_visible(root, predicate):
    for node in root.iter("node"):
        if is_visible(node) and predicate(node):
            return node
    return None

def scroll_gesture(root, up=True):
    """Swipe in the largest scrollable viewport instead of fixed LOGS panels.

    Android 11: labs scroll pane is y=24..382, while LOGS is y=448..548.
    Whole-screen swipes beginning at 72% of screen height hit the LOGS pane.
    """
    candidates = []
    for node in root.iter("node"):
        if node.get("scrollable") != "true":
            continue
        b = list(map(int, re.findall(r"\d+", node.get("bounds", ""))))
        if len(b) != 4:
            continue
        x1, y1, x2, y2 = b
        width, height = x2 - x1, y2 - y1
        if width <= 0 or height < 80:
            continue
        pad = max(12, int(height * .2))
        top, bottom = y1 + pad, y2 - pad
        if bottom - top < 40:
            continue
        candidates.append((width * height, -y1, (x1 + x2) // 2, bottom, top))
    if not candidates:
        return None
    _, _, x, bottom, top = max(candidates)
    return (x, bottom, x, top) if up else (x, top, x, bottom)


def manual_section_pattern(lo, hi):
    """Find exactly the displayed laboratory group in either language."""
    end = str(hi)
    return r"(?:Manual Labs|Εργαστήρια)\s*" + str(lo) + r"\s*[–—-]\s*" + end


def incomplete_lab_names(results):
    """Missing sections/controls are incomplete coverage, never a green QA run."""
    incomplete = {"SECTION_NOT_FOUND", "LAB_NOT_FOUND", "HARNESS_OR_UI_ERROR"}
    return [item["name"] for item in results
            if re.fullmatch(r"lab-\d{2}", item.get("name", ""))
            and item.get("status") in incomplete]

def find_accessible_action(root, label):
    """Find a visible clickable action by exact text or content description."""
    def named(node):
        if node.get("clickable") != "true":
            return False
        return any(matching(r"^" + re.escape(label) + r"$",
                            node.get(field, ""), re.I)
                   for field in ("text", "content-desc"))
    return find_visible(root, named)


# Allowlist: only non-purchasing account actions may be tapped by unattended QA.
SAFE_ACCOUNT_ACTIONS = (r"^Refresh gifted PRO$", r"^Restore Play purchases$")


def is_safe_account_action(label):
    return any(matching(pattern, label, re.I) for pattern in SAFE_ACCOUNT_ACTIONS)


def has_welcome_dialog(root):
    """Scoped recognition even when the heading is scrolled out of view."""
    visible_title = find_visible(root, lambda n: bool(matching(
        r"^(WELCOME|ΚΑΛΩΣ ΗΡΘΑΤΕ)$", n.get("text", ""), re.I))) is not None
    if visible_title:
        return True
    mute = find_visible(root, lambda n: bool(matching(
        r"^(Mute voice instructions|Σίγαση φωνητικών οδηγιών)$",
        n.get("text", ""), re.I)))
    body = find_visible(root, lambda n: bool(matching(
        r"^(Although this is an Android application|Παρότι αυτή είναι εφαρμογή Android)",
        n.get("text", ""), re.I)))
    return intro_button(root, r"^OK$") is not None and (body is not None
           or (mute is not None and hide_checkbox(root) is not None))


def has_widget_offer(root):
    title = find_visible(root, lambda n: bool(matching(
        r"^GEL DEVICE MONITOR WIDGET$", n.get("text", ""), re.I)))
    if title is not None:
        return True
    # In the repaired dialog the heading scrolls but both footer actions remain.
    return (intro_button(root, r"^(Add Widget|Προσθήκη Widget)$") is not None
            and intro_button(root, r"^(Later|Αργότερα)$") is not None)


def hide_checkbox(root):
    return find_visible(root, lambda n: n.get("checkable") == "true"
                        and bool(matching(r"^(Do not show again|Να μην εμφανιστεί ξανά)$",
                                          n.get("text", ""), re.I)))


def intro_button(root, pattern):
    return find_visible(root, lambda n: n.get("clickable") == "true"
                        and bool(matching(pattern, n.get("text", ""), re.I)))


def dismiss_scoped_intro(root, dump, tap, back, scroll, evidence=lambda _label: None):
    """Dismiss only known onboarding modals, never Add Widget or generic OK.

    Returns the modal name and whether the explicit action was actually
    clicked. A clipped legacy widget may be cancelled with Back *only*
    after its own hide checkbox was checked. No success is invented.
    """
    widget = has_widget_offer(root)
    welcome = has_welcome_dialog(root)
    if not (widget or welcome):
        return None
    name = "widget-offer" if widget else "welcome"
    checkbox = hide_checkbox(root)
    # The new fixed footer keeps actions visible; the body may need scrolling
    # to reveal its own preference. Other checkboxes are not touched.
    for _ in range(5):
        if checkbox is not None:
            break
        if scroll_gesture(root) is None:
            break
        scroll(root)
        root = dump()
        checkbox = hide_checkbox(root)
    if checkbox is not None and checkbox.get("checked") == "false":
        tap(checkbox)
        root = dump()
    pattern = r"^(Later|Αργότερα)$" if widget else r"^OK$"
    action = intro_button(root, pattern)
    for _ in range(5):
        if action is not None or scroll_gesture(root) is None:
            break
        scroll(root)
        root = dump()
        action = intro_button(root, pattern)
    detector = has_widget_offer if widget else has_welcome_dialog
    if action is not None:
        evidence(name + "-action-visible")
        tap(action)
        if detector(dump()):
            raise AssertionError(name + " explicit action did not dismiss modal")
        return name, True
    evidence(name + "-action-unreachable")
    # Legacy widget was genuinely clipped. Do not equate cancel with
    # successful explicit Later; Back is safe only in this confirmed dialog.
    checkbox = hide_checkbox(root)
    if widget and checkbox is not None and checkbox.get("checked") == "true":
        back()
        if detector(dump()):
            raise AssertionError("Widget offer did not dismiss with Back")
        return name, False
    raise AssertionError(name + " action unreachable")


def apple_lab_numbers(root):
    """Numbered button headings, not the differently formatted lab result log."""
    found = set()
    for node in root.iter("node"):
        if not is_visible(node):
            continue
        match = re.match(r"^LAB\s*(\d+)\s*-\s*\S", node.get("text", ""), re.I)
        if match:
            found.add(int(match.group(1)))
    return found


def find_bidirectional(dump, swipe, predicate, pages=0):
    """Search current viewport, then forward and back within bounded budgets.

    An Activity recreation can retain a small screen's previous scroll
    position. Repeated XML at the end of one direction does not prove that
    a control is absent elsewhere. No scrollable viewport means no gesture.
    """
    root = dump()
    found = find_visible(root, predicate)
    if found is not None or pages <= 0:
        return found
    for up, budget in ((True, pages), (False, pages * 2)):
        for _ in range(budget):
            before = ET.tostring(root)
            if not swipe(root, up):
                break
            root = dump()
            found = find_visible(root, predicate)
            if found is not None:
                return found
            if ET.tostring(root) == before:
                break
    return None


def apple_home_mode(root):
    """Observe the mode from the real declaration or exact platform switch."""
    declaration = find_visible(root, lambda n: n.get("resource-id", "").endswith("/btnAppleDeviceDeclaration"))
    if declaration is not None:
        return "apple"
    toggle = find_visible(root, lambda n: n.get("resource-id", "").endswith("/btnReturnAndroid"))
    if toggle is None:
        return None
    if matching(r"^(RETURN TO ANDROID MODE|ΕΠΙΣΤΡΟΦΗ ΣΕ ANDROID)$", toggle.get("text", ""), re.I):
        return "apple"
    if matching(r"^(RETURN TO APPLE MODE|ΕΠΙΣΤΡΟΦΗ ΣΕ APPLE)$", toggle.get("text", ""), re.I):
        return "android"
    return None



def collect_apple_lab_inventory(entry, dump, swipe, evidence=lambda _root: None):
    """Accumulate real visible headings from entry and BOTH scroll directions.

    Capture before every swipe, including the already verified entry viewport.
    A later gesture may move a nested pane unexpectedly. Do not lose earlier
    actual observations or stop merely because six numbers were seen.
    """
    seen = set()
    def observe(root):
        numbers = apple_lab_numbers(root)
        if numbers - seen:
            evidence(root)
        seen.update(numbers)
    if entry is not None:
        observe(entry)
    root = dump()
    observe(root)
    for up, budget in ((False, 16), (True, 20)):
        for _ in range(budget):
            before = ET.tostring(root)
            if not swipe(root, up):
                break
            root = dump()
            observe(root)
            if ET.tostring(root) == before:
                break
        else:
            raise AssertionError("Apple lab inventory scroll did not settle")
    return seen
