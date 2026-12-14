import Std

namespace Aoc

/-- Read a single input file, then print both answers on separate lines. -/
def run (args : List String) (solve : String → String × String) : IO Unit := do
  match args with
  | [path] =>
    let input ← IO.FS.readFile (System.FilePath.mk path)
    let (part1, part2) := solve input
    IO.println part1
    IO.println part2
  | _ => throw (IO.userError "Expected exactly one input file path")

end Aoc
