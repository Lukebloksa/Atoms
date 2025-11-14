package org.example.atoms;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.paint.Color;

public class HelloApplication extends Application {
    public static final int COLS = 8, ROWS = 8, CELL = 64;

    private Logic logic = new Logic();

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(COLS * CELL, ROWS * CELL);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        redraw(gc);
        stage.setTitle("Exploding Atoms – Player " + logic.getCurrentPlayer());

        canvas.setOnMouseClicked(event -> {
            double x = event.getX();
            double y = event.getY();

            int col = (int) (x / CELL);
            int row = (int) (y / CELL);

            if (logic.getWinner() != 0) {
                return;
            }

            if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                boolean moveOk = logic.addAtom(row, col);

                if (!moveOk) {
                    return;
                }

                redraw(gc);

                int winner = logic.getWinner();
                if (winner != 0) {
                    stage.setTitle("Exploding Atoms – Player " + winner + " wins!");
                } else {
                    logic.nextPlayer();
                    stage.setTitle("Exploding Atoms – Player " + logic.getCurrentPlayer());
                }
            }
        });

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    private void drawGrid(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, COLS * CELL, ROWS * CELL);

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1);

        for (int c = 0; c <= COLS; c++) {
            double x = c * CELL;
            gc.strokeLine(x, 0, x, ROWS * CELL);
        }

        for (int r = 0; r <= ROWS; r++) {
            double y = r * CELL;
            gc.strokeLine(0, y, COLS * CELL, y);
        }
    }

    private void drawAtoms(GraphicsContext gc) {
        int[][] board = logic.getBoard();
        int[][] owners = logic.getOwner();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int count = board[row][col];
                if (count <= 0) continue;

                double x = col * CELL;
                double y = row * CELL;

                int owner = owners[row][col];
                if (owner == 1) {
                    gc.setFill(Color.RED);
                } else if (owner == 2) {
                    gc.setFill(Color.BLUE);
                } else {
                    gc.setFill(Color.BLACK);
                }

                if (count == 1) {
                    gc.fillOval(x + CELL / 2.0 - 8, y + CELL / 2.0 - 8, 16, 16);
                } else if (count == 2) {
                    gc.fillOval(x + CELL / 3.0 - 8, y + CELL / 2.0 - 8, 16, 16);
                    gc.fillOval(x + 2 * CELL / 3.0 - 8, y + CELL / 2.0 - 8, 16, 16);
                } else {
                    gc.fillOval(x + CELL / 2.0 - 12, y + CELL / 2.0 - 12, 24, 24);
                }
            }
        }
    }


    private void redraw(GraphicsContext gc) {
        drawGrid(gc);
        drawAtoms(gc);
    }

    public static void main(String[] args) {
        launch();
    }
}
