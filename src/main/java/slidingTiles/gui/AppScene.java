package slidingTiles.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import slidingTiles.core.GameTimer;
import slidingTiles.core.PuzzleBoard;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AppScene extends Scene {
    private PuzzleBoard board;
    private PuzzleGrid puzzleGridPane;
    private GameTimer timer;

    private BorderPane rootLayout;
    private Label messageLabel;
    private Label movesLabel, scoreLabel, bestScoreLabel, timerLabel;
    private Button applySelectionBtn, rearrangeBtn, shuffleBtn;
    private ComboBox<String> puzzleSelectionBox;

    private boolean gameInProgress = false;
    private static final int DEFAULT_MAX_MOVES = 50;
    private static final int DEFAULT_MOVE_POINTS = 10;

    private final List<int[][]> presetConfigurations = new ArrayList<>();
    private final String[] configStrings = {
            "073214568", "124857063", "204153876", "624801753",
            "670132584", "781635240", "280163547"
    };

    public AppScene(double width, double height) {
        super(new BorderPane(), width, height);
        this.rootLayout = (BorderPane) getRoot();
        this.rootLayout.setStyle("-fx-background-color: #ECEFF1;");

        parseConfigurations();
        initComponents();
        layoutComponents();
        attachListeners();

        puzzleSelectionBox.getSelectionModel().selectFirst();
        applySelectedConfiguration();
    }

    private void parseConfigurations() {
        for (String s : configStrings) {
            int[][] config = new int[3][3];
            for (int i = 0; i < 9; i++) {
                config[i / 3][i % 3] = Character.getNumericValue(s.charAt(i));
            }
            presetConfigurations.add(config);
        }
    }

    private void initComponents() {
        board = new PuzzleBoard(DEFAULT_MAX_MOVES, DEFAULT_MOVE_POINTS);
        puzzleGridPane = new PuzzleGrid(board);
        timer = new GameTimer(elapsedSeconds -> timerLabel.setText("Time: " + GameTimer.formatTime(elapsedSeconds)));

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        movesLabel = new Label();
        scoreLabel = new Label();
        bestScoreLabel = new Label();
        timerLabel = new Label("Time: 00:00");

        Font statusFont = Font.font("Arial", FontWeight.NORMAL, 14);
        movesLabel.setFont(statusFont);
        scoreLabel.setFont(statusFont);
        bestScoreLabel.setFont(statusFont);
        timerLabel.setFont(statusFont);

        puzzleSelectionBox = new ComboBox<>();
        for (int i = 0; i < presetConfigurations.size(); i++) {
            puzzleSelectionBox.getItems().add("Configuration " + (i + 1));
        }

        applySelectionBtn = new Button("Apply Selection");
        rearrangeBtn = new Button("Rearrange");
        shuffleBtn = new Button("Shuffle");
        
        rearrangeBtn.setTooltip(new Tooltip("Resets the current puzzle to its starting layout"));
    }

    private void layoutComponents() {
        VBox statusPanel = new VBox(10, timerLabel, movesLabel, scoreLabel, bestScoreLabel);
        statusPanel.setPadding(new Insets(10));
        statusPanel.setAlignment(Pos.TOP_LEFT);
        statusPanel.setMinWidth(150);

        HBox controlPanel = new HBox(10, puzzleSelectionBox, applySelectionBtn, rearrangeBtn, shuffleBtn);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setAlignment(Pos.CENTER);

        rootLayout.setTop(messageLabel);
        BorderPane.setAlignment(messageLabel, Pos.CENTER);
        BorderPane.setMargin(messageLabel, new Insets(10));
        rootLayout.setCenter(puzzleGridPane.getGridNode());
        rootLayout.setRight(statusPanel);
        rootLayout.setBottom(controlPanel);
    }

    private void attachListeners() {
        puzzleGridPane.setMoveAttemptCallback(this::handleMoveAttempt);
        
        applySelectionBtn.setOnAction(e -> applySelectedConfiguration());
        applySelectionBtn.setOnKeyPressed(e -> handleKeyEvent(e, this::applySelectedConfiguration));

        rearrangeBtn.setOnAction(e -> {
            board.reset();
            timer.stop();
            timer.reset();
            gameInProgress = false;
            puzzleGridPane.refreshFullGridDisplay();
            updateUIState();
            hideMessage();
        });
        rearrangeBtn.setOnKeyPressed(e -> handleKeyEvent(e, () -> rearrangeBtn.fire()));

        shuffleBtn.setOnAction(e -> {
            Random random = new Random();
            int randomIndex = random.nextInt(presetConfigurations.size());
            puzzleSelectionBox.getSelectionModel().select(randomIndex);
            applySelectedConfiguration();
        });
        shuffleBtn.setOnKeyPressed(e -> handleKeyEvent(e, () -> shuffleBtn.fire()));
    }
    
    private void handleKeyEvent(KeyEvent event, Runnable action) {
        if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
            action.run();
            event.consume();
        }
    }

    private void applySelectedConfiguration() {
        int selectedIndex = puzzleSelectionBox.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < presetConfigurations.size()) {
            board.loadConfiguration(presetConfigurations.get(selectedIndex));
            puzzleGridPane.refreshFullGridDisplay();
            timer.stop(); 
            timer.reset();
            gameInProgress = false;
            updateUIState();
            hideMessage();
        }
    }

    private void handleMoveAttempt() {
        if (!gameInProgress && board.canContinuePlay() && board.getUsedMoves() > 0) {
            gameInProgress = true;
            timer.start();
            hideMessage();
        } else if (gameInProgress && timer.isPaused() && !board.isSolved() && board.canContinuePlay()) {
            timer.resume();
        }

        updateUIState();

        if (board.isSolved()) {
            gameInProgress = false;
            timer.pause();
            board.calculateWinBonus();
            updateUIState(); 
            showMessage("Congratulations! You solved the puzzle!", true);
        } else if (!board.canContinuePlay()) {
            gameInProgress = false;
            timer.pause();
            updateUIState();
            showMessage("Game Over. No more moves left. Try Again!", false);
        }
    }

    private void updateUIState() {
        int remainingMoves = board.getMaxMoves() - board.getUsedMoves();
        movesLabel.setText(String.format("Moves: %d/%d (%d left)", board.getUsedMoves(), board.getMaxMoves(), remainingMoves));
        scoreLabel.setText("Score: " + board.getScore());
        bestScoreLabel.setText("Best Score: " + board.getBestScore());

        boolean controlsDisabled = gameInProgress;
        applySelectionBtn.setDisable(controlsDisabled);
        puzzleSelectionBox.setDisable(controlsDisabled);
        shuffleBtn.setDisable(controlsDisabled);
        
        rearrangeBtn.setDisable(board.getUsedMoves() == 0 && !gameInProgress);
    }

    private void showMessage(String text, boolean isWin) {
        messageLabel.setText(text);
        messageLabel.setTextFill(isWin ? Color.GREEN : Color.RED);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
        messageLabel.requestFocus();
    }

    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }

    public void stopGameSystems() {
        if (timer != null) {
            timer.stop();
        }
    }
}