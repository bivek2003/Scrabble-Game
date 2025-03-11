package scrabble;

/**
 * Represents a move in the Scrabble game, containing details about the word placed,
 * its score, position, orientation, and the resulting board state.
 *
 * @author Bivek Sharma Panthi
 */
public class Move {
    /**
     * The word placed on the board.
     */
    public String word;

    /**
     * The score obtained from this move.
     */
    public int score;

    /**
     * The starting row of the word.
     */
    public int startRow;

    /**
     * The starting column of the word.
     */
    public int startCol;

    /**
     * Indicates whether the word is placed vertically (true) or horizontally (false).
     */
    public boolean placementVertical;

    /**
     * The board state after making the move.
     */
    public Board resultBoard;

    /**
     * Constructs a new Move object with the given details.
     *
     * @param word              The word placed on the board.
     * @param score             The score obtained from this move.
     * @param start             The starting row of the word.
     * @param pos               The starting column of the word.
     * @param placementVertical True if the word is placed vertically, false if placed horizontally.
     * @param resultBoard       The resulting board state after the move.
     */
    public Move(String word, int score, int start, int pos, boolean placementVertical, Board resultBoard) {
        this.word = word;
        this.score = score;
        this.startRow = start;
        this.startCol = pos;
        this.placementVertical = placementVertical;
        this.resultBoard = resultBoard;
    }
}
