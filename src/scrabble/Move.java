package scrabble;

/**
 * Helper class representing a candidate move.
 * It stores the word played, its score, the starting board coordinates,
 * the orientation (placementVertical true = vertical; false = horizontal),
 * and the resulting board after the move.
 */
public class Move {
    public String word;
    public int score;
    public int startRow;
    public int startCol;
    public boolean placementVertical;
    public Board resultBoard;

    public Move(String word, int score, int start, int pos, boolean placementVertical, Board resultBoard) {
        this.word = word;
        this.score = score;
        // For both orientations, we record the starting coordinates.
        this.startRow = start;
        this.startCol = pos;
        this.placementVertical = placementVertical;
        this.resultBoard = resultBoard;
    }
}
