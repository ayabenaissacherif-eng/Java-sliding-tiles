package slidingTiles.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GridSquare extends Button {
    private int row;
    private int col;
    private int value;

    public GridSquare(int row, int col) {
        super();
        this.row = row;
        this.col = col;
        this.value = -1; 

        setMinSize(80, 80);
        setMaxSize(80, 80);
        setFont(Font.font("Arial", FontWeight.BOLD, 28));
        setAlignment(Pos.CENTER);
        setFocusTraversable(true);
        updateAppearance(0); 
    }

    public void updateAppearance(int newValue) {
        this.value = newValue;
        if (value == 0) {
            setText("");
            setStyle(
                "-fx-background-color: #CFD8DC;" + 
                "-fx-background-radius: 8;" +
                "-fx-border-color: #B0BEC5;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;"
            );
            setAccessibleText("Empty Tile at row " + (row + 1) + " column " + (col + 1));
        } else {
            setText(String.valueOf(value));
            setStyle(
                "-fx-background-color: #607D8B;" + 
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #455A64;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 2;"
            );
             setAccessibleText("Tile " + value + " at row " + (row + 1) + " column " + (col + 1));
        }
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}