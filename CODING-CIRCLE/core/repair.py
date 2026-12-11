from llm import ask

def repair_code(code, error, task):
    prompt = f"""You are a Python debugging and code repair engine.

Original task:
{task}

Current code:
{code}

Execution or validation error:
{error}

Rethink and repair:
- Re-read the task, current code, and error carefully.
- Identify the likely root cause before changing code.
- Check whether the error comes from the solution or generated tests.
- Preserve existing correct functionality.
- Return the complete corrected Python program, not tests.
- Do not use placeholders, ellipses, or duplicate functions.
- Check that the correction addresses the reported error.
- Return Python code only, without markdown fences.
"""
    return ask(prompt, tokens=1500)

if __name__ == "__main__":
    print("Repair engine ready.")
