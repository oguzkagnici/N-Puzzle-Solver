package npuzzle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SolverTest {

    private static Board board(int... tiles) {
        int dimension = (int) Math.sqrt(tiles.length);
        int[][] grid = new int[dimension][dimension];
        for (int index = 0; index < tiles.length; index++) {
            grid[index / dimension][index % dimension] = tiles[index];
        }
        return new Board(grid);
    }

    @Test
    void solvesTheSampleBoardInTwoMoves() {
        Solver solver = new Solver(board(1, 2, 3, 4, 0, 6, 7, 5, 8));
        assertEquals(2, solver.moves());
        assertEquals(3, solver.solution().size());
        assertEquals(board(1, 2, 3, 4, 0, 6, 7, 5, 8), solver.solution().get(0));
        assertEquals(board(1, 2, 3, 4, 5, 6, 7, 8, 0), solver.solution().get(2));
    }

    @Test
    void solvedBoardNeedsNoMoves() {
        Solver solver = new Solver(board(1, 2, 3, 4, 5, 6, 7, 8, 0));
        assertEquals(0, solver.moves());
        assertEquals(1, solver.solution().size());
    }

    @Test
    void everyStepOnThePathIsOneSlide() {
        Solver solver = new Solver(board(8, 1, 3, 4, 0, 2, 7, 6, 5));
        List<Board> path = solver.solution();
        assertEquals(solver.moves() + 1, path.size());
        for (int index = 1; index < path.size(); index++) {
            assertTrue(path.get(index - 1).neighbours().contains(path.get(index)),
                    "step " + index + " is not a single slide");
        }
        assertTrue(path.get(path.size() - 1).isGoal());
    }

    @Test
    void rejectsUnsolvableBoards() {
        assertThrows(IllegalArgumentException.class, () -> new Solver(board(1, 2, 3, 4, 5, 6, 8, 7, 0)));
        assertThrows(IllegalArgumentException.class, () -> new Solver(null));
    }
}
