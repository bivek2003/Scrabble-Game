package scrabble;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * ScoreEvaluator uses the existing scoring logic (via ValidMove.move,
 * as used by ScoreChecker) to evaluate a candidate move.
 * It temporarily redirects System.out, calls ValidMove.move(original, candidate),
 * and then parses the printed output to extract the score.
 */
public class ScoreEvaluator {

    /**
     * Evaluates the move by calling ValidMove.move on the given boards,
     * capturing its output.
     * Returns the score if the move is legal, or -1 if it is illegal.
     */
    public static int evaluateMove(Board original, Board candidate) {
        // Save the current System.out.
        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream tempOut = new PrintStream(baos);
        System.setOut(tempOut);

        // Invoke the existing scoring logic.
        ValidMove vm = new ValidMove();
        vm.move(original, candidate);

        // Restore System.out.
        System.out.flush();
        System.setOut(oldOut);

        String output = baos.toString();
        int score = -1;
        // Look for a line containing "score is" (as printed by ScoreChecker/ValidMove).
        String[] lines = output.split("\n");
        for (String line : lines) {
            if (line.contains("score is")) {
                // Expected format: "score is 67"
                String[] parts = line.split("score is");
                if (parts.length >= 2) {
                    try {
                        score = Integer.parseInt(parts[1].trim());
                    } catch (NumberFormatException e) {
                        score = -1;
                    }
                }
                break;
            }
        }
        return score;
    }
}
