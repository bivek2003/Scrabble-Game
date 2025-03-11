package scrabble;

/**
 * Represents a square on the Scrabble board. Each square can contain a tile and may have a premium
 * effect (e.g., multiplier for words or letters). The class tracks whether the premium effect has been used,
 * whether the square is blank, and if a tile is placed on the square.
 * This class is used to store information about each square on the board, including the tile, its premium effect,
 * and the status of any bonuses applied to the square.
 *
 * @author Bivek Sharma Panthi
 */
public class Square {

    /**
     * The premium indicator for the square, representing any multiplier bonuses
     * (e.g., "3." for a 3x word multiplier, ".2" for a 2x letter multiplier, or ".." for no bonus).
     */
    private String premium;

    /**
     * The character representing the tile placed on the square. If no tile is placed, the value is '\0'.
     */
    private char tile;

    /**
     * The row index of the square on the board.
     * Row values range from 0 to 14 for a standard 15x15 Scrabble board.
     */
    private final int row;

    /**
     * The column index of the square on the board.
     * Column values range from 0 to 14 for a standard 15x15 Scrabble board.
     */
    private final int col;

    /**
     * The original premium indicator for the square. This stores the premium information
     * of the square when the game starts and is used to track the square's original bonus status.
     */
    private String originalPremium;

    /**
     * A flag indicating whether the premium effect (such as a multiplier) has been used on this square.
     * Once a premium is used (e.g., after placing a tile on the square), this is set to true.
     */
    private boolean premiumUsed;

    /**
     * A flag indicating whether the square is a blank square.
     * This is used to track if a blank tile is placed or if it's an empty square on the board.
     */
    private boolean blank = false;

    /**
     * Constructs a Square object with a specific token representing the tile and premium effect.
     *
     * @param token      The string representing the square, which may include a tile or a premium indicator.
     * @param row        The row index of the square.
     * @param col        The column index of the square.
     * @param isOriginal A flag indicating if the square is part of the original (pre-filled) board.
     */
    public Square(String token, int row, int col, boolean isOriginal) {
        this.row = row;
        this.col = col;
        // If the token starts with a space, it indicates a played tile.
        if (token.length() == 2 && token.charAt(0) == ' ') {
            this.tile = token.charAt(1);
            this.premium = null; // once a tile is played the bonus is “used”
            if (isOriginal) {
                // Ideally the original board should show the bonus marker;
                // but if a tile is pre–placed we assume bonus is no longer active.
                this.originalPremium = null;
            }
        } else if (token.equals("..")) {
            this.tile = '\0';
            this.premium = "..";
            if (isOriginal) {
                this.originalPremium = "..";
            }
        } else if (token.matches("[23]\\.")) {
            // For example, "2." or "3." – word multipliers.
            this.tile = '\0';
            this.premium = token;
            if (isOriginal) {
                this.originalPremium = token;
            }
        } else if (token.matches("\\.[23]")) {
            // For example, ".2" or ".3" – letter multipliers.
            this.tile = '\0';
            this.premium = token;
            if (isOriginal) {
                this.originalPremium = token;
            }
        } else if (token.matches("[A-Za-z]")) {
            // A tile already on the board.
            this.tile = token.charAt(0);
            this.premium = null;
            if (isOriginal) {
                this.originalPremium = null;
            }
        } else {
            // Fallback: treat the token as the bonus marker.
            this.tile = '\0';
            this.premium = token;
            if (isOriginal) {
                this.originalPremium = token;
            }
        }
    }

    /**
     * Sets a tile on the square.
     *
     * @param tile The tile to place on the square.
     */
    public void setTile(char tile) {
        this.tile = tile;
        // When a tile is placed, the premium is considered used.
        this.premium = null;
    }

    /**
     * Checks if the premium effect is still active (i.e., not yet used).
     *
     * @return true if the premium is still active, false otherwise.
     */
    public boolean isPremiumActive() {
        return !premiumUsed;
    }

    /**
     * Sets whether the square is a blank tile (i.e., a tile with no letter).
     *
     * @param blank true if the square is a blank tile, false otherwise.
     */
    public void setBlank(boolean blank) {
        this.blank = blank;
    }

    /**
     * Checks if the square contains a blank tile.
     *
     * @return true if the square is blank, false otherwise.
     */
    public boolean isBlank() {
        return blank;
    }

    /**
     * Marks the square as having used its premium effect.
     */
    public void usePremium() {
        premiumUsed = true;
    }

    /**
     * Gets the row index of the square.
     *
     * @return the row index of the square.
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the column index of the square.
     *
     * @return the column index of the square.
     */
    public int getCol() {
        return col;
    }

    /**
     * Gets the tile placed on the square.
     *
     * @return the tile placed on the square, or '\0' if no tile is placed.
     */
    public char getTile() {
        return tile;
    }

    /**
     * Gets the premium effect (if any) associated with the square.
     *
     * @return the premium effect string, or null if no premium is associated with the square.
     */
    public String getPremium() {
        return premium;
    }

    /**
     * Gets the original premium effect for the square (before any tiles were placed).
     *
     * @return the original premium effect string, or null if no premium was set initially.
     */
    public String getOriginalPremium() {
        return originalPremium;
    }

    /**
     * Checks if the square contains a tile.
     *
     * @return true if the square contains a tile, false otherwise.
     */
    public boolean hasTile() {
        return tile != '\0';
    }
}
