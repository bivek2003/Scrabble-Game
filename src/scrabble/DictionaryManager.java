package scrabble;
import java.io.*;
import java.util.*;

/**
 * DictionaryManager loads a dictionary file and stores all words.
 * It also computes all prefixes of every word so that we can quickly check
 * if a given prefix is valid.
 */
public class DictionaryManager {
    private static final Set<String> dictionary = new HashSet<>();
    private static final Set<String> prefixes = new HashSet<>();

    public DictionaryManager(String dictFile) throws IOException {
        loadDictionary(dictFile);
    }

    private void loadDictionary(String dictFile) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(dictFile))) {
            String word;
            while ((word = br.readLine()) != null) {
                word = word.trim();
                if (word.isEmpty()) continue;
                dictionary.add(word);
                // For each word, add all prefixes to the prefixes set.
                for (int i = 1; i <= word.length(); i++) {
                    prefixes.add(word.substring(0, i));
                }
            }
        }
    }

    public static boolean isValidWord(String word) {
        return dictionary.contains(word);
    }

    // Checks whether there is any word in the dictionary that starts with the given prefix.
    public static boolean isValidPrefix(String prefix) {
        return prefixes.contains(prefix);
    }
}
