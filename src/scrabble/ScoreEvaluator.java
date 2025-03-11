package scrabble;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code ScoreEvaluator} class is responsible for evaluating a move in a Scrabble game.
 * It compares the original board with the candidate board, determines if the move is valid,
 * calculates the score, and reconstructs the formed word.
 * The class analyzes the newly placed tiles, identifies the word orientation (horizontal or vertical),
 * and extracts the full word from the candidate board.
 *
 * @author Bivek Sharma Panthi
 */
public class ScoreEvaluator {

    /**
     * A record representing the result of evaluating a move.
     *
     * @param valid      Indicates whether the move is valid.
     * @param score      The score obtained from the move.
     * @param formedWord The word that was formed as a result of the move.
     */
    public record ScoreResult(boolean valid, int score, String formedWord) {
    }

    /**
     * Evaluates a move by comparing the original board with the candidate board.
     * It determines the word orientation and reconstructs the full word.
     *
     * @param original  The original state of the board before the move.
     * @param candidate The candidate board after the move.
     * @return A {@code ScoreResult} object containing move validity, score, and the formed word.
     */
    public static ScoreResult evaluateMove(Board original, Board candidate) {
        int rawScore = new HumanSolver().move(original, candidate);
        System.out.println(rawScore);
        boolean isValid = rawScore > 0;
        String formedWord = "Unknown";

        if (isValid) {
            // Determine the coordinates where the candidate board differs from the original
            List<int[]> newTiles = getNewTiles(original, candidate);
            if (newTiles.isEmpty()) {
                isValid = false;
            } else {
                boolean horizontal;
                int moveRow = newTiles.getFirst()[0];
                int moveCol = newTiles.getFirst()[1];

                // Check if all new tiles are in the same row or column
                boolean sameRow = true;
                boolean sameCol = true;
                for (int[] pos : newTiles) {
                    if (pos[0] != newTiles.getFirst()[0]) {
                        sameRow = false;
                    }
                    if (pos[1] != newTiles.getFirst()[1]) {
                        sameCol = false;
                    }
                }
                if (sameRow) {
                    horizontal = true;
                    // For horizontal words, choose the leftmost new tile as the starting point
                    moveCol = newTiles.getFirst()[1];
                    for (int[] pos : newTiles) {
                        if (pos[1] < moveCol) {
                            moveCol = pos[1];
                        }
                    }
                } else if (sameCol) {
                    horizontal = false;
                    // For vertical words, choose the topmost new tile as the starting point
                    moveRow = newTiles.getFirst()[0];
                    for (int[] pos : newTiles) {
                        if (pos[0] < moveRow) {
                            moveRow = pos[0];
                        }
                    }
                } else {
                    // If tiles are not aligned, choose the first changed tile and decide
                    // based on which extension (horizontal or vertical) yields a longer word.
                    int row = newTiles.getFirst()[0];
                    int col = newTiles.getFirst()[1];
                    String horiz = getFullWord(candidate, row, col, true);
                    String vert = getFullWord(candidate, row, col, false);
                    horizontal = horiz.length() >= vert.length();
                    moveRow = row;
                    moveCol = col;
                }
                formedWord = getFullWord(candidate, moveRow, moveCol, horizontal);
            }
        }
        return new ScoreResult(isValid, rawScore, formedWord);
    }

    /**
     * Identifies positions where the candidate board differs from the original board.
     * These positions indicate newly placed tiles.
     *
     * @param original  The original board state.
     * @param candidate The candidate board state.
     * @return A list of positions ({@code [row, col]}) where new tiles have been placed.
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
     * Extracts the full word from the candidate board starting at the given position in a specified direction.
     *
     * @param board      The board state after the move.
     * @param row        The row index of the starting tile.
     * @param col        The column index of the starting tile.
     * @param horizontal {@code true} if the word is horizontal, {@code false} if vertical.
     * @return The full word formed at the given position.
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
