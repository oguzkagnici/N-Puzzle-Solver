package npuzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Solves a sliding puzzle with the A* search algorithm.
 *
 * <p>The priority of a node is the number of moves made so far plus the Manhattan
 * distance of its board, which never overestimates the remaining work. Because the
 * heuristic is consistent, a board only has to be expanded once: the first time it
 * leaves the frontier it is already on a cheapest path.
 */
public final class Solver {

    private final int moves;
    private final List<Board> solution;

    /**
     * @throws IllegalArgumentException when the board is null or cannot be solved
     */
    public Solver(Board initial) {
        if (initial == null) {
            throw new IllegalArgumentException("an initial board is required");
        }
        if (!initial.isSolvable()) {
            throw new IllegalArgumentException("the board cannot be solved");
        }
        SearchNode goal = search(initial);
        this.moves = goal.moves();
        this.solution = pathTo(goal);
    }

    private static SearchNode search(Board initial) {
        PriorityQueue<SearchNode> frontier = new PriorityQueue<>(SearchNode.BY_PRIORITY);
        Set<Board> explored = new HashSet<>();

        frontier.add(new SearchNode(initial, 0, null));
        while (!frontier.isEmpty()) {
            SearchNode node = frontier.poll();
            if (node.board().isGoal()) {
                return node;
            }
            if (!explored.add(node.board())) {
                continue;
            }
            for (Board neighbour : node.board().neighbours()) {
                if (!explored.contains(neighbour)) {
                    frontier.add(new SearchNode(neighbour, node.moves() + 1, node));
                }
            }
        }
        throw new IllegalStateException("no solution found");
    }

    private static List<Board> pathTo(SearchNode goal) {
        List<Board> path = new ArrayList<>();
        for (SearchNode node = goal; node != null; node = node.previous()) {
            path.add(node.board());
        }
        Collections.reverse(path);
        return path;
    }

    /** Number of moves in the shortest solution. */
    public int moves() {
        return moves;
    }

    /** The boards from the initial position to the goal, both included. */
    public List<Board> solution() {
        return List.copyOf(solution);
    }
}
