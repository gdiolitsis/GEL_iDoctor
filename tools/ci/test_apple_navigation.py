"""Both run #35 API30 snapshots were already Apple mode but scrolled to bottom."""
import pathlib
import unittest
import xml.etree.ElementTree as ET
from ui_audit_selectors import apple_home_mode, find_bidirectional, scroll_gesture

FIXTURES = pathlib.Path(__file__).parent / "fixtures"
DECLARATION = '/btnAppleDeviceDeclaration'
def has_declaration(n):
    return n.get("resource-id", "").endswith(DECLARATION)

class AppleNavigationTest(unittest.TestCase):
    def test_exact_failure_snapshots_show_apple_mode_and_require_upward_search(self):
        for lang in ("el", "en"):
            with self.subTest(lang=lang):
                bottom = ET.parse(FIXTURES / ("api30-" + lang + "-apple-home-bottom-run35.xml")).getroot()
                self.assertEqual(apple_home_mode(bottom), "apple")
                self.assertFalse(any(has_declaration(n) for n in bottom.iter("node")))
                # An inferred top viewport with the exact real layout id;
                # this is a selector replay, not an emulator navigation pass.
                top = ET.fromstring('<hierarchy><node scrollable="true" bounds="[0,80][320,640]"/>'
                    '<node resource-id="com.gel.iDoctor:id/btnAppleDeviceDeclaration" bounds="[12,100][308,160]"/>'
                    '</hierarchy>')
                state = [bottom]
                gestures = []
                def swipe(root, up):
                    gesture = scroll_gesture(root, up)
                    self.assertIsNotNone(gesture)
                    gestures.append((up, gesture))
                    # At bottom a swipe upward cannot move any farther.
                    if not up:
                        state[0] = top
                    return True
                found = find_bidirectional(lambda: state[0], swipe, has_declaration, 10)
                self.assertIsNotNone(found)
                self.assertTrue(has_declaration(found))
                self.assertEqual([x[0] for x in gestures], [True, False])
                self.assertLess(gestures[1][1][1], gestures[1][1][3])
                self.assertTrue(all(0 <= v <= 640 for v in gestures[1][1]))

    def test_unknown_platform_is_not_mistaken_for_android(self):
        root = ET.fromstring('<hierarchy><node resource-id="com.gel.iDoctor:id/btnReturnAndroid" '
            'text="Unexpected" bounds="[12,80][308,100]"/></hierarchy>')
        self.assertIsNone(apple_home_mode(root))
        root[0].set("text", "RETURN TO APPLE MODE")
        self.assertEqual(apple_home_mode(root), "android")

    def test_non_scrollable_or_zero_budget_never_fabricates_result(self):
        root = ET.Element("hierarchy")
        calls = []
        self.assertIsNone(find_bidirectional(lambda:root,lambda r,u: calls.append(u) or False,has_declaration,0))
        self.assertEqual(calls, [])
        self.assertIsNone(find_bidirectional(lambda:root,lambda r,u: calls.append(u) or False,has_declaration,5))
        self.assertEqual(calls, [True, False])

if __name__ == "__main__":
    unittest.main()
