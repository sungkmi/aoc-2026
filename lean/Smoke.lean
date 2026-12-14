import Aoc

-- An unrelated example, not an AoC puzzle.
example (n : Nat) : n + 0 = n := by simp

def main (args : List String) : IO Unit :=
  Aoc.run args fun text => (toString text.length, toString (2 + 3 : Nat))
