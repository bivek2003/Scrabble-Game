package scrabble;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles the validation and scoring of human moves in a Scrabble game.
 * Ensures that moves are placed correctly and calculates the total score.
 *
 * @author Bivek Sharma Panthi
 */
public class HumanSolver {

    /**
     * Evaluates a move by comparing the original board and the candidate board.
     * Checks for validity and calculates the score if the move is valid.
     *
     * @param original The original board before the move.
     * @param candidate The board after the move.
     * @return The total score for the move, or -1 if the move is invalid.
     */
    public int move(Board original, Board candidate) {
        List<int[]> placed = new ArrayList<>();
        for (int i = 0; i < original.size(); i++) {
            for (int j = 0; j < original.size(); j++) {
                char oTile = original.grid[i][j].getTile();
                char cTile = candidate.grid[i][j].getTile();
                if (oTile == '\0' && cTile != '\0') {
                    placed.add(new int[]{i, j});
                } else if (oTile != '\0' && cTile != '\0') {
                    if (oTile != cTile) {
                        return -1;
                    }
                }
            }
        }
        if (placed.isEmpty()) {
            return -1;
        }

        Set<String> placedSet = new HashSet<>();
        for (int[] pos : placed) {
            placedSet.add(pos[0] + "," + pos[1]);
        }

        if (!boardIsEmpty(original)) {
            boolean anyNewTouchesOld = false;
            for (int[] p : placed) {
                if (isAdjacentToOld(original, p)) {
                    anyNewTouchesOld = true;
                    break;
                }
            }
            if (!anyNewTouchesOld && placed.size() > 1) {
                boolean pairFound = false;
                for (int[] p : placed) {
                    if (isAdjacentToNew(p, placed)) {
                        pairFound = true;
                        break;
                    }
                }
                if (!pairFound) return -1;
            }

            if (placed.size() == 1 && !anyNewTouchesOld) {
                return -1;
            }
        }
        boolean allSameRow = true;
        boolean allSameCol = true;
        int firstRow = placed.getFirst()[0];
        int firstCol = placed.getFirst()[1];
        for (int[] p : placed) {
            if (p[0] != firstRow) {
                allSameRow = false;
            }
            if (p[1] != firstCol) {
                allSameCol = false;
            }
        }

        int totalScore = 0;
        Set<String> scoredWords = new HashSet<>();

        if (allSameRow) {
            int minCol = Integer.MAX_VALUE, maxCol = Integer.MIN_VALUE;
            for (int[] p : placed) {
                if (p[1] < minCol) minCol = p[1];
                if (p[1] > maxCol) maxCol = p[1];
            }
            int hScore = scoreWord(candidate, firstRow, minCol, firstRow, maxCol, false, placedSet);
            totalScore += hScore;
            scoredWords.add("H:" + firstRow + ":" + minCol + ":" + maxCol);

            for (int[] p : placed) {
                int r = p[0], c = p[1];
                int start = r, end = r;
                while (start > 0 && candidate.grid[start - 1][c].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[end + 1][c].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    if (!scoredWords.contains("V:" + c + ":" + start + ":" + end)) {
                        int vScore = scoreWord(candidate, start, c, end, c, true, placedSet);
                        totalScore += vScore;
                        scoredWords.add("V:" + c + ":" + start + ":" + end);
                    }
                }
            }

        } else if (allSameCol) {
            int minRow = Integer.MAX_VALUE, maxRow = Integer.MIN_VALUE;
            for (int[] p : placed) {
                if (p[0] < minRow) minRow = p[0];
                if (p[0] > maxRow) maxRow = p[0];
            }
            int vScore = scoreWord(candidate, minRow, firstCol, maxRow, firstCol, true, placedSet);
            totalScore += vScore;
            scoredWords.add("V:" + firstCol + ":" + minRow + ":" + maxRow);

            for (int[] p : placed) {
                int r = p[0], c = p[1];
                int start = c, end = c;
                while (start > 0 && candidate.grid[r][start - 1].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[r][end + 1].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    if (!scoredWords.contains("H:" + r + ":" + start + ":" + end)) {
                        int hScore = scoreWord(candidate, r, start, r, end, false, placedSet);
                        totalScore += hScore;
                        scoredWords.add("H:" + r + ":" + start + ":" + end);
                    }
                }
            }

        } else {
            for (int[] p : placed) {
                int r = p[0], c = p[1];
                int start = c, end = c;
                while (start > 0 && candidate.grid[r][start - 1].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[r][end + 1].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    String horiz = extractHorizontal(candidate, r, start, end);
                    String key = "H:" + r + ":" + start + ":" + end;
                    if (!scoredWords.contains(key)) {
                        if (DictionaryManager.isValidWord(horiz)) {
                            return -1;
                        }
                        totalScore += scoreWord(candidate, r, start, r, end, false, placedSet);
                        scoredWords.add(key);
                    }
                }

                start = r; end = r;
                while (start > 0 && candidate.grid[start - 1][c].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[end + 1][c].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    String vert = extractVertical(candidate, c, start, end);
                    String key = "V:" + c + ":" + start + ":" + end;
                    if (!scoredWords.contains(key)) {
                        if (DictionaryManager.isValidWord(vert)) {
                            return -1;
                        }
                        totalScore += scoreWord(candidate, start, c, end, c, true, placedSet);
                        scoredWords.add(key);
                    }
                }
            }
        }
        return totalScore;
    }

