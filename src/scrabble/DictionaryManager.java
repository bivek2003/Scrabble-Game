package scrabble;
import java.io.*;
import java.util.*;
/**
 * @author Bivek Sharma Panthi
 **/
public class DictionaryManager {
    private static final Set<String> dictionary = new HashSet<>();

    public DictionaryManager(String dictFile) throws IOException {
        loadDictionary(dictFile);
    }

    private void loadDictionary(String dictFile) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(dictFile))) {
            String word;
            while ((word = br.readLine()) != null) {
                dictionary.add(word.trim());
            }
        }
    }

    public static boolean isValidWord(String word) {
        return dictionary.contains(word);
    }
}
