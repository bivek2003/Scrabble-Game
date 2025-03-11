package scrabble;

import java.util.*;

/**
 * The ComputerSolver class is responsible for finding the optimal move in a Scrabble game.
 * It evaluates possible tile placements, checks word validity using a dictionary, and calculates scores
 * based on Scrabble rules.
 *
 * @author Bivek Sharma Panthi
 */
public class ComputerSolver {
    /**
     * Stores the highest score found during move exploration.
     */

    private static int maxScore;
    /**
     * Stores the best move found during move exploration.
     */

    private static Move bestMove;

    /**
     * Finds the best possible move given the current board state and the player's tray.
     *
     * @param original    The current Scrabble board.
     * @param trayStr     The string representation of the player's tile tray.
     * @param isFirstMove Indicates if this is the first move of the game.
     * @return The best move found, or null if no valid move is possible.
     */
    public static Move solve(Board original, String trayStr, boolean isFirstMove) {
        maxScore = -1;
        bestMove = null;

        // Check if the board is empty or tray is invalid
        boolean boardEmpty = isBoardEmpty(original);
        if (trayStr.isEmpty()) return null;

        // Get anchor points to start moves
        int size = original.size();
        int center = size / 2;
        List<int[]> anchors = isFirstMove ? Collections.singletonList(new int[]{center, center}) : getAnchors(original);
        if (anchors.isEmpty()) return null;

        // Parse tray and handle wildcards
        List<Tile> baseTray = parseTray(trayStr);
        int wildcardCount = (int) baseTray.stream().filter(t -> t.letter == '*').count();
        List<List<Character>> assignments = generateAssignments(wildcardCount);

        // Try each wildcard assignment
        for (List<Character> assignment : assignments) {
            List<Tile> tray = assignWildcards(baseTray, assignment);
            exploreMoves(original, tray, anchors, boardEmpty);
        }

        return bestMove;
    }

    /**
     * Parses the given tray string into a list of Tile objects.
     *
     * @param trayStr The string representing the player's tray.
     * @return A list of Tile objects.
     */
    private static List<Tile> parseTray(String trayStr) {
        List<Tile> tray = new ArrayList<>();
        for (char c : trayStr.toCharArray()) {
            tray.add(new Tile(c, c == '*'));
        }
        return tray;
    }

    /**
     * Generates all possible wildcard assignments using the English alphabet.
     *
     * @param wildcardCount The number of wildcard tiles.
     * @return A list of possible wildcard character assignments.
     */
    private static List<List<Character>> generateAssignments(int wildcardCount) {
        List<List<Character>> assignments = new ArrayList<>();
        char[] letters = "abcdefghijklmnopqrstuvwxyz".toCharArray();
        generateAssignmentsHelper(wildcardCount, letters, new ArrayList<>(), assignments);
        return assignments;
    }

    /**
     * Recursive helper function to generate wildcard assignments.
     *
     * @param wildcardCount The number of wildcards remaining.
     * @param letters       The available letter choices.
     * @param current       The current assignment being built.
     * @param assignments   The list of all possible assignments.
     */
    private static void generateAssignmentsHelper(int wildcardCount, char[] letters, List<Character> current, List<List<Character>> assignments) {
        if (current.size() == wildcardCount) {
            assignments.add(new ArrayList<>(current));
            return;
        }
        for (char c : letters) {
            current.add(c);
            generateAssignmentsHelper(wildcardCount, letters, current, assignments);
            current.removeLast();
        }
    }

    /**
     * Assigns actual letters to wildcard tiles.
     *
     * @param baseTray   The original tray with wildcard tiles.
     * @param assignment The assigned letters for wildcards.
     * @return A new list of tiles with assigned wildcard values.
     */
    private static List<Tile> assignWildcards(List<Tile> baseTray, List<Character> assignment) {
        List<Tile> tray = new ArrayList<>();
        int wildcardIdx = 0;
        for (Tile tile : baseTray) {
            if (tile.letter == '*') {
                tray.add(new Tile(assignment.get(wildcardIdx++), true));
            } else {
                tray.add(new Tile(tile.letter, false));
            }
        }
        return tray;
    }

