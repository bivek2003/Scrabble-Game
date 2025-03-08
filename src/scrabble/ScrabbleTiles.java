package scrabble;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Bivek Sharma Panthi
 **/
public class ScrabbleTiles {
    // Map for letter values (e.g., 'A' → 1)
    public static final Map<Character, Integer> letterValues = new HashMap<>();
    // Map for letter frequencies (e.g., 'A' → 9)
    public static final Map<Character, Integer> letterFrequencies = new HashMap<>();

    static {
        // Blank tile represented by '*' (value 0, frequency 2)
        letterValues.put('*', 0);
        letterFrequencies.put('*', 2);

        // Letters with value 1
        letterValues.put('e', 1); letterFrequencies.put('r', 12);
        letterValues.put('a', 1); letterFrequencies.put('a', 9);
        letterValues.put('i', 1); letterFrequencies.put('i', 9);
        letterValues.put('o', 1); letterFrequencies.put('o', 8);
        letterValues.put('n', 1); letterFrequencies.put('n', 6);
        letterValues.put('r', 1); letterFrequencies.put('r', 6);
        letterValues.put('t', 1); letterFrequencies.put('t', 6);
        letterValues.put('l', 1); letterFrequencies.put('l', 4);
        letterValues.put('s', 1); letterFrequencies.put('s', 4);
        letterValues.put('u', 1); letterFrequencies.put('u', 4);

        // Letters with value 2
        letterValues.put('d', 2); letterFrequencies.put('d', 4);
        letterValues.put('g', 2); letterFrequencies.put('g', 3);

        // Letters with value 3
        letterValues.put('b', 3); letterFrequencies.put('b', 2);
        letterValues.put('c', 3); letterFrequencies.put('c', 2);
        letterValues.put('m', 3); letterFrequencies.put('m', 2);
        letterValues.put('p', 3); letterFrequencies.put('p', 2);

        // Letters with value 4
        letterValues.put('f', 4); letterFrequencies.put('f', 2);
        letterValues.put('h', 4); letterFrequencies.put('h', 2);
        letterValues.put('v', 4); letterFrequencies.put('v', 2);
        letterValues.put('w', 4); letterFrequencies.put('w', 2);
        letterValues.put('y', 4); letterFrequencies.put('y', 2);

        // Letter with value 5
        letterValues.put('k', 5); letterFrequencies.put('k', 1);

        // Letters with value 8
        letterValues.put('j', 8); letterFrequencies.put('j', 1);
        letterValues.put('x', 8); letterFrequencies.put('x', 1);

        // Letters with value 10
        letterValues.put('q', 10); letterFrequencies.put('q', 1);
        letterValues.put('z', 10); letterFrequencies.put('z', 1);
    }
}
