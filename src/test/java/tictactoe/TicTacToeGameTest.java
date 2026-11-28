package tictactoe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ResourceLock("tictactoe.console")
class TicTacToeGameTest {

    @Test
    void createsAGameForEachMode() {
        assertFalse(capture(() -> new TicTacToeGame(4, 1).printBoardNxN()).isEmpty());
        new TicTacToeGame(3, 2, new Scanner(""));
        new TicTacToeGame(3, 3);
    }

    @Test
    void rejectsABadSizeOrMode() {
        assertThrows(IllegalArgumentException.class, () -> new TicTacToeGame(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new TicTacToeGame(Board.MAX_SIZE + 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new TicTacToeGame(3, 4));
    }

    @Test
    void humanVersusHumanCanEndInAWin() {
        String input = String.join("\n",
                "0 0",
                "1 0",
                "1 1",
                "0 1",
                "2 2");
        TicTacToeGame game = new TicTacToeGame(3, 1, new Scanner(input));

        String output = play(game);

        assertTrue(output.contains("Player X wins!"));
        assertFalse(output.contains("Computer wins!"));
    }

    @Test
    void humanVersusHumanCanEndInATie() {
        // X O X
        // X O O
        // O X X
        String input = String.join("\n",
                "0 0",
                "0 1",
                "0 2",
                "1 1",
                "1 0",
                "1 2",
                "2 1",
                "2 0",
                "2 2");
        TicTacToeGame game = new TicTacToeGame(3, 1, new Scanner(input));

        String output = play(game);

        assertTrue(output.contains("It's a tie."));
    }

    @Test
    void humanVersusComputerFinishes() {
        TicTacToeGame game = new TicTacToeGame(3, 2, new Scanner(everySquare(3)));

        String output = play(game);

        assertTrue(isGameOverMessage(output));
    }

    @Test
    void computerVersusComputerFinishes() {
        TicTacToeGame game = new TicTacToeGame(3, 3);

        String output = play(game);

        assertTrue(isGameOverMessage(output));
    }

    @Test
    void humanVersusComputerCanWinAndTie() {
        assertBothOutcomes(2);
    }

    @Test
    void computerVersusComputerCanWinAndTie() {
        assertBothOutcomes(3);
    }

    private static void assertBothOutcomes(int mode) {
        boolean win = false;
        boolean tie = false;
        for (int attempt = 0; attempt < 500 && !(win && tie); attempt++) {
            TicTacToeGame game = mode == 2
                    ? new TicTacToeGame(3, mode, new Scanner(everySquare(3)))
                    : new TicTacToeGame(3, mode);
            String output = play(game);
            if (output.contains("It's a tie.")) {
                tie = true;
            } else if (output.contains("You win!") || output.contains("wins!")) {
                win = true;
            } else {
                throw new AssertionError("Game ended without a win or a tie:\n" + output);
            }
        }
        assertTrue(win, "expected at least one win");
        assertTrue(tie, "expected at least one tie");
    }

    private static boolean isGameOverMessage(String output) {
        return output.contains("Player X wins!")
                || output.contains("Player O wins!")
                || output.contains("You win!")
                || output.contains("Computer wins!")
                || output.contains("It's a tie.");
    }

    private static String everySquare(int size) {
        StringBuilder input = new StringBuilder();
        for (int pass = 0; pass < size * size; pass++) {
            for (int row = 0; row < size; row++) {
                for (int col = 0; col < size; col++) {
                    input.append(row).append(' ').append(col).append('\n');
                }
            }
        }
        return input.toString();
    }

    private static String play(TicTacToeGame game) {
        return capture(() -> {
            int guard = 0;
            while (guard++ < 100) {
                game.firstPlays();
                if (game.checkWinner()) {
                    return;
                }
                game.secondPlays();
                if (game.checkWinner()) {
                    return;
                }
            }
            throw new AssertionError("game did not finish");
        });
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
            return buffer.toString();
        } finally {
            System.setOut(original);
        }
    }
}
