import os
import subprocess
import json
import ast
import math
import re

BASE = os.path.dirname(os.path.abspath(__file__))
WORKSPACE = os.path.join(BASE, "workspace")
MODEL = os.path.abspath(os.path.join(
    BASE, os.path.expanduser("~/CODING-CIRCLE/model/ABCD_CubeXnano1.0-0.5b_v1.gguf")
))
SCHEMA = os.path.join(BASE, "tool_schema.json")

os.makedirs(WORKSPACE, exist_ok=True)

SYSTEM = """
You are CubeX AI, created by CubeX Labs Inc. You are operating as FANG, a conversational AI terminal agent.

Understand natural language in English, Malayalam and Manglish.
You can use a Linux terminal to work on programming and file tasks.

Decide whether a terminal action is necessary.

Return a JSON object following the supplied JSON schema.

For terminal work:
action = run
command = actual shell command
message = empty string

For normal conversation:
action = reply
command = empty string
message = natural response

You must never claim that an action succeeded before observing its
actual terminal result.

After receiving terminal output, decide the next action.
Continue until the task is completed or you need user input.

Do not invent terminal results.
Do not use placeholder commands.
"""



def calculate(expression):
    expression = expression.strip()
    expression = re.sub(
        r"^(?:(?:what\s+is|calculate|compute|solve)\s+)+",
        "", expression, flags=re.IGNORECASE
    )
    expression = expression.rstrip(" ?=.")
    expression = (
        expression.replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("–", "-")
        .replace("^", "**")
    )
    expression = re.sub(r"([0-9)])\s*[xX]\s*([0-9(])", r"\1*\2", expression)

    if not expression or len(expression) > 500:
        return None
    if not re.fullmatch(r"[0-9a-zA-Z_\s().,+*/%\-*]+", expression):
        return None

    tree = ast.parse(expression, mode="eval")
    if sum(1 for _ in ast.walk(tree)) > 256:
        raise ValueError("Calculation is too complex")

    constants = {"pi": math.pi, "e": math.e}

    def evaluate(node):
        if isinstance(node, ast.Expression):
            value = evaluate(node.body)

        elif isinstance(node, ast.Constant) and type(node.value) in (int, float):
            value = node.value

        elif isinstance(node, ast.Name) and node.id in constants:
            value = constants[node.id]

        elif isinstance(node, ast.UnaryOp) and isinstance(node.op, (ast.UAdd, ast.USub)):
            operand = evaluate(node.operand)
            value = operand if isinstance(node.op, ast.UAdd) else -operand

        elif isinstance(node, ast.BinOp):
            left, right = evaluate(node.left), evaluate(node.right)

            if isinstance(node.op, ast.Add):
                value = left + right
            elif isinstance(node.op, ast.Sub):
                value = left - right
            elif isinstance(node.op, ast.Mult):
                value = left * right
            elif isinstance(node.op, ast.Div):
                value = left / right
            elif isinstance(node.op, ast.FloorDiv):
                value = left // right
            elif isinstance(node.op, ast.Mod):
                value = left % right
            elif isinstance(node.op, ast.Pow):
                if abs(right) > 100:
                    raise ValueError("Power limit exceeded")
                value = left ** right
            else:
                raise ValueError("Unsupported operator")

        elif isinstance(node, ast.Call) and isinstance(node.func, ast.Name):
            if len(node.args) != 1 or node.keywords:
                raise ValueError("Function requires exactly one argument")

            x = evaluate(node.args[0])
            name = node.func.id

            if name in ("sqrt", "root"):
                value = math.sqrt(x)
            elif name == "sin":
                value = math.sin(math.radians(x))
            elif name == "cos":
                value = math.cos(math.radians(x))
            elif name == "tan":
                radians = math.radians(x)
                if abs(math.cos(radians)) < 1e-12:
                    raise ValueError("Tangent is undefined at this angle")
                value = math.tan(radians)
            else:
                raise ValueError("Unsupported function")

        else:
            raise ValueError("Unsupported expression")

        if not isinstance(value, (int, float)):
            raise ValueError("Invalid result")
        if abs(value) > 1e100 or not math.isfinite(value):
            raise ValueError("Result out of range")
        return value

    result = evaluate(tree)
    if isinstance(result, float) and result.is_integer():
        result = int(result)
    return result


