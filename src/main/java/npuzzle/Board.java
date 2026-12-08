package npuzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * An immutable sliding puzzle configuration.
 *
 * <p>The board is a square grid of {@code dimension x dimension} cells holding the
 * numbers {@code 1 .. dimension^2 - 1} and a single {@code 0} that marks the empty
 * cell. Two boards are equal when every tile is in the same place.
 */
public final class Board {

    private static final int EMPTY = 0;

    private final int[][] tiles;
    private final int emptyRow;
    private final int emptyColumn;

    /**
     * Creates a board from a square grid. The grid is copied, so later changes to
     * {@code tiles} do not affect the board.
     *
     * @throws IllegalArgumentException when the grid is not square or does not
     *                                  contain exactly one empty cell
     */
    public Board(int[][] tiles) {
        if (tiles == null || tiles.length == 0) {
            throw new IllegalArgumentException("the board must not be empty");
        }
        int size = tiles.length;
        this.tiles = new int[size][size];

        int emptyRow = -1;
        int emptyColumn = -1;
        for (int row = 0; row < size; row++) {
            if (tiles[row] == null || tiles[row].length != size) {
                throw new IllegalArgumentException("the board must be square");
            }
            for (int column = 0; column < size; column++) {
                int tile = tiles[row][column];
                if (tile == EMPTY) {
                    if (emptyRow != -1) {
                        throw new IllegalArgumentException("the board must contain exactly one empty cell");
                    }
                    emptyRow = row;
                    emptyColumn = column;
                }
                this.tiles[row][column] = tile;
            }
        }
        if (emptyRow == -1) {
            throw new IllegalArgumentException("the board must contain exactly one empty cell");
        }
        this.emptyRow = emptyRow;
        this.emptyColumn = emptyColumn;
    }

    public int dimension() {
        return tiles.length;
    }

    public int tileAt(int row, int column) {
        return tiles[row][column];
    }

    /** Returns a copy of the tiles so that the board stays immutable. */
    public int[][] tiles() {
        int[][] copy = new int[dimension()][dimension()];
        for (int row = 0; row < dimension(); row++) {
            copy[row] = Arrays.copyOf(tiles[row], dimension());
        }
        return copy;
    }

    /**
     * Sum of the Manhattan distances between every tile and its goal position.
     * This is an admissible heuristic for the A* search.
     */
    public int manhattan() {
        int distance = 0;
        for (int row = 0; row < dimension(); row++) {
            for (int column = 0; column < dimension(); column++) {
                int tile = tiles[row][column];
                if (tile != EMPTY) {
                    distance += Math.abs(row - goalRow(tile)) + Math.abs(column - goalColumn(tile));
                }
            }
        }
        return distance;
    }

    private int goalRow(int tile) {
        return (tile - 1) / dimension();
    }

    private int goalColumn(int tile) {
        return (tile - 1) % dimension();
    }

    public boolean isGoal() {
        for (int row = 0; row < dimension(); row++) {
            for (int column = 0; column < dimension(); column++) {
                int expected = row * dimension() + column + 1;
                int actual = tiles[row][column];
                if (row == dimension() - 1 && column == dimension() - 1) {
                    expected = EMPTY;
                }
                if (actual != expected) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Boards reachable by sliding one neighbouring tile into the empty cell. */
    public List<Board> neighbours() {
        List<Board> neighbours = new ArrayList<>(4);
        if (emptyRow > 0) {
            neighbours.add(moved(emptyRow - 1, emptyColumn));
        }
        if (emptyRow < dimension() - 1) {
            neighbours.add(moved(emptyRow + 1, emptyColumn));
        }
        if (emptyColumn > 0) {
            neighbours.add(moved(emptyRow, emptyColumn - 1));
        }
        if (emptyColumn < dimension() - 1) {
            neighbours.add(moved(emptyRow, emptyColumn + 1));
        }
        return neighbours;
    }

    private Board moved(int row, int column) {
        int[][] copy = tiles();
        copy[emptyRow][emptyColumn] = copy[row][column];
        copy[row][column] = EMPTY;
        return new Board(copy);
    }

    /**
     * A board is solvable when the number of inversions is even for an odd
     * dimension, and when inversions plus the row of the empty cell counted from
     * the bottom is odd for an even dimension.
     */
    public boolean isSolvable() {
        int inversions = 0;
        int[] flat = new int[dimension() * dimension()];
        int index = 0;
        for (int[] row : tiles) {
            for (int tile : row) {
                flat[index++] = tile;
            }
        }
        for (int i = 0; i < flat.length; i++) {
            for (int j = i + 1; j < flat.length; j++) {
                if (flat[i] != EMPTY && flat[j] != EMPTY && flat[i] > flat[j]) {
                    inversions++;
                }
            }
        }
        if (dimension() % 2 == 1) {
            return inversions % 2 == 0;
        }
        int emptyRowFromBottom = dimension() - emptyRow;
        return (inversions + emptyRowFromBottom) % 2 == 1;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Board)) {
            return false;
        }
        return Arrays.deepEquals(tiles, ((Board) other).tiles);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(tiles);
    }

    /**
     * Renders the board in the assignment format: the dimension on its own line,
     * then one line per row with a leading space before every tile.
     */
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        text.append(dimension()).append('\n');
        for (int[] row : tiles) {
            for (int tile : row) {
                text.append(' ').append(tile);
            }
            text.append('\n');
        }
        return text.toString();
    }
}
