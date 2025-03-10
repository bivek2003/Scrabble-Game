package scrabble;

import java.io.*;
import java.util.*;

/**
 * Solver for 2.3.2 – Word Solver.
 *
 * This program loads the dictionary, reads a board configuration and tray from standard input,
 * generates candidate moves (including handling wildcards), checks that each move is connected,
 * and uses ScoreEvaluator to determine the best (highest scoring) legal move.
 */
public class Solver {

    public static void main(String[] args) throws Exception {
        if(args.length!=1){
            System.err.println("Usage: No dictionary file loaded");
        }
        String word = args[0];
        DictionaryManager dictionaryManager = new DictionaryManager("./dictionaries_and_examples/" + word);
        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            // Read board configuration: first non-empty line is board size.
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            int size = Integer.parseInt(line);
            Board original = Board.parse(sc, size, true);
            // Next non-empty line is the tray letters.
            if (!sc.hasNextLine()) break;
            String tray = sc.nextLine().trim();

            // Solve for the best move using the board and tray.
            Move bestMove = solve(original, tray);

            // Print board and solution.
            System.out.println("Input Board:");
            printBoard(original);
            System.out.println("Tray: " + tray);
            System.out.println();
            if (bestMove != null) {
                System.out.println("Solution " + bestMove.word + " has " + bestMove.score + " points");
                System.out.println();
                System.out.println("Solution Board:");
                printBoard(bestMove.resultBoard);
            } else {
                System.out.println("No legal move found.");
            }
            System.out.println();
        }
    }

    /**
     * Generate candidate moves (vertical and horizontal) and use ScoreEvaluator.evaluateMove
     * to score them. Only candidate moves that are connected (adjacent to an existing word, or
     * covering the center on an empty board) are considered. Wildcard handling is included.
     * When comparing with the dictionary the candidate word is converted to lowercase.
     */
    public static Move solve(Board original, String tray) {
        Move bestMove = null;
        int bestScore = -1;
        int boardSize = original.size();

        // Build frequency map for tray letters and count wildcards ('*')
        Map<Character, Integer> trayFreq = new HashMap<>();
        int wildcardCount = 0;
        for (char c : tray.toCharArray()) {
            if (c == '*') {
                wildcardCount++;
            } else {
                trayFreq.put(c, trayFreq.getOrDefault(c, 0) + 1);
            }
        }
        int trayLength = tray.length();
        // --- Vertical candidate moves ---
        for (int col = 0; col < boardSize; col++) {
            for (int startRow = 0; startRow < boardSize; startRow++) {
                for (int len = 1; startRow + len <= boardSize && len <= trayLength; len++) {
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
                    // Build the pattern for this vertical segment.
                    for (int r = 0; r < len; r++) {
                        int row = startRow + r;
                        if (original.grid[row][col].hasTile()) {
                            pattern[r] = original.grid[row][col].getTile();
                        } else {
                            pattern[r] = '?';
                            hasVariable = true;
                        }
                    }
                    if (!hasVariable) continue;

                    // Generate candidate words (with wildcards) for the pattern.
                    List<Candidate> candidates = new ArrayList<>();
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), wildcardCount, candidates, 0);

                    // --- NEW: If any candidate uses all tray letters, keep only those.
                    boolean fullPlayExists = false;
                    for (Candidate cand : candidates) {
                        if (cand.usedCount == tray.length()) {
                            fullPlayExists = true;
                            break;
                        }
                    }
                    if (fullPlayExists) {
                        List<Candidate> filtered = new ArrayList<>();
                        for (Candidate cand : candidates) {
                            if (cand.usedCount == tray.length()) {
                                filtered.add(cand);
                            }
                        }
                        candidates = filtered;
                    }
                    // --- End new filtering

                    for (Candidate cand : candidates) {
                        String candidateWord = cand.word;
                        // Convert candidate to lowercase for dictionary lookup.
                        if (!DictionaryManager.isValidWord(candidateWord.toLowerCase()))
                            continue;

                        // Simulate move by copying the board and placing candidate letters.
                        Board candidateBoard = copyBoard(original);
                        for (int r = 0; r < candidateWord.length(); r++) {
                            int row = startRow + r;
                            if (!original.grid[row][col].hasTile()) {
                                candidateBoard.grid[row][col].setTile(candidateWord.charAt(r));
                            }
                        }

                        // Check connectivity: candidate move must be adjacent to an existing tile
                        // (or cover center if board is empty)
                        if (!isMoveConnected(original, candidateBoard))
                            continue;

                        // Evaluate move score using ScoreEvaluator (which internally uses ScoreChecker/ValidMove logic).
                        ScoreEvaluator.ScoreResult score = ScoreEvaluator.evaluateMove(original, candidateBoard);
                        // Add bingo bonus if all tray letters are used.
                        if (score.score > bestScore) {
                            bestScore = score.score;
                            bestMove = new Move(score.formedWord, score.score, startRow, col, true, candidateBoard);
                        }
                    }
                }
            }
        }

        // --- Horizontal candidate moves ---
        for (int row = 0; row < boardSize; row++) {
            for (int startCol = 0; startCol < boardSize; startCol++) {
                for (int len = 1; startCol + len <= boardSize && len <= trayLength; len++) {
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
                    // Build the pattern for this horizontal segment.
                    for (int c = 0; c < len; c++) {
                        int col = startCol + c;
                        if (original.grid[row][col].hasTile()) {
                            pattern[c] = original.grid[row][col].getTile();
                        } else {
                            pattern[c] = '?';
                            hasVariable = true;
                        }
                    }
                    if (!hasVariable) continue;

                    List<Candidate> candidates = new ArrayList<>();
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), wildcardCount, candidates, 0);

                    // --- NEW: Filter candidates to keep only those that use full tray letters if possible.
                    boolean fullPlayExists = false;
                    for (Candidate cand : candidates) {
                        if (cand.usedCount == tray.length()) {
                            fullPlayExists = true;
                            break;
                        }
                    }
                    if (fullPlayExists) {
                        List<Candidate> filtered = new ArrayList<>();
                        for (Candidate cand : candidates) {
                            if (cand.usedCount == tray.length()) {
                                filtered.add(cand);
                            }
                        }
                        candidates = filtered;
                    }

                    for (Candidate cand : candidates) {
                        String candidateWord = cand.word;

                        if (!DictionaryManager.isValidWord(candidateWord.toLowerCase()))
                            continue;

                        // Simulate move.
                        Board candidateBoard = copyBoard(original);
                        for (int c = 0; c < len; c++) {
                            int col = startCol + c;
                            if (!original.grid[row][col].hasTile()) {
                                candidateBoard.grid[row][col].setTile(candidateWord.charAt(c));
                            }
                        }

                        ScoreEvaluator.ScoreResult score = ScoreEvaluator.evaluateMove(original, candidateBoard);
                        if (score.score > bestScore) {
                            bestScore = score.score;
                            bestMove = new Move(score.formedWord, score.score, row, startCol, false, candidateBoard);
                        }
                    }
                }
            }
        }
        return bestMove;
    }

    /**
     * Recursively generates candidate words for a given pattern.
     * For positions marked '?' it substitutes letters from the tray (using trayFreq)
     * and also uses available wildcards to try any letter 'a'-'z'. Wildcard substitutions
     * are appended as lowercase letters.
     *
     * @param pattern       The board segment pattern (with '?' for empty cells)
     * @param index         Current index in the pattern.
     * @param current       Candidate word being built.
     * @param trayFreq      Frequency map for available letters from the tray.
     * @param wildcardCount Number of wildcards available.
     * @param candidates    List to collect candidate words.
     * @param usedCount     Count of letters used from the tray (or wildcard).
     */
    static void generateCandidates(char[] pattern, int index, StringBuilder current,
                                   Map<Character, Integer> trayFreq, int wildcardCount,
                                   List<Candidate> candidates, int usedCount) {
        // Pruning: if current prefix is non-empty and not a valid prefix, abort recursion.
        if (!current.isEmpty() && !DictionaryManager.isValidPrefix(current.toString().toLowerCase())) {
            return;
        }
        if (index == pattern.length) {
            candidates.add(new Candidate(current.toString(), usedCount));
            return;
        }
        if (pattern[index] != '?') {
            // If the board already has a letter, keep it.
            current.append(pattern[index]);
            generateCandidates(pattern, index + 1, current, trayFreq, wildcardCount, candidates, usedCount);
            current.deleteCharAt(current.length() - 1);
        } else {
            // Try placing each letter available in the tray.
            for (char c : new ArrayList<>(trayFreq.keySet())) {
                if (trayFreq.get(c) > 0) {
                    trayFreq.put(c, trayFreq.get(c) - 1);
                    current.append(c);
                    generateCandidates(pattern, index + 1, current, trayFreq, wildcardCount, candidates, usedCount + 1);
                    current.deleteCharAt(current.length() - 1);
                    trayFreq.put(c, trayFreq.get(c) + 1);
                }
            }
            // Try wildcard substitution if available.
            if (wildcardCount > 0) {
                for (char c = 'a'; c <= 'z'; c++) {
                    // Append as uppercase letter to denote wildcard substitution.
                    current.append(Character.toUpperCase(c));
                    generateCandidates(pattern, index + 1, current, trayFreq, wildcardCount - 1, candidates, usedCount + 1);
                    current.deleteCharAt(current.length() - 1);
                }
            }
        }
    }


    // Helper class for candidate words.
    static class Candidate {
        String word;
        int usedCount;
        Candidate(String word, int usedCount) {
            this.word = word;
            this.usedCount = usedCount;
        }
    }

    /**
     * Checks if the candidate move (the candidate board) is connected to the existing board.
     * If the original board is empty, the move must cover the center cell.
     * Otherwise, at least one newly placed tile must be adjacent (up, down, left, right)
     * to an already placed tile in the original board.
     */
    static boolean isMoveConnected(Board original, Board candidate) {
        int size = original.size();
        boolean isFirstMove = true;
        // Determine if board is empty.
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (original.grid[i][j].hasTile()) {
                    isFirstMove = false;
                    break;
                }
            }
            if (!isFirstMove) break;
        }

        // Collect positions where a tile was newly played.
        List<int[]> played = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (!original.grid[i][j].hasTile() && candidate.grid[i][j].hasTile()) {
                    played.add(new int[]{i, j});
                }
            }
        }
        if (played.isEmpty()) return false;

        if (isFirstMove) {
            int center = size / 2;
            for (int[] pos : played) {
                if (pos[0] == center && pos[1] == center) return true;
            }
            return false;
        } else {
            // Check if at least one newly played tile is adjacent to an existing tile.
            for (int[] pos : played) {
                int i = pos[0], j = pos[1];
                int[][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} };
                for (int[] d : dirs) {
                    int ni = i + d[0], nj = j + d[1];
                    if (ni >= 0 && ni < size && nj >= 0 && nj < size) {
                        if (original.grid[ni][nj].hasTile()) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }

    // Makes a deep copy of the board.
    static Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                Square origSquare = original.grid[i][j];
                Square newSquare = new Square(origSquare.getPremium() != null ? origSquare.getPremium() : "..", i, j, true);
                if (origSquare.hasTile()){
                    newSquare.setTile(origSquare.getTile());
                }
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    // Prints the board.
    static void printBoard(Board board) {
        int size = board.size();
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                if (board.grid[i][j].hasTile()){
                    System.out.print(board.grid[i][j].getTile() + " ");
                } else {
                    System.out.print(board.grid[i][j].getPremium() + " ");
                }
            }
            System.out.println();
        }
    }

}