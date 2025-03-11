package scrabble;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;

/**
 * Main Scrabble game class that:
 *  - Loads a dictionary file from user selection
 *  - Displays scoreboard at the top
 *  - Displays two images on the right (Human, AI)
 *  - Uses bigger board squares, bigger tile fonts
 *  - Has new buttons for Shuffle, Reset, Resign, Skip, Swap, Submit
 */
public class ScrabbleGame extends Application {

    private static final int BOARD_SIZE = 15;
    private Board board;
    private TileBag tileBag;

    // Human and computer trays
    private final List<Character> humanTray = new ArrayList<>();
    private List<Character> originalHumanTray = new ArrayList<>();
    private final List<Character> computerTray = new ArrayList<>();

    // UI elements
    private GridPane boardGrid;
    private Label humanScoreLabel;
    private Label computerScoreLabel;
    private HBox humanTrayBox;
    private HBox computerTrayBox;

    // Scores and turn info
    private int humanScore = 0;
    private int computerScore = 0;
    private boolean humanTurn = true;
    private boolean isFirstMove = true;
    private final String SHUFFLE_COLOR = "#FFA726";
    private final String RESET_COLOR = "#8D6E63";
    private Button shuffleButton;
    private Button resetButton;
    // Track placed tiles (row,col -> tile)
    private final Map<String, Character> placedTiles = new HashMap<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // 1) Prompt user to select dictionary file
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Dictionary File for Scrabble Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile == null) {
                showAlert("No File Selected", "No file was selected. Exiting game.");
                System.exit(0);
            }
            DictionaryManager dictionaryManager = new DictionaryManager(selectedFile.getAbsolutePath());

            // 2) Initialize board, tile bag, trays
            tileBag = new TileBag();
            board = initializeBoard(BOARD_SIZE);

            drawTiles(humanTray, 7);
            originalHumanTray = new ArrayList<>(humanTray);
            drawTiles(computerTray, 7);

            // 3) Build the main UI
            BorderPane root = new BorderPane();
            // Warm wheat background
            root.setStyle("-fx-background-color: #F5DEB3;");

            // --- Center: Board Grid ---
            boardGrid = new GridPane();
            boardGrid.setPadding(new Insets(10));
            boardGrid.setHgap(2);
            boardGrid.setVgap(2);

            buildBoardGrid();
            root.setCenter(boardGrid);

            // --- Bottom: Human tray + control buttons ---
            VBox bottomBox = new VBox(5);
            bottomBox.setPadding(new Insets(10));
            bottomBox.setAlignment(Pos.CENTER);

            // Human tray area
            humanTrayBox = new HBox(5);
            humanTrayBox.setAlignment(Pos.CENTER);

            VBox rightBox = new VBox(30);
            rightBox.setPadding(new Insets(10));
            rightBox.setAlignment(Pos.TOP_CENTER);

            Label humanTrayTitle = new Label("Human Tray");
            humanTrayTitle.setFont(Font.font("Arial", 20));
            humanTrayTitle.setStyle("-fx-font-weight: bold;");

            refreshTrayUI(humanTray, humanTrayBox, true);
            // Make tray accept dragged-back tiles from the board
            humanTrayBox.setOnDragOver(event -> {
                if (event.getGestureSource() != humanTrayBox && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });
            humanTrayBox.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                boolean success = false;
                if (db.hasString()) {
                    Object data = ((StackPane) event.getGestureSource()).getUserData();
                    if (data instanceof int[] pos) {
                        board.grid[pos[0]][pos[1]].setTile('\0');
                        placedTiles.remove(pos[0] + "," + pos[1]);
                        char tile = db.getString().charAt(0);
                        humanTray.add(tile);
                        refreshTrayUI(humanTray, humanTrayBox, true);
                        buildBoardGrid();
                        success = true;
                    }
                }
                updateButtonStates();
                event.setDropCompleted(success);
                event.consume();
            });

            VBox buttonBox = new VBox(10);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.setPadding(new Insets(10, 0, 10, 0));  // Top/bottom padding

            // First row of buttons
            HBox firstRow = new HBox(10);
            firstRow.setAlignment(Pos.CENTER);
            shuffleButton = createStyledButton("Shuffle", SHUFFLE_COLOR);
            resetButton = createStyledButton("Reset", RESET_COLOR);
            Button resignButton = createStyledButton("Resign", "#EF5350");
            firstRow.getChildren().addAll(shuffleButton, resetButton, resignButton);

            // Second row of buttons (after line break)
            HBox secondRow = new HBox(10);
            secondRow.setAlignment(Pos.CENTER);
            Button skipButton = createStyledButton("Skip", "#26A69A");
            Button swapButton = createStyledButton("Swap", "#7E57C2");
            Button submitButton = createStyledButton("Submit", "#66BB6A");
            secondRow.getChildren().addAll(skipButton, swapButton, submitButton);

            buttonBox.getChildren().addAll(firstRow, secondRow);
            // Add event handlers
            shuffleButton.setOnAction(e -> handleShuffle());
            resetButton.setOnAction(e -> handleReset());
            resignButton.setOnAction(e -> handleResign());
            skipButton.setOnAction(e -> handleSkip());
            swapButton.setOnAction(e -> handleSwap());
            submitButton.setOnAction(e -> handlePlayWord());

            updateButtonStates();
            // --- Right: Human image + label, AI image + label, plus computer tray if desired ---

            // 4) Insert the human image + name
            Image humanImage = new Image(new File("resources/human.jpg").toURI().toString());
            ImageView humanView = new ImageView(humanImage);
            humanView.setFitWidth(50);  // Adjust width
            humanView.setFitHeight(50);
            Label humanNameLabel = new Label("Human:");
            humanNameLabel.setFont(Font.font("Arial", 18));
            humanScoreLabel = new Label("0"); // Initial score
            humanScoreLabel.setFont(Font.font("Arial", 18));

            HBox humanRow = new HBox(10, humanView, humanNameLabel, humanScoreLabel);
            humanRow.setAlignment(Pos.CENTER_LEFT);

            // 5) Insert the computer image + name
            Image aiImage = new Image(new File("resources/robot.jpg").toURI().toString());
            ImageView aiView = new ImageView(aiImage);
            aiView.setFitWidth(60);
            aiView.setFitHeight(50);
            Label computerNameLabel = new Label("AI:");
            computerNameLabel.setFont(Font.font("Arial", 18));
            computerScoreLabel = new Label("0"); // Initial score
            computerScoreLabel.setFont(Font.font("Arial", 18));
            computerScoreLabel.setTextFill(Color.RED);

            HBox computerRow = new HBox(10, aiView, computerNameLabel, computerScoreLabel);
            computerRow.setAlignment(Pos.CENTER_LEFT);

            // If you still want to show the computer tray for debugging:
            Label compTrayLabel = new Label("Computer Tray");
            compTrayLabel.setFont(Font.font("Arial", 16));
            computerTrayBox = new HBox(10);
            computerTrayBox.setAlignment(Pos.CENTER);
            refreshTrayUI(computerTray, computerTrayBox, false);

            // Add everything to the right box
            rightBox.getChildren().addAll(
                    humanRow, computerRow,
                    compTrayLabel, computerTrayBox,
                    humanTrayTitle, humanTrayBox,
                    buttonBox
            );

            root.setRight(rightBox);

            // Final scene
            Scene scene = new Scene(root, 1200, 900);
            primaryStage.setTitle("Scrabble Game");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    private void updateButtonStates() {
        boolean trayFull = humanTray.size() == 7;

        // Enable/disable buttons
        shuffleButton.setDisable(!trayFull);
        resetButton.setDisable(!trayFull);

        // Update visual style
        String disabledStyle = "-fx-opacity: 0.5; -fx-cursor: default;";
        if (trayFull) {
            shuffleButton.setStyle(createBaseStyle(SHUFFLE_COLOR));
            resetButton.setStyle(createBaseStyle(RESET_COLOR));
        } else {
            shuffleButton.setStyle(createBaseStyle(SHUFFLE_COLOR) + disabledStyle);
            resetButton.setStyle(createBaseStyle(RESET_COLOR) + disabledStyle);
        }
    }
    private String createBaseStyle(String color) {
        return "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);" +
                "-fx-cursor: hand;";
    }
    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        String baseStyle = "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);" +
                "-fx-cursor: hand;";  // Cursor style here

        btn.setStyle(baseStyle);
        btn.setStyle(createBaseStyle(color));

        // Hover effect
        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle +
                "-fx-background-color: derive(" + color + ", -20%);" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 7, 0, 0, 2);"));

        // Normal state when mouse exits
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        // Pressed effect
        btn.setOnMousePressed(e -> btn.setStyle(baseStyle +
                "-fx-background-color: derive(" + color + ", -30%);" +
                "-fx-translate-y: 1;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);"));

        btn.setOnMouseReleased(e -> btn.setStyle(baseStyle));

        return btn;
    }

    private Board initializeBoard(int size) {
        Board b = new Board(size);
        int[][] tripleWordCoords = {
                {0, 0}, {0, 7}, {0, 14},
                {7, 0}, {7, 14},
                {14, 0}, {14, 7}, {14, 14}
        };
        for (int[] c : tripleWordCoords) {
            b.grid[c[0]][c[1]] = new Square("3.", c[0], c[1], true);
        }
        int[][] doubleWordCoords = {
                {1, 1}, {2, 2}, {3, 3}, {4, 4},
                {13, 13}, {12, 12}, {11, 11}, {10, 10},
                {1, 13}, {2, 12}, {3, 11}, {4, 10},
                {13, 1}, {12, 2}, {11, 3}, {10, 4},
                {7, 7} // center square (pink)
        };
        for (int[] c : doubleWordCoords) {
            b.grid[c[0]][c[1]] = new Square("2.", c[0], c[1], true);
        }
        int[][] doubleLetterCoords = {
                {0, 3}, {0, 11},
                {2, 6}, {2, 8},
                {3, 0}, {3, 7}, {3, 14},
                {6, 2}, {6, 6}, {6, 8}, {6, 12},
                {7, 3}, {7, 11},
                {8, 2}, {8, 6}, {8, 8}, {8, 12},
                {11, 0}, {11, 7}, {11, 14},
                {12, 6}, {12, 8},
                {14, 3}, {14, 11}
        };
        for (int[] c : doubleLetterCoords) {
            b.grid[c[0]][c[1]] = new Square(".2", c[0], c[1], true);
        }
        int[][] tripleLetterCoords = {
                {1, 5}, {1, 9},
                {5, 1}, {5, 5}, {5, 9}, {5, 13},
                {9, 1}, {9, 5}, {9, 9}, {9, 13},
                {13, 5}, {13, 9}
        };
        for (int[] c : tripleLetterCoords) {
            b.grid[c[0]][c[1]] = new Square(".3", c[0], c[1], true);
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (b.grid[i][j] == null) {
                    b.grid[i][j] = new Square("..", i, j, true);
                }
            }
        }
        return b;
    }


    private void buildBoardGrid() {
        boardGrid.getChildren().clear();
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Square sq = board.grid[i][j];
                StackPane cell = new StackPane();
                cell.setPrefSize(50, 50);
                cell.setAlignment(Pos.TOP_CENTER);

                Color bgColor = switch (sq.getOriginalPremium()) {
                    case "3." -> sq.isPremiumActive() ? Color.RED : Color.BEIGE;
                    case "2." -> sq.isPremiumActive() ? Color.PINK : Color.BEIGE;
                    case ".3" -> sq.isPremiumActive() ? Color.DARKBLUE : Color.BEIGE;
                    case ".2" -> sq.isPremiumActive() ? Color.LIGHTBLUE : Color.BEIGE;
                    default -> Color.BEIGE;
                };
                cell.setBackground(new Background(new BackgroundFill(bgColor, new CornerRadii(10), Insets.EMPTY)));

                if (sq.hasTile()) {
                    StackPane tileLabel = createTileLabel(sq.getTile());
                    cell.getChildren().add(tileLabel);
                    if (placedTiles.containsKey(i + "," + j)) {
                        int finalI = i;
                        int finalJ = j;
                        cell.setOnDragDetected(event -> {
                            Dragboard db = cell.startDragAndDrop(TransferMode.MOVE);
                            ClipboardContent content = new ClipboardContent();
                            content.putString(String.valueOf(sq.getTile()));
                            db.setContent(content);
                            SnapshotParameters params = new SnapshotParameters();
                            params.setFill(Color.TRANSPARENT);
                            db.setDragView(cell.snapshot(params, null));
                            cell.setUserData(new int[]{finalI, finalJ});
                            event.consume();
                        });
                    }
                } else {
                    setupSquareDragDrop(cell, i, j);
                }
                boardGrid.add(cell, j, i);
            }
        }
    }

    private StackPane createTileLabel(char c) {
        int value = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0);

        // Create text elements with different positions
        Text letterText = new Text(String.valueOf(Character.toUpperCase(c)));
        letterText.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        Text valueText = new Text(String.valueOf(value));
        valueText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));

        // Position elements using StackPane
        StackPane tilePane = new StackPane();
        tilePane.setStyle("-fx-background-color: burlywood; " +
                "-fx-border-color: black; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10; " +
                "-fx-cursor: hand;");
        tilePane.setPrefSize(45, 45);

        // Center the letter
        StackPane.setAlignment(letterText, Pos.CENTER);

        // Position value in bottom-right
        StackPane.setAlignment(valueText, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(valueText, new Insets(0, 3, 3, 0)); // Add some margin

        tilePane.getChildren().addAll(letterText, valueText);

        return tilePane;
    }

    private void setupSquareDragDrop(StackPane cell, int row, int col) {
        cell.setOnDragOver(event -> {
            if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });
        cell.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString()) {
                char tile = db.getString().charAt(0);
                if (!placedTiles.containsKey(row + "," + col)) {
                    board.grid[row][col].setTile(tile);
                    placedTiles.put(row + "," + col, tile);
                    humanTray.remove((Character) tile);
                    refreshTrayUI(humanTray, humanTrayBox, true);
                    buildBoardGrid();
                    success = true;
                }
            }
            updateButtonStates();
            event.setDropCompleted(success);
            event.consume();
        });
    }

    private void refreshTrayUI(List<Character> tray, HBox trayBox, boolean draggable) {
        trayBox.getChildren().clear();
        for (char c : tray) {
            StackPane tileLabel = createTileLabel(c);
            if (draggable) {
                tileLabel.setOnDragDetected(event -> {
                    Dragboard db = tileLabel.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(String.valueOf(c));
                    db.setContent(content);
                    SnapshotParameters params = new SnapshotParameters();
                    params.setFill(Color.TRANSPARENT);
                    db.setDragView(tileLabel.snapshot(params, null));
                    event.consume();
                });
            } else {
                tileLabel.setOpacity(0.4);
            }
            trayBox.getChildren().add(tileLabel);
        }
    }

    private void handlePlayWord() {
        if (placedTiles.isEmpty()) {
            showAlert("No Tiles Placed", "Please place at least one tile before submitting your play.");
            return;
        }
        Board candidate = copyBoard(board);
        for (String key : placedTiles.keySet()) {
            String[] parts = key.split(",");
            int r = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            candidate.grid[r][c].setTile(placedTiles.get(key));
        }
        ScoreEvaluator.ScoreResult result = ScoreEvaluator.evaluateMove(board, candidate);
        if (result.valid) {
            for (String key : placedTiles.keySet()) {
                String[] parts = key.split(",");
                int r = Integer.parseInt(parts[0]);
                int c = Integer.parseInt(parts[1]);
                board.grid[r][c].usePremium();
            }
        }
        if (result.score < 0) {
            showAlert("Invalid Move", "Your move was not valid. Try again.");
            return;
        }
        if (isFirstMove && !placedTiles.containsKey("7,7")) {
            showAlert("Invalid First Move", "The first move must cover the center square (7,7).");
            return;
        }
        board = candidate;
        isFirstMove = false;
        int moveScore = result.score;
        if (placedTiles.size() == humanTray.size()) {
            moveScore += 50;
        }
        humanScore += moveScore;
        humanScoreLabel.setText(String.valueOf(humanScore));
        for (String key : placedTiles.keySet()) {
            char used = placedTiles.get(key);
            humanTray.remove((Character) used);
        }
        drawTiles(humanTray, 7 - humanTray.size());
        placedTiles.clear();
        buildBoardGrid();
        refreshTrayUI(humanTray, humanTrayBox, true);
        if (checkGameOver()) return;
        humanTurn = false;
        computerTurn();
    }

    private void handleShuffle() {
        if (humanTray.size() == 7) { // Only allow shuffle when tray is full
            Collections.shuffle(humanTray);
            refreshTrayUI(humanTray, humanTrayBox, true);
        }
    }

    private void handleReset() {
        if (humanTray.size() + placedTiles.size() == 7) {
            humanTray.clear();
            humanTray.addAll(originalHumanTray);
            placedTiles.clear();
            buildBoardGrid();
            refreshTrayUI(humanTray, humanTrayBox, true);
            updateButtonStates();
        }
    }

    private void handleResign() {
        showAlert("Resignation", "You have resigned. Game over.");
        System.exit(0);
    }

    private void handleSkip() {
        if (isFirstMove) {
            showAlert("First Move Passed", "Computer will now play the first move from the center.");
            isFirstMove = false;
        }
        // Return all placed tiles to human tray
        for (String key : placedTiles.keySet()) {
            char tile = placedTiles.get(key);
            humanTray.add(tile);
        }
        placedTiles.clear();
        buildBoardGrid();
        refreshTrayUI(humanTray, humanTrayBox, true);
        humanTurn = false;
        updateButtonStates();
        computerTurn();
    }

    private void handleSwap() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Swap Tile");
        dialog.setHeaderText("Enter the letter of the tile you want to swap:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(letterStr -> {
            if (letterStr.length() != 1) {
                showAlert("Invalid Input", "Please enter a single letter.");
                return;
            }
            char letter = letterStr.toLowerCase().charAt(0);
            if (!humanTray.contains(letter)) {
                showAlert("Tile Not Found", "You do not have that tile in your tray.");
                return;
            }
            humanTray.remove((Character) letter);
            tileBag.returnTile(letter);
            if (!tileBag.isEmpty()) {
                humanTray.add(tileBag.drawTile());
            }
            refreshTrayUI(humanTray, humanTrayBox, true);
        });
    }

    private void computerTurn() {
        Move bestMove = Solver.solve(board, buildTrayString(computerTray));
        if (bestMove == null) {
            showAlert("Computer Passes", "Computer found no move and passes.");
        } else {
            ScoreEvaluator.ScoreResult sr = ScoreEvaluator.evaluateMove(board, bestMove.resultBoard);
            int moveScore = sr.score;

            // Handle blank tile removal
            List<Character> used = new ArrayList<>();
            for (int i = 0; i < bestMove.word.length(); i++) {
                char c = bestMove.word.charAt(i);
                char lowerChar = Character.toLowerCase(c);

                if (computerTray.contains(lowerChar)) {
                    used.add(lowerChar);
                } else {
                    // Check if blank tile was used
                    if (computerTray.contains('*')) {
                        used.add('*');
                    } else {
                        showAlert("Error", "Invalid tile usage detected!");
                        return;
                    }
                }
            }

            // Remove used tiles (both letters and blanks)
            computerTray.removeAll(used);

            // Update rest of the computer turn logic
            computerScore += moveScore;
            computerScoreLabel.setText(String.valueOf(computerScore));
            board = bestMove.resultBoard;
            buildBoardGrid();
            drawTiles(computerTray, 7 - computerTray.size());
            refreshTrayUI(computerTray, computerTrayBox, false);
            showAlert("Computer Played", "Computer played \"" + bestMove.word + "\" for " + moveScore + " points.");
        }

        if (checkGameOver()) return;
        humanTurn = true;
    }

    private boolean checkGameOver() {
        if (tileBag.isEmpty() && (humanTray.isEmpty() || computerTray.isEmpty())) {
            int humanLeftover = leftoverTileScore(humanTray);
            int compLeftover = leftoverTileScore(computerTray);
            humanScore -= humanLeftover;
            computerScore -= compLeftover;
            if (humanTray.isEmpty()) {
                humanScore += compLeftover;
            } else if (computerTray.isEmpty()) {
                computerScore += humanLeftover;
            }
            showAlert("Game Over", finalScoreMessage());
            return true;
        }
        return false;
    }

    private int leftoverTileScore(List<Character> tray) {
        int sum = 0;
        for (char c : tray) {
            sum += ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0);
        }
        return sum;
    }

    private String finalScoreMessage() {
        String winner;
        if (humanScore > computerScore) {
            winner = "Human wins!";
        } else if (computerScore > humanScore) {
            winner = "Computer wins!";
        } else {
            winner = "It's a tie!";
        }
        return "Final Scores:\nHuman: " + humanScore + "\nComputer: " + computerScore + "\n" + winner;
    }

    private String buildTrayString(List<Character> tray) {
        StringBuilder sb = new StringBuilder();
        for (char c : tray) {
            if (ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0) == 0 &&
                    Character.isLowerCase(c) && c != '*') {
                // blank tile used as letter
                sb.append('*');
            } else {
                sb.append(c);
            }
        }
        System.out.println(sb);
        return sb.toString();
    }

    private void drawTiles(List<Character> tray, int n) {
        for (int i = 0; i < n; i++) {
            if (tileBag.isEmpty()) break;
            char c = tileBag.drawTile();
            tray.add(c);
        }
    }

    private Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                Square origSquare = original.grid[i][j];
                String prem = (origSquare.getOriginalPremium() != null) ? origSquare.getOriginalPremium() : "..";
                Square newSquare = new Square(prem, i, j, true);
                if (origSquare.hasTile()){
                    newSquare.setTile(origSquare.getTile());
                }
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
