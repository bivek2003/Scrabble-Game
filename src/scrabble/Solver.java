package scrabble;

import java.util.*;

/**
 * A more efficient Scrabble solver using a Trie (from DictionaryManager).
 * We use an anchor-based approach for horizontal and vertical placements.
 */
public class Solver {

    /**
     * Finds the best move from the given board + tray.
     * Returns null if no move is found.
     */
    public static Move solve(Board original, String tray) {
        // We track the best move found so far
        final int[] bestScore = {-1};
        final Move[] bestMove = {null};

        // If the board is completely empty, we must cover the center anchor
        boolean boardEmpty = isBoardEmpty(original);
        // Collect anchors for horizontal and vertical
        // (One approach is to do a row-based anchor find, then a column-based anchor find
        //  or you can "transpose" the board to reuse code. We'll do row-based + col-based.)

        // For each row, find anchors
        for (int row = 0; row < original.size(); row++) {
            List<Integer> anchors = findAnchorsInRow(original, row, boardEmpty);
            for (int anchorCol : anchors) {
                // We attempt to place letters around (row, anchorCol).
                // We'll do a backtracking approach: "extend left" then "extend right".
                // We'll track partial words as we go.
                Map<Character, Integer> trayFreq = buildTrayFreq(tray);
                // For each possible "left extension" length up to anchorCol
                // we generate partial words from the anchor going left,
                // then for each partial, we extend to the right.
                // A known technique is the "crossSet" approach, but let's keep it simpler.

                extendLeft(original, row, anchorCol, 0, trayFreq, "",
                        boardEmpty, true, // horizontal = true
                        new ArrayList<>(), // placements
                        bestScoreHolder -> {
                            // callback: if we found a better move, store it
                            if (bestScoreHolder.score > bestScore[0]) {
                                bestScore[0] = bestScoreHolder.score;
                                bestMove[0] = bestScoreHolder.move;
                            }
                        });
            }
        }

        // Repeat for columns (we can do a naive approach, or transpose the board, etc.)
        // For simplicity, let's just do the same anchor logic column-wise.
        for (int col = 0; col < original.size(); col++) {
            List<Integer> anchors = findAnchorsInColumn(original, col, boardEmpty);
            for (int anchorRow : anchors) {
                Map<Character, Integer> trayFreq = buildTrayFreq(tray);
                extendLeft(original, anchorRow, col, 0, trayFreq, "",
                        boardEmpty, false, // vertical
                        new ArrayList<>(),
                        bestScoreHolder -> {
                            if (bestScoreHolder.score > bestScore[0]) {
                                bestScore[0] = bestScoreHolder.score;
                                bestMove[0] = bestScoreHolder.move;
                            }
                        });
            }
        }

        return (bestScore[0] > -1) ? bestMove[0] : null;
    }

