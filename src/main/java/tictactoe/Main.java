package tictactoe;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int size = promptForInt(sc, "Enter the size of your board:", 1, Integer.MAX_VALUE);
        int choice = promptForInt(
                sc,
                "Which way you wanna play, you dig? [1] human & human [2] human & computer [3] computer & computer",
                1,
                3);
        TicTacToeGame game = new TicTacToeGame(size, choice, sc);

        System.out.println("Board in the beginning:");
        game.printBoardNxN();

        while (true) {
            game.firstPlays();
            if (game.checkWinner()) {
                break;
            }
            game.printBoardNxN();
            game.secondPlays();
            if (game.checkWinner()) {
                break;
            }
            game.printBoardNxN();
        }
    }

    /**
     * Reads a whole line so a typo does not leave a bad token behind for the next read.
     */
    private static int promptForInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.println(prompt);
            if (!sc.hasNextLine()) {
                throw new IllegalStateException("No more input.");
            }
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Fall through and ask again.
            }
            System.out.println("try again.");
        }
    }
}
