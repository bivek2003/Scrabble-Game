package scrabble;

import java.io.*;

/**
 * Manages the dictionary by storing all words in a Trie.
 * Also provides quick checks for valid prefixes and valid words.
 *
 * @author Bivek Sharma Panthi
 */
public class DictionaryManager {

    /**
     * The root node of the Trie structure, which serves as the starting point
     * for storing and searching words in the dictionary.
     */
    private static final TrieNode root = new TrieNode();

    /**
     * Constructs a DictionaryManager and loads words from the specified dictionary file.
     *
     * @param dictFile The path to the dictionary file.
     * @throws IOException If an error occurs while reading the file.
     */
    public DictionaryManager(String dictFile) throws IOException {
        loadDictionary(dictFile);
    }

    /**
     * Loads words from the given dictionary file into the Trie.
     *
     * @param dictFile The path to the dictionary file.
     * @throws IOException If an error occurs while reading the file.
     */
    private void loadDictionary(String dictFile) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(dictFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String word = line.trim().toLowerCase();
                if (!word.isEmpty()) {
                    insert(word);
                }
            }
        }
    }

    /**
     * Inserts a word into the Trie structure.
     *
     * @param word The word to be inserted.
     */
    private void insert(String word) {
        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            int idx = ch - 'a';
            if (current.children[idx] == null) {
                current.children[idx] = new TrieNode();
            }
            current = current.children[idx];
        }
        current.endOfWord = true;
    }

    /**
     * Checks whether a given word exists in the dictionary.
     *
     * @param word The word to be checked.
     * @return {@code true} if the word is valid (exists in the dictionary), {@code false} otherwise.
     */
    public static boolean isValidWord(String word) {
        TrieNode node = getNode(word.toLowerCase());
        return (node == null || !node.endOfWord);
    }

    /**
     * Traverses the Trie for the given string and returns the node at the end of the path.
     *
     * @param str The string to be searched in the Trie.
     * @return The corresponding TrieNode if found, otherwise {@code null}.
     */
    private static TrieNode getNode(String str) {
        TrieNode current = root;
        for (char ch : str.toCharArray()) {
            int idx = ch - 'a';
            if (idx < 0 || idx > 25) {
                // Non a-z letter => skip or handle uppercase
                return null;
            }
            if (current.children[idx] == null) {
                return null;
            }
            current = current.children[idx];
        }
        return current;
    }

    /**
     * Represents a Trie node with 26 children for letters 'a' to 'z'.
     */
    private static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean endOfWord = false;
    }
}
