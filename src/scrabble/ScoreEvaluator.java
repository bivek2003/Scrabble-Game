package scrabble;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class ScoreEvaluator {

    public static int evaluateMove(Board original, Board candidate) {

        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream tempOut = new PrintStream(baos);
        System.setOut(tempOut);

        ValidMove vm = new ValidMove();
        vm.move(original, candidate);

        System.out.flush();
        System.setOut(oldOut);

        String output = baos.toString();
        int score = -1;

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
