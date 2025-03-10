package scrabble;

import java.util.*;

class TileBag {
    private final List<Character> tiles = new ArrayList<>();
    private final Random rand = new Random();

    public TileBag() {
        // Initialize according to ScrabbleTiles frequencies
        for (Map.Entry<Character, Integer> e : ScrabbleTiles.letterFrequencies.entrySet()) {
            char c = e.getKey();
            int freq = e.getValue();
            for (int i = 0; i < freq; i++) {
                tiles.add(c);
            }
        }
        // Shuffle
        Collections.shuffle(tiles);
    }

    public boolean isEmpty() {
        return tiles.isEmpty();
    }

    public char drawTile() {
        if (tiles.isEmpty()) {
            throw new RuntimeException("Tile bag is empty!");
        }
        return tiles.remove(tiles.size() - 1);
    }

    public void returnTile(char c) {
        tiles.add(c);
        Collections.shuffle(tiles);
    }
}
