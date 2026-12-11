import ast
import subprocess
import os
import sys
from pathlib import Path

def syntax_check(path):
    path = Path(path)
    try:
        ast.parse(path.read_text(encoding="utf-8"))
        return True, "Syntax OK"
    except SyntaxError as e:
        return False, f"SyntaxError: {e}"

def run_code(path, timeout=10):
    try:
        result = subprocess.run(
            [sys.executable, str(path)],
            capture_output=True,
            text=True,
            timeout=timeout,
            env={**os.environ, "PYTHONPATH": str(Path(path).resolve().parent.parent / "workspace") + os.pathsep + os.environ.get("PYTHONPATH", "")}
        )
        return result.returncode, result.stdout, result.stderr
    except subprocess.TimeoutExpired:
        return -1, "", "Execution timed out"
    except Exception as e:
        return -1, "", str(e)

if __name__ == "__main__":
    target = Path(sys.argv[1])
    ok, message = syntax_check(target)
    print(message)
    if ok:
        code, out, err = run_code(target)
        print("Exit code:", code)
        print(out)
        if err:
            print(err)