    /**
     * Explores all possible moves given the current state of the board.
     *
     * @param board      The game board.
     * @param tray       The list of tiles available to the player.
     * @param anchors    List of anchor positions to start placing tiles.
     * @param boardEmpty Indicates whether the board is empty.
     */
    private static void exploreMoves(Board board, List<Tile> tray, List<int[]> anchors, boolean boardEmpty) {
        for (int[] anchor : anchors) {
            exploreDirection(board, anchor[0], anchor[1], tray, boardEmpty, true);  // Horizontal
            exploreDirection(board, anchor[0], anchor[1], tray, boardEmpty, false); // Vertical
        }
    }

    /**
     * Explores a specific direction (horizontal or vertical) for possible moves.
     *
     * @param board      The game board.
     * @param row        The starting row position.
     * @param col        The starting column position.
     * @param tray       The list of tiles available to the player.
     * @param boardEmpty Indicates whether the board is empty.
     * @param horizontal If true, explores horizontally; otherwise, explores vertically.
     */
    private static void exploreDirection(Board board, int row, int col, List<Tile> tray, boolean boardEmpty, boolean horizontal) {
        backtrack(board, row, col, tray, new ArrayList<>(), boardEmpty, horizontal);
    }

    /**
     * Uses backtracking to find valid tile placements on the board.
     *
     * @param board      The game board.
     * @param row        The current row position.
     * @param col        The current column position.
     * @param tray       The list of available tiles.
     * @param placements The list of placements made so far.
     * @param boardEmpty Indicates whether the board is empty.
     * @param horizontal If true, places tiles horizontally; otherwise, places them vertically.
     */
    private static void backtrack(Board board, int row, int col, List<Tile> tray, List<Placement> placements, boolean boardEmpty, boolean horizontal) {
        if (row >= board.size() || col >= board.size()) return;
        if (placements.isEmpty() && board.grid[row][col].hasTile()) return;

        if (board.grid[row][col].hasTile()) {
            int nextRow = horizontal ? row : row + 1;
            int nextCol = horizontal ? col + 1 : col;
            backtrack(board, nextRow, nextCol, tray, placements, boardEmpty, horizontal);
            return;
        }

        for (int i = 0; i < tray.size(); i++) {
            Tile tile = tray.get(i);
            List<Tile> newTray = new ArrayList<>(tray);
            newTray.remove(i);

            Board modified = copyBoard(board);
            modified.grid[row][col].setTile(Character.toUpperCase(tile.letter));
            modified.grid[row][col].setBlank(tile.isWildcard);

            List<Placement> newPlacements = new ArrayList<>(placements);
            newPlacements.add(new Placement(row, col, tile.letter, tile.isWildcard));

            validateAndScore(modified, newPlacements, horizontal, boardEmpty);
            int nextRow = horizontal ? row : row + 1;
            int nextCol = horizontal ? col + 1 : col;
            backtrack(modified, nextRow, nextCol, newTray, newPlacements, boardEmpty, horizontal);
        }
    }

