import subprocess
import os

WORKSPACE = os.path.abspath("./workspace")
os.makedirs(WORKSPACE, exist_ok=True)

print("FANG TERMINAL AGENT v0.1")
print("Workspace:", WORKSPACE)
print("Type exit to quit.\n")

while True:
    cmd = input("Command> ").strip()

    if cmd.lower() in ("exit", "quit"):
        break

    if not cmd:
        continue

    try:
        result = subprocess.run(
            cmd,
            shell=True,
            cwd=WORKSPACE,
            capture_output=True,
            text=True,
            timeout=30
        )

        print("\n--- OUTPUT ---")
        print(result.stdout)
        if result.stderr:
            print("--- ERROR ---")
            print(result.stderr)
        print("Exit code:", result.returncode)
        print("-------------\n")

    except Exception as e:
        print("Execution error:", e)
