import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "core"))

from validator import syntax_check, run_code
from agent import clean_code


class CoreTests(unittest.TestCase):

    def test_code_extraction(self):
        code = clean_code("Here is the code:\n```python\nprint('PASS')\n```")
        self.assertEqual(code.strip(), "print('PASS')")

    def test_syntax_valid(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / "valid.py"
            p.write_text("print('PASS')\n")
            ok, _ = syntax_check(p)
            self.assertTrue(ok)

    def test_syntax_invalid(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / "invalid.py"
            p.write_text("def broken(:\n")
            ok, _ = syntax_check(p)
            self.assertFalse(ok)

    def test_execution(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d) / "run.py"
            p.write_text("print('PASS')\n")
            code, out, err = run_code(p)
            self.assertEqual(code, 0)
            self.assertIn("PASS", out)


if __name__ == "__main__":
    unittest.main()
