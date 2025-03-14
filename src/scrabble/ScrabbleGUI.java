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
 * The ScrabbleGUI class represents the graphical user interface (GUI) for the Scrabble game.
 * It manages the user interface components and game logic for a simple version of Scrabble.
 * The game alternates turns between the human player and the computer player, with each player
 * taking turns to place tiles on the board. The GUI also handles the player's tray, score, and
 * various game operations like shuffling and resetting the tiles.
 *
 * @author Bivek Sharma Panthi
 */
public class ScrabbleGUI extends Application {

    /**
     * The size of the board, represented as a constant. The board is 15x15.
     */
    private static final int BOARD_SIZE = 15;

    /**
     * The main board object that represents the Scrabble board during the game.
     * It contains all the tiles and their respective positions.
     */
    private Board board;

    /**
     * The candidate board that is used to temporarily hold the tiles being placed
     * during the human's or computer's turn.
     */
    private Board candidateBoard;

    /**
     * The tile bag that holds all the Scrabble tiles from which players can draw.
     */
    private TileBag tileBag;

    /**
     * The list representing the human player's tray containing the current tiles.
     * Each character represents a tile in the tray.
     */
    private final List<Character> humanTray = new ArrayList<>();

    /**
     * A copy of the initial human tray. Used for resetting or shuffling the tray.
     */
    private List<Character> originalHumanTray = new ArrayList<>();

    /**
     * The list representing the computer player's tray containing the current tiles.
     * Each character represents a tile in the tray.
     */
    private final List<Character> computerTray = new ArrayList<>();

    /**
     * The GridPane UI element that displays the Scrabble board on the screen.
     * Each tile in the board is placed in a corresponding cell.
     */
    private GridPane boardGrid;

    /**
     * The label UI element that displays the current score of the human player.
     */
    private Label humanScoreLabel;

    /**
     * The label UI element that displays the current score of the computer player.
     */
    private Label computerScoreLabel;

    /**
     * The HBox container that holds the human player's tray tiles on the UI.
     */
    private HBox humanTrayBox;

    /**
     * The HBox container that holds the computer player's tray tiles on the UI.
     */
    private HBox computerTrayBox;

    /**
     * The HBox container that highlights the row of tiles the human player has selected
     * during their turn.
     */
    private HBox humanRow;

    /**
     * The current score of the human player. It is updated during gameplay.
     */
    private HBox computerRow;

    /**
     * The current score of the human player. It is updated during gameplay.
     */
    private int humanScore = 0;

    /**
     * The current score of the computer player. It is updated during gameplay.
     */
    private int computerScore = 0;

    /**
     * A boolean flag indicating whether it's the human player's turn.
     * If true, it means it's the human player's turn to play; otherwise, it is the computer's turn.
     */
    private boolean humanTurn = true;

    /**
     * A boolean flag indicating whether it's the first move of the game.
     * The first move has specific rules that may affect gameplay.
     */
    private boolean isFirstMove = true;

    /**
     * The color code used for the shuffle button to indicate its active state.
     */
    private final String SHUFFLE_COLOR = "#FFA726";

    /**
     * The color code used for the reset button to indicate its active state.
     */
    private final String RESET_COLOR = "#8D6E63";

    /**
     * The button UI element used to shuffle the tiles in the human player's tray.
     */
    private Button shuffleButton;

    /**
     * The button UI element used to reset the board or trays to their initial state.
     */
    private Button resetButton;

    /**
     * The button UI element used to reset the board or trays to their initial state.
     */
    private final Map<String, Character> placedTiles = new HashMap<>();

    private Label tilesRemainingLabel;

