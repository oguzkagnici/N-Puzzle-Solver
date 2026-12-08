package npuzzle;

import java.io.IOException;
import java.nio.file.Path;

/** Command line entry point: {@code Main [input-file] [output-file]}. */
public final class Main {

    private static final Path DEFAULT_INPUT = Path.of("input.txt");
    private static final Path DEFAULT_OUTPUT = Path.of("output.txt");

    private Main() {
    }

    public static void main(String[] args) {
        Path input = args.length > 0 ? Path.of(args[0]) : DEFAULT_INPUT;
        Path output = args.length > 1 ? Path.of(args[1]) : DEFAULT_OUTPUT;

        try {
            Board initial = PuzzleIO.readBoard(input);
            if (!initial.isSolvable()) {
                System.err.println(input + " describes a board that cannot be solved");
                System.exit(1);
            }

            Solver solver = new Solver(initial);
            PuzzleIO.writeSolution(output, solver);
            System.out.printf("Minimum number of moves = %d (written to %s)%n", solver.moves(), output);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Could not solve " + input + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
