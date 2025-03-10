package scrabble;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ValidMove checks the difference between two boards and determines if the move is valid.
 * If valid, returns the total score. If invalid, returns -1.
 */
public class ValidMove {

    public int move(Board original, Board candidate) {
        // 1. Identify newly placed tiles
        List<int[]> placed = new ArrayList<>();
        for (int i = 0; i < original.size(); i++) {
            for (int j = 0; j < original.size(); j++) {
                char oTile = original.grid[i][j].getTile();
                char cTile = candidate.grid[i][j].getTile();
                if (oTile != '\0' && cTile != '\0') {
                    // Already had a tile, must be same tile
                    if (oTile != cTile) {
                        // Means changed an existing tile => invalid
                        return -1;
                    }
                } else if (oTile == '\0' && cTile != '\0') {
                    // newly placed
                    placed.add(new int[]{i, j});
                }
            }
        }

        if (placed.isEmpty()) {
            // no tiles placed => invalid
            return -1;
        }

        // 2. All newly placed tiles must be in one row or one column
        boolean sameRow = true;
        boolean sameCol = true;
        int firstRow = placed.get(0)[0];
        int firstCol = placed.get(0)[1];
        for (int[] p : placed) {
            if (p[0] != firstRow) {
                sameRow = false;
            }
            if (p[1] != firstCol) {
                sameCol = false;
            }
        }
        if (!sameRow && !sameCol) {
            return -1;
        }

        // 3. Check connectivity (already handled in game logic, but let's do it).
        // Must connect to existing tiles or be the first move. We'll do a simpler check:
        if (!isConnected(original, candidate, placed)) {
            return -1;
        }

        // 4. Build a list of all words formed and validate them
        // We must check the main word + any perpendicular words crossing new tiles
        Set<String> wordsFormed = new HashSet<>();
        int totalScore = 0;

        if (sameRow) {
            // There's a single row
            int row = firstRow;
            // find min col and max col among placed
            int minCol = Integer.MAX_VALUE, maxCol = Integer.MIN_VALUE;
            for (int[] p : placed) {
                if (p[1] < minCol) minCol = p[1];
                if (p[1] > maxCol) maxCol = p[1];
            }
            // We'll extract the entire range [minCol..maxCol] from candidate
            // and see if it's a valid word. Then also check perpendiculars.
            String horizontalWord = extractHorizontal(candidate, row, minCol, maxCol);
            if (horizontalWord.length() < 2) {
                // Must form at least a 2-letter word
                return -1;
            }
            if (!DictionaryManager.isValidWord(horizontalWord)) {
                return -1;
            }
            int hScore = scoreWord(candidate, row, minCol, row, maxCol, false);
            totalScore += hScore;
            wordsFormed.add(horizontalWord);

            // Now check perpendicular words crossing each newly placed tile
            for (int[] p : placed) {
                int r = p[0], c = p[1];
                // Expand up/down
                int start = r, end = r;
                while (start > 0 && candidate.grid[start - 1][c].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[end + 1][c].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    // length >= 2
                    String verticalWord = extractVertical(candidate, c, start, end);
                    if (verticalWord.length() > 1) {
                        if (!DictionaryManager.isValidWord(verticalWord)) {
                            return -1;
                        }
                        int vScore = scoreWord(candidate, start, c, end, c, true);
                        totalScore += vScore;
                        wordsFormed.add(verticalWord);
                    }
                }
            }

        } else {
            // There's a single column
            int col = firstCol;
            int minRow = Integer.MAX_VALUE, maxRow = Integer.MIN_VALUE;
            for (int[] p : placed) {
                if (p[0] < minRow) minRow = p[0];
                if (p[0] > maxRow) maxRow = p[0];
            }
            String verticalWord = extractVertical(candidate, col, minRow, maxRow);
            if (verticalWord.length() < 2) {
                return -1;
            }
            if (!DictionaryManager.isValidWord(verticalWord)) {
                return -1;
            }
            int vScore = scoreWord(candidate, minRow, col, maxRow, col, true);
            totalScore += vScore;
            wordsFormed.add(verticalWord);

            // Check perpendicular words crossing each newly placed tile
            for (int[] p : placed) {
                int r = p[0], c = p[1];
                // Expand left/right
                int start = c, end = c;
                while (start > 0 && candidate.grid[r][start - 1].hasTile()) {
                    start--;
                }
                while (end < candidate.size() - 1 && candidate.grid[r][end + 1].hasTile()) {
                    end++;
                }
                if (end - start >= 1) {
                    String horizontalWord = extractHorizontal(candidate, r, start, end);
                    if (horizontalWord.length() > 1) {
                        if (!DictionaryManager.isValidWord(horizontalWord)) {
                            return -1;
                        }
                        int hScore = scoreWord(candidate, r, start, r, end, false);
                        totalScore += hScore;
                        wordsFormed.add(horizontalWord);
                    }
                }
            }
        }

        return totalScore;
    }

