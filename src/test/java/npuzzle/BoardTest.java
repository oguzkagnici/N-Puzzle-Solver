package npuzzle;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardTest {

    private static Board board(int... tiles) {
        int dimension = (int) Math.sqrt(tiles.length);
        int[][] grid = new int[dimension][dimension];
        for (int index = 0; index < tiles.length; index++) {
            grid[index / dimension][index % dimension] = tiles[index];
        }
        return new Board(grid);
    }

    @Test
    void reportsDimension() {
        assertEquals(3, board(1, 2, 3, 4, 5, 6, 7, 8, 0).dimension());
        assertEquals(4, board(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 0).dimension());
    }

    @Test
    void computesManhattanDistance() {
        assertEquals(0, board(1, 2, 3, 4, 5, 6, 7, 8, 0).manhattan());
        assertEquals(1, board(1, 2, 3, 4, 5, 6, 7, 0, 8).manhattan());
        assertEquals(2, board(1, 2, 3, 4, 0, 6, 7, 5, 8).manhattan());
    }

    @Test
    void recognisesTheGoal() {
        assertTrue(board(1, 2, 3, 4, 5, 6, 7, 8, 0).isGoal());
        assertFalse(board(1, 2, 3, 4, 5, 6, 7, 0, 8).isGoal());
    }

    @Test
    void listsNeighboursOfTheEmptyCell() {
        assertEquals(2, board(1, 2, 3, 4, 5, 6, 7, 8, 0).neighbours().size());
        assertEquals(3, board(1, 0, 3, 4, 5, 6, 7, 8, 2).neighbours().size());
        assertEquals(4, board(1, 2, 3, 4, 0, 6, 7, 5, 8).neighbours().size());
    }

    @Test
    void neighboursAreOneSlideAway() {
        Board start = board(1, 2, 3, 4, 0, 6, 7, 5, 8);
        List<Board> neighbours = start.neighbours();
        assertEquals(4, neighbours.size());
        assertTrue(neighbours.contains(board(1, 2, 3, 4, 5, 6, 7, 0, 8)));
        assertTrue(neighbours.contains(board(1, 0, 3, 4, 2, 6, 7, 5, 8)));
    }

    @Test
    void ignoresChangesToTheSourceArray() {
        int[][] grid = {{1, 2, 3}, {4, 0, 6}, {7, 5, 8}};
        Board board = new Board(grid);
        grid[0][0] = 9;
        assertEquals(1, board.tileAt(0, 0));
        int[][] copy = board.tiles();
        copy[0][0] = 9;
        assertEquals(1, board.tileAt(0, 0));
    }

    @Test
    void comparesByTileLayout() {
        assertEquals(board(1, 2, 3, 4, 0, 6, 7, 5, 8), board(1, 2, 3, 4, 0, 6, 7, 5, 8));
        assertEquals(board(1, 2, 3, 4, 0, 6, 7, 5, 8).hashCode(), board(1, 2, 3, 4, 0, 6, 7, 5, 8).hashCode());
        assertNotEquals(board(1, 2, 3, 4, 0, 6, 7, 5, 8), board(1, 2, 3, 4, 5, 6, 7, 0, 8));
    }

    @Test
    void rendersInTheAssignmentFormat() {
        assertEquals("3\n 1 2 3\n 4 0 6\n 7 5 8\n", board(1, 2, 3, 4, 0, 6, 7, 5, 8).toString());
    }

    @Test
    void rejectsInvalidGrids() {
        assertThrows(IllegalArgumentException.class, () -> new Board(new int[0][]));
        assertThrows(IllegalArgumentException.class, () -> new Board(new int[][] {{1, 2}, {3}}));
        assertThrows(IllegalArgumentException.class, () -> new Board(new int[][] {{1, 2}, {3, 4}}));
    }

    @Test
    void detectsUnsolvableBoards() {
        assertFalse(board(1, 2, 3, 4, 5, 6, 8, 7, 0).isSolvable());
        assertTrue(board(1, 2, 3, 4, 5, 6, 7, 8, 0).isSolvable());
        assertTrue(board(1, 2, 3, 4, 0, 6, 7, 5, 8).isSolvable());
    }

    @Test
    void keepsTilesAccessible() {
        int[][] tiles = board(1, 2, 3, 4, 5, 6, 7, 8, 0).tiles();
        assertArrayEquals(new int[] {1, 2, 3}, tiles[0]);
    }
}
