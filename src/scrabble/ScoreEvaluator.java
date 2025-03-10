package scrabble;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScoreEvaluator {
    public static class ScoreResult {
        int score;
        String formedWord;

        ScoreResult(int score, String formedWord) {
            this.score = score;
            this.formedWord = formedWord;
        }
    }

    public static ScoreResult evaluateMove(Board original, Board candidate) {

        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream tempOut = new PrintStream(baos);
        System.setOut(tempOut);

        ValidMove vm = new ValidMove();
        vm.move(original, candidate);

        System.out.flush();
        System.setOut(oldOut);
        String formedWord = null;

        String output = baos.toString();
        int score = -1;
        String[] lines = output.split("\n");
        for (String line : lines) {
            if (line.contains("score is")) {
                Pattern pattern = Pattern.compile("\\b([a-zA-Z])\\b(?= at \\()");
                Matcher matcher = pattern.matcher(lines[0]);

                StringBuilder extractedWord = new StringBuilder();
                while (matcher.find()) {
                    extractedWord.append(matcher.group(1));
                }
                formedWord = extractedWord.toString();
                String[] parts = line.split("score is");
                if (parts.length >= 2) {
                    try {
                        score = Integer.parseInt(parts[1].trim());
                    } catch (NumberFormatException e) {
                        System.out.println("wrong number found");
                    }
                }
                break;
            }
        }
        return new ScoreResult(score, formedWord);
    }
}
