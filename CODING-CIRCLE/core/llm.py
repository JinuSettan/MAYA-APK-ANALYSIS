import subprocess
from pathlib import Path

MODEL = Path(__file__).resolve().parent.parent / "model" / "ABCD_CubeXnano1.0-0.5b_v1.gguf"

def ask(prompt, tokens=512):
    if not MODEL.exists():
        raise FileNotFoundError(f"Model missing: {MODEL}")

    result = subprocess.run(
        [
            "llama-cli",
            "-m", str(MODEL),
            "-t", "6",
            "-tb", "6",
            "-p", prompt,
            "-n", str(tokens),
            "--no-display-prompt",
            "--single-turn",
            "--simple-io"
        ],
        capture_output=True,
        text=True,
        timeout=300
    )

    if result.returncode != 0:
        raise RuntimeError(result.stderr)

    return result.stdout.strip()

if __name__ == "__main__":
    question = input("ABCD > ")
    print("\n", ask(question))
