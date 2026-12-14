# Advent of Code 2026

A spoiler-free learning lab for [Advent of Code 2026](https://adventofcode.com/2026).

Lean 4 and J are the primary languages. Scala is an optional reference implementation; Rust is reserved for performance experiments. Solve independently before comparing approaches.

## Setup (macOS)

- Install Lean via [elan](https://lean-lang.org/install/). The project pins Lean 4.36.0; Lake is included. From the repository root, run:
  ```sh
  cd lean
  lake build
  cd ..
  ```
- Install J from [Jsoftware](https://www.jsoftware.com/). Use the actual J executable rather than Java's similarly named jconsole. For example:
  ```sh
  export JCONSOLE="$HOME/opt/j9.7/bin/jconsole"
  ```
  Adjust that path to your installation. J 9.7 is the intended baseline.
- Install [Scala CLI](https://scala-cli.virtuslab.org/) and Apple Command Line Tools (`xcode-select --install`) to build the Scala Native runner. Scala and Scala Native versions are pinned in `scripts/aoc.scala`.

From the repository root:
```sh
./scripts/build.sh
./aoc smoke
```

The smoke test reads an invented input, checks a small Lean theorem and J idioms, and compares the two output lines with known expectations.

## Daily workflow

1. Read the puzzle on AoC; write your own specification and test cases.
2. Copy the starter files:
   ```sh
   cp lean/Days/Template.lean lean/Days/Day01.lean
   cp j/days/template.ijs j/days/day01.ijs
   cp notes/template.md notes/day01.md
   ```
3. Save your personal input locally as `inputs/day01.txt`. Never commit it.
4. Solve in one language first (odd days Lean, even days J), then solve independently in the other.
5. For Lean, state and prove one meaningful property. For J, refactor toward array operations, predict intermediate shapes, and record reusable idioms.
6. Run both, check independently derived expectations, compare answers, and write a short retrospective.

```sh
./aoc run lean 1
./aoc run j 1
./aoc test lean 1
./aoc test j 1
./aoc compare 1
```

Pass an alternative input path as the final positional argument to run or compare.

## Shared execution contract

Each completed implementation accepts exactly one input file path as its argument. On success it emits precisely two nonempty stdout lines: part 1 and part 2, in that order, in a canonical human-readable representation (e.g. decimal numbers with a minus sign, not J's underscore). No labels or debug output on stdout. Exit nonzero on failure. Send diagnostics to stderr. Templates deliberately fail until implemented.

For independently invented fixtures, create `tests/day01/case.in` and `tests/day01/case.out` (two expected answer lines). For private fixtures use the ignored `tests/local/day01/` directory. Tests discover both locations; an empty test suite fails rather than silently succeeding.

Optional languages follow the same contract:
- Scala CLI: `scala/Day01.scala`, invoked with `scala run ... -- INPUT`; set SCALA to override the executable.
- Rust: a Cargo project in `rust/`, with a `day01` binary at `rust/src/bin/day01.rs`; set CARGO to override the executable.
- Example: `./aoc compare 1 --languages lean j scala rust` after adding those implementations.

Rebuild with `./scripts/build.sh` after editing the runner. The generated `./aoc` executable runs without a JVM. Only optional Scala and Rust solutions need their respective toolchains at run time. No mathlib or external J add-ons are required initially; add dependencies deliberately when the learning task calls for them.

## Learning material

- Lean: [Functional Programming in Lean](https://lean-lang.org/functional_programming_in_lean/), [Theorem Proving in Lean 4](https://lean-lang.org/theorem_proving_in_lean4/), [Language Reference](https://lean-lang.org/doc/reference/latest/).
- J: [J Vocabulary](https://www.jsoftware.com/help/dictionary/vocabul.htm), [Learning J](https://www.jsoftware.com/help/learning/contents.htm), [J Phrases](https://www.jsoftware.com/docs/help902/phrases/contents.htm), and the executable local [idiom notebook](j/idioms/README.md).
- See [AGENTS.md](AGENTS.md) for tutor-mode rules.

## Public repository policy

Commit original code, original notes and independently constructed tests only. Do not commit AoC puzzle text, downloaded inputs, official examples copied verbatim, personal outputs/answer logs, cookies or session tokens. Follow [AoC's about page](https://adventofcode.com/2026/about). Do not fetch puzzles or submit answers automatically.