    /**
     * Checks if a newly placed tile is adjacent to an existing tile on the board.
     *
     * @param original The original board before the move.
     * @param pos The position of the newly placed tile.
     * @return True if the tile is adjacent to an existing tile, false otherwise.
     */
    private boolean isAdjacentToOld(Board original, int[] pos) {
        int r = pos[0], c = pos[1];
        int size = original.size();
        int[][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} };
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nr < size && nc >= 0 && nc < size) {
                if (original.grid[nr][nc].hasTile()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if a newly placed tile is adjacent to another newly placed tile.
     *
     * @param pos The position of the tile.
     * @param placed The list of newly placed tiles.
     * @return True if the tile is adjacent to another newly placed tile, false otherwise.
     */
    private boolean isAdjacentToNew(int[] pos, List<int[]> placed) {
        int r = pos[0], c = pos[1];
        for (int[] p : placed) {
            if (p == pos) continue;
            if (Math.abs(p[0] - r) + Math.abs(p[1] - c) == 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Determines whether the board is completely empty.
     *
     * @param b The board to check.
     * @return True if the board has no tiles placed, false otherwise.
     */
    private boolean boardIsEmpty(Board b) {
        for (int i = 0; i < b.size(); i++) {
            for (int j = 0; j < b.size(); j++) {
                if (b.grid[i][j].hasTile()) return false;
            }
        }
        return true;
    }

    /**
     * Extracts a horizontal word from the board based on given start and end columns.
     *
     * @param b The board to extract from.
     * @param row The row where the word is located.
     * @param startCol The starting column of the word.
     * @param endCol The ending column of the word.
     * @return The extracted word as a string.
     */
    private String extractHorizontal(Board b, int row, int startCol, int endCol) {
        StringBuilder sb = new StringBuilder();
        for (int c = startCol; c <= endCol; c++) {
            if (b.grid[row][c].hasTile()) {
                sb.append(Character.toLowerCase(b.grid[row][c].getTile()));
            } else {
                return sb.toString();
            }
        }
        return sb.toString();
    }

    /**
     * Extracts a vertical word from the board based on given start and end rows.
     *
     * @param b The board to extract from.
     * @param col The column where the word is located.
     * @param startRow The starting row of the word.
     * @param endRow The ending row of the word.
     * @return The extracted word as a string.
     */
    private String extractVertical(Board b, int col, int startRow, int endRow) {
        StringBuilder sb = new StringBuilder();
        for (int r = startRow; r <= endRow; r++) {
            if (b.grid[r][col].hasTile()) {
                sb.append(Character.toLowerCase(b.grid[r][col].getTile()));
            } else {
                return sb.toString();
            }
        }
        return sb.toString();
    }

    /**
     * Calculates the score of a word based on tile values and premium squares.
     *
     * @param b The board where the word is placed.
     * @param r1 The starting row of the word.
     * @param c1 The starting column of the word.
     * @param r2 The ending row of the word.
     * @param c2 The ending column of the word.
     * @param vertical True if the word is vertical, false if horizontal.
     * @param placedSet The set of newly placed tiles.
     * @return The total score for the word.
     */
    private int scoreWord(Board b, int r1, int c1, int r2, int c2, boolean vertical, Set<String> placedSet) {
        int wordScore = 0;
        int wordMultiplier = 1;
        if (vertical) {
            for (int r = r1; r <= r2; r++) {
                String posKey = r + "," + c1;
                Square square = b.grid[r][c1];
                char tile = square.getTile();
                int letterScore = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(tile), 0);
                if (placedSet.contains(posKey)) {
                    String prem = square.getOriginalPremium();
                    if (prem != null) {
                        switch (prem) {
                            case ".2" -> letterScore *= 2;
                            case ".3" -> letterScore *= 3;
                            case "2." -> wordMultiplier *= 2;
                            case "3." -> wordMultiplier *= 3;
                        }
                    }
                }
                wordScore += letterScore;
            }
        } else {
            for (int c = c1; c <= c2; c++) {
                String posKey = r1 + "," + c;
                Square square = b.grid[r1][c];
                char tile = square.getTile();
                int letterScore = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(tile), 0);
                if (placedSet.contains(posKey)) {
                    String prem = square.getOriginalPremium();
                    if (prem != null) {
                        switch (prem) {
                            case ".2" -> letterScore *= 2;
                            case ".3" -> letterScore *= 3;
                            case "2." -> wordMultiplier *= 2;
                            case "3." -> wordMultiplier *= 3;
                        }
                    }
                }
                wordScore += letterScore;
            }
        }
        return wordScore * wordMultiplier;
    }
}
