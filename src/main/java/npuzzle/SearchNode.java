package npuzzle;

import java.util.Comparator;

/**
 * A node of the A* search tree: a board, the number of moves that led to it and
 * the node it was reached from.
 */
final class SearchNode {

    /** Orders nodes by estimated total cost, breaking ties towards the goal. */
    static final Comparator<SearchNode> BY_PRIORITY = Comparator
            .comparingInt(SearchNode::priority)
            .thenComparingInt(node -> node.board.manhattan());

    private final Board board;
    private final int moves;
    private final SearchNode previous;

    SearchNode(Board board, int moves, SearchNode previous) {
        this.board = board;
        this.moves = moves;
        this.previous = previous;
    }

    Board board() {
        return board;
    }

    int moves() {
        return moves;
    }

    SearchNode previous() {
        return previous;
    }

    /** Estimated cost of a cheapest solution through this node. */
    int priority() {
        return moves + board.manhattan();
    }
}
