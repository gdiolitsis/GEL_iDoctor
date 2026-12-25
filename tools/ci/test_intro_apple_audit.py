"""Run #34 XML regression fixtures; no simulated result counts as APK UI pass."""
import pathlib, unittest
import xml.etree.ElementTree as ET
from ui_audit_selectors import (has_widget_offer, has_welcome_dialog, hide_checkbox,
                                intro_button, dismiss_scoped_intro, apple_lab_numbers)

FIXTURES=pathlib.Path(__file__).parent/"fixtures"
def fixture(name):
    return ET.parse(FIXTURES/(name+".xml")).getroot()

class ModalReplay:
    def __init__(self,root):
        self.root=root
        self.tapped=[]
        self.back_count=0
        self.evidence=[]
    def dump(self):
        return self.root
    def tap(self,n):
        self.tapped.append(n.get("text"))
        if n.get("checkable")=="true":
            n.set("checked","true")
        elif n.get("text") in ("OK","Later","ΑΡΓΟΤΕΡΑ"):
            self.root=ET.Element("hierarchy")
        else:
            raise AssertionError("Unexpected action: " + n.get("text",""))
    def back(self):
        self.back_count+=1
        self.root=ET.Element("hierarchy")
    def scroll(self,root):
        raise AssertionError("Fixture should not need scrolling")
    def run(self):
        return dismiss_scoped_intro(self.root,self.dump,self.tap,self.back,
                                    self.scroll,self.evidence.append)

class IntroAppleAuditTest(unittest.TestCase):
    def test_api30_greek_widget_is_genuinely_clipped_and_scoped_cancel_is_not_pass(self):
        root=fixture("api30-el-widget-clipped")
        self.assertTrue(has_widget_offer(root))
        self.assertIsNone(intro_button(root,r"^Αργότερα$"))
        self.assertIsNotNone(hide_checkbox(root))
        replay=ModalReplay(root)
        self.assertEqual(replay.run(),("widget-offer",False))
        self.assertEqual(replay.tapped,["Να μην εμφανιστεί ξανά"])
        self.assertEqual(replay.back_count,1)
        self.assertEqual(replay.evidence,["widget-offer-action-unreachable"])

    def test_api30_english_welcome_recognized_even_if_title_scrolled_out(self):
        root=fixture("api30-en-welcome-scrolled")
        self.assertTrue(has_welcome_dialog(root))
        replay=ModalReplay(root)
        self.assertEqual(replay.run(),("welcome",True))
        self.assertIn("OK",replay.tapped)
        self.assertEqual(replay.back_count,0)

    def test_widget_footer_identifies_dialog_when_title_scrolled_out(self):
        root=ET.fromstring('<hierarchy>'
            '<node text="Do not show again" checkable="true" checked="false" bounds="[10,20][200,50]"/>'
            '<node text="ADD WIDGET" clickable="true" bounds="[10,320][300,380]"/>'
            '<node text="Later" clickable="true" bounds="[10,390][300,450]"/>'
            '</hierarchy>')
        replay=ModalReplay(root)
        self.assertEqual(replay.run(),("widget-offer",True))
        self.assertNotIn("ADD WIDGET",replay.tapped)

    def test_unrelated_checkbox_and_ok_are_never_clicked(self):
        root=ET.fromstring('<hierarchy><node text="Do not show again" checkable="true" bounds="[10,20][200,50]"/>'
            '<node text="OK" clickable="true" bounds="[10,320][300,380]"/></hierarchy>')
        replay=ModalReplay(root)
        self.assertIsNone(replay.run())
        self.assertEqual(replay.tapped,[])

    def test_api36_evidence_is_exactly_six_numbered_labs(self):
        root=fixture("api36-en-six-apple-labs")
        self.assertEqual(apple_lab_numbers(root),set(range(1,7)))
        ET.SubElement(root,"node",text="LAB 7 - obsolete",bounds="[10,10][50,50]")
        self.assertNotEqual(apple_lab_numbers(root),set(range(1,7)))

if __name__ == "__main__":
    unittest.main()
