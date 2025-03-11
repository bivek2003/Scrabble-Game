package scrabble;

import java.util.*;

/**
 * Represents a Scrabble board with a grid of squares.
 * The board can be parsed from an input source.
 *
 * @author Bivek Sharma Panthi
 */
public class Board {
    /**
     * The 2D array representing the grid of squares on the board.
     */
    public Square[][] grid;
    /**
     * The size of the board (number of rows and columns).
     */
    private final int size;

    /**
     * Constructs a Board object with the given size.
     * Initializes an empty grid of the specified size.
     *
     * @param size The size of the board.
     */
    public Board(int size) {
        this.grid = new Square[size][size];
        this.size = size;
    }

    /**
     * Parses a board from an input scanner.
     * Reads a board layout from the scanner and initializes the grid.
     *
     * @param scanner    The scanner to read the board layout from.
     * @param size       The size of the board.
     * @param isOriginal Indicates whether the board is the original configuration.
     * @return A Board object initialized with the parsed data.
     */
    public static Board parse(Scanner scanner, int size, boolean isOriginal) {
        Board board = new Board(size);
        for (int i = 0; i < size; i++) {
            String[] tokens = scanner.nextLine().trim().split("\\s+");
            for (int j = 0; j < size; j++) {
                board.grid[i][j] = new Square(tokens[j], i, j, isOriginal);
            }
        }
        return board;
    }

    /**
     * Gets the size of the board.
     *
     * @return The size of the board.
     */
    public int size() {
        return size;
    }
}
