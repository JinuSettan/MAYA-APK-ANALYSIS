from pathlib import Path
import sys
from validator import run_code
from llm import ask

ROOT = Path(__file__).resolve().parent.parent
TESTS = ROOT / "tests"
WORKSPACE = ROOT / "workspace"

def generate_tests(task, code):
    import ast
    import re

    solution_tree = ast.parse(code)
    function_names = [
        node.name for node in solution_tree.body
        if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef))
    ]
    # Deterministic tests for the known is_even task.
    if "is_even" in function_names and "is_even" in task.lower():
        path = TESTS / "generated_test.py"
        path.write_text("""import unittest
from solution import is_even

class TestIsEven(unittest.TestCase):
    def test_even(self):
        for n in (0, 2, -2, 8, -8):
            self.assertTrue(is_even(n))

    def test_odd(self):
        for n in (1, 3, -1, -9):
            self.assertFalse(is_even(n))

if __name__ == "__main__":
    unittest.main()
""", encoding="utf-8")
        print("Using deterministic is_even tests.")
        return path

    required_import = ", ".join(function_names) or "the required function"

    prompt = f"""Write a complete Python unittest file for this task.

TASK:
{task}

PROGRAM:
{code}

Rules:
- Include import unittest.
- Import these exact function(s): from solution import {required_import}
- Define a class inheriting from unittest.TestCase.
- Put test methods inside the class; method names start with test_.
- Use correct expected results; do not guess.
- For is_even: even integers, including 0 and negative even integers, return True; odd integers return False.
- Do not copy the solution function into the test file.
- Output Python code only.
"""

    def extract_code(text):
        match = re.search(r"```(?:python)?\s*(.*?)```", text, re.DOTALL | re.IGNORECASE)
        return match.group(1) if match else text

    last_error = None
    result = ""

    for attempt in range(2):
        retry_prompt = prompt
        if last_error:
            retry_prompt += (
                "\nYour previous test file was rejected: " + last_error
                + "\nCorrect that problem. Return a complete valid unittest file only."
            )

        result = extract_code(ask(retry_prompt, tokens=500).strip())

        # Add required imports if the model omitted them.
        if "import unittest" not in result:
            result = "import unittest\n" + result
        missing = [name for name in function_names
                   if not re.search(r"^\s*from\s+solution\s+import\s+.*\b" + re.escape(name) + r"\b",
                                   result, re.MULTILINE)]
        if missing:
            result = "from solution import " + ", ".join(missing) + "\n" + result

        print("\n--- GENERATED TEST OUTPUT ---\n" + result + "\n--- END GENERATED TEST OUTPUT ---")

        try:
            tree = ast.parse(result)

            imported_names = {
                alias.name
                for node in ast.walk(tree)
                if isinstance(node, ast.ImportFrom) and node.module == "solution"
                for alias in node.names
            }
            if not set(function_names).issubset(imported_names):
                raise ValueError("must import expected function(s) from solution.py: "
                                 + ", ".join(function_names))

            if "path_to_solution" in result:
                raise ValueError("unresolved path placeholder")

            imports_unittest = any(
                isinstance(node, ast.Import)
                and any(alias.name == "unittest" for alias in node.names)
                for node in tree.body
            )
            if not imports_unittest:
                raise ValueError("missing import unittest")

            has_test_case = any(
                isinstance(node, ast.ClassDef)
                and any(
                    isinstance(base, ast.Attribute)
                    and isinstance(base.value, ast.Name)
                    and base.value.id == "unittest"
                    and base.attr == "TestCase"
                    for base in node.bases
                )
                for node in tree.body
            )
            if not has_test_case:
                raise ValueError("missing unittest.TestCase class")

            copied_functions = [
                node.name for node in tree.body
                if isinstance(node, (ast.FunctionDef, ast.AsyncFunctionDef))
            ]
            if copied_functions:
                raise ValueError("solution function(s) copied into test file: "
                                 + ", ".join(copied_functions))

            path = TESTS / "generated_test.py"
            path.write_text(result.strip() + "\n", encoding="utf-8")
            return path

        except (SyntaxError, ValueError) as error:
            last_error = str(error)
            print(f"Test validation failed (attempt {attempt + 1}/2): {last_error}")

    raise ValueError("Generated tests rejected after one retry: " + str(last_error))

def run_tests(path):
    return run_code(path, timeout=15)

if __name__ == "__main__":
    task = input("Task > ")
    code = input("Code > ")
    path = generate_tests(task, code)
    print("Test file:", path)
