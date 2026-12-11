# CODING-CIRCLE

A local Python coding-agent workspace powered by the ABCD GGUF model.

## Components
- core/agent.py: Code generation, validation and syntax-error repair.
- core/circle.py: Code generation and saving.
- core/llm.py: Local inference using llama-cli.
- core/validator.py: Syntax checking and code execution.
- core/tester.py: Unit-test generation and execution.
- core/repair.py: Code repair generation.
- core/terminal.py: Workspace command interface.
- core/darkweb_search.py: Ahmia search through Tor SOCKS5.
- tests/test_core.py: Core unit tests.

## Requirements
- Python 3
- llama-cli available on PATH
- ABCD model at model/ABCD_CubeXnano1.0-0.5b_v1.gguf

The model and datasets are not included in this source-only copy.

## Run tests
PYTHONPATH=core python -m unittest discover -s tests -v

## Start
Run separately: python core/agent.py
Run separately: python core/circle.py
Run separately: python core/terminal.py

## Safety
Generated Python code executes locally. The validator is not a security sandbox. Do not execute untrusted code.

## Ahmia search
Requires curl and a running Tor SOCKS5 proxy at 127.0.0.1:9050.

Model weights, datasets, caches, workspace files and development backups are excluded.
