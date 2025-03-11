package scrabble;

import java.io.IOException;
import java.util.Scanner;

/**
 * The ScoreChecker class is responsible for verifying the validity of a move
 * in a Scrabble game. It loads a dictionary, reads board states, and evaluates
 * the move using the HumanSolver.
 * Usage: The program expects a dictionary file to be loaded. It then takes
 * board input, processes the move, and outputs the results.
 *
 * @author Bivek Sharma Panthi
 */
public class ScoreChecker {

    /**
     * The main method to execute the Scrabble score-checking logic.
     * It reads board configurations, processes a move, and displays the board states.
     *
     * @param args The command-line arguments; expects a single argument specifying the dictionary file name.
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: No dictionary file loaded");
        }
        String word = args[0];

        try {
            DictionaryManager dictionaryManager = new DictionaryManager("./dictionaries_and_examples/" + word);
            Scanner sc = new Scanner(System.in);
            int size = sc.nextInt();
            sc.nextLine();
            // Parse the original board (which should show the bonus markers)
            Board original = Board.parse(sc, size, true);
            size = sc.nextInt();
            sc.nextLine();
            // Parse the result board (which will show played letters where a move was made)
            Board result = Board.parse(sc, size, false);
            System.out.println("original board:");
            traverseTile(size, original);
            System.out.println("result board:");
            traverseTile(size, result);
            HumanSolver humanSolver = new HumanSolver();
            humanSolver.move(original, result);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Traverses the board and prints the tile representation.
     * If a tile is placed, it prints the letter; otherwise, it prints the bonus marker.
     *
     * @param size   The size of the board.
     * @param result The board state after the move.
     */
    public static void traverseTile(int size, Board result) {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (result.grid[i][j].hasTile()) {
                    System.out.print(result.grid[i][j].getTile() + " ");
                } else {
                    System.out.print(result.grid[i][j].getPremium() + " ");
                }
            }
            System.out.println();
        }
    }
}
