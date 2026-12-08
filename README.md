# N-Puzzle Solver

An optimal solver for the sliding puzzle (also called the *n*-puzzle or the
15-puzzle). The program reads a board from a text file, searches for a shortest
sequence of moves with A* and writes the move count and every intermediate board
to an output file.

The project started as a university assignment. The search code has since been
rewritten so that it actually is A*: the original expanded the wrong node and
never recorded which boards it had already seen, so it could revisit states and
return paths that were longer than necessary.

## Features

- Optimal solutions for any square board size (3x3, 4x4, 5x5, ...).
- Manhattan distance heuristic, admissible and consistent.
- Rejects boards that cannot be solved instead of searching forever.
- Immutable `Board` type, so a solution path is safe to keep around.
- Unit tests for the board, the heuristic, the solvability rule and the search.

## Requirements

- JDK 17 or newer
- Maven 3.6 or newer

## Build and run

```sh
mvn package
java -jar target/n-puzzle-solver-1.0.0.jar input.txt output.txt
```

Both arguments are optional; they default to `input.txt` and `output.txt`.

## Input format

The first line is the board dimension `n`, followed by `n` lines of `n` tiles.
The empty cell is written as `0`.

```
3
1 2 3
4 0 6
7 5 8
```

## Output format

The first line reports the length of the shortest solution. Each following block
is a board on the solution path, starting with the initial board and ending with
the goal. Blocks are separated by a blank line.

```
Minimum number of moves = 2
3
 1 2 3
 4 0 6
 7 5 8

3
 1 2 3
 4 5 6
 7 0 8

3
 1 2 3
 4 5 6
 7 8 0
```

## Project layout

```
.
├── input.txt
├── output.txt
├── pom.xml
└── src
    ├── main/java/npuzzle
    │   ├── Board.java      # immutable board, heuristic, neighbours, solvability
    │   ├── Main.java       # command line entry point
    │   ├── PuzzleIO.java   # reading boards and writing solutions
    │   ├── SearchNode.java # a node of the search tree
    │   └── Solver.java     # A* search
    └── test/java/npuzzle
        ├── BoardTest.java
        └── SolverTest.java
```

## How it works

A* explores boards in order of `f = g + h`, where `g` is the number of moves made
so far and `h` is the sum of the Manhattan distances between each tile and its
goal position. `h` never overestimates the remaining work, so the first goal the
search reaches is reached in the fewest possible moves.

Because the heuristic is consistent, a board never has to be expanded twice. The
solver keeps a `HashSet` of expanded boards and skips any board that is already
in it. Nodes with equal `f` are ordered by `h`, which keeps the search focused on
boards that look closer to the goal.

Solvability follows the standard parity argument. Flatten the board and count the
inversions, that is, pairs of tiles `a, b` with `a` before `b` and `a > b`,
ignoring the empty cell:

- odd dimension: the board is solvable when the inversion count is even;
- even dimension: the board is solvable when the inversion count plus the row of
  the empty cell counted from the bottom is odd.

## Tests

```sh
mvn test
```

`BoardTest` covers dimensions, the heuristic, neighbours, immutability, equality,
the text format and the solvability rule. `SolverTest` checks the sample board,
a board that is already solved, that consecutive boards on the path differ by a
single slide, and the rejection of unsolvable boards.

## Notes

- The search is exhaustive in the worst case; 4x4 boards with a large Manhattan
  distance can take a few seconds.
- `output.txt` in this repository is the result of solving `input.txt`.