    /**
     * Validates and scores a given board configuration after placing tiles.
     *
     * @param board      The modified game board.
     * @param placements List of placed tiles.
     * @param horizontal Indicates if the placement is horizontal.
     * @param boardEmpty Indicates whether the board is empty.
     */
    private static void validateAndScore(Board board, List<Placement> placements, boolean horizontal, boolean boardEmpty) {
        if (placements.isEmpty()) return;

        // Check connectivity for non-first moves
        if (!boardEmpty) {
            Set<String> newPositions = new HashSet<>();
            for (Placement p : placements) newPositions.add(p.row + "," + p.col);
            boolean connected = false;
            for (Placement p : placements) {
                int r = p.row, c = p.col;
                if ((r > 0 && board.grid[r - 1][c].hasTile() && !newPositions.contains((r - 1) + "," + c)) ||
                        (r < board.size() - 1 && board.grid[r + 1][c].hasTile() && !newPositions.contains((r + 1) + "," + c)) ||
                        (c > 0 && board.grid[r][c - 1].hasTile() && !newPositions.contains(r + "," + (c - 1))) ||
                        (c < board.size() - 1 && board.grid[r][c + 1].hasTile() && !newPositions.contains(r + "," + (c + 1)))) {
                    connected = true;
                    break;
                }
            }
            if (!connected) return;
        }

        // Extract and validate the main word
        int mainRow = placements.getFirst().row;
        int mainCol = placements.getFirst().col;
        String mainWord;
        int startRow, startCol;
        if (horizontal) {
            int minCol = mainCol;
            while (minCol > 0 && board.grid[mainRow][minCol - 1].hasTile()) minCol--;
            mainWord = extractHorizontal(board, mainRow, minCol);
            startRow = mainRow;
            startCol = minCol;
        } else {
            int minRow = mainRow;
            while (minRow > 0 && board.grid[minRow - 1][mainCol].hasTile()) minRow--;
            mainWord = extractVertical(board, mainCol, minRow);
            startRow = minRow;
            startCol = mainCol;
        }
        if (mainWord.length() < 2 || DictionaryManager.isValidWord(mainWord.toLowerCase())) return;

        // Check cross words
        Set<String> newPositions = new HashSet<>();
        for (Placement p : placements) newPositions.add(p.row + "," + p.col);
        int score = scoreWord(board, mainWord, startRow, startCol, horizontal, newPositions);

        for (Placement p : placements) {
            String crossWord;
            int crossStartRow, crossStartCol;
            if (horizontal) {
                int minRow = p.row;
                while (minRow > 0 && board.grid[minRow - 1][p.col].hasTile()) minRow--;
                crossWord = extractVertical(board, p.col, minRow);
                crossStartRow = minRow;
                crossStartCol = p.col;
            } else {
                int minCol = p.col;
                while (minCol > 0 && board.grid[p.row][minCol - 1].hasTile()) minCol--;
                crossWord = extractHorizontal(board, p.row, minCol);
                crossStartRow = p.row;
                crossStartCol = minCol;
            }
            if (crossWord.length() > 1) {
                if (DictionaryManager.isValidWord(crossWord.toLowerCase())) return;
                score += scoreWord(board, crossWord, crossStartRow, crossStartCol, !horizontal, newPositions);
            }
        }

        if (score > maxScore) {
            maxScore = score;
            bestMove = new Move(mainWord, score, placements.getFirst().row, placements.getFirst().col, horizontal, board);
        }
    }

