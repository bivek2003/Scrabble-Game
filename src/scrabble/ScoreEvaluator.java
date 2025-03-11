package scrabble;

import java.util.ArrayList;
import java.util.List;

public class ScoreEvaluator {
    public static class ScoreResult {
        public final boolean valid;
        public final int score;
        public final String formedWord;

        public ScoreResult(boolean valid, int score, String formedWord) {
            this.valid = valid;
            this.score = score;
            this.formedWord = formedWord;
        }
    }

    /**
     * Evaluates the candidate move by comparing the original and candidate boards.
     * It determines the move orientation by finding which squares have changed and then
     * reconstructs the full word from the candidate board.
     */
    public static ScoreResult evaluateMove(Board original, Board candidate) {
        int rawScore = new ValidMove().move(original, candidate);
        boolean isValid = rawScore > 0;
        String formedWord = "Unknown";

        if (isValid) {
            // Determine the coordinates where the candidate board differs from the original
            List<int[]> newTiles = getNewTiles(original, candidate);
            if (newTiles.isEmpty()) {
                isValid = false;
            } else {
                boolean horizontal;
                int moveRow = newTiles.get(0)[0];
                int moveCol = newTiles.get(0)[1];

                // Check if all new tiles are in the same row or column
                boolean sameRow = true;
                boolean sameCol = true;
                for (int[] pos : newTiles) {
                    if (pos[0] != newTiles.get(0)[0]) {
                        sameRow = false;
                    }
                    if (pos[1] != newTiles.get(0)[1]) {
                        sameCol = false;
                    }
                }
                if (sameRow) {
                    horizontal = true;
                    // For horizontal words, choose the leftmost new tile as the starting point
                    moveCol = newTiles.get(0)[1];
                    for (int[] pos : newTiles) {
                        if (pos[1] < moveCol) {
                            moveCol = pos[1];
                        }
                    }
                } else if (sameCol) {
                    horizontal = false;
                    // For vertical words, choose the topmost new tile as the starting point
                    moveRow = newTiles.get(0)[0];
                    for (int[] pos : newTiles) {
                        if (pos[0] < moveRow) {
                            moveRow = pos[0];
                        }
                    }
                } else {
                    // If tiles are not aligned, choose the first changed tile and decide
                    // based on which extension (horizontal or vertical) yields a longer word.
                    int row = newTiles.get(0)[0];
                    int col = newTiles.get(0)[1];
                    String horiz = getFullWord(candidate, row, col, true);
                    String vert = getFullWord(candidate, row, col, false);
                    if (horiz.length() >= vert.length()) {
                        horizontal = true;
                        moveRow = row;
                        moveCol = col;
                    } else {
                        horizontal = false;
                        moveRow = row;
                        moveCol = col;
                    }
                }
                formedWord = getFullWord(candidate, moveRow, moveCol, horizontal);
            }
        }
        return new ScoreResult(isValid, rawScore, formedWord);
    }

    /**
     * Returns a list of positions [row, col] where the candidate board has a tile
     * different from the original board.
     */
    private static List<int[]> getNewTiles(Board original, Board candidate) {
        List<int[]> newTiles = new ArrayList<>();
        int size = original.size();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (original.grid[i][j].getTile() != candidate.grid[i][j].getTile()) {
                    newTiles.add(new int[]{i, j});
                }
            }
        }
        return newTiles;
    }

    /**
     * Reconstructs the full word from the candidate board starting at (row, col) in the given direction.
     * This scan picks up both newly placed and forced (already existing) letters.
     */
    private static String getFullWord(Board board, int row, int col, boolean horizontal) {
        if (horizontal) {
            int startCol = col;
            while (startCol > 0 && board.grid[row][startCol - 1].hasTile()) {
                startCol--;
            }
            StringBuilder word = new StringBuilder();
            while (startCol < board.size() && board.grid[row][startCol].hasTile()) {
                word.append(board.grid[row][startCol].getTile());
                startCol++;
            }
            return word.toString();
        } else {
            int startRow = row;
            while (startRow > 0 && board.grid[startRow - 1][col].hasTile()) {
                startRow--;
            }
            StringBuilder word = new StringBuilder();
            while (startRow < board.size() && board.grid[startRow][col].hasTile()) {
                word.append(board.grid[startRow][col].getTile());
                startRow++;
            }
            return word.toString();
        }
    }
}
