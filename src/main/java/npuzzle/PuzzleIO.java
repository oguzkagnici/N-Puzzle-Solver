package npuzzle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads boards from a text file and writes solutions back out. */
public final class PuzzleIO {

    private PuzzleIO() {
    }

    /**
     * Reads a board from a file whose first number is the dimension, followed by
     * {@code dimension * dimension} tiles in row-major order.
     */
    public static Board readBoard(Path path) throws IOException {
        String[] tokens = Files.readString(path, StandardCharsets.UTF_8).trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            throw new IOException("the input file is empty");
        }

        int dimension = Integer.parseInt(tokens[0]);
        int cellCount = dimension * dimension;
        if (tokens.length < cellCount + 1) {
            throw new IOException("expected " + cellCount + " tiles, found " + (tokens.length - 1));
        }

        int[][] tiles = new int[dimension][dimension];
        for (int index = 0; index < cellCount; index++) {
            tiles[index / dimension][index % dimension] = Integer.parseInt(tokens[index + 1]);
        }
        return new Board(tiles);
    }

    /** Writes the move count followed by every board on the solution path. */
    public static void writeSolution(Path path, Solver solver) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append("Minimum number of moves = ").append(solver.moves()).append('\n');
        for (Board board : solver.solution()) {
            text.append(board).append('\n');
        }
        Files.writeString(path, text.toString(), StandardCharsets.UTF_8);
    }
}
