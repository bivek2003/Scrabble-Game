package scrabble;

import java.util.*;
import java.util.function.Consumer;

/**
 * A more efficient Scrabble solver using a Trie (from DictionaryManager).
 * It uses an anchor‐based approach for horizontal and vertical placements.
 */
public class Solver {

    /**
     * Finds the best move from the given board and tray.
     * Returns null if no move is found.
     */
    public static Move solve(Board original, String tray) {
        final int[] bestScore = {-1};
        final Move[] bestMove = {null};

        boolean boardEmpty = isBoardEmpty(original);

        // Search horizontal anchors
        for (int row = 0; row < original.size(); row++) {
            List<Integer> anchors = findAnchorsInRow(original, row, boardEmpty);
            for (int anchorCol : anchors) {
                Map<Character, Integer> trayFreq = buildTrayFreq(tray);
                extendLeft(original, row, anchorCol, 0, trayFreq, "",
                        boardEmpty, true, new ArrayList<>(),
                        bestScoreHolder -> {
                            if (bestScoreHolder.score > bestScore[0]) {
                                bestScore[0] = bestScoreHolder.score;
                                bestMove[0] = bestScoreHolder.move;
                            }
                        });
            }
        }

        // Search vertical anchors
        for (int col = 0; col < original.size(); col++) {
            List<Integer> anchors = findAnchorsInColumn(original, col, boardEmpty);
            for (int anchorRow : anchors) {
                Map<Character, Integer> trayFreq = buildTrayFreq(tray);
                extendLeft(original, anchorRow, col, 0, trayFreq, "",
                        boardEmpty, false, new ArrayList<>(),
                        bestScoreHolder -> {
                            if (bestScoreHolder.score > bestScore[0]) {
                                bestScore[0] = bestScoreHolder.score;
                                bestMove[0] = bestScoreHolder.move;
                            }
                        });
            }
        }

        if (bestMove[0] != null) {
            System.out.println("Formed words: " + bestMove[0].word);
            System.out.println("Total score is " + bestMove[0].score);
        }
        return (bestScore[0] > -1) ? bestMove[0] : null;
    }

