package scrabble;

import java.util.List;

public class Move {
    public String word;
    public int score;
    public int startRow;
    public int startCol;
    public boolean placementVertical;
    public Board resultBoard;
    public List<Character> usedTiles;

    public Move(String word, int score, int start, int pos, boolean placementVertical, Board resultBoard) {
        this.word = word;
        this.score = score;
        this.startRow = start;
        this.startCol = pos;
        this.placementVertical = placementVertical;
        this.resultBoard = resultBoard;
    }
}
