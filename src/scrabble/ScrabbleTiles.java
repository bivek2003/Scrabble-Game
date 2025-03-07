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
        letterValues.put('E', 1); letterFrequencies.put('E', 12);
        letterValues.put('A', 1); letterFrequencies.put('A', 9);
        letterValues.put('I', 1); letterFrequencies.put('I', 9);
        letterValues.put('O', 1); letterFrequencies.put('O', 8);
        letterValues.put('N', 1); letterFrequencies.put('N', 6);
        letterValues.put('R', 1); letterFrequencies.put('R', 6);
        letterValues.put('T', 1); letterFrequencies.put('T', 6);
        letterValues.put('L', 1); letterFrequencies.put('L', 4);
        letterValues.put('S', 1); letterFrequencies.put('S', 4);
        letterValues.put('U', 1); letterFrequencies.put('U', 4);

        // Letters with value 2
        letterValues.put('D', 2); letterFrequencies.put('D', 4);
        letterValues.put('G', 2); letterFrequencies.put('G', 3);

        // Letters with value 3
        letterValues.put('B', 3); letterFrequencies.put('B', 2);
        letterValues.put('C', 3); letterFrequencies.put('C', 2);
        letterValues.put('M', 3); letterFrequencies.put('M', 2);
        letterValues.put('P', 3); letterFrequencies.put('P', 2);

        // Letters with value 4
        letterValues.put('F', 4); letterFrequencies.put('F', 2);
        letterValues.put('H', 4); letterFrequencies.put('H', 2);
        letterValues.put('V', 4); letterFrequencies.put('V', 2);
        letterValues.put('W', 4); letterFrequencies.put('W', 2);
        letterValues.put('Y', 4); letterFrequencies.put('Y', 2);

        // Letter with value 5
        letterValues.put('K', 5); letterFrequencies.put('K', 1);

        // Letters with value 8
        letterValues.put('J', 8); letterFrequencies.put('J', 1);
        letterValues.put('X', 8); letterFrequencies.put('X', 1);

        // Letters with value 10
        letterValues.put('Q', 10); letterFrequencies.put('Q', 1);
        letterValues.put('Z', 10); letterFrequencies.put('Z', 1);
    }
}