    /**
     * Backtracking method to extend "left" from an anchor. Once we place some letters to the left,
     * we then place at least one letter on the anchor itself, and then "extend right".
     *
     * For a real game, you'd incorporate partial constraints from existing tiles.
     * This is a simplified demonstration that still uses the Trie for prefix checking.
     */
    private static void extendLeft(Board original,
                                   int row, int col,
                                   int leftDepth,
                                   Map<Character, Integer> trayFreq,
                                   String prefix,
                                   boolean boardEmpty,
                                   boolean horizontal,
                                   List<Placement> placements,
                                   java.util.function.Consumer<BestMoveHolder> onFoundMove) {
        // If col-leftDepth < 0 (or row-leftDepth < 0 in vertical), we can't go further
        if (leftDepth > 0) {
            if (horizontal && (col - leftDepth < 0)) return;
            if (!horizontal && (row - leftDepth < 0)) return;
        }

        // We can either stop going further left or place a tile from the tray (if empty).
        // If we are "done" placing left tiles, we then must place at least 1 tile at anchor
        // (if anchor is empty) or skip if anchor is already filled, then extend right.

        // 1) Recur further left (place a letter if that square is empty).
        int targetRow = row - (horizontal ? 0 : leftDepth);
        int targetCol = col - (horizontal ? leftDepth : 0);
        Square sq = original.grid[targetRow][targetCol];
        char existingTile = sq.getTile();

        if (existingTile != '\0') {
            // Square is occupied => forced letter
            String newPrefix = prefix + Character.toLowerCase(existingTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) {
                return; // no point continuing
            }
            // Keep going
            extendLeft(original, row, col, leftDepth + 1, trayFreq, newPrefix, boardEmpty,
                    horizontal, placements, onFoundMove);
        } else {
            // The square is empty => we can place a letter from the tray or a blank
            // or we can choose to stop extending left
            // If we choose to stop, we proceed to place at anchor
            // Let's do the "stop" first:
            if (leftDepth > 0) {
                // Place anchor letter (the anchor is targetRow/targetCol if leftDepth=0,
                // but actually the anchor is row,col. We'll skip details for brevity).
                // We'll "simulate" that we are done going left, so place something at anchor
                // and then extend right. This is a simplified approach.
                placeAtAnchorAndExtendRight(original, row, col, trayFreq, prefix,
                        boardEmpty, horizontal, placements, onFoundMove);
            }
            // Then try placing each possible letter from the tray
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                // If letter == '*', it can represent any letter a–z
                if (letter == '*') {
                    for (char c = 'a'; c <= 'z'; c++) {
                        if (!DictionaryManager.isValidPrefix(prefix + c)) {
                            continue;
                        }
                        // Place
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(targetRow, targetCol, Character.toUpperCase(c)));
                        extendLeft(original, row, col, leftDepth + 1, trayFreq, prefix + c, boardEmpty,
                                horizontal, placements, onFoundMove);
                        // backtrack
                        trayFreq.put(letter, trayFreq.get(letter) + 1);
                        placements.remove(placements.size() - 1);
                    }
                } else {
                    // normal letter
                    char lower = Character.toLowerCase(letter);
                    if (!DictionaryManager.isValidPrefix(prefix + lower)) {
                        continue;
                    }
                    trayFreq.put(letter, trayFreq.get(letter) - 1);
                    if (trayFreq.get(letter) == 0) trayFreq.remove(letter);

                    placements.add(new Placement(targetRow, targetCol, lower));
                    extendLeft(original, row, col, leftDepth + 1, trayFreq, prefix + lower, boardEmpty,
                            horizontal, placements, onFoundMove);

                    // backtrack
                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    /**
     * Once we have extended left (or decided not to), we place at least one tile on the anchor
     * (if empty), then extend right. This is a simplified approach to illustrate the concept.
     */
    private static void placeAtAnchorAndExtendRight(Board original,
                                                    int anchorRow, int anchorCol,
                                                    Map<Character, Integer> trayFreq,
                                                    String prefix,
                                                    boolean boardEmpty,
                                                    boolean horizontal,
                                                    List<Placement> placements,
                                                    java.util.function.Consumer<BestMoveHolder> onFoundMove) {
        // If anchor already has a tile, just proceed with that forced letter
        char anchorTile = original.grid[anchorRow][anchorCol].getTile();
        if (anchorTile != '\0') {
            String newPrefix = prefix + Character.toLowerCase(anchorTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) return;
            // Then extend right
            extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix, boardEmpty, horizontal, placements, onFoundMove);
        } else {
            // Try placing any letter from the tray (including blanks)
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                if (letter == '*') {
                    for (char c = 'a'; c <= 'z'; c++) {
                        String newPrefix = prefix + c;
                        if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(anchorRow, anchorCol, Character.toUpperCase(c)));
                        extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix,
                                boardEmpty, horizontal, placements, onFoundMove);
                        // backtrack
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
                    extendRight(original, anchorRow, anchorCol, 1, trayFreq, newPrefix,
                            boardEmpty, horizontal, placements, onFoundMove);

                    // backtrack
                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    /**
     * Extends the word to the right from the anchor, placing tiles or using forced squares.
     */
    private static void extendRight(Board original,
                                    int anchorRow, int anchorCol,
                                    int offset,
                                    Map<Character, Integer> trayFreq,
                                    String prefix,
                                    boolean boardEmpty,
                                    boolean horizontal,
                                    List<Placement> placements,
                                    java.util.function.Consumer<BestMoveHolder> onFoundMove) {
        int r = anchorRow + (horizontal ? 0 : offset);
        int c = anchorCol + (horizontal ? offset : 0);
        if (r < 0 || r >= original.size() || c < 0 || c >= original.size()) {
            // We are out of bounds => finalize the word
            validateAndScore(original, placements, horizontal, onFoundMove);
            return;
        }

        // Check if square is occupied
        Square sq = original.grid[r][c];
        char existingTile = sq.getTile();
        if (existingTile != '\0') {
            // forced letter
            String newPrefix = prefix + Character.toLowerCase(existingTile);
            if (!DictionaryManager.isValidPrefix(newPrefix)) {
                // invalid => stop
                validateAndScore(original, placements, horizontal, onFoundMove);
                return;
            }
            // continue
            extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix,
                    boardEmpty, horizontal, placements, onFoundMove);
        } else {
            // We can place a tile from tray or stop
            // If we stop, we finalize the word
            validateAndScore(original, placements, horizontal, onFoundMove);

            // Try each letter from tray
            List<Character> possibleLetters = getAllTrayLetters(trayFreq);
            for (char letter : possibleLetters) {
                if (letter == '*') {
                    for (char cch = 'a'; cch <= 'z'; cch++) {
                        String newPrefix = prefix + cch;
                        if (!DictionaryManager.isValidPrefix(newPrefix)) continue;
                        trayFreq.put(letter, trayFreq.get(letter) - 1);
                        placements.add(new Placement(r, c, Character.toUpperCase(cch)));
                        extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix,
                                boardEmpty, horizontal, placements, onFoundMove);
                        placements.remove(placements.size() - 1);
                        trayFreq.put(letter, trayFreq.get(letter) + 1);
                    }
                } else {
                    char lower = Character.toLowerCase(letter);
                    String newPrefix = prefix + lower;
                    if (!DictionaryManager.isValidPrefix(newPrefix)) {
                        continue;
                    }
                    trayFreq.put(letter, trayFreq.get(letter) - 1);
                    if (trayFreq.get(letter) == 0) trayFreq.remove(letter);

                    placements.add(new Placement(r, c, lower));
                    extendRight(original, anchorRow, anchorCol, offset + 1, trayFreq, newPrefix,
                            boardEmpty, horizontal, placements, onFoundMove);

                    placements.remove(placements.size() - 1);
                    trayFreq.put(letter, trayFreq.getOrDefault(letter, 0) + 1);
                }
            }
        }
    }

    /**
     * Once we decide to "stop" extending in either direction, we build a candidate board
     * from the placements, evaluate with ValidMove, and see if it's the best so far.
     */
    private static void validateAndScore(Board original,
                                         List<Placement> placements,
                                         boolean horizontal,
                                         java.util.function.Consumer<BestMoveHolder> onFoundMove) {
        if (placements.isEmpty()) return; // no move

        // Build a candidate board
        Board candidate = copyBoard(original);
        StringBuilder formedLetters = new StringBuilder();
        for (Placement p : placements) {
            candidate.grid[p.r][p.c].setTile(p.letter);
            formedLetters.append(Character.toLowerCase(p.letter));
        }

        // Evaluate
        int sc = new ValidMove().move(original, candidate);
        if (sc > 0) {
            // We found a valid move.
            // The "word" in a multi–word scenario might not be unique, but let's store formedLetters as a reference
            Move m = new Move(formedLetters.toString(), sc, placements.get(0).r, placements.get(0).c, horizontal, candidate);
            BestMoveHolder holder = new BestMoveHolder(sc, m);
            onFoundMove.accept(holder);
        }
    }

    /**
     * Finds anchors in a given row. If the board is empty, the anchor is the center (row, 7).
     * Otherwise, an anchor is an empty square adjacent to an occupied square.
     */
    private static List<Integer> findAnchorsInRow(Board b, int row, boolean boardEmpty) {
        List<Integer> anchors = new ArrayList<>();
        int size = b.size();
        if (boardEmpty) {
            // If board is empty, only anchor is center if row==7
            if (row == size / 2) {
                anchors.add(size / 2);
            }
            return anchors;
        }
        for (int col = 0; col < size; col++) {
            if (!b.grid[row][col].hasTile()) {
                // check adjacency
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

    /**
     * Same logic but for columns. If board is empty, anchor is (7, col) if col==7.
     */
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

    /**
     * Builds a frequency map of letters in the tray (including '*' for blanks).
     */
    private static Map<Character, Integer> buildTrayFreq(String tray) {
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : tray.toCharArray()) {
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        return freq;
    }

    /**
     * Returns a list of all distinct letters in trayFreq (including '*' for blanks).
     */
    private static List<Character> getAllTrayLetters(Map<Character, Integer> trayFreq) {
        List<Character> result = new ArrayList<>();
        for (Map.Entry<Character, Integer> e : trayFreq.entrySet()) {
            if (e.getValue() > 0) {
                result.add(e.getKey());
            }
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

    /**
     * Simple struct to store a tile placement (row, col, letter).
     */
    private static class Placement {
        int r, c;
        char letter;

        public Placement(int r, int c, char letter) {
            this.r = r;
            this.c = c;
            this.letter = letter;
        }
    }

    /**
     * Simple holder for a best-move scenario so we can pass it to a callback.
     */
    private static class BestMoveHolder {
        int score;
        Move move;

        public BestMoveHolder(int score, Move move) {
            this.score = score;
            this.move = move;
        }
    }
}
