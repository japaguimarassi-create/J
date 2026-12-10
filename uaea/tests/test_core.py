import tempfile
import unittest
import zipfile
from pathlib import Path

from uaea.core import BundleError, pack, unpack, verify


class BundleTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.source = self.root / "input"
        self.source.mkdir()
        (self.source / "hello.txt").write_text("UAEA test payload", encoding="utf-8")
        (self.source / "data.json").write_text('{"ok":true}', encoding="utf-8")
        self.bundle = self.root / "sample.uaea"

    def tearDown(self):
        self.temp.cleanup()

    def test_pack_verify_unpack(self):
        pack(self.source, self.bundle, "Inspect these files")
        result = verify(self.bundle)
        self.assertTrue(result["valid"])
        self.assertEqual(result["files"], 2)
        destination = self.root / "out"
        unpack(self.bundle, destination)
        self.assertEqual((destination / "payload" / "hello.txt").read_text(), "UAEA test payload")

    def test_tampering_is_detected(self):
        pack(self.source, self.bundle, "Inspect these files")
        rewritten = self.root / "tampered.uaea"
        with zipfile.ZipFile(self.bundle) as source, zipfile.ZipFile(rewritten, "w") as target:
            for item in source.infolist():
                data = source.read(item.filename)
                if item.filename.endswith("hello.txt"):
                    data = b"changed"
                target.writestr(item.filename, data)
        with self.assertRaises(BundleError):
            verify(rewritten)

    def test_path_traversal_is_rejected(self):
        pack(self.source, self.bundle, "Inspect these files")
        rewritten = self.root / "bad.uaea"
        with zipfile.ZipFile(self.bundle) as source, zipfile.ZipFile(rewritten, "w") as target:
            for item in source.infolist():
                name = "payload/../../escape.txt" if item.filename.startswith("payload/") else item.filename
                target.writestr(name, source.read(item.filename))
        with self.assertRaises(BundleError):
            verify(rewritten)

    def test_empty_task_is_rejected(self):
        with self.assertRaises(BundleError):
            pack(self.source, self.bundle, "   ")


if __name__ == "__main__":
    unittest.main()
