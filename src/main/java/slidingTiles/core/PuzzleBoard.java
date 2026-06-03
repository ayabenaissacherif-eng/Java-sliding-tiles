package slidingTiles.core;

import java.util.Arrays;

public class PuzzleBoard {
    private int[][] grid;
    private int[][] initialGrid;
    private int emptyRow, emptyCol;

    private int maxMoves;
    private int usedMoves;
    private int score;
    private int bestScore;
    private final int movePoints;

    public static final int[][] WIN_STATE = {
        {1, 2, 3},
        {8, 0, 4},
        {7, 6, 5}
    };

    public PuzzleBoard(int maxMoves, int movePoints) {
        this.grid = new int[3][3];
        this.initialGrid = new int[3][3];
        this.maxMoves = maxMoves;
        this.movePoints = movePoints;
        this.bestScore = 0;
        resetMetrics();
    }

    public void loadConfiguration(int[][] config) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.initialGrid[i][j] = config[i][j];
                this.grid[i][j] = config[i][j];
                if (this.grid[i][j] == 0) {
                    this.emptyRow = i;
                    this.emptyCol = j;
                }
            }
        }
        // Keep existing bestScore unless it's a full game reset.
        // For loading a new config, it's effectively a new game session for that config.
        this.bestScore = 0; 
        resetMetrics();
    }

    private void resetMetrics() {
        this.usedMoves = 0;
        this.score = 0;
    }

    public void reset() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                this.grid[i][j] = this.initialGrid[i][j];
                if (this.grid[i][j] == 0) {
                    this.emptyRow = i;
                    this.emptyCol = j;
                }
            }
        }
        resetMetrics();
    }

    public boolean attemptMove(int r, int c) {
        if (isSolved() || !canContinuePlay()) {
            // If already solved, or no moves left, no further action possible.
            return false;
        }

        if (r < 0 || r >= 3 || c < 0 || c >= 3 || grid[r][c] == 0) {
            // Clicking out of bounds or on the empty tile itself.
            // This is not a "move" that consumes from maxMoves or gives score.
            return false; 
        }

        // At this point, grid[r][c] is a numbered tile.
        boolean isAdjacentToEmpty = (Math.abs(r - emptyRow) == 1 && c == emptyCol) ||
                                    (Math.abs(c - emptyCol) == 1 && r == emptyRow);

        if (isAdjacentToEmpty) {
            // This is a valid, successful move.
            this.grid[emptyRow][emptyCol] = this.grid[r][c];
            this.grid[r][c] = 0;
            this.emptyRow = r;
            this.emptyCol = c;

            this.usedMoves++; // Only increment usedMoves for successful tile swaps
            this.score += this.movePoints;
            if (this.score > this.bestScore) {
                this.bestScore = this.score;
            }
            return true;
        } else {
            // Clicked a numbered tile, but it's not movable.
            // This does not count as a "move".
            return false;
        }
    }

    public boolean isSolved() {
        for (int i = 0; i < 3; i++) {
            if (!Arrays.equals(this.grid[i], WIN_STATE[i])) {
                return false;
            }
        }
        return true;
    }

    public void calculateWinBonus() {
        int bonusPerUnusedMove = 2; 
        int bonus = Math.max(0, (this.maxMoves - this.usedMoves)) * bonusPerUnusedMove;
        this.score += bonus;
        if (this.score > this.bestScore) {
            this.bestScore = this.score;
        }
    }

    public boolean canContinuePlay() {
        return this.usedMoves < this.maxMoves;
    }

    public int[][] getGridState() {
        return this.grid;
    }
    
    public int getGridValue(int r, int c) {
        return this.grid[r][c];
    }

    public int getEmptyRow() {
        return this.emptyRow;
    }

    public int getEmptyCol() {
        return this.emptyCol;
    }

    public int getMaxMoves() {
        return this.maxMoves;
    }

    public int getUsedMoves() {
        return this.usedMoves;
    }

    public int getScore() {
        return this.score;
    }

    public int getBestScore() {
        return this.bestScore;
    }
}