    private static void extendLeft(Board original,
                                   int row, int col,
                                   int leftDepth,
                                   Map<Character, Integer> trayFreq,
                                   String prefix,
                                   boolean boardEmpty,
                                   boolean horizontal,
                                   List<Placement> placements,
                                   Consumer<BestMoveHolder> onFoundMove) {
        if (leftDepth > 0) {
            if (horizontal && (col - leftDepth < 0)) return;
            if (!horizontal && (row - leftDepth < 0)) return;
        }

        int targetRow = row - (horizontal ? 0 : leftDepth);
        int targetCol = col - (horizontal ? leftDepth : 0);
        Square sq = original.grid[targetRow][targetCol];
        char existingTile = sq.getTile();

        if (existingTile != '\0') {
            // Forced tile already on board
            String newPrefix = prefix + Character.toLowerCase(existingTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) {
                return;
            }
            extendLeft(original, row, col, leftDepth + 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
        } else {
            // Option: stop extending left and place at the anchor
            if (leftDepth > 0) {
                placeAtAnchorAndExtendRight(original, row, col, trayFreq, prefix, boardEmpty, horizontal, placements, onFoundMove);
            }
            // Option: try placing a letter from the tray
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                if (letter == '*') {
                    for (char c = 'a'; c <= 'z'; c++) {
                        if (!DictionaryManager.isValidPrefix(prefix + c)) continue;
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(targetRow, targetCol, Character.toUpperCase(c)));
                        extendLeft(original, row, col, leftDepth + 1, trayFreq, prefix + c, boardEmpty, horizontal, placements, onFoundMove);
                        trayFreq.put(letter, trayFreq.get(letter) + 1);
                        placements.remove(placements.size() - 1);
                    }
                } else {
                    char lower = Character.toLowerCase(letter);
                    if (!DictionaryManager.isValidPrefix(prefix + lower)) continue;
                    trayFreq.put(letter, trayFreq.get(letter) - 1);
                    if (trayFreq.get(letter) == 0) trayFreq.remove(letter);
                    placements.add(new Placement(targetRow, targetCol, lower));
                    extendLeft(original, row, col, leftDepth + 1, trayFreq, prefix + lower, boardEmpty, horizontal, placements, onFoundMove);
                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    private static void placeAtAnchorAndExtendRight(Board original,
                                                    int anchorRow, int anchorCol,
                                                    Map<Character, Integer> trayFreq,
                                                    String prefix,
                                                    boolean boardEmpty,
                                                    boolean horizontal,
                                                    List<Placement> placements,
                                                    Consumer<BestMoveHolder> onFoundMove) {
        char anchorTile = original.grid[anchorRow][anchorCol].getTile();
        if (anchorTile != '\0') {
            String newPrefix = prefix + Character.toLowerCase(anchorTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) return;
            extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
        } else {
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                if (letter == '*') {
                    for (char c = 'a'; c <= 'z'; c++) {
                        String newPrefix = prefix + c;
                        if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(anchorRow, anchorCol, Character.toUpperCase(c)));
                        extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
                        placements.remove(placements.size() - 1);
                        trayFreq.put(letter, trayFreq.get(letter) + 1);
                    }
                } else {
                    char lower = Character.toLowerCase(letter);
                    String newPrefix = prefix + lower;
                    if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                    trayFreq.put(letter, trayFreq.get(letter) - 1);
                    if (trayFreq.get(letter) == 0) trayFreq.remove(letter);
                    placements.add(new Placement(anchorRow, anchorCol, lower));
                    extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    private static void extendRight(Board original,
                                    int anchorRow, int anchorCol,
                                    int offset,
                                    Map<Character, Integer> trayFreq,
                                    String prefix,
                                    boolean boardEmpty,
                                    boolean horizontal,
                                    List<Placement> placements,
                                    Consumer<BestMoveHolder> onFoundMove) {
        int r = anchorRow + (horizontal ? 0 : offset);
        int c = anchorCol + (horizontal ? offset : 0);
        if (r < 0 || r >= original.size() || c < 0 || c >= original.size()) {
            // Out of bounds – finalize the word.
            validateAndScore(original, placements, horizontal, onFoundMove);
            return;
        }

        Square sq = original.grid[r][c];
        char existingTile = sq.getTile();
        if (existingTile != '\0') {
            // Forced letter on board.
            String newPrefix = prefix + Character.toLowerCase(existingTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) {
                validateAndScore(original, placements, horizontal, onFoundMove);
                return;
            }
            extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
        } else {
            // Option: stop extending and finalize.
            validateAndScore(original, placements, horizontal, onFoundMove);
            // Option: try placing a letter from tray.
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                if (letter == '*') {
                    for (char cch = 'a'; cch <= 'z'; cch++) {
                        String newPrefix = prefix + cch;
                        if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(r, c, Character.toUpperCase(cch)));
                        extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
                        placements.remove(placements.size() - 1);
                        trayFreq.put(letter, trayFreq.get(letter) + 1);
                    }
                } else {
                    char lower = Character.toLowerCase(letter);
                    String newPrefix = prefix + lower;
                    if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                    trayFreq.put(letter, trayFreq.get(letter) - 1);
                    if (trayFreq.get(letter) == 0) trayFreq.remove(letter);
                    placements.add(new Placement(r, c, lower));
                    extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    /**
     * Finalizes the candidate move: it copies the board, places the tiles,
     * reconstructs the full word from the candidate (including forced letters),
     * and checks the complete word against the dictionary.
     */
    private static void validateAndScore(Board original,
                                         List<Placement> placements,
                                         boolean horizontal,
                                         Consumer<BestMoveHolder> onFoundMove) {
        if (placements.isEmpty()) return;

        Board candidate = copyBoard(original);
        for (Placement p : placements) {
            candidate.grid[p.r][p.c].setTile(p.letter);
        }
        // Determine starting coordinate from the first placement
        int startR = placements.get(0).r;
        int startC = placements.get(0).c;
        // Reconstruct the full word from candidate board (scanning forced letters as well)
        String fullWord = getFullWord(candidate, startR, startC, horizontal);

        // Validate the complete word
        if (!DictionaryManager.isValidWord(fullWord)) {
            return;
        }

        int sc = new ValidMove().move(original, candidate);
        if (sc > 0) {
            Move m = new Move(fullWord, sc, startR, startC, horizontal, candidate);
            BestMoveHolder holder = new BestMoveHolder(sc, m);
            onFoundMove.accept(holder);
        }
    }

    /**
     * Scans from the given position to reconstruct the full word (including forced letters).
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

    private static List<Integer> findAnchorsInRow(Board b, int row, boolean boardEmpty) {
        List<Integer> anchors = new ArrayList<>();
        int size = b.size();
        if (boardEmpty) {
            if (row == size / 2) {
                anchors.add(size / 2);
            }
            return anchors;
        }
        for (int col = 0; col < size; col++) {
            if (!b.grid[row][col].hasTile()) {
                if ((row > 0 && b.grid[row - 1][col].hasTile()) ||
                        (row < size - 1 && b.grid[row + 1][col].hasTile()) ||
                        (col > 0 && b.grid[row][col - 1].hasTile()) ||
                        (col < size - 1 && b.grid[row][col + 1].hasTile())) {
                    anchors.add(col);
                }
            }
        }
        return anchors;
    }

    private static List<Integer> findAnchorsInColumn(Board b, int col, boolean boardEmpty) {
        List<Integer> anchors = new ArrayList<>();
        int size = b.size();
        if (boardEmpty) {
            if (col == size / 2) {
                anchors.add(size / 2);
            }
            return anchors;
        }
        for (int row = 0; row < size; row++) {
            if (!b.grid[row][col].hasTile()) {
                if ((row > 0 && b.grid[row - 1][col].hasTile()) ||
                        (row < size - 1 && b.grid[row + 1][col].hasTile()) ||
                        (col > 0 && b.grid[row][col - 1].hasTile()) ||
                        (col < size - 1 && b.grid[row][col + 1].hasTile())) {
                    anchors.add(row);
                }
            }
        }
        return anchors;
    }

    private static boolean isBoardEmpty(Board b) {
        for (int i = 0; i < b.size(); i++) {
            for (int j = 0; j < b.size(); j++) {
                if (b.grid[i][j].hasTile()) return false;
            }
        }
        return true;
    }

    private static Map<Character, Integer> buildTrayFreq(String tray) {
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : tray.toCharArray()) {
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        return freq;
    }

    private static List<Character> getAllTrayLetters(Map<Character, Integer> trayFreq) {
        List<Character> result = new ArrayList<>();
        for (Map.Entry<Character, Integer> entry : trayFreq.entrySet()) {
            if (entry.getValue() > 0) result.add(entry.getKey());
        }
        return result;
    }

    private static Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                Square origSquare = original.grid[i][j];
                String prem = (origSquare.getOriginalPremium() != null) ? origSquare.getOriginalPremium() : "..";
                Square newSquare = new Square(prem, i, j, true);
                if (origSquare.hasTile()){
                    newSquare.setTile(origSquare.getTile());
                }
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    // A simple helper struct to store a tile placement.
    private static class Placement {
        int r, c;
        char letter;
        public Placement(int r, int c, char letter) {
            this.r = r;
            this.c = c;
            this.letter = letter;
        }
    }

    // Holder for a candidate move (with its score) so we can update the best move.
    private static class BestMoveHolder {
        int score;
        Move move;
        public BestMoveHolder(int score, Move move) {
            this.score = score;
            this.move = move;
        }
    }
}
