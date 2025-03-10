package scrabble;

import java.util.*;

/**
 * @author Bivek Sharma Panthi
 **/
public class ValidMove {

    public void move(Board original, Board result) {
        // 1. Compatibility check: every square’s tile or bonus marker must match.
        for (int i = 0; i < original.size(); i++) {
            for (int j = 0; j < original.size(); j++) {
                Square orig = original.grid[i][j];
                Square res = result.grid[i][j];
                // (a) A tile that was on the original must remain.
                if (orig.hasTile() && !res.hasTile()) {
                    System.out.println("Incompatible boards: tile removed at (" + i + ", " + j + ")");
                    return;
                }
                // (b) If both have a tile, they must be identical.
                if (orig.hasTile() && res.hasTile() && orig.getTile() != res.getTile()) {
                    System.out.println("Incompatible boards: tile removed at (" + i + ", " + j + ")");
                    return;
                }
                // (c) For empty squares, the premium markers must match.
                if (!orig.hasTile() && !res.hasTile()) {
                    String op = orig.getPremium();
                    String rp = res.getPremium();
                    if (op == null && rp != null || op != null && rp == null || op != null && !op.equals(rp)) {
                        System.out.println("Incompatible boards: multiplier mismatch at (" + i + ", " + j + ")");
                        return;
                    }
                }
            }
        }

        // 2. Gather played (new) tiles.
        boolean flag = false;
        Map<List<Integer>, Character> played = new LinkedHashMap<>();
        int playSize = 7;
        for (int i = 0; i < original.size(); i++) {
            for (int j = 0; j < original.size(); j++) {
                if (!original.grid[i][j].hasTile() && result.grid[i][j].hasTile()) {
                    played.put(Arrays.asList(i, j), result.grid[i][j].getTile());
                    if(i+1 <original.size() && played.size() == playSize){
                        if(original.grid[i+1][j].hasTile() && result.grid[i+1][j].hasTile()){
                            played.put(Arrays.asList(i+1, j), result.grid[i+1][j].getTile());
                            playSize+=1;
                            flag = true;
                        }
                    }
                }

            }
        }

        // 3. Print played tiles.
        if (played.isEmpty()) {
            System.out.println("play is empty");
            System.out.println("play is not legal");
            return;
        }
        StringBuilder playSb = new StringBuilder();
        playSb.append("play is ");
        for (Map.Entry<List<Integer>, Character> entry : played.entrySet()) {
            List<Integer> pos = entry.getKey();
            playSb.append(entry.getValue())
                    .append(" at (")
                    .append(pos.get(0))
                    .append(", ")
                    .append(pos.get(1))
                    .append("), ");
        }
        System.out.println(playSb.substring(0, playSb.length() - 2));

        // 4. Connectivity check.
        boolean isFirstMove = true;
        for (int i = 0; i < original.size(); i++) {
            for (int j = 0; j < original.size(); j++) {
                if (original.grid[i][j].hasTile()) {
                    isFirstMove = false;
                    break;
                }
            }
            if (!isFirstMove) break;
        }
        boolean connected = true;
        if (isFirstMove) {
            // First move must cover the center square.
            int center = original.size() / 2;
            if (!played.containsKey(Arrays.asList(center, center))) {
                connected = false;
            }
        } else {
            // At least one new tile must be adjacent to an already placed tile.
            boolean touchesExisting = false;
            for (Map.Entry<List<Integer>, Character> entry : played.entrySet()) {
                int i = entry.getKey().get(0);
                int j = entry.getKey().get(1);
                int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] d : dirs) {
                    int ni = i + d[0], nj = j + d[1];
                    if (ni >= 0 && ni < original.size() && nj >= 0 && nj < original.size()) {
                        if (original.grid[ni][nj].hasTile() && !played.containsKey(Arrays.asList(ni, nj))) {
                            touchesExisting = true;
                            break;
                        }
                    }
                }
                if (touchesExisting) break;
            }
            if (!touchesExisting) {
                connected = false;
            }
        }

        // 5. Determine the main direction of play.
        // (All played tiles must lie in a straight line.)
        List<List<Integer>> positions = new ArrayList<>(played.keySet());
        boolean horizontal = positions.stream().allMatch(pos -> pos.getFirst().equals(positions.getFirst().getFirst()));
        boolean vertical = positions.stream().allMatch(pos -> pos.get(1).equals(positions.getFirst().get(1)));
        if (!horizontal && !vertical) {
            System.out.println("play is not legal");
            return;
        }

        // 6. Build the main word and compute its score.
        int mainScore = 0;
        String mainWord = "";
        if (horizontal) {
            int row = positions.getFirst().getFirst();
            int minCol = positions.stream().mapToInt(pos -> pos.get(1)).min().getAsInt();
            int maxCol = positions.stream().mapToInt(pos -> pos.get(1)).max().getAsInt();
            // Extend to the left and right.
            int startCol = minCol;
            while (startCol > 0 && (result.grid[row][startCol - 1].hasTile() || original.grid[row][startCol - 1].hasTile())) {
                startCol--;
            }
            int endCol = maxCol;
            while (endCol < original.size() - 1 && (result.grid[row][endCol + 1].hasTile() || original.grid[row][endCol + 1].hasTile())) {
                endCol++;
            }
            WordResult wr = computeWordScoreHorizontal(row, startCol, endCol, original, result, played);
            mainWord = wr.word;
            mainScore = wr.score;
        } else if (vertical) {
            int col = positions.getFirst().get(1);
            int minRow = positions.stream().mapToInt(List::getFirst).min().getAsInt();
            int maxRow = positions.stream().mapToInt(List::getFirst).max().getAsInt();
            // Extend upward and downward.
            int startRow = minRow;
            while (startRow > 0 && (result.grid[startRow - 1][col].hasTile() || original.grid[startRow - 1][col].hasTile())) {
                startRow--;
            }
            int endRow = maxRow;
            while (endRow < original.size() - 1 && (result.grid[endRow + 1][col].hasTile() || original.grid[endRow + 1][col].hasTile())) {
                endRow++;
            }
            WordResult wr = computeWordScoreVertical(col, startRow, endRow, original, result, played);
            mainWord = wr.word;
            mainScore = wr.score;
        }

        // 7. Compute cross (perpendicular) words for each played tile.
        int crossScoreTotalV = 0;
        int crossScoreTotalH = 0;
        List<String> crossWords = new ArrayList<>();
        // For each new tile, check if a perpendicular word is formed.
        for (Map.Entry<List<Integer>, Character> entry : played.entrySet()) {
            int i = entry.getKey().get(0);
            int j = entry.getKey().get(1);
            WordResult crossWr;
            if (horizontal && !flag) { // main word horizontal: check vertical cross word.
                int startRow = i;
                while (startRow > 0 && (result.grid[startRow - 1][j].hasTile() || original.grid[startRow - 1][j].hasTile())) {
                    startRow--;
                }
                int endRow = i;
                while (endRow < original.size() - 1 && (result.grid[endRow + 1][j].hasTile() || original.grid[endRow + 1][j].hasTile())) {
                    endRow++;
                }
                // Only consider if more than one letter.
                if (endRow - startRow >= 1) {
                    crossWr = computeWordScoreVertical(j, startRow, endRow, original, result, played);
                    if(isWord(crossWr.word)) {
                        crossWords.add(crossWr.word);
                        crossScoreTotalV += crossWr.score;
                    }
                }
            } else if(!flag){ // main word vertical: check horizontal cross word.
                int startCol = j;
                while (startCol > 0 && (result.grid[i][startCol - 1].hasTile() || original.grid[i][startCol - 1].hasTile())) {
                    startCol--;
                }
                int endCol = j;
                while (endCol < original.size() - 1 && (result.grid[i][endCol + 1].hasTile() || original.grid[i][endCol + 1].hasTile())) {
                    endCol++;
                }
                if (endCol - startCol >= 1) {
                    crossWr = computeWordScoreHorizontal(i, startCol, endCol, original, result, played);
                    if (isWord(crossWr.word)) {
                        crossWords.add(crossWr.word);
                        crossScoreTotalH += crossWr.score;
                    }

                }
            }
        }

        // 8. Validate that all formed words are legal.
        // (main word and each cross word must be valid)
        if (!isWord(mainWord)) {
            System.out.println("play is not legal");
            return;
        }
        // 9. Final decision: move is legal only if connected.
        if (connected) {
            int totalScore = 0;
            totalScore += mainScore+Math.max(crossScoreTotalV, crossScoreTotalH);
            if (played.size() == playSize) {
                totalScore += 50;
            }
            System.out.println("play is legal");
            System.out.println("score is " + totalScore);
        } else {
            System.out.println("play is not legal");
        }
    }

    // Helper: returns a WordResult holding the word string and its computed score.
    private WordResult computeWordScoreHorizontal(int row, int startCol, int endCol, Board original, Board result, Map<List<Integer>, Character> played) {
        StringBuilder sb = new StringBuilder();
        int baseSum = 0;
        int wordMult = 1;

        for (int j = startCol; j <= endCol; j++) {
            char letter = result.grid[row][j].hasTile() ? result.grid[row][j].getTile() : original.grid[row][j].getTile();
            sb.append(letter);
            int base = Character.isUpperCase(letter) ? 0 : ScrabbleTiles.letterValues.getOrDefault(letter, 0);
            int letterMult = 1;  // Reset letter multiplier per tile

            if (played.containsKey(Arrays.asList(row, j))) {
                String prem = original.grid[row][j].getPremium();

                // Apply **word multiplier** if the premium matches `[23]\.`
                if (prem != null && prem.matches("[23]\\.")) {
                    wordMult *= (prem.charAt(0) - '0');
                }

                // Apply **letter multiplier** if the premium matches `\.[23]`
                if (prem != null && prem.matches("\\.[23]")) {
                    letterMult = (prem.charAt(1) - '0');  // Convert character '2' or '3' to int 2 or 3
                }
            }

            baseSum += base * letterMult;  // Apply letter multiplier to the base score
        }

        return new WordResult(sb.toString(), baseSum * wordMult);
    }


    private WordResult computeWordScoreVertical(int col, int startRow, int endRow, Board original, Board result, Map<List<Integer>, Character> played) {
        StringBuilder sb = new StringBuilder();
        int baseSum = 0;
        int wordMult = 1;

        for (int i = startRow; i <= endRow; i++) {
            char letter = result.grid[i][col].hasTile() ? result.grid[i][col].getTile() : original.grid[i][col].getTile();
            sb.append(letter);
            int base = Character.isUpperCase(letter) ? 0 : ScrabbleTiles.letterValues.getOrDefault(letter, 0);
            int letterMult = 1;  // Reset letter multiplier per tile

            if (played.containsKey(Arrays.asList(i, col))) {
                String prem = original.grid[i][col].getPremium();

                // Apply **word multiplier** if the premium matches `[23]\.`
                if (prem != null && prem.matches("[23]\\.")) {
                    wordMult *= (prem.charAt(0) - '0');
                }

                // Apply **letter multiplier** if the premium matches `\.[23]`
                if (prem != null && prem.matches("\\.[23]")) {
                    letterMult = (prem.charAt(1) - '0');  // Convert character '2' or '3' to int 2 or 3
                }
            }

            baseSum += base * letterMult;  // Apply letter multiplier to the base score
        }

        return new WordResult(sb.toString(), baseSum * wordMult);
    }



    public boolean isWord(String word) {
        return DictionaryManager.isValidWord(word.toLowerCase());
    }

    // A simple helper class to bundle a word string with its computed score.
    private static class WordResult {
        String word;
        int score;

        WordResult(String word, int score) {
            this.word = word;
            this.score = score;
        }
    }
}
