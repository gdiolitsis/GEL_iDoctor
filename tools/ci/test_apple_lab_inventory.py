"""Replay actual final APK #36 attempt2 XML, not an emulator test."""
import pathlib
import unittest
import xml.etree.ElementTree as ET
from ui_audit_selectors import apple_lab_numbers, collect_apple_lab_inventory

FIXTURES = pathlib.Path(__file__).parent / "fixtures"

class InventoryTest(unittest.TestCase):
    def setUp(self):
        self.entry = ET.parse(FIXTURES / "api30-el-labs-start-run36.xml").getroot()
        self.bottom = ET.parse(FIXTURES / "api30-el-labs-bottom-run36.xml").getroot()

    def test_exact_captured_entry_not_lost_after_scroll(self):
        self.assertEqual(apple_lab_numbers(self.entry), {1,2,3})
        self.assertEqual(apple_lab_numbers(self.bottom), {4,5,6})
        evidence = []
        calls = []
        # A retained offset exposes the bottom; no further movement.
        seen = collect_apple_lab_inventory(self.entry, lambda: self.bottom,
                    lambda root, up: calls.append(up) or True, evidence.append)
        self.assertEqual(seen, set(range(1,7)))
        self.assertEqual(calls, [False, True])
        self.assertEqual(evidence, [self.entry, self.bottom])

    def test_missing_and_unexpected_labs_still_fail_exact_inventory(self):
        seen = collect_apple_lab_inventory(None, lambda: self.bottom,
                                          lambda root, up: False)
        self.assertNotEqual(seen, set(range(1,7)))
        extra = ET.fromstring(ET.tostring(self.bottom))
        ET.SubElement(extra, "node", text="LAB 7 - Unexpected", bounds="[0,1][10,20]")
        seen = collect_apple_lab_inventory(self.entry, lambda: extra,
                                          lambda root, up: False)
        self.assertEqual(seen, set(range(1,8)))

if __name__ == "__main__":
    unittest.main()
