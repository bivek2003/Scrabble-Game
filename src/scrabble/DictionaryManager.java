package scrabble;

import java.io.*;
import java.util.*;

/**
 * Manages the dictionary by storing all words in a Trie.
 * Also provides quick checks for valid prefixes and valid words.
 */
public class DictionaryManager {

    private static TrieNode root = new TrieNode();

    public DictionaryManager(String dictFile) throws IOException {
        loadDictionary(dictFile);
    }

    /**
     * Loads each word from the dictionary file into the Trie.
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
     * Inserts a single word into the Trie.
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
     * Checks if the given word is in the dictionary.
     */
    public static boolean isValidWord(String word) {
        TrieNode node = getNode(word.toLowerCase());
        return (node != null && node.endOfWord);
    }

    /**
     * Checks if the given prefix is valid (i.e., is the start of some word).
     */
    public static boolean isValidPrefix(String prefix) {
        TrieNode node = getNode(prefix.toLowerCase());
        return (node != null); // If we can traverse that prefix in the trie, it's valid
    }

    /**
     * Traverses the Trie for the given string and returns the node at the end,
     * or null if the path doesn't exist.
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
     * A simple TrieNode with 26 children for letters a–z.
     */
    private static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean endOfWord = false;
    }
}