    private boolean isConnected(Board original, Board candidate, List<int[]> placed) {
        // If the original board has no tiles at all, it's the first move => automatically connected
        if (boardIsEmpty(original)) {
            return true;
        }
        // Otherwise, at least one of the newly placed tiles must be adjacent to an existing tile
        int size = original.size();
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};
        for (int[] p : placed) {
            int r = p[0], c = p[1];
            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 0 && nr < size && nc >= 0 && nc < size) {
                    if (original.grid[nr][nc].hasTile()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean boardIsEmpty(Board b) {
        for (int i = 0; i < b.size(); i++) {
            for (int j = 0; j < b.size(); j++) {
                if (b.grid[i][j].hasTile()) return false;
            }
        }
        return true;
    }

    private String extractHorizontal(Board b, int row, int startCol, int endCol) {
        StringBuilder sb = new StringBuilder();
        for (int c = startCol; c <= endCol; c++) {
            if (b.grid[row][c].hasTile()) {
                sb.append(Character.toLowerCase(b.grid[row][c].getTile()));
            } else {
                // gap => end
                return sb.toString();
            }
        }
        return sb.toString();
    }

    private String extractVertical(Board b, int col, int startRow, int endRow) {
        StringBuilder sb = new StringBuilder();
        for (int r = startRow; r <= endRow; r++) {
            if (b.grid[r][col].hasTile()) {
                sb.append(Character.toLowerCase(b.grid[r][col].getTile()));
            } else {
                // gap => end
                return sb.toString();
            }
        }
        return sb.toString();
    }

    /**
     * Score a single word from (r1,c1) to (r2,c2). horizontal if r1==r2, vertical if c1==c2.
     */
    private int scoreWord(Board b, int r1, int c1, int r2, int c2, boolean vertical) {
        int wordScore = 0;
        int wordMultiplier = 1;

        if (vertical) {
            for (int r = r1; r <= r2; r++) {
                char tile = b.grid[r][c1].getTile();
                int letterScore = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(tile), 0);
                String prem = b.grid[r][c1].getOriginalPremium();
                if (prem != null) {
                    if (prem.equals(".2")) {
                        letterScore *= 2;
                    } else if (prem.equals(".3")) {
                        letterScore *= 3;
                    } else if (prem.equals("2.")) {
                        wordMultiplier *= 2;
                    } else if (prem.equals("3.")) {
                        wordMultiplier *= 3;
                    }
                }
                wordScore += letterScore;
            }
        } else {
            for (int c = c1; c <= c2; c++) {
                char tile = b.grid[r1][c].getTile();
                int letterScore = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(tile), 0);
                String prem = b.grid[r1][c].getOriginalPremium();
                if (prem != null) {
                    if (prem.equals(".2")) {
                        letterScore *= 2;
                    } else if (prem.equals(".3")) {
                        letterScore *= 3;
                    } else if (prem.equals("2.")) {
                        wordMultiplier *= 2;
                    } else if (prem.equals("3.")) {
                        wordMultiplier *= 3;
                    }
                }
                wordScore += letterScore;
            }
        }

        return wordScore * wordMultiplier;
    }
}
