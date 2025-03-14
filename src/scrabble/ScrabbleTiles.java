package scrabble;

import java.io.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * A utility class for storing and managing Scrabble tile information, including the letter values
 * and frequencies for each tile. It also includes the blank tile '*' with a value of 0 and a frequency of 2.
 * This class contains two static maps:
 * - `letterValues`: Maps each letter (or '*' for the blank tile) to its corresponding point value.
 * - `letterFrequencies`: Maps each letter (or '*' for the blank tile) to its frequency (i.e., how many times the tile appears in the game).
 * The class is designed to be used for retrieving letter values and frequencies during gameplay.
 *
 * Tile data is loaded from a file "scrabble_tiles.txt" located in the same package.
 *
 * @author Bivek Sharma Panthi
 */
public class ScrabbleTiles {
    /**
     * A map that associates each letter (or '*' for blank tiles) with its corresponding Scrabble point value.
     * The map is populated with values read from "scrabble_tiles.txt".
     */
    public static final Map<Character, Integer> letterValues = new HashMap<>();

    /**
     * A map that associates each letter (or '*' for blank tiles) with its frequency in a standard Scrabble set.
     * The frequency indicates how many tiles of each letter are available in the game.
     */
    public static final Map<Character, Integer> letterFrequencies = new HashMap<>();

    // Static block to initialize the maps by loading data from the file
    static {
        loadTileData();
    }

    /**
     * Loads tile data from "scrabble_tiles.txt" and populates the letterValues and letterFrequencies maps.
     * Each line in the file should be formatted as: "tile value frequency" (e.g., "e 1 12").
     * Throws a RuntimeException if the file cannot be read, is malformed, or is missing required tiles.
     */
    private static void loadTileData() {
        try (BufferedReader br = new BufferedReader(new FileReader("./dictionaries_and_examples/scrabble_tiles.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\s+");
                if (parts.length == 3) {
                    char tile = parts[0].charAt(0);
                    int value = Integer.parseInt(parts[1]);
                    int frequency = Integer.parseInt(parts[2]);
                    letterValues.put(tile, value);
                    letterFrequencies.put(tile, frequency);
                }
            }
        }catch (Exception e) {
            throw new RuntimeException("Error loading tile data", e);
        }
    }

}