package scrabble;

import java.util.*;

public class Solver {

    public static void main(String[] args) throws Exception {
        if(args.length!=1){
            System.err.println("Usage: No dictionary file loaded");
        }

        String word = args[0];

        DictionaryManager dictionaryManager = new DictionaryManager("./dictionaries_and_examples/"+word);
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

            Move bestMove = solve(original, tray);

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
     * Generate candidate moves and use ScoreEvaluator.evaluateMove to score them.
     */
    public static Move solve(Board original, String tray) {
        Move bestMove = null;
        int bestScore = -1;
        int boardSize = original.size();

        // Build frequency map for tray letters (using letters as provided, with no conversion).
        Map<Character, Integer> trayFreq = new HashMap<>();
        for (char c : tray.toCharArray()) {
            trayFreq.put(c, trayFreq.getOrDefault(c, 0) + 1);
        }

        // --- Vertical candidate moves ---
        for (int col = 0; col < boardSize; col++) {
            for (int startRow = 0; startRow < boardSize; startRow++) {
                for (int len = 1; startRow + len <= boardSize; len++) {
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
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

                    List<Candidate> candidates = new ArrayList<>();
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), candidates, 0);

                    for (Candidate cand : candidates) {
                        String candidateWord = cand.word;
                        boolean fits = true;
                        for (int r = 0; r < len; r++) {
                            if (pattern[r] != '?' && pattern[r] != candidateWord.charAt(r)) {
                                fits = false;
                                break;
                            }
                        }
                        if (!fits) continue;
                        if (!DictionaryManager.isValidWord(candidateWord))
                            continue;

                        // Record positions where letters are played.
                        List<int[]> playedPositions = new ArrayList<>();
                        for (int r = 0; r < len; r++) {
                            int row = startRow + r;
                            if (pattern[r] == '?') {
                                playedPositions.add(new int[]{row, col});
                            }
                        }

                        // Simulate the move by copying the board and placing candidate letters.
                        Board candidateBoard = copyBoard(original);
                        for (int r = 0; r < len; r++) {
                            int row = startRow + r;
                            if (!original.grid[row][col].hasTile()) {
                                candidateBoard.grid[row][col].setTile(candidateWord.charAt(r));
                            }
                        }

                        // Use ScoreEvaluator (which internally uses your ScoreChecker/ValidMove logic).
                        int score = ScoreEvaluator.evaluateMove(original, candidateBoard);
                        // Optionally, add a bingo bonus if all tray letters are used.
                        if (cand.usedCount == tray.length()) {
                            score += 50;
                        }
                        if (score > bestScore) {
                            bestScore = score;
                            bestMove = new Move(candidateWord, score, startRow, col, true, candidateBoard);
                        }
                    }
                }
            }
        }

        // --- Horizontal candidate moves ---
        for (int row = 0; row < boardSize; row++) {
            for (int startCol = 0; startCol < boardSize; startCol++) {
                for (int len = 1; startCol + len <= boardSize; len++) {
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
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
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), candidates, 0);

                    for (Candidate cand : candidates) {
                        String candidateWord = cand.word;
                        boolean fits = true;
                        for (int c = 0; c < len; c++) {
                            if (pattern[c] != '?' && pattern[c] != candidateWord.charAt(c)) {
                                fits = false;
                                break;
                            }
                        }
                        if (!fits) continue;
                        if (!DictionaryManager.isValidWord(candidateWord))
                            continue;

                        List<int[]> playedPositions = new ArrayList<>();
                        for (int c = 0; c < len; c++) {
                            int col = startCol + c;
                            if (pattern[c] == '?') {
                                playedPositions.add(new int[]{row, col});
                            }
                        }

                        Board candidateBoard = copyBoard(original);
                        for (int c = 0; c < len; c++) {
                            int col = startCol + c;
                            if (!original.grid[row][col].hasTile()) {
                                candidateBoard.grid[row][col].setTile(candidateWord.charAt(c));
                            }
                        }

                        int score = ScoreEvaluator.evaluateMove(original, candidateBoard);
                        if (cand.usedCount == tray.length()) {
                            score += 50;
                        }
                        if (score > bestScore) {
                            bestScore = score;
                            bestMove = new Move(candidateWord, score, row, startCol, false, candidateBoard);
                        }
                    }
                }
            }
        }
        return bestMove;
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
     * Recursively generates candidate words for a given pattern.
     * Only letters present in trayFreq are tried.
     */
    static void generateCandidates(char[] pattern, int index, StringBuilder current,
                                   Map<Character, Integer> trayFreq, List<Candidate> candidates, int usedCount) {
        if (index == pattern.length) {
            candidates.add(new Candidate(current.toString(), usedCount));
            return;
        }
        if (pattern[index] != '?') {
            current.append(pattern[index]);
            generateCandidates(pattern, index + 1, current, trayFreq, candidates, usedCount);
            current.deleteCharAt(current.length() - 1);
        } else {
            // Iterate only over letters available in trayFreq.
            for (char c : new ArrayList<>(trayFreq.keySet())) {
                if (trayFreq.get(c) > 0) {
                    trayFreq.put(c, trayFreq.get(c) - 1);
                    current.append(c);
                    generateCandidates(pattern, index + 1, current, trayFreq, candidates, usedCount + 1);
                    current.deleteCharAt(current.length() - 1);
                    trayFreq.put(c, trayFreq.get(c) + 1);
                }
            }
        }
    }

    // Makes a deep copy of a board.
    static Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                Square origSquare = original.grid[i][j];
                Square newSquare = new Square(origSquare.getPremium() != null ? origSquare.getPremium() : "..", i, j, true);
                if (origSquare.hasTile()) {
                    newSquare.setTile(origSquare.getTile());
                }
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    // Print the board (similar to your ScoreChecker output).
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
