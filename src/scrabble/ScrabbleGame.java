package scrabble;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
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
                event.setDropCompleted(success);
                event.consume();
            });

            // Control buttons
            HBox buttonBox = new HBox(10);
            buttonBox.setAlignment(Pos.CENTER);

            Button shuffleButton = new Button("Shuffle");
            shuffleButton.setOnAction(e -> handleShuffle());

            Button resetButton = new Button("Reset");
            resetButton.setOnAction(e -> handleReset());

            Button resignButton = new Button("Resign");
            resignButton.setOnAction(e -> handleResign());

            Button skipButton = new Button("Skip");
            skipButton.setOnAction(e -> handleSkip());

            Button swapButton = new Button("Swap");
            swapButton.setOnAction(e -> handleSwap());

            Button submitButton = new Button("Submit");
            submitButton.setOnAction(e -> handlePlayWord());

            buttonBox.getChildren().addAll(shuffleButton, resetButton, resignButton, skipButton, swapButton, submitButton);

            // --- Right: Human image + label, AI image + label, plus computer tray if desired ---

            // 4) Insert the human image + name
            Image humanImage = new Image(new File("resources/human.jpg").toURI().toString());
            ImageView humanView = new ImageView(humanImage);
            humanView.setFitWidth(50);  // Adjust width
            humanView.setFitHeight(50);
            Label humanNameLabel = new Label("Human");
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
            Label computerNameLabel = new Label("AI");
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

    // ----------------------------
    // Board initialization, build, tile label creation, tray refresh, etc.
    // remain the same as your previous code.
    // Just with the bigger squares and tile font size as you prefer.
    // ----------------------------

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

                Color bgColor = Color.BEIGE;
                if (sq.getPremium() != null) {
                    bgColor = switch (sq.getPremium()) {
                        case "3." -> Color.RED;
                        case "2." -> Color.PINK;
                        case ".3" -> Color.DARKBLUE;
                        case ".2" -> Color.LIGHTBLUE;
                        default -> Color.BEIGE;
                    };
                }
                cell.setBackground(new Background(new BackgroundFill(bgColor, new CornerRadii(10), Insets.EMPTY)));

                if (sq.hasTile()) {
                    Label tileLabel = createTileLabel(sq.getTile());
                    cell.getChildren().add(tileLabel);
                    if (placedTiles.containsKey(i + "," + j)) {
                        int finalI = i;
                        int finalJ = j;
                        cell.setOnDragDetected(event -> {
                            Dragboard db = cell.startDragAndDrop(TransferMode.MOVE);
                            ClipboardContent content = new ClipboardContent();
                            content.putString(String.valueOf(sq.getTile()));
                            db.setContent(content);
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

    private Label createTileLabel(char c) {
        int value = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0);
        Label label = new Label(Character.toUpperCase(c) + "\n" + value);
        label.setFont(Font.font("Arial", 18));
        label.setAlignment(Pos.CENTER);
        label.setPrefSize(45, 45);
        label.setStyle("-fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 10; " +
                "-fx-background-radius: 10; -fx-background-color: burlywood;");
        return label;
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
            event.setDropCompleted(success);
            event.consume();
        });
    }

    private void refreshTrayUI(List<Character> tray, HBox trayBox, boolean draggable) {
        trayBox.getChildren().clear();
        for (char c : tray) {
            Label tileLabel = createTileLabel(c);
            if (draggable) {
                tileLabel.setOnDragDetected(event -> {
                    Dragboard db = tileLabel.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(String.valueOf(c));
                    db.setContent(content);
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
        Collections.shuffle(humanTray);
        refreshTrayUI(humanTray, humanTrayBox, true);
    }

    private void handleReset() {
        humanTray.clear();
        humanTray.addAll(originalHumanTray);
        placedTiles.clear();
        buildBoardGrid();
        refreshTrayUI(humanTray, humanTrayBox, true);
    }

    private void handleResign() {
        showAlert("Resignation", "You have resigned. Game over.");
        System.exit(0);
    }

    private void handleSkip() {
        placedTiles.clear();
        buildBoardGrid();
        refreshTrayUI(humanTray, humanTrayBox, true);
        humanTurn = false;
        if (isFirstMove) {
            showAlert("First Move Passed", "Computer will now play the first move from the center.");
        }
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
            if (bestMove.word.length() == computerTray.size()) {
                moveScore += 50;
            }
            computerScore += moveScore;
            computerScoreLabel.setText(String.valueOf(computerScore));
            List<Character> used = new ArrayList<>();
            for (int i = 0; i < bestMove.word.length(); i++) {
                char c = bestMove.word.charAt(i);
                used.add(Character.toLowerCase(c));
            }
            for (char c : used) {
                computerTray.remove((Character) c);
            }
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
