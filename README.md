# Project Report: Sliding Puzzle Game

## Table of Contents
- [1. Introduction](#1-introduction)
- [2. Project Objectives](#2-project-objectives)
- [3. Implemented Features](#3-implemented-features)
- [4. System Architecture](#4-system-architecture)
- [5. Key Code Explanations](#5-key-code-explanations)
- [6. UML Diagrams](#6-uml-diagrams)
  - [6.1. Use Case Diagram](#61-use-case-diagram)
  - [6.2. Class Diagram](#62-class-diagram)
  - [6.3. Sequence Diagram (Player Moves Tile)](#63-sequence-diagram-player-moves-tile)
- [7. Technologies & Dependencies](#7-technologies--dependencies)
- [8. How to Run the Application](#8-how-to-run-the-application)

**Student: **
**Course:** Génie Logiciel (GL)
**Module:** L2/ISIL
**Academic Year:** 2024/2025

---

## 1. Introduction

This report details the design and implementation of a Sliding Puzzle game, developed as the final project for the Génie Logiciel course. The project aimed to replicate the core functionalities of the classic 8-puzzle game, emphasizing best development practices, including a clear separation of concerns and user-friendly interaction within a Java desktop application. The application was built using Java and the JavaFX framework.

## 2. Project Objectives

The primary objectives of this project were:
*   To recreate the renowned Sliding Puzzle game.
*   To implement core game mechanics: tile movement, puzzle state management.
*   To incorporate features such as move tracking, a scoring system, puzzle selection from predefined configurations, and game controls (rearrange/shuffle).
*   To implement optional bonus features: smooth tile animations, a game timer, and a winning message.
*   To apply software engineering principles in designing a robust and maintainable application.
*   To produce a concise report documenting the system, including key UML diagrams, dependencies, and execution instructions.

## 3. Implemented Features

The developed Sliding Puzzle game includes the following features:

*   **Gameplay Mechanics:**
    *   A 3x3 grid with 8 numbered tiles and one empty space.
    *   Players can click on a tile adjacent to the empty space to move it.
    *   The objective is to arrange the tiles into a predefined solved state (`1-2-3, 8-0-4, 7-6-5`, where 0 is the empty space, as per the project document's visual).
*   **Move Tracking:**
    *   The game initializes with a maximum number of allowed moves (e.g., 50, configurable).
    *   The number of moves made and remaining moves are displayed and updated.
*   **Scoring System:**
    *   The player's score increases by 10 points with every valid move.
    *   An additional bonus (2 points per unused move) is awarded upon successfully solving the puzzle.
    *   The best score achieved within the current application run is displayed.
*   **Puzzle Selection:**
    *   A ComboBox allows players to choose from several predefined puzzle configurations.
*   **Game Controls:**
    *   **Rearrange Button:** Resets the current puzzle to its initial selected/shuffled state.
    *   **Shuffle Button:** Loads a new, randomly selected puzzle configuration.
    *   **Apply Selection Button:** Applies the configuration chosen in the ComboBox. Control buttons are disabled during active gameplay until the game ends.
*   **Bonus Features Implemented:**
    *   **Smooth Tile Animations:** Tiles animate smoothly when moved.
    *   **Game Timer:** Tracks game duration, pausing and resetting appropriately.
    *   **Winning/Losing Message:** Displayed upon game completion.

## 4. System Architecture

The application follows a separation of concerns, dividing logic into distinct packages:

*   **Model (`slidingTiles.core` package):**
    *   `PuzzleBoard`: Central class for game logic. Manages the tile grid (`PuzzlePiece[][]`), empty space location, current puzzle configuration (`puzzleState`), move validation (`isMovable`), tile swapping (`swapPieces`), win condition checking (`isPuzzleSolved` against `ACTUAL_WIN_STATE_FROM_PDF_IMAGE`), and score/move counting.
    *   `PuzzlePiece`: Data class representing a tile's value and its (row, column) position.
    *   `GameTimer`: Manages the game timer on a separate thread, updating the UI via `Platform.runLater`.
*   **View/Presenter (`slidingTiles.gui` package):**
    *   `AppScene`: Main UI class (extends `javafx.scene.Scene`). Initializes and arranges all UI elements (labels, buttons, `PuzzleGrid`) within a `BorderPane`. Handles events from control buttons and the `ComboBox`. It orchestrates the game flow by interacting with `PuzzleBoard` for logic and `PuzzleGrid` for display updates. It manages the `gameInProgress` state.
    *   `PuzzleGrid`: Custom UI component managing the visual `GridPane` of tiles. It creates and styles `GridSquare` instances. It handles click events on tiles (`performSwap`), initiates calls to `PuzzleBoard.move()`, triggers tile animations (`animateSwap`), and updates the visual positions of `GridSquare`s in the `GridPane`. It uses a callback (`onMoveCallback`) to inform `AppScene` of move attempts.
    *   `GridSquare`: Custom `Button` representing a single tile. It holds a `PuzzlePiece` and updates its own text and style (e.g., blank for empty, numbered with blue background) via its `updateDisplay()` method.
*   **Application Entry (`slidingTiles` package):**
    *   `App`: Standard JavaFX `Application` subclass, launches `AppScene`.
    *   `AppLauncher`: (If creating a shaded JAR) A non-JavaFX main class that calls `App.main(args)` to ensure JavaFX initializes correctly when run from a fat JAR.
    *   `SystemInfo`: Utility for version information.

## 5. Key Code Explanations

*   **`PuzzleBoard.move(int row, int column)`:**
    This method is the core of the game's turn logic.
    1.  Checks if moves are available (`canProgress()`).
    2.  Validates if the selected tile at `(row, column)` is adjacent to the empty space (`isMovable()`).
    3.  If valid, it calls `swapPieces()` to update the `gridPieces` array (swapping the clicked `PuzzlePiece` with the empty one) and updates the `emptyPieceLocation`. The `row` and `column` properties of the involved `PuzzlePiece` objects are also updated to reflect their new positions.
    4.  Increments `validMoves`, adds `movePoints` to `score`, and updates `bestScore` if applicable.
    5.  Increments `usedMoves`.

*   **`PuzzleGrid.performSwap(GridSquare clickedSquare)`:**
    This UI-side method orchestrates a tile move attempt:
    1.  Retrieves the `PuzzlePiece` associated with the `clickedSquare`.
    2.  Asks the `PuzzleBoard` if this piece is movable.
    3.  If movable:
        a.  Identifies the `GridSquare` currently representing the empty slot (using `board.getEmptyPieceLocation()`).
        b.  Calls `board.move()` to update the logical state in `PuzzleBoard`.
        c.  Updates the `PuzzlePiece` references within the `clickedSquare` and the (previously) `emptySquare` using their `setPiece()` method. This causes each `GridSquare` to refresh its display (text and style) via `updateDisplay()`.
        d.  Initiates `animateSwap()` for a visual transition of the two `GridSquare` nodes.
        e.  The animation's `onFinished` callback updates the `GridPane`'s children (removes and re-adds squares at new positions) and swaps the `GridSquare` references in the `gridButtons[][]` array to maintain logical consistency.
    4.  Triggers the `onMoveCallback` to notify `AppScene` about the move.

*   **`AppScene.setMoveCallback()`:**
    This method defines the actions taken after `PuzzleGrid` reports a move:
    1.  Manages the `gameInProgress` state. If a game starts, it hides previous messages and starts/resumes the timer.
    2.  Updates UI labels for moves and score.
    3.  Checks `board.isPuzzleSolved()`. If true, marks the game as ended, declares the player a winner, calculates bonus score, and displays a "Congratulations" message.
    4.  Checks `!board.canProgress()`. If true (out of moves) and not already won, marks the game as ended and displays a "Try Again" message.
    5.  If the game has ended (either by winning or running out of moves), it pauses the timer.
    6.  Updates the enabled/disabled state of control buttons (e.g., "Apply Selection" is disabled while `gameInProgress`).

## 6. UML Diagrams

### 6.1. Use Case Diagram

![Use Case Diagram](assets/use_case_diagram.png)
*Illustrates player interactions with game functionalities.*

### 6.2. Class Diagram

![Class Diagram](assets/class_diagram.png)
*Depicts main classes and their key relationships. Attributes and methods simplified for compatibility in initial rendering.*

### 6.3. Sequence Diagram (Player Moves Tile)

![Sequence Diagram](assets/sequence_diagram.png)
*Shows basic object interactions for a tile move event.*

## 7. Technologies & Dependencies

*   **Programming Language:** Java (targetting Java 11, compatible with JDK 11+)
*   **Framework:** JavaFX (version 17.0.10 or compatible)
    *   `javafx.controls`: For UI elements like buttons, labels, ComboBox, Scene.
    *   `javafx.graphics`: For rendering, layout panes (`BorderPane`, `GridPane`, `HBox`, `VBox`), Stage.
    *   `javafx.base`: For properties and collections.
*   **Build Tool:** Apache Maven
    *   `maven-compiler-plugin`: To compile Java sources.
    *   `javafx-maven-plugin`: To assist with running JavaFX applications.
    *   `maven-shade-plugin`: To create a single executable "fat" JAR bundling all dependencies.
*   **IDE (Development Environment):** Eclipse IDE for Java Developers.

## 8. How to Run the Application

The application is packaged as an executable JAR file.

**Prerequisites:**
*   Java Runtime Environment (JRE) version 11 or higher installed on the system.

**Build the JAR:**
1.  Ensure `src/main/java/slidingTiles/AppLauncher.java` exists in your project:
    ```java
    package slidingTiles;

    public class AppLauncher {
        public static void main(String[] args) {
            App.main(args);
        }
    }
    ```
2.  From the project root directory (where `pom.xml` is), run:
    ```bash
    mvn clean package
    ```
    This command will compile the code and use the `maven-shade-plugin` to create an executable JAR file in the `target/` directory (e.g., `target/sliding-puzzle-game-1.0.jar`).

**Run the JAR:**
Open a terminal or command prompt, navigate to the `target/` directory, and execute:
```bash
java -jar sliding-puzzle-game-1.0.jar
```
On many systems, double-clicking the JAR file may also launch the application if Java is correctly associated with `.jar` files.
