package scrabble;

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
 * @author Bivek Sharma Panthi
 */
public class ScrabbleTiles {
    /**
     * A map that associates each letter (or '*' for blank tiles) with its corresponding Scrabble point value.
     * The map is populated with values based on the official Scrabble tile distribution.
     */
    public static final Map<Character, Integer> letterValues = new HashMap<>();

    /**
     * A map that associates each letter (or '*' for blank tiles) with its frequency in a standard Scrabble set.
     * The frequency indicates how many tiles of each letter are available in the game.
     */
    public static final Map<Character, Integer> letterFrequencies = new HashMap<>();

    static {
        // Blank tile represented by '*' (value 0, frequency 2)
        letterValues.put('*', 0);
        letterFrequencies.put('*', 2);

        // Letters with value 1
        letterValues.put('e', 1);
        letterFrequencies.put('r', 12);
        letterValues.put('a', 1);
        letterFrequencies.put('a', 9);
        letterValues.put('i', 1);
        letterFrequencies.put('i', 9);
        letterValues.put('o', 1);
        letterFrequencies.put('o', 8);
        letterValues.put('n', 1);
        letterFrequencies.put('n', 6);
        letterValues.put('r', 1);
        letterFrequencies.put('r', 6);
        letterValues.put('t', 1);
        letterFrequencies.put('t', 6);
        letterValues.put('l', 1);
        letterFrequencies.put('l', 4);
        letterValues.put('s', 1);
        letterFrequencies.put('s', 4);
        letterValues.put('u', 1);
        letterFrequencies.put('u', 4);

        // Letters with value 2
        letterValues.put('d', 2);
        letterFrequencies.put('d', 4);
        letterValues.put('g', 2);
        letterFrequencies.put('g', 3);

        // Letters with value 3
        letterValues.put('b', 3);
        letterFrequencies.put('b', 2);
        letterValues.put('c', 3);
        letterFrequencies.put('c', 2);
        letterValues.put('m', 3);
        letterFrequencies.put('m', 2);
        letterValues.put('p', 3);
        letterFrequencies.put('p', 2);

        // Letters with value 4
        letterValues.put('f', 4);
        letterFrequencies.put('f', 2);
        letterValues.put('h', 4);
        letterFrequencies.put('h', 2);
        letterValues.put('v', 4);
        letterFrequencies.put('v', 2);
        letterValues.put('w', 4);
        letterFrequencies.put('w', 2);
        letterValues.put('y', 4);
        letterFrequencies.put('y', 2);

        // Letter with value 5
        letterValues.put('k', 5);
        letterFrequencies.put('k', 1);

        // Letters with value 8
        letterValues.put('j', 8);
        letterFrequencies.put('j', 1);
        letterValues.put('x', 8);
        letterFrequencies.put('x', 1);

        // Letters with value 10
        letterValues.put('q', 10);
        letterFrequencies.put('q', 1);
        letterValues.put('z', 10);
        letterFrequencies.put('z', 1);
    }
}