def calculate_pearson(text):
    lower = text.lower()
    if not any(term in lower for term in (
        "karl pearson", "pearson correlation", "correlation coefficient"
    )):
        return None

    x_match = re.search(r"(?im)^\s*X\s*[:=]\s*([^\r\n]*)", text)
    y_match = re.search(r"(?im)^\s*Y\s*[:=]\s*([^\r\n]*)", text)

    if not x_match or not y_match:
        return "Provide both datasets in one line using X=...; Y=..."

    number_pattern = r"[-+]?(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][-+]?\d+)?"

    def parse_values(raw):
        matches = list(re.finditer(number_pattern, raw))
        if not matches:
            raise ValueError("Dataset contains no numbers")

        prefix = raw[:matches[0].start()]
        if re.sub(r"[\s,]+", "", prefix):
            raise ValueError("Invalid dataset format")

        for left, right in zip(matches, matches[1:]):
            if re.sub(r"[\s,]+", "", raw[left.end():right.start()]):
                raise ValueError("Invalid dataset format")

        suffix = raw[matches[-1].end():].strip()
        if suffix and not re.match(r"^(calculate|compute|solve|please\b)", suffix, re.I):
            raise ValueError("Invalid text after dataset")

        return [float(match.group()) for match in matches]

    try:
        xs = parse_values(x_match.group(1))
        ys = parse_values(y_match.group(1))
    except ValueError as exc:
        return str(exc)

    if len(xs) != len(ys):
        return "X and Y must contain the same number of values."
    if len(xs) < 2:
        return "At least two paired observations are required."

    mean_x = math.fsum(xs) / len(xs)
    mean_y = math.fsum(ys) / len(ys)

    dx = [x - mean_x for x in xs]
    dy = [y - mean_y for y in ys]

    numerator = math.fsum(a * b for a, b in zip(dx, dy))
    sum_x2 = math.fsum(a * a for a in dx)
    sum_y2 = math.fsum(b * b for b in dy)

    if sum_x2 == 0 or sum_y2 == 0:
        return "Correlation is undefined when either dataset has zero variance."

    r = numerator / math.sqrt(sum_x2 * sum_y2)
    r = max(-1.0, min(1.0, r))

    if math.isclose(r, 1.0, abs_tol=1e-12):
        r = 1.0
    elif math.isclose(r, -1.0, abs_tol=1e-12):
        r = -1.0

    return (
        f"Observations (n) = {len(xs)}\n"
        f"Mean of X = {mean_x:.6f}\n"
        f"Mean of Y = {mean_y:.6f}\n"
        f"Sum of dx*dy = {numerator:.6f}\n"
        f"Sum of dx^2 = {sum_x2:.6f}\n"
        f"Sum of dy^2 = {sum_y2:.6f}\n"
        f"Pearson r = {r:.6f}"
    )

history = []
MAX_ACTIONS = 6

def generate():
    prompt = SYSTEM + "\n\n" + "\n".join(history[-12:]) + "\nAssistant:"

    p = subprocess.run(
        [
            "llama-cli",
            "-m", MODEL,
            "-c", "4096",
            "-n", "256",
            "--temp", "0.1",
            "--json-schema", json.dumps(json.load(open(SCHEMA))),
            "--no-display-prompt",
            "--single-turn",
            "--simple-io",
            "--no-show-timings",
            "-p", prompt
        ],
        capture_output=True,
        text=True,
        timeout=180
    )

    if p.returncode != 0:
        raise RuntimeError(p.stderr[-2000:] or "llama-cli failed")

    return p.stdout.strip()

def parse(raw):
    if not isinstance(raw, str):
        return None

    start = raw.find("{")
    end = raw.rfind("}")

    if start == -1 or end < start:
        return None

    try:
        data = json.loads(raw[start:end + 1])
    except (json.JSONDecodeError, ValueError):
        return None

    if not isinstance(data, dict):
        return None

    if set(data) != {"action", "command", "message"}:
        return None

    if data["action"] not in ("run", "reply"):
        return None

    if not isinstance(data["command"], str):
        return None

    if not isinstance(data["message"], str):
        return None

    if data["action"] == "run" and not data["command"].strip():
        return None

    if data["action"] == "reply" and data["command"].strip():
        return None

    return data

