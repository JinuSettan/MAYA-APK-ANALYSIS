from pathlib import Path
from datetime import datetime
import re
import sys

from llm import ask
from validator import syntax_check, run_code
from repair import repair_code
from tester import generate_tests

ROOT = Path(__file__).resolve().parent.parent
WORKSPACE = ROOT / "workspace"
BACKUPS = ROOT / "backups"
TESTS = ROOT / "tests"
MAX_REPAIRS = 3

WORKSPACE.mkdir(exist_ok=True)
BACKUPS.mkdir(exist_ok=True)
TESTS.mkdir(exist_ok=True)

def clean_code(text):
    text = text.strip()
    blocks = re.findall(r"```(?:python)?\s*(.*?)```", text, re.DOTALL | re.IGNORECASE)
    if blocks:
        text = max(blocks, key=len)
    return text.strip() + "\n"

def backup(path):
    if path.exists():
        stamp = datetime.now().strftime("%Y%m%d_%H%M%S_%f")
        target = BACKUPS / f"{path.stem}_{stamp}{path.suffix}"
        target.write_text(path.read_text(encoding="utf-8"), encoding="utf-8")

def agent(task):
    path = WORKSPACE / "solution.py"
    test_path = TESTS / "generated_test.py"

    print("\n[1] Generating solution...")
    code = clean_code(ask(
        "Write complete Python code for this task.\n"
        "Return code only. Avoid placeholders.\n\nTASK:\n" + task,
        tokens=1800
    ))

    for attempt in range(MAX_REPAIRS + 1):
        backup(path)
        path.write_text(code, encoding="utf-8")

        print(f"\n[2] Syntax check | attempt {attempt + 1}")
        ok, message = syntax_check(path)
        print(message)

        feedback = ""

        if not ok:
            feedback = "Syntax validation failed:\n" + message
        else:
            print("\n[3] Generating task tests...")
            try:
                test_path = generate_tests(task, code)
                test_ok, test_message = syntax_check(test_path)

                if not test_ok:
                    feedback = "Generated test syntax failed:\n" + test_message
                    print(feedback)
                    print("Stopping safely: generated tests have invalid syntax; solution not repaired.")
                    return False
                else:
                    print("\n[4] Running generated tests...")
                    result, output, error = run_code(test_path, timeout=15)
                    print("Test exit code:", result)
                    if output:
                        print(output)
                    if error:
                        print(error)

                    if result == 0:
                        print("\n[5] TESTS PASS")
                        print("Solution:", path)
                        print("Tests:", test_path)
                        return True

                    feedback = (
                        f"Test exit code: {result}\n"
                        f"Test output:\n{output}\n"
                        f"Test error:\n{error}"
                    )
                    print("Stopping safely: tests failed; failure may be in generated tests.")
                    print("Solution left unchanged; review the generated tests before repairing.")
                    return False
            except Exception as exc:
                feedback = f"Test generation or execution failed: {exc}"
                print(feedback)
                print("Stopping safely: test generation/execution failed; solution not repaired.")
                return False

        if attempt >= MAX_REPAIRS:
            print("\nRepair limit reached.")
            print("Last solution:", path)
            print("Test file:", test_path)
            return False

        print(f"\n[6] Repairing | attempt {attempt + 1}")
        repaired = clean_code(repair_code(code, feedback, task))
        if any(marker in repaired for marker in (
            "unittest.TestCase", "unittest.main()", "generated_test.py"
        )):
            print("Repair rejected: response looks like test code; keeping current solution.")
            return False
        code = repaired

    return False

if __name__ == "__main__":
    print("CODING-CIRCLE | ABCD")
    task = input("\nTask > ").strip()
    if task:
        agent(task)
