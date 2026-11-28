package tictactoe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ResourceLock("tictactoe.console")
class GameCheckerTest {

    @Test
    void unfinishedGameIsNotOver() {
        GameChecker checker = new GameChecker(new Board(3), 1);

        assertFalse(checker.checkWinner());
    }

    @Test
    void humanVersusHumanNamesTheWinningPlayer() {
        assertTrue(resultFor('X', 1).contains("Player X wins!"));
        assertTrue(resultFor('O', 1).contains("Player O wins!"));
    }

    @Test
    void humanVersusComputerUsesYouAndComputer() {
        String xWins = resultFor('X', 2);
        String oWins = resultFor('O', 2);

        assertTrue(xWins.contains("You win!"));
        assertFalse(xWins.contains("Player X wins!"));
        assertTrue(oWins.contains("Computer wins!"));
        assertFalse(oWins.contains("Player O wins!"));
    }

    @Test
    void computerVersusComputerNamesTheWinningPlayer() {
        String result = resultFor('X', 3);

        assertTrue(result.contains("Player X wins!"));
        assertFalse(result.contains("You win!"));
        assertFalse(result.contains("Computer wins!"));
    }

    @Test
    void fullBoardWithNoLineIsATie() {
        Board board = new Board(3);
        // X O X
        // X O O
        // O X X
        char[] marks = {'X', 'O', 'X', 'X', 'O', 'O', 'O', 'X', 'X'};
        int index = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                board.placeMove(row, col, marks[index++]);
            }
        }
        String output = capture(() -> assertTrue(new GameChecker(board, 3).checkWinner()));

        assertTrue(output.contains("It's a tie."));
        assertFalse(output.contains("You tie."));
        assertFalse(output.contains("wins!"));
    }

    private static String resultFor(char winner, int mode) {
        Board board = new Board(3);
        board.placeMove(0, 0, winner);
        board.placeMove(0, 1, winner);
        board.placeMove(0, 2, winner);
        return capture(() -> assertTrue(new GameChecker(board, mode).checkWinner()));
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