def execute(command):
    if not isinstance(command, str) or not command.strip():
        return "Execution blocked: empty command."

    if len(command) > 4000:
        return "Execution blocked: command exceeds 4000 characters."

    print("\
[Kali proposed command]")
    print(command)

    approval = input("\
Run this command in Kali? [y/N]: ").strip().lower()

    if approval != "y":
        return "Execution declined by user."

    try:
        p = subprocess.run(
            [
                "nethunter",
                "cd /home/kali/fang-workspace && " + command
            ],
            capture_output=True,
            text=True,
            timeout=120
        )

        return (
            f"Exit code: {p.returncode}\
"
            f"STDOUT:\
{p.stdout}\
"
            f"STDERR:\
{p.stderr}"
        )[:10000]

    except subprocess.TimeoutExpired:
        return "Kali execution timed out after 120 seconds."

    except Exception as e:
        return "Kali execution error: " + str(e)

def main():
    print("\nFANG v0.4 — Constrained Tool Protocol")
    print("Workspace:", "/home/kali/fang-workspace")
    print("Type exit to quit.\n")

    while True:
        try:
            user = input("You: ").strip()
        except (KeyboardInterrupt, EOFError):
            break

        if user.lower() in ("exit", "quit"):
            break

        if not user:
            continue

        if re.match(r"^\s*X\s*[:=]", user, re.I):
            x_line = user
            y_line = input("Y dataset: ").strip()

            stats_question = (
                x_line + "\n" + y_line +
                "\nCalculate Karl Pearson's correlation coefficient."
            )
            stats_answer = calculate_pearson(stats_question)

            if stats_answer is not None:
                print("\nFANG Statistics:\n" + stats_answer)
                print()
                continue

        stats_answer = calculate_pearson(user)
        if stats_answer is not None:
            print("\nFANG Statistics:\n" + stats_answer)
            print()
            continue

        try:
            result = calculate(user)
            if result is not None:
                answer = str(result)
                print("\nFANG Calculator:", answer)
                history.append("User: " + user)
                history.append("Calculator result: " + answer)
                print()
                continue
        except (SyntaxError, ValueError, ZeroDivisionError, OverflowError):
            pass

        identity_questions = (
            "who are you", "what are you", "who created you",
            "who made you", "where are you from", "your creator",
            "your company"
        )
        normalized = " ".join(user.lower().split())

        if any(q in normalized for q in identity_questions):
            answer = "I am CubeX AI, created by CubeX Labs Inc. I operate as FANG, your conversational AI terminal agent."
            print("\nFANG:", answer)
            history.append("User: " + user)
            history.append("Assistant: " + answer)
            print()
            continue

        history.append("User: " + user)

        for step in range(MAX_ACTIONS):
            try:
                raw = generate()
                data = parse(raw)

                if not data:
                    print("\nRaw output:", raw)
                    history.append("Invalid model output: " + raw)
                    break

                action = data.get("action")
                command = data.get("command", "").strip()
                message = data.get("message", "").strip()

                # Reply actions never execute commands.
                # Only an explicit "run" action can reach terminal approval.
                if action == "reply":
                    command = ""

                if action == "run" and not command:
                    history.append(
                        "Protocol error: run action requires a non-empty command."
                    )
                    continue

                # Never trust a model-generated success message for a tool action.
                if action == "run":
                    message = ""

                if action == "reply":
                    message = data.get("message", "")
                    print("\nFANG:", message)
                    history.append("Assistant: " + message)
                    break

                if action == "run":
                    command = data.get("command", "").strip()

                    if not command:
                        history.append("Tool error: empty command")
                        continue

                    result = execute(command)
                    print("\n[Terminal result]\n", result)

                    history.append("Tool command: " + command)
                    history.append("Tool result: " + result)
                    continue

                print("Unknown action:", action)
                break

            except Exception as e:
                print("\nAgent error:", e)
                break

        else:
            print("\nAction limit reached.")

        print()

if __name__ == "__main__":
    main()
