package org.example.atoms;

import java.util.ArrayDeque;
import java.util.Queue;

import static org.example.atoms.HelloApplication.COLS;
import static org.example.atoms.HelloApplication.ROWS;

public class Logic {
    private int[][] board = new int[ROWS][COLS];
    private int[][] owner = new int[ROWS][COLS];

    private int currentPlayer = 1;
    private boolean player1Started = false;
    private boolean player2Started = false;
    private int winner = 0;

    private int criticalMass(int row, int col) {
        boolean top = row == 0;
        boolean bottom = row == ROWS - 1;
        boolean left = col == 0;
        boolean right = col == COLS - 1;

        int edges = 0;
        if (top) {
            edges++;
        }
        if (bottom) {
            edges++;
        }
        if (left) {
            edges++;
        }
        if (right) {
            edges++;
        }

        if (edges == 2) {
            return 2;
        }
        if (edges == 1) {
            return 3;
        }
        return 4;
    }

    public boolean addAtom(int row, int col) {
        if (winner != 0) {
            return false;
        }

        if (owner[row][col] != 0 && owner[row][col] != currentPlayer) {
            return false;
        }

        board[row][col]++;
        owner[row][col] = currentPlayer;

        if (currentPlayer == 1) {
            player1Started = true;
        } else if (currentPlayer == 2) {
            player2Started = true;
        }

        if (board[row][col] >= criticalMass(row, col)) {
            explode(row, col);
        }

        int w = computeWinner();
        if (w != 0) {
            winner = w;
        }

        return true;
    }

    private void explode(int startRow, int startCol) {
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startRow, startCol});

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int row = cell[0];
            int col = cell[1];

            if (board[row][col] < criticalMass(row, col)) {
                continue;
            }

            int max = criticalMass(row, col);

            board[row][col] -= max;
            if (board[row][col] < 0) {
                board[row][col] = 0;
            }

            if (board[row][col] == 0) {
                owner[row][col] = 0;
            } else {
                owner[row][col] = currentPlayer;
            }

            int[][] neighbors = {
                    {row - 1, col},
                    {row + 1, col},
                    {row, col - 1},
                    {row, col + 1}
            };

            for (int[] n : neighbors) {
                int nr = n[0];
                int nc = n[1];

                if (nr < 0 || nr >= ROWS || nc < 0 || nc >= COLS) continue;

                board[nr][nc]++;
                owner[nr][nc] = currentPlayer;

                if (board[nr][nc] >= criticalMass(nr, nc)) {
                    queue.add(new int[]{nr, nc});
                }
            }
        }
    }

    private int computeWinner() {
        if (!player1Started || !player2Started) {
            return 0;
        }

        boolean has1 = false;
        boolean has2 = false;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] <= 0) continue;

                if (owner[r][c] == 1) has1 = true;
                if (owner[r][c] == 2) has2 = true;
            }
        }

        if (has1 && !has2) {
            return 1;
        }
        if (!has1 && has2) {
            return 2;
        }
        return 0;
    }

    public void nextPlayer() {
        if (winner != 0) return;
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public int getWinner() {
        return winner;
    }

    public int[][] getBoard() {
        return board;
    }

    public int[][] getOwner() {
        return owner;
    }
}