    /**
     * Scores a given word based on its placement on the board.
     *
     * @param board        The game board.
     * @param word         The word to be scored.
     * @param startRow     The starting row of the word.
     * @param startCol     The starting column of the word.
     * @param horizontal   If true, the word is placed horizontally; otherwise, it is placed vertically.
     * @param newPositions Set of newly placed tile positions.
     * @return The computed score of the word.
     */
    private static int scoreWord(Board board, String word, int startRow, int startCol, boolean horizontal, Set<String> newPositions) {
        int score = 0;
        int wordMultiplier = 1;
        char[] chars = word.toUpperCase().toCharArray();

        for (int i = 0; i < chars.length; i++) {
            int r = horizontal ? startRow : startRow + i;
            int c = horizontal ? startCol + i : startCol;
            Square sq = board.grid[r][c];
            int letterScore = sq.isBlank() ? 0 : ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(sq.getTile()), 0);
            if (newPositions.contains(r + "," + c)) {
                String prem = sq.getOriginalPremium();
                if (prem != null) {
                    switch (prem) {
                        case ".2":
                            letterScore *= 2;
                            break;
                        case ".3":
                            letterScore *= 3;
                            break;
                        case "2.":
                            wordMultiplier *= 2;
                            break;
                        case "3.":
                            wordMultiplier *= 3;
                            break;
                    }
                }
            }
            score += letterScore;
        }
        return score * wordMultiplier;
    }

    /**
     * Extracts a word formed horizontally from the given board starting at a specified row and column.
     *
     * @param board    The board to extract the word from.
     * @param row      The row where the word extraction starts.
     * @param startCol The starting column for extracting the horizontal word.
     * @return The extracted horizontal word as a string.
     */
    private static String extractHorizontal(Board board, int row, int startCol) {
        StringBuilder word = new StringBuilder();
        int col = startCol;
        while (col < board.size() && board.grid[row][col].hasTile()) {
            word.append(board.grid[row][col].getTile());
            col++;
        }
        return word.toString();
    }

    /**
     * Extracts a word formed vertically from the given board starting at a specified row and column.
     *
     * @param board    The board to extract the word from.
     * @param col      The column where the word extraction starts.
     * @param startRow The starting row for extracting the vertical word.
     * @return The extracted vertical word as a string.
     */
    private static String extractVertical(Board board, int col, int startRow) {
        StringBuilder word = new StringBuilder();
        int row = startRow;
        while (row < board.size() && board.grid[row][col].hasTile()) {
            word.append(board.grid[row][col].getTile());
            row++;
        }
        return word.toString();
    }

    /**
     * Checks if the board is empty.
     *
     * @param board The Scrabble board.
     * @return True if the board is empty, false otherwise.
     */
    private static boolean isBoardEmpty(Board board) {
        for (int r = 0; r < board.size(); r++) {
            for (int c = 0; c < board.size(); c++) {
                if (board.grid[r][c].hasTile()) return false;
            }
        }
        return true;
    }

    /**
     * Retrieves the list of anchor points on the board where new words can be placed.
     *
     * @param board The Scrabble board.
     * @return A list of anchor points.
     */
    private static List<int[]> getAnchors(Board board) {
        List<int[]> anchors = new ArrayList<>();
        for (int r = 0; r < board.size(); r++) {
            for (int c = 0; c < board.size(); c++) {
                if (!board.grid[r][c].hasTile() && (
                        (r > 0 && board.grid[r - 1][c].hasTile()) ||
                                (r < board.size() - 1 && board.grid[r + 1][c].hasTile()) ||
                                (c > 0 && board.grid[r][c - 1].hasTile()) ||
                                (c < board.size() - 1 && board.grid[r][c + 1].hasTile()))) {
                    anchors.add(new int[]{r, c});
                }
            }
        }
        return anchors;
    }

    /**
     * Creates a deep copy of the given board.
     *
     * @param original The board to be copied.
     * @return A new Board instance that is a duplicate of the given board.
     */
    private static Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Square orig = original.grid[i][j];
                String prem = orig.getOriginalPremium() != null ? orig.getOriginalPremium() : "..";
                Square newSq = new Square(prem, i, j, true);
                newSq.setTile(orig.getTile());
                newSq.setBlank(orig.isBlank());
                copy.grid[i][j] = newSq;
            }
        }
        return copy;
    }

    /**
     * Represents a tile in the Scrabble game, which may be a wildcard.
     */
    private static class Tile {
        char letter;
        boolean isWildcard;

        /**
         * Constructs a Tile with the specified letter and wildcard status.
         *
         * @param letter     The letter assigned to the tile.
         * @param isWildcard Indicates whether the tile is a wildcard.
         */
        Tile(char letter, boolean isWildcard) {
            this.letter = letter;
            this.isWildcard = isWildcard;
        }
    }

    /**
     * Represents a tile placement on the board.
     */
    private static class Placement {
        int row, col;
        char letter;
        boolean isWildcard;

        /**
         * Constructs a Placement object.
         *
         * @param row        The row position.
         * @param col        The column position.
         * @param letter     The letter being placed.
         * @param isWildcard Indicates if the tile is a wildcard.
         */
        Placement(int row, int col, char letter, boolean isWildcard) {
            this.row = row;
            this.col = col;
            this.letter = letter;
            this.isWildcard = isWildcard;
        }
    }
}