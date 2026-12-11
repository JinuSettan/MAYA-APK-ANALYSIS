from pathlib import Path
import shlex
from llm import ask as ask_abcd
from darkweb_search import ahmia_search

ROOT = Path(__file__).resolve().parent.parent
WORKSPACE = (ROOT / "workspace").resolve()


def safe_path(raw="."):
    path = (WORKSPACE / raw).resolve()
    if path != WORKSPACE and WORKSPACE not in path.parents:
        raise ValueError("Access allowed only inside workspace/")
    return path


def execute(line):
    try:
        parts = shlex.split(line)
    except ValueError as exc:
        return f"Parse error: {exc}"

    if not parts:
        return ""

    command, *args = parts

    if command == "help":
        return "Commands: help, pwd, ls [path], cat <file>, write <file> <text>, ask <message>, darksearch <query>, exit"

    if command == "pwd":
        return str(WORKSPACE)

    if command == "ls":
        try:
            path = safe_path(args[0] if args else ".")
        except ValueError as exc:
            return str(exc)
        if not path.is_dir():
            return "Not a directory"
        return "\n".join(sorted(item.name for item in path.iterdir())) or "(empty)"

    if command == "cat":
        if len(args) != 1:
            return "Usage: cat <file>"
        try:
            path = safe_path(args[0])
        except ValueError as exc:
            return str(exc)
        if not path.is_file():
            return "File not found"
        return path.read_text(encoding="utf-8")

    if command == "darksearch":
        if not args:
            return "Usage: darksearch <query>"
        try:
            results = ahmia_search(" ".join(args), limit=5)
            if not results:
                return "No indexed onion results found."
            lines = []
            for i, item in enumerate(results, 1):
                lines.append(f"{i}. {item['title']}")
                lines.append(f"   Host: {item['host']}")
                lines.append(f"   URL: {item['url']}")
                if item["description"]:
                    lines.append(f"   {item['description'][:160]}")
            return "\n".join(lines)
        except Exception as exc:
            return f"Ahmia search error: {exc}"

    if command == "ask":
        if not args:
            return "Usage: ask <message>"
        try:
            return ask_abcd("Answer in English. User: " + " ".join(args), tokens=256)
        except Exception as exc:
            return f"ABCD error: {exc}"

    if command == "write":
        if len(args) < 2:
            return "Usage: write <file> <text>"
        try:
            path = safe_path(args[0])
        except ValueError as exc:
            return str(exc)
        if path.is_dir():
            return "Cannot write to a directory"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(" ".join(args[1:]), encoding="utf-8")
        return f"File written: {path.name}"

    if command == "write":
        if len(args) < 2:
            return "Usage: write <file> <text>"
        try:
            path = safe_path(args[0])
        except ValueError as exc:
            return str(exc)
        if path.is_dir():
            return "Cannot write to a directory"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(" ".join(args[1:]), encoding="utf-8")
        return f"File written: {path.name}"

    if command == "exit":
        return None

    return f"Command not allowed: {command}"


def main():
    print("ABCD Terminal v1 | workspace-only")
    print("Type help for commands.")
    while True:
        try:
            line = input("abcd$ ")
        except (EOFError, KeyboardInterrupt):
            print()
            break

        result = execute(line)
        if result is None:
            break
        if result:
            print(result)


if __name__ == "__main__":
    main()
