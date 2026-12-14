#!/usr/bin/env python3
"""Small, dependency-free runner for the learning repository."""
import argparse
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
LANGS = ("lean", "j", "scala", "rust")
PRIMARY = ("lean", "j")
TIMEOUT = 120


def day_id(value):
    number = int(value)
    if not 1 <= number <= 25:
        raise argparse.ArgumentTypeError("day must be in 1..25")
    return f"{number:02d}"


def answers(text):
    # Keep spaces meaningful; normalize only platform line endings.
    lines = text.splitlines()
    if len(lines) != 2 or any(not line.strip() for line in lines):
        raise ValueError("expected exactly two nonempty answer lines")
    return tuple(lines)


def command(lang, day, path):
    if lang == "lean":
        cwd = ROOT / "lean"
        source = "Smoke.lean" if day is None else f"Days/Day{day}.lean"
        cmd = ["lake", "env", "lean", "--run", source, str(path)]
    elif lang == "j":
        cwd = ROOT / "j"
        source = "smoke.ijs" if day is None else f"days/day{day}.ijs"
        cmd = [os.environ.get("JCONSOLE", "jconsole"), source, str(path)]
    elif lang == "scala" and day is not None:
        cwd = ROOT
        source = f"scala/Day{day}.scala"
        cmd = [os.environ.get("SCALA", "scala"), "run", source, "--", str(path)]
    elif lang == "rust" and day is not None:
        cwd = ROOT / "rust"
        source = f"src/bin/day{day}.rs"
        cmd = [os.environ.get("CARGO", "cargo"), "run", "--quiet", "--bin",
               f"day{day}", "--", str(path)]
    else:
        raise ValueError(f"no smoke fixture for {lang}")
    if not (cwd / source).is_file():
        raise FileNotFoundError(cwd / source)
    return cmd, cwd


def run(lang, day, path):
    path = path.resolve(strict=True)
    cmd, cwd = command(lang, day, path)
    result = subprocess.run(
        cmd, cwd=cwd, stdin=subprocess.DEVNULL, capture_output=True,
        text=True, timeout=TIMEOUT, check=False,
    )
    if result.stderr:
        print(result.stderr, file=sys.stderr, end="")
    if result.returncode:
        raise RuntimeError(f"{lang} exited {result.returncode}: {result.stdout}")
    try:
        return answers(result.stdout)
    except ValueError as exc:
        raise RuntimeError(f"{lang}: {exc}; stdout={result.stdout!r}") from exc


def check(lang, day, path, expected_path):
    expected = answers(expected_path.read_text(encoding="utf-8"))
    actual = run(lang, day, path)
    if actual != expected:
        raise RuntimeError(f"{lang}: {path.name}: expected {expected!r}, got {actual!r}")
    print(f"PASS {lang}: {path.name}")


def input_arg(args):
    return Path(args.input) if args.input else ROOT / "inputs" / f"day{args.day}.txt"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    subs = parser.add_subparsers(dest="action", required=True)
    for action in ("run", "test"):
        p = subs.add_parser(action)
        p.add_argument("language", choices=LANGS)
        p.add_argument("day", type=day_id)
        if action == "run":
            p.add_argument("input", nargs="?")
    p = subs.add_parser("compare")
    p.add_argument("day", type=day_id)
    p.add_argument("input", nargs="?")
    p.add_argument("--languages", nargs="+", choices=LANGS, default=PRIMARY)
    p = subs.add_parser("smoke")
    p.add_argument("--languages", nargs="+", choices=PRIMARY, default=PRIMARY)
    args = parser.parse_args()
    try:
        if args.action == "run":
            print(*run(args.language, args.day, input_arg(args)), sep="\n")
        elif args.action == "compare":
            if len(set(args.languages)) < 2:
                raise ValueError("compare needs at least two distinct languages")
            results = {lang: run(lang, args.day, input_arg(args))
                       for lang in args.languages}
            if len(set(results.values())) != 1:
                raise RuntimeError(f"implementations disagree: {results!r}")
            print("AGREE:", ", ".join(results))
            print(*next(iter(results.values())), sep="\n")
        elif args.action == "test":
            fixtures = []
            for base in (ROOT / "tests", ROOT / "tests" / "local"):
                fixtures += sorted((base / f"day{args.day}").glob("*.in"))
            if not fixtures:
                raise ValueError("no fixtures; add original .in/.out pairs")
            for fixture in fixtures:
                check(args.language, args.day, fixture, fixture.with_suffix(".out"))
        else:
            for lang in args.languages:
                check(lang, None, ROOT / "tests/smoke.in", ROOT / "tests/smoke.out")
    except (OSError, ValueError, RuntimeError, subprocess.TimeoutExpired) as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
