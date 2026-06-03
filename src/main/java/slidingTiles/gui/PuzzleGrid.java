package slidingTiles.gui;

import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import slidingTiles.core.PuzzleBoard;

public class PuzzleGrid {
    private PuzzleBoard board;
    private GridPane gridPane;
    private GridSquare[][] uiSquares;
    private Runnable moveAttemptCallback;

    public PuzzleGrid(PuzzleBoard board) {
        this.board = board;
        this.gridPane = new GridPane();
        this.uiSquares = new GridSquare[3][3];

        setupGridPane();
        createSquares();
    }

    private void setupGridPane() {
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(8);
        gridPane.setVgap(8);
        gridPane.setPadding(new Insets(15));
        gridPane.setStyle(
            "-fx-background-color: #90A4AE;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #546E7A;" +
            "-fx-border-width: 3;" +
            "-fx-border-radius: 10;"
        );
        gridPane.setAccessibleText("Game Grid");
    }

    private void createSquares() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                uiSquares[r][c] = new GridSquare(r, c);
                final int finalR = r;
                final int finalC = c;
                uiSquares[r][c].setOnAction(event -> handleTileClick(finalR, finalC));
                uiSquares[r][c].setOnKeyPressed((KeyEvent event) -> {
                    if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                        handleTileClick(finalR, finalC);
                        event.consume();
                    }
                });
                gridPane.add(uiSquares[r][c], c, r);
            }
        }
    }

    public void refreshFullGridDisplay() {
        int[][] currentBoardState = board.getGridState();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                uiSquares[r][c].updateAppearance(currentBoardState[r][c]);
            }
        }
    }

    private void handleTileClick(int r, int c) {
        if (!board.canContinuePlay() && !board.isSolved()) {
            if (moveAttemptCallback != null) {
                moveAttemptCallback.run(); 
            }
            return;
        }
        
        int oldEmptyRow = board.getEmptyRow();
        int oldEmptyCol = board.getEmptyCol();

        boolean moveMade = board.attemptMove(r, c);

        if (moveMade) {
            GridSquare clickedUiSquare = uiSquares[r][c]; 
            GridSquare targetUiSquare = uiSquares[oldEmptyRow][oldEmptyCol]; 

            animateSquareSwap(clickedUiSquare, targetUiSquare, () -> {
                clickedUiSquare.updateAppearance(board.getGridValue(r, c));
                targetUiSquare.updateAppearance(board.getGridValue(oldEmptyRow, oldEmptyCol));
                targetUiSquare.requestFocus(); 
                if (moveAttemptCallback != null) {
                    moveAttemptCallback.run();
                }
            });
        } else {
             if (moveAttemptCallback != null) {
                moveAttemptCallback.run();
            }
        }
    }

    private void animateSquareSwap(Node activeNode, Node passiveNode, Runnable onAnimationEnd) {
        double activeNodeX = activeNode.getLayoutX();
        double activeNodeY = activeNode.getLayoutY();
        double passiveNodeX = passiveNode.getLayoutX();
        double passiveNodeY = passiveNode.getLayoutY();

        activeNode.toFront();
        passiveNode.toFront();

        TranslateTransition transActive = new TranslateTransition(Duration.millis(120), activeNode);
        transActive.setToX(passiveNodeX - activeNodeX);
        transActive.setToY(passiveNodeY - activeNodeY);

        TranslateTransition transPassive = new TranslateTransition(Duration.millis(120), passiveNode);
        transPassive.setToX(activeNodeX - passiveNodeX);
        transPassive.setToY(activeNodeY - passiveNodeY);

        ParallelTransition pt = new ParallelTransition(transActive, transPassive);
        pt.setOnFinished(event -> {
            activeNode.setTranslateX(0);
            activeNode.setTranslateY(0);
            passiveNode.setTranslateX(0);
            passiveNode.setTranslateY(0);
            onAnimationEnd.run();
        });
        pt.play();
    }

    public Node getGridNode() {
        return gridPane;
    }

    public void setMoveAttemptCallback(Runnable callback) {
        this.moveAttemptCallback = callback;
    }
}