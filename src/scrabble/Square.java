package scrabble;
/**
 * @author Bivek Sharma Panthi
 **/
public class Square {
    private String premium; // bonus indicator (e.g. "3.", "2.", ".3", ".2" or "..")
    private char tile;
    private int row;
    private int col;
    // For the original board, we want to store the bonus (even if later a tile is played)
    private String originalPremium;
    private boolean premiumUsed;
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
    // Inside class Square in package scrabble:
    public void setTile(char tile) {
        this.tile = tile;
        // When a tile is placed, the premium is considered used.
        this.premium = null;
    }
    public boolean isPremiumActive() {
        return !premiumUsed;
    }

    public void usePremium() {
        premiumUsed = true;
    }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getTile() { return tile; }
    public String getPremium() { return premium; }
    public String getOriginalPremium() { return originalPremium; }
    public boolean hasTile() { return tile != '\0'; }
}
