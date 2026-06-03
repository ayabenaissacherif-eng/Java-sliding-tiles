package slidingTiles.core;

public class PuzzlePiece {
    private final int value; 
    private int row;
    private int column;

    public PuzzlePiece(int value, int row, int column) {
        this.value = value;
        this.row = row;
        this.column = column;
    }

    public int getValue() {
        return value;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public boolean isEmpty() {
        return this.value == 0;
    }
}