package tictactoe;

import java.util.Scanner;

public class HumanPlayer implements Player {
    private final Board board;
    private final Scanner sc;
    private final char move;

    public HumanPlayer(Board board, Scanner sc, char move) {
        this.board = board;
        this.sc = sc;
        this.move = move;
    }

    public void playerPlays() {
        int humanMoveX;
        int humanMoveY;
        while (true) {
            System.out.println("Player " + move + ", enter your x y coordinates.");
            int[] coordinates = readCoordinates();
            if (coordinates == null) {
                System.out.println("try again.");
                continue;
            }
            humanMoveX = coordinates[0];
            humanMoveY = coordinates[1];
            if (!board.isValidMove(humanMoveX, humanMoveY)) {
                System.out.println("try again.");
                continue;
            }
            break;
        }
        System.out.println("**************Your Move*************");
        placeMove(humanMoveX, humanMoveY, move);
    }

    /**
     * Reads one line and expects two whole numbers.
     * Returns null when the line is missing numbers so the caller can ask again.
     * A bad token is consumed with the line, so the next prompt starts clean.
     */
    private int[] readCoordinates() {
        if (!sc.hasNextLine()) {
            throw new IllegalStateException("No more input.");
        }
        String line = sc.nextLine().trim();
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            return null;
        }
        try {
            return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void placeMove(int x, int y, char mark) {
        if (!board.isValidMove(x, y)) {
            return;
        }
        board.placeMove(x, y, mark);
    }
}
