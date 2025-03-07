package scrabble;

import java.util.*;
/**
 * @author Bivek Sharma Panthi
 **/
public class Board {
    public Square[][] grid;
    private int size;
    public Board(int size) {
        this.grid = new Square[size][size];
        this.size = size;
    }
    // The isOriginal flag tells the parser whether to save the bonus (if not overridden)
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
    public int size() { return size; }
}
