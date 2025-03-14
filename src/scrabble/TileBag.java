package scrabble;

import java.util.*;

/**
 * This class represents the tile bag in the game of Scrabble.
 * It contains a collection of tiles based on Scrabble letter frequencies and allows for drawing and returning tiles.
 *
 * @author Bivek Sharma Panthi
 */
public class TileBag {

    /**
     * The list of tiles in the bag, each tile represented by a character.
     */
    private final List<Character> tiles = new ArrayList<>();

    /**
     * Constructs a new tile bag and initializes it with tiles based on the Scrabble letter frequencies.
     * The tiles are then shuffled to randomize their order.
     */
    public TileBag() {
        // Initialize according to ScrabbleTiles frequencies
        for (Map.Entry<Character, Integer> e : ScrabbleTiles.letterFrequencies.entrySet()) {
            char c = e.getKey();
            int freq = e.getValue();
            for (int i = 0; i < freq; i++) {
                tiles.add(c);
            }
        }
        System.out.println("Total tiles initialized: " + tiles.size());
        // Shuffle
        Collections.shuffle(tiles);
    }

    /**
     * Checks if the tile bag is empty.
     *
     * @return true if there are no tiles left in the bag, false otherwise.
     */
    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    /**
     * Draws a tile from the bag, removing it from the list of available tiles.
     *
     * @return the drawn tile as a character.
     * @throws RuntimeException if the tile bag is empty.
     */
    public char drawTile() {
        if (tiles.isEmpty()) {
            throw new RuntimeException("Tile bag is empty!");
        }
        return tiles.removeLast();
    }

    /**
     * Returns a tile to the bag and reshuffles the tiles.
     * This is used when a player decides to return a tile to the bag.
     *
     * @param c the tile to be returned to the bag.
     */
    public void returnTile(char c) {
        tiles.add(c);
        Collections.shuffle(tiles);
    }

    /**
     * Returns the number of tiles remaining in the bag.
     *
     * @return the number of tiles left in the bag.
     */
    public int getRemainingTiles() {
        return tiles.size();
    }
}