    /**
     * A map that stores the placed tiles on the board with their coordinates (e.g., "A1") as keys
     * and the corresponding tile characters as values.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * The main entry point for the JavaFX application.
     * This method initializes the application and sets up the game board, tiles, player trays,
     * and UI elements. It also launches the primary stage and makes the window visible.
     *
     * @param primaryStage The main window for the application. It is used to set up the stage
     *                     and display the interface.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Prompt user to select dictionary file
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Dictionary File for Scrabble Game");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile == null) {
                showAlert("No File Selected", "No file was selected. Exiting game.");
                System.exit(0);
            }
            DictionaryManager dictionaryManager = new DictionaryManager(selectedFile.getAbsolutePath());

            // Initialize game components
            tileBag = new TileBag();
            board = initializeBoard();
            candidateBoard = copyBoard(board);

            drawTiles(humanTray, 7);
            originalHumanTray = new ArrayList<>(humanTray);
            drawTiles(computerTray, 7);

            // Build UI
            BorderPane root = new BorderPane();
            root.setStyle("-fx-background-color: #F5DEB3;"); // Warm wheat background

            // Center: Board Grid
            boardGrid = new GridPane();
            boardGrid.setPadding(new Insets(10));
            boardGrid.setHgap(2);
            boardGrid.setVgap(2);
            buildBoardGrid();
            root.setCenter(boardGrid);

            // Bottom: Human tray + controls
            VBox bottomBox = new VBox(5);
            bottomBox.setPadding(new Insets(10));
            bottomBox.setAlignment(Pos.CENTER);

            // Human tray
            humanTrayBox = new HBox(5);
            humanTrayBox.setAlignment(Pos.CENTER);
            VBox rightBox = new VBox(30);
            rightBox.setPadding(new Insets(10));
            rightBox.setAlignment(Pos.TOP_CENTER);

            tilesRemainingLabel = new Label("Tiles Remaining: " + tileBag.getRemainingTiles());
            tilesRemainingLabel.setFont(Font.font("Arial", 16));
            Label humanTrayTitle = new Label("Human Tray");
            humanTrayTitle.setFont(Font.font("Arial", 20));
            humanTrayTitle.setStyle("-fx-font-weight: bold;");
            refreshTrayUI(humanTray, humanTrayBox, true);

            // Handle drag-back from board to tray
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
                    char tile = db.getString().charAt(0);
                    Object sourceData = ((StackPane) event.getGestureSource()).getUserData();
                    if (sourceData instanceof int[] prevPos) {
                        int prevRow = prevPos[0];
                        int prevCol = prevPos[1];
                        if (placedTiles.containsKey(prevRow + "," + prevCol)) {
                            String prem = candidateBoard.grid[prevRow][prevCol].getOriginalPremium() != null
                                    ? candidateBoard.grid[prevRow][prevCol].getOriginalPremium()
                                    : "..";
                            candidateBoard.grid[prevRow][prevCol] = new Square(prem, prevRow, prevCol, true);
                            placedTiles.remove(prevRow + "," + prevCol);
                            humanTray.add(tile);
                            refreshTrayUI(humanTray, humanTrayBox, true);
                            buildBoardGrid();
                            success = true;
                        }
                    }
                }
                updateButtonStates();
                event.setDropCompleted(success);
                event.consume();
            });

            // Action buttons
            VBox buttonBox = new VBox(10);
            buttonBox.setAlignment(Pos.CENTER);
            buttonBox.setPadding(new Insets(10, 0, 10, 0));

            HBox firstRow = new HBox(10);
            firstRow.setAlignment(Pos.CENTER);
            shuffleButton = createStyledButton("Shuffle", SHUFFLE_COLOR);
            resetButton = createStyledButton("Reset", RESET_COLOR);
            Button resignButton = createStyledButton("Resign", "#EF5350");
            firstRow.getChildren().addAll(shuffleButton, resetButton, resignButton);

            HBox secondRow = new HBox(10);
            secondRow.setAlignment(Pos.CENTER);
            Button skipButton = createStyledButton("Skip", "#26A69A");
            Button swapButton = createStyledButton("Swap", "#7E57C2");
            Button submitButton = createStyledButton("Submit", "#66BB6A");
            secondRow.getChildren().addAll(skipButton, swapButton, submitButton);

            buttonBox.getChildren().addAll(firstRow, secondRow);

            shuffleButton.setOnAction(e -> handleShuffle());
            resetButton.setOnAction(e -> handleReset());
            resignButton.setOnAction(e -> handleResign());
            skipButton.setOnAction(e -> handleSkip());
            swapButton.setOnAction(e -> handleSwap());
            submitButton.setOnAction(e -> handlePlayWord());

            updateButtonStates();

            // Right: Player info and computer tray
            Image humanImage = new Image(new File("resources/human.jpg").toURI().toString());
            ImageView humanView = new ImageView(humanImage);
            humanView.setFitWidth(50);
            humanView.setFitHeight(50);
            Label humanNameLabel = new Label("Human:");
            humanNameLabel.setFont(Font.font("Arial", 18));
            humanScoreLabel = new Label("0");
            humanScoreLabel.setFont(Font.font("Arial", 18));
            humanRow = new HBox(10, humanView, humanNameLabel, humanScoreLabel);
            humanRow.setAlignment(Pos.CENTER_LEFT);

            Image aiImage = new Image(new File("resources/robot.jpg").toURI().toString());
            ImageView aiView = new ImageView(aiImage);
            aiView.setFitWidth(60);
            aiView.setFitHeight(50);
            Label computerNameLabel = new Label("AI:");
            computerNameLabel.setFont(Font.font("Arial", 18));
            computerScoreLabel = new Label("0");
            computerScoreLabel.setFont(Font.font("Arial", 18));
            computerScoreLabel.setTextFill(Color.RED);
            computerRow = new HBox(10, aiView, computerNameLabel, computerScoreLabel);
            computerRow.setAlignment(Pos.CENTER_LEFT);

            Label compTrayLabel = new Label("Computer Tray");
            compTrayLabel.setFont(Font.font("Arial", 16));
            computerTrayBox = new HBox(10);
            computerTrayBox.setAlignment(Pos.CENTER);
            refreshTrayUI(computerTray, computerTrayBox, false);

            rightBox.getChildren().addAll(
                    tilesRemainingLabel, humanRow, computerRow,
                    compTrayLabel, computerTrayBox,
                    humanTrayTitle, humanTrayBox,
                    buttonBox
            );
            root.setRight(rightBox);

            // Set up scene
            Scene scene = new Scene(root, 1200, 900);
            primaryStage.setTitle("Scrabble Game");
            primaryStage.setScene(scene);
            primaryStage.show();

            // Initial turn highlight
            updateTurnHighlight();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Initializes the 15x15 board with premium squares, such as triple word and double word squares.
     * The premium squares are assigned to specific coordinates, which are used to mark the special
     * scoring zones of the board.
     *
     * @return A new `Board` object representing the initialized Scrabble board with premium squares.
     */
    private Board initializeBoard() {
        Board b = new Board(BOARD_SIZE);
        int[][] tripleWordCoords = {{0, 0}, {0, 7}, {0, 14}, {7, 0}, {7, 14}, {14, 0}, {14, 7}, {14, 14}};
        for (int[] c : tripleWordCoords) b.grid[c[0]][c[1]] = new Square("3.", c[0], c[1], true);

        int[][] doubleWordCoords = {{1, 1}, {2, 2}, {3, 3}, {4, 4}, {13, 13}, {12, 12}, {11, 11}, {10, 10},
                {1, 13}, {2, 12}, {3, 11}, {4, 10}, {13, 1}, {12, 2}, {11, 3}, {10, 4}, {7, 7}};
        for (int[] c : doubleWordCoords) b.grid[c[0]][c[1]] = new Square("2.", c[0], c[1], true);

        int[][] doubleLetterCoords = {{0, 3}, {0, 11}, {2, 6}, {2, 8}, {3, 0}, {3, 7}, {3, 14},
                {6, 2}, {6, 6}, {6, 8}, {6, 12}, {7, 3}, {7, 11}, {8, 2}, {8, 6}, {8, 8}, {8, 12},
                {11, 0}, {11, 7}, {11, 14}, {12, 6}, {12, 8}, {14, 3}, {14, 11}};
        for (int[] c : doubleLetterCoords) b.grid[c[0]][c[1]] = new Square(".2", c[0], c[1], true);

        int[][] tripleLetterCoords = {{1, 5}, {1, 9}, {5, 1}, {5, 5}, {5, 9}, {5, 13},
                {9, 1}, {9, 5}, {9, 9}, {9, 13}, {13, 5}, {13, 9}};
        for (int[] c : tripleLetterCoords) b.grid[c[0]][c[1]] = new Square(".3", c[0], c[1], true);

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (b.grid[i][j] == null) b.grid[i][j] = new Square("..", i, j, true);
            }
        }
        return b;
    }

    private void updateTilesRemainingLabel() {
        tilesRemainingLabel.setText("Tiles Remaining: " + tileBag.getRemainingTiles());
    }
    /**
     * Builds the visual representation of the Scrabble board grid, creating a `StackPane` for each
     * square on the board. The method adds the necessary UI elements for each square on the board,
     * such as tiles, backgrounds, and special features.
     */
    private void buildBoardGrid() {
        boardGrid.getChildren().clear();
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Square sq = candidateBoard.grid[i][j];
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
                } else {
                    setupSquareDragDrop(cell, i, j);
                }
                boardGrid.add(cell, j, i);
            }
        }
    }

    /**
     * Creates a tile UI element for a given character, representing a Scrabble tile.
     * The tile displays the letter along with its corresponding point value.
     *
     * @param c The character representing the tile (a letter).
     * @return A `StackPane` representing the visual layout of the tile, including the letter and its value.
     */
    private StackPane createTileLabel(char c) {
        int value = ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0);
        Text letterText = new Text(String.valueOf(Character.toUpperCase(c)));
        letterText.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        Text valueText = new Text(String.valueOf(value));
        valueText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));

        StackPane tilePane = new StackPane();
        tilePane.setStyle("-fx-background-color: burlywood; -fx-border-color: black; -fx-border-width: 2; " +
                "-fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        tilePane.setPrefSize(45, 45);

        StackPane.setAlignment(letterText, Pos.CENTER);
        StackPane.setAlignment(valueText, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(valueText, new Insets(0, 3, 3, 0));
        tilePane.getChildren().addAll(letterText, valueText);
        return tilePane;
    }

    /**
     * Sets up drag-and-drop functionality for the empty board squares. When a tile is dragged over a square,
     * the square highlights to indicate that it can accept the tile. The tile is placed on the square if dropped.
     *
     * @param cell The `StackPane` representing the square where the tile can be placed.
     * @param row  The row index of the square.
     * @param col  The column index of the square.
     */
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
                Object sourceData = ((StackPane) event.getGestureSource()).getUserData();
                if (sourceData instanceof int[] prevPos) {
                    int prevRow = prevPos[0];
                    int prevCol = prevPos[1];
                    if (placedTiles.containsKey(prevRow + "," + prevCol)) {
                        String token = candidateBoard.grid[prevRow][prevCol].getOriginalPremium() != null
                                ? candidateBoard.grid[prevRow][prevCol].getOriginalPremium()
                                : "..";
                        candidateBoard.grid[prevRow][prevCol] = new Square(token, prevRow, prevCol, true);
                        placedTiles.remove(prevRow + "," + prevCol);
                        humanTray.add(tile);
                        refreshTrayUI(humanTray, humanTrayBox, true);
                        buildBoardGrid();
                        success = true;
                    }
                }
                if (!placedTiles.containsKey(row + "," + col)) {
                    candidateBoard.grid[row][col].setTile(tile);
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

    /**
     * Refreshes the human player's tray UI by clearing the current tray and re-adding the tiles.
     * Optionally, the tiles can be made draggable, allowing the player to select and place them on the board.
     *
     * @param tray      The list of characters representing the current tray of tiles for the human player.
     * @param trayBox   The `HBox` container that holds the human player's tray tiles in the UI.
     * @param draggable A boolean flag that determines whether the tray tiles should be draggable.
     */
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

    /**
     * Handles the action of the human player playing a word on the board. The method checks if any tiles
     * have been placed, validates the word, and updates the score. It also updates the UI to reflect the
     * played word and the new state of the game.
     */
    private void handlePlayWord() {
        if (placedTiles.isEmpty()) {
            showAlert("No Tiles Placed", "Please place at least one tile before submitting your play.");
            return;
        }
        ScoreEvaluator.ScoreResult result = ScoreEvaluator.evaluateMove(board, candidateBoard);
        if (result.score() < 0) {
            showAlert("Invalid Move", "Your move was not valid. Try again.");
            return;
        }
        if (isFirstMove && !placedTiles.containsKey("7,7")) {
            showAlert("Invalid First Move", "The first move must cover the center square (7,7).");
            return;
        }
        for (String key : placedTiles.keySet()) {
            String[] parts = key.split(",");
            int r = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            board.grid[r][c].usePremium();
        }
        board = candidateBoard;
        candidateBoard = copyBoard(board);
        isFirstMove = false;
        int moveScore = result.score();
        if (placedTiles.size() == 7) moveScore += 50; // Bonus for using all tiles
        humanScore += moveScore;
        humanScoreLabel.setText(String.valueOf(humanScore));
        for (String key : placedTiles.keySet()) {
            char used = placedTiles.get(key);
            humanTray.remove((Character) used);
        }
        drawTiles(humanTray, 7 - humanTray.size());
        updateTilesRemainingLabel();
        placedTiles.clear();
        buildBoardGrid();
        refreshTrayUI(humanTray, humanTrayBox, true);
        if (checkGameOver()) return;
        humanTurn = false;
        updateTurnHighlight();
        computerTurn();
    }

    /**
     * Handles the action of shuffling the human player's tray tiles. If the player has fewer than 7 tiles,
     * the tray is refilled with new tiles from the tile bag. If the player already has 7 tiles, an alert is shown
     * indicating that the shuffle cannot be performed.
     */
    private void handleShuffle() {
        if (humanTray.size() == 7) {
            Collections.shuffle(humanTray);
            refreshTrayUI(humanTray, humanTrayBox, true);
        }
    }

    /**
     * Handles the action of resetting the human player's move. This action is invoked if the player wishes to
     * undo their move and return to the previous state. It clears the placed tiles and restores the tray to its
     * original state.
     */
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

    /**
     * Handles the action of the human player resigning from the game. The method updates the scores, shows a
     * resignation message with the final scores, and terminates the game.
     */
    private void handleResign() {
        humanScoreLabel.setText(String.valueOf(humanScore));
        computerScoreLabel.setText(String.valueOf(computerScore));
        // Show resignation alert with final scores
        String message = "You have resigned. Computer wins!\n" +
                "Final Scores:\nHuman: " + humanScore + "\nComputer: " + computerScore;
        showAlert("Resignation", message);
        System.exit(0);
    }

    /**
     * Handles the action of skipping the current player's turn. A confirmation alert is displayed
     * to confirm the player's choice to pass their turn.
     */
    private void handleSkip() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Pass");
        confirmAlert.setHeaderText("Are you sure you want to pass your turn?");
        Optional<ButtonType> confirmResult = confirmAlert.showAndWait();

        if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
            if (isFirstMove) {
                showAlert("First Move Passed", "Computer will now play the first move from the center.");
            }
            for (String key : placedTiles.keySet()) {
                char tile = placedTiles.get(key);
                humanTray.add(tile);
            }
            placedTiles.clear();
            buildBoardGrid();
            refreshTrayUI(humanTray, humanTrayBox, true);
            humanTurn = false;
            updateButtonStates();
            updateTurnHighlight();
            computerTurn();
        }
    }

    /**
     * Handles the action of swapping tiles in the human player's tray. A confirmation alert is displayed
     * to confirm the player's choice to swap tiles with the tile bag.
     */
    private void handleSwap() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Swap");
        confirmAlert.setHeaderText("Are you sure you want to swap a tile? This will end your turn.");
        Optional<ButtonType> confirmResult = confirmAlert.showAndWait();

        if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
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
                if (!tileBag.isEmpty()) humanTray.add(tileBag.drawTile());
                updateTilesRemainingLabel();
                refreshTrayUI(humanTray, humanTrayBox, true);
                humanTurn = false;
                updateButtonStates();
                updateTurnHighlight();
                computerTurn();
            });
        }
    }

    /**
     * Executes the computer's turn by determining the best possible move using the `ComputerSolver`.
     * If the computer cannot make a move, an alert is displayed stating that the computer passes.
     */
    private void computerTurn() {
        Move bestMove = ComputerSolver.solve(board, buildTrayString(computerTray), isFirstMove);
        if (bestMove == null) {
            showAlert("Computer Passes", "Computer found no move and passes.");
        } else {
            int moveScore = bestMove.score;
            List<Character> used = new ArrayList<>();
            for (int i = 0; i < bestMove.word.length(); i++) {
                char c = bestMove.word.charAt(i);
                char lowerChar = Character.toLowerCase(c);
                if (computerTray.contains(lowerChar)) used.add(lowerChar);
                else if (computerTray.contains('*')) used.add('*');
            }
            if (bestMove.word.length() == 7) {
                computerScore += 50;
            }
            computerTray.removeAll(used);
            computerScore += moveScore;
            computerScoreLabel.setText(String.valueOf(computerScore));
            board = bestMove.resultBoard;
            candidateBoard = copyBoard(board);
            buildBoardGrid();
            drawTiles(computerTray, 7 - computerTray.size());
            updateTilesRemainingLabel();
            refreshTrayUI(computerTray, computerTrayBox, false);
            showAlert("Computer Played", "Computer played \"" + bestMove.word + "\" for " + moveScore + " points.");
        }
        if (isFirstMove) {
            isFirstMove = false;
        }

        if (checkGameOver()) return;
        humanTurn = true;
        originalHumanTray = new ArrayList<>(humanTray);
        updateButtonStates();
        updateTurnHighlight();
    }

    /**
     * Checks whether the game is over. The game is over if the tile bag is empty and either the human
     * or computer player's tray is empty, or both trays are empty. It also calculates and deducts the
     * score of leftover tiles for each player.
     *
     * @return A boolean value indicating whether the game is over.
     */
    private boolean checkGameOver() {
        if (tileBag.isEmpty() && (humanTray.isEmpty() || computerTray.isEmpty())) {
            int humanLeftover = leftoverTileScore(humanTray);
            int compLeftover = leftoverTileScore(computerTray);
            humanScore -= humanLeftover;
            computerScore -= compLeftover;
            if (humanTray.isEmpty()) humanScore += compLeftover;
            else if (computerTray.isEmpty()) computerScore += humanLeftover;
            showAlert("Game Over", finalScoreMessage());
            return true;
        }
        return false;
    }

    /**
     * Calculates the score of the leftover tiles in a player's tray. The score is based on the values
     * of the tiles remaining in the tray.
     *
     * @param tray The list of tiles in the player's tray.
     * @return The total score of the leftover tiles.
     */
    private int leftoverTileScore(List<Character> tray) {
        int sum = 0;
        for (char c : tray) {
            sum += ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0);
        }
        return sum;
    }

    /**
     * Generates the final score message at the end of the game, including the winner and the scores of
     * both the human player and the computer player.
     *
     * @return A string containing the final scores and the result of the game (winner or tie).
     */
    private String finalScoreMessage() {
        String winner = humanScore > computerScore ? "Human wins!" : computerScore > humanScore ? "Computer wins!" : "It's a tie!";
        return "Final Scores:\nHuman: " + humanScore + "\nComputer: " + computerScore + "\n" + winner;
    }

    /**
     * Builds a string representing the player's tray for use in the computer solver. The string consists
     * of the tiles in the tray, with special handling for blank tiles (denoted by '*').
     *
     * @param tray The list of tiles in the player's tray.
     * @return A string representing the player's tray, formatted for use by the solver.
     */
    private String buildTrayString(List<Character> tray) {
        StringBuilder sb = new StringBuilder();
        for (char c : tray) {
            if (ScrabbleTiles.letterValues.getOrDefault(Character.toLowerCase(c), 0) == 0 && Character.isLowerCase(c) && c != '*') {
                sb.append('*');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Draws a specified number of tiles from the tile bag and adds them to the player's tray.
     * If there are fewer tiles remaining in the tile bag than the specified number, all the remaining
     * tiles are drawn.
     *
     * @param tray The list representing the player's tray to which the drawn tiles will be added.
     * @param n    The number of tiles to draw.
     */
    private void drawTiles(List<Character> tray, int n) {
        for (int i = 0; i < n; i++) {
            if (tileBag.isEmpty()) break;
            tray.add(tileBag.drawTile());
        }
    }

    /**
     * Creates a copy of the given board, including the premium squares, tiles, and the state of each square.
     *
     * @param original The original board to be copied.
     * @return A new `Board` object that is a copy of the original board.
     */
    private Board copyBoard(Board original) {
        int size = original.size();
        Board copy = new Board(size);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Square origSquare = original.grid[i][j];
                String prem = origSquare.getOriginalPremium() != null ? origSquare.getOriginalPremium() : "..";
                Square newSquare = new Square(prem, i, j, true);
                if (origSquare.hasTile()) newSquare.setTile(origSquare.getTile());
                copy.grid[i][j] = newSquare;
            }
        }
        return copy;
    }

    /**
     * Displays an alert dialog with a specified title and message. The alert is of type `INFORMATION` and
     * is used to show messages to the user, such as game notifications or results.
     *
     * @param title   The title of the alert.
     * @param message The content text of the alert.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Updates the states of the shuffle and reset buttons based on whether the human player has a full tray
     * (7 tiles). The buttons are disabled if the tray is not full, and styled accordingly.
     */
    private void updateButtonStates() {
        boolean trayFull = humanTray.size() == 7;
        shuffleButton.setDisable(!trayFull);
        resetButton.setDisable(!trayFull);
        String disabledStyle = "-fx-opacity: 0.5; -fx-cursor: default;";
        if (trayFull) {
            shuffleButton.setStyle(createBaseStyle(SHUFFLE_COLOR));
            resetButton.setStyle(createBaseStyle(RESET_COLOR));
        } else {
            shuffleButton.setStyle(createBaseStyle(SHUFFLE_COLOR) + disabledStyle);
            resetButton.setStyle(createBaseStyle(RESET_COLOR) + disabledStyle);
        }
    }

    /**
     * Updates the visual highlight of the current player's turn. The human player's turn is highlighted in
     * green, while the computer player's turn is highlighted in red.
     */
    private void updateTurnHighlight() {
        if (humanTurn) {
            humanRow.setStyle("-fx-background-color: rgba(0, 255, 0, 0.3); -fx-background-radius: 10;");
            computerRow.setStyle("-fx-background-color: transparent;");
        } else {
            humanRow.setStyle("-fx-background-color: transparent;");
            computerRow.setStyle("-fx-background-color: rgba(255, 0, 0, 0.3); -fx-background-radius: 10;");
        }
    }

    /**
     * Creates a base style string for a button, which includes the background color, text color, font size,
     * font weight, padding, and cursor style. This style is used for buttons that require a consistent design.
     *
     * @param color The background color of the button.
     * @return A string representing the button's style.
     */
    private String createBaseStyle(String color) {
        return "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14px; " +
                "-fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1); -fx-cursor: hand;";
    }

    /**
     * Creates a styled button with a specified text label and background color. The button includes hover
     * and press effects that change its appearance based on user interaction.
     *
     * @param text  The text to be displayed on the button.
     * @param color The background color of the button.
     * @return A `Button` object styled according to the specified parameters.
     */
    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        String baseStyle = createBaseStyle(color);
        btn.setStyle(baseStyle);

        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle +
                "-fx-background-color: derive(" + color + ", -20%); -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 7, 0, 0, 2);"));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
        btn.setOnMousePressed(e -> btn.setStyle(baseStyle +
                "-fx-background-color: derive(" + color + ", -30%); -fx-translate-y: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);"));
        btn.setOnMouseReleased(e -> btn.setStyle(baseStyle));
        return btn;
    }
}