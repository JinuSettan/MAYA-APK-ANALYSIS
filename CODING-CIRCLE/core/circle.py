from pathlib import Path
from llm import ask

ROOT = Path(__file__).resolve().parent.parent
WORKSPACE = ROOT / "workspace"
BACKUPS = ROOT / "backups"

WORKSPACE.mkdir(exist_ok=True)
BACKUPS.mkdir(exist_ok=True)

def build_prompt(task):
    return f"""You are a Python coding agent.
Complete the user's programming task.

Requirements:
- Output complete Python code.
- Do not omit required functions.
- Do not use placeholders or ellipses.
- Avoid unnecessary duplicate code.
- Output code only, without markdown fences.

TASK:
{task}
"""

def generate(task):
    return ask(build_prompt(task), tokens=1200)

def save_code(code, filename="solution.py"):
    path = WORKSPACE / filename
    path.write_text(code.strip() + "\n", encoding="utf-8")
    return path

def run_task():
    task = input("CODING-CIRCLE TASK > ").strip()
    if not task:
        print("Empty task.")
        return

    print("\nGenerating code...\n")
    code = generate(task)
    path = save_code(code)

    print(f"Saved: {path}")
    print("\n--- GENERATED CODE ---\n")
    print(code)

if __name__ == "__main__":
    run_task()
