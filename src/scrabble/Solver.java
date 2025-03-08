package scrabble;

import java.io.*;
import java.util.*;

/**
 * Solver for 2.3.2 – Word Solver.
 *
 * This program loads the dictionary (from the file given as command-line argument),
 * reads board configurations and tray letters from standard input, and for each input
 * finds the highest scoring legal move. It then prints the input board and tray,
 * followed by the solution word, its score, and the resulting board.
 *
 * Note: This implementation uses a brute-force search over every contiguous segment
 * (vertical and horizontal) and “fills in” empty squares with letters from the tray.
 */
public class Solver {

    public static void main(String[] args) throws Exception {
        if(args.length != 1){
            System.err.println("Usage: java -jar solver.jar dictionaryFile");
            return;
        }
        // Load dictionary
        DictionaryManager dm = new DictionaryManager(args[0]);
        Scanner sc = new Scanner(System.in);
        while(sc.hasNextLine()){
            // Read board configuration (first line is board size)
            String line = sc.nextLine().trim();
            if(line.isEmpty()) continue;
            int size = Integer.parseInt(line);
            Board original = Board.parse(sc, size, true);
            // Next line is the tray letters
            if(!sc.hasNextLine()) break;
            String tray = sc.nextLine().trim();

            Move bestMove = solve(original, tray);

            System.out.println("Input Board:");
            printBoard(original);
            System.out.println("Tray: " + tray);
            System.out.println();
            if(bestMove != null) {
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
     * Try every contiguous segment on the board (both vertical and horizontal) that has at least one
     * empty square. For each segment, generate candidate words by “filling” empty squares with tray letters.
     * For each candidate that is in the dictionary and “connected” (or covers the center if the board is empty),
     * simulate the move and compute its score.
     * Returns the move (with word, score and resulting board) with the highest score.
     */
    public static Move solve(Board original, String tray) {
        Move bestMove = null;
        int bestScore = -1;
        int boardSize = original.size();
        // Create frequency map for tray letters (all assumed uppercase)
        Map<Character, Integer> trayFreq = new HashMap<>();
        for(char c: tray.toCharArray()){
            char up = Character.toUpperCase(c);
            trayFreq.put(up, trayFreq.getOrDefault(up,0)+1);
        }

        // Check if board is empty (i.e. no played tiles)
        boolean boardEmpty = true;
        for (int i = 0; i < boardSize; i++){
            for (int j = 0; j < boardSize; j++){
                if(original.grid[i][j].hasTile()){
                    boardEmpty = false;
                    break;
                }
            }
            if(!boardEmpty) break;
        }

        // --- Vertical candidate moves ---
        for (int col = 0; col < boardSize; col++){
            for (int startRow = 0; startRow < boardSize; startRow++){
                for (int len = 1; startRow + len <= boardSize; len++){
                    // Build pattern for the vertical segment from (startRow, col) to (startRow+len-1, col)
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
                    for (int r = 0; r < len; r++){
                        int row = startRow + r;
                        if(original.grid[row][col].hasTile()){
                            pattern[r] = original.grid[row][col].getTile();
                        } else {
                            pattern[r] = '?';
                            hasVariable = true;
                        }
                    }
                    if(!hasVariable) continue; // skip segments that add no new letter

                    // Generate candidate words for this pattern using tray letters.
                    List<Candidate> candidates = new ArrayList<>();
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), candidates, 0);

                    for(Candidate cand : candidates){
                        String candidateWord = cand.word;
                        // Ensure candidate matches the fixed letters in pattern.
                        boolean fits = true;
                        for (int r = 0; r < len; r++){
                            if(pattern[r] != '?' && pattern[r] != candidateWord.charAt(r)){
                                fits = false;
                                break;
                            }
                        }
                        if(!fits) continue;
                        if(!DictionaryManager.isValidWord(candidateWord)) continue;

                        // Collect positions where a letter is played (i.e. originally empty)
                        List<int[]> playedPositions = new ArrayList<>();
                        for (int r = 0; r < len; r++){
                            int row = startRow + r;
                            if(pattern[r] == '?'){
                                playedPositions.add(new int[]{row, col});
                            }
                        }
                        // Check connectivity: if board is not empty, at least one played square must be adjacent to an already played tile;
                        // if board is empty, one of the played squares must be the center.
                        if(!isConnected(original, playedPositions, boardEmpty)){
                            continue;
                        }

                        // Simulate move by copying board and placing candidate letters in the segment.
                        Board result = copyBoard(original);
                        for (int r = 0; r < len; r++){
                            int row = startRow + r;
                            if(!original.grid[row][col].hasTile()){
                                result.grid[row][col].setTile(candidateWord.charAt(r));
                            }
                        }

                        int score = computeScoreVertical(startRow, startRow+len-1, col, original, result, playedPositions);
                        // Add bingo bonus if all tray letters are used.
                        if(cand.usedCount == tray.length()){
                            score += 50;
                        }
                        if(score > bestScore){
                            bestScore = score;
                            bestMove = new Move(candidateWord, score, startRow, col, true, result);
                        }
                    }
                }
            }
        }

        // --- Horizontal candidate moves ---
        for (int row = 0; row < boardSize; row++){
            for (int startCol = 0; startCol < boardSize; startCol++){
                for (int len = 1; startCol + len <= boardSize; len++){
                    char[] pattern = new char[len];
                    boolean hasVariable = false;
                    for (int c = 0; c < len; c++){
                        int col = startCol + c;
                        if(original.grid[row][col].hasTile()){
                            pattern[c] = original.grid[row][col].getTile();
                        } else {
                            pattern[c] = '?';
                            hasVariable = true;
                        }
                    }
                    if(!hasVariable) continue;
                    List<Candidate> candidates = new ArrayList<>();
                    generateCandidates(pattern, 0, new StringBuilder(), new HashMap<>(trayFreq), candidates, 0);
                    for(Candidate cand : candidates){
                        String candidateWord = cand.word;
                        boolean fits = true;
                        for (int c = 0; c < len; c++){
                            if(pattern[c] != '?' && pattern[c] != candidateWord.charAt(c)){
                                fits = false;
                                break;
                            }
                        }
                        if(!fits) continue;
                        if(!DictionaryManager.isValidWord(candidateWord)) continue;
                        List<int[]> playedPositions = new ArrayList<>();
                        for (int c = 0; c < len; c++){
                            int col = startCol + c;
                            if(pattern[c]=='?'){
                                playedPositions.add(new int[]{row, col});
                            }
                        }
                        if(!isConnected(original, playedPositions, boardEmpty)){
                            continue;
                        }
                        Board result = copyBoard(original);
                        for (int c = 0; c < len; c++){
                            int col = startCol + c;
                            if(!original.grid[row][col].hasTile()){
                                result.grid[row][col].setTile(candidateWord.charAt(c));
                            }
                        }
                        int score = computeScoreHorizontal(row, startCol, startCol+len-1, original, result, playedPositions);
                        if(cand.usedCount == tray.length()){
                            score += 50;
                        }
                        if(score > bestScore){
                            bestScore = score;
                            bestMove = new Move(candidateWord, score, row, startCol, false, result);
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
        int usedCount; // number of letters chosen from the tray (i.e. in positions that were '?')
        Candidate(String word, int usedCount) {
            this.word = word;
            this.usedCount = usedCount;
        }
    }

    /**
     * Recursively generate candidate words for a given pattern.
     * For positions marked '?' choose any letter available in trayFreq.
     * The parameter usedCount counts how many letters have been chosen from the tray.
     */
    static void generateCandidates(char[] pattern, int index, StringBuilder current,
                                   Map<Character,Integer> trayFreq, List<Candidate> candidates, int usedCount) {
        if(index == pattern.length) {
            candidates.add(new Candidate(current.toString(), usedCount));
            return;
        }
        if(pattern[index] != '?') {
            current.append(pattern[index]);
            generateCandidates(pattern, index+1, current, trayFreq, candidates, usedCount);
            current.deleteCharAt(current.length()-1);
        } else {
            // Try each possible letter A-Z (assume tray letters are uppercase)
            for(char c = 'A'; c <= 'Z'; c++){
                if(trayFreq.getOrDefault(c, 0) > 0) {
                    trayFreq.put(c, trayFreq.get(c)-1);
                    current.append(c);
                    generateCandidates(pattern, index+1, current, trayFreq, candidates, usedCount+1);
                    current.deleteCharAt(current.length()-1);
                    trayFreq.put(c, trayFreq.get(c)+1);
                }
            }
        }
    }

    /**
     * A move is considered “connected” if (a) the board is empty and one of the played positions
     * is the center or (b) at least one played position is adjacent (up, down, left or right) to
     * an already played tile on the original board.
     */
    static boolean isConnected(Board original, List<int[]> playedPositions, boolean boardEmpty) {
        int size = original.size();
        if(boardEmpty) {
            int center = size / 2;
            for (int[] pos: playedPositions) {
                if(pos[0] == center && pos[1] == center) return true;
            }
            return false;
        }
        for (int[] pos: playedPositions) {
            int i = pos[0], j = pos[1];
            int[][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} };
            for (int[] d: dirs) {
                int ni = i+d[0], nj = j+d[1];
                if(ni >= 0 && ni < size && nj >= 0 && nj < size){
                    if(original.grid[ni][nj].hasTile() && !containsPosition(playedPositions, ni, nj)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static boolean containsPosition(List<int[]> list, int i, int j) {
        for (int[] pos: list) {
            if(pos[0] == i && pos[1] == j) return true;
        }
        return false;
    }

    // Make a deep copy of a board.
    static Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                Square origSquare = original.grid[i][j];
                // Create a new Square with the same premium marker.
                // (If a tile is present, we add it afterward.)
                Square newSquare = new Square(origSquare.getPremium() != null ? origSquare.getPremium() : "..", i, j, true);
                if(origSquare.hasTile()){
                    newSquare.setTile(origSquare.getTile());
                }
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    // Print the board in a similar style to ScoreChecker.
    static void printBoard(Board board) {
        int size = board.size();
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                if(board.grid[i][j].hasTile()){
                    System.out.print(board.grid[i][j].getTile() + " ");
                } else {
                    System.out.print(board.grid[i][j].getPremium() + " ");
                }
            }
            System.out.println();
        }
    }

    // Compute the score for a vertical move.
    // This method extends the main word in the vertical direction and then, for each played tile,
    // computes any cross (horizontal) words that are formed.
    static int computeScoreVertical(int startRow, int endRow, int col, Board original, Board result, List<int[]> playedPositions) {
        int baseSum = 0;
        int wordMult = 1;
        // Extend upward and downward (if adjacent cells have tiles)
        int rowUp = startRow;
        while(rowUp > 0 && (result.grid[rowUp-1][col].hasTile() || original.grid[rowUp-1][col].hasTile())) {
            rowUp--;
        }
        int rowDown = endRow;
        while(rowDown < original.size()-1 && (result.grid[rowDown+1][col].hasTile() || original.grid[rowDown+1][col].hasTile())) {
            rowDown++;
        }
        for (int i = rowUp; i <= rowDown; i++){
            char letter = result.grid[i][col].hasTile() ? result.grid[i][col].getTile() : original.grid[i][col].getTile();
            baseSum += ScrabbleTiles.letterValues.getOrDefault(Character.toUpperCase(letter), 0);
            if(containsPosition(playedPositions, i, col)){
                String prem = original.grid[i][col].getPremium();
                if(prem != null && prem.matches("[23]\\.")){
                    wordMult *= (prem.charAt(0) - '0');
                }
            }
        }
        int mainScore = baseSum * wordMult;
        int crossScoreTotal = 0;
        // For each played tile, check for horizontal cross words.
        for (int[] pos: playedPositions) {
            int i = pos[0], j = pos[1];
            int startCol = j;
            while(startCol > 0 && (result.grid[i][startCol-1].hasTile() || original.grid[i][startCol-1].hasTile()))
                startCol--;
            int endCol = j;
            while(endCol < original.size()-1 && (result.grid[i][endCol+1].hasTile() || original.grid[i][endCol+1].hasTile()))
                endCol++;
            if(endCol - startCol >= 1) {
                int crossBase = 0;
                int crossMult = 1;
                for (int c = startCol; c <= endCol; c++){
                    char letter = result.grid[i][c].hasTile() ? result.grid[i][c].getTile() : original.grid[i][c].getTile();
                    crossBase += ScrabbleTiles.letterValues.getOrDefault(Character.toUpperCase(letter), 0);
                    if(c == j){
                        String prem = original.grid[i][c].getPremium();
                        if(prem != null && prem.matches("[23]\\.")){
                            crossMult *= (prem.charAt(0) - '0');
                        }
                    }
                }
                crossScoreTotal += crossBase * crossMult;
            }
        }
        return mainScore + crossScoreTotal;
    }

    // Compute the score for a horizontal move.
    static int computeScoreHorizontal(int row, int startCol, int endCol, Board original, Board result, List<int[]> playedPositions) {
        int baseSum = 0;
        int wordMult = 1;
        int colLeft = startCol;
        while(colLeft > 0 && (result.grid[row][colLeft-1].hasTile() || original.grid[row][colLeft-1].hasTile()))
            colLeft--;
        int colRight = endCol;
        while(colRight < original.size()-1 && (result.grid[row][colRight+1].hasTile() || original.grid[row][colRight+1].hasTile()))
            colRight++;
        for (int j = colLeft; j <= colRight; j++){
            char letter = result.grid[row][j].hasTile() ? result.grid[row][j].getTile() : original.grid[row][j].getTile();
            baseSum += ScrabbleTiles.letterValues.getOrDefault(Character.toUpperCase(letter), 0);
            if(containsPosition(playedPositions, row, j)){
                String prem = original.grid[row][j].getPremium();
                if(prem != null && prem.matches("[23]\\.")){
                    wordMult *= (prem.charAt(0) - '0');
                }
            }
        }
        int mainScore = baseSum * wordMult;
        int crossScoreTotal = 0;
        // For each played tile, check vertical cross words.
        for (int[] pos: playedPositions) {
            int i = pos[0], j = pos[1];
            int startRow = i;
            while(startRow > 0 && (result.grid[startRow-1][j].hasTile() || original.grid[startRow-1][j].hasTile()))
                startRow--;
            int endRow = i;
            while(endRow < original.size()-1 && (result.grid[endRow+1][j].hasTile() || original.grid[endRow+1][j].hasTile()))
                endRow++;
            if(endRow - startRow >= 1) {
                int crossBase = 0;
                int crossMult = 1;
                for (int r = startRow; r <= endRow; r++){
                    char letter = result.grid[r][j].hasTile() ? result.grid[r][j].getTile() : original.grid[r][j].getTile();
                    crossBase += ScrabbleTiles.letterValues.getOrDefault(Character.toUpperCase(letter), 0);
                    if(r == i){
                        String prem = original.grid[r][j].getPremium();
                        if(prem != null && prem.matches("[23]\\.")){
                            crossMult *= (prem.charAt(0) - '0');
                        }
                    }
                }
                crossScoreTotal += crossBase * crossMult;
            }
        }
        return mainScore + crossScoreTotal;
    }
}

