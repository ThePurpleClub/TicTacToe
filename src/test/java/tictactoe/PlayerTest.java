package tictactoe;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ResourceLock("tictactoe.console")
class PlayerTest {

    private PrintStream originalOut;

    @BeforeEach
    void silenceOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void playerPlaysSkipsBadInputAndPlacesTheMark() {
        Board board = new Board(3);
        Scanner scanner = new Scanner(String.join("\n",
                "nope",
                "1",
                "9 9",
                "-1 0",
                "1 1"));
        new HumanPlayer(board, scanner, 'X').playerPlays();

        assertEquals('X', board.getCell(1, 1));
        assertEquals(' ', board.getCell(0, 0));
    }

    @Test
    void occupiedSquareIsRejectedAndTheNextLineIsUsed() {
        Board board = new Board(3);
        board.placeMove(0, 0, 'X');
        Scanner scanner = new Scanner("0 0\n2 1\n");

        new HumanPlayer(board, scanner, 'O').playerPlays();

        assertEquals('X', board.getCell(0, 0));
        assertEquals('O', board.getCell(2, 1));
    }

    @Test
    void secondPlayerDoesNotLoseAMoveAfterBadInput() {
        Board board = new Board(3);
        Scanner scanner = new Scanner("foo\n0 0\n1 1\n");
        HumanPlayer first = new HumanPlayer(board, scanner, 'X');
        HumanPlayer second = new HumanPlayer(board, scanner, 'O');

        first.playerPlays();
        second.playerPlays();

        assertEquals('X', board.getCell(0, 0));
        assertEquals('O', board.getCell(1, 1));
    }

    @Test
    void inputRunningOutDoesNotSpin() {
        Board board = new Board(3);
        HumanPlayer player = new HumanPlayer(board, new Scanner("abc\n"), 'X');

        assertThrows(IllegalStateException.class, player::playerPlays);
    }

    @Test
    void computerPlacesASingleMarkOnAnEmptySquare() {
        Board board = new Board(3);

        new ComputerPlayer(board, 'X').playerPlays();

        int marks = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (board.getCell(row, col) == 'X') {
                    marks++;
                }
            }
        }
        assertEquals(1, marks);
    }

    @Test
    void computerDoesNotOverwriteATakenSquare() {
        Board board = new Board(3);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (row != 2 || col != 1) {
                    board.placeMove(row, col, 'X');
                }
            }
        }

        new ComputerPlayer(board, 'O').playerPlays();

        assertEquals('O', board.getCell(2, 1));
        assertEquals('X', board.getCell(0, 0));
    }

    @Test
    void computerReturnsWhenTheBoardIsFull() {
        Board board = new Board(1);
        board.placeMove(0, 0, 'X');

        new ComputerPlayer(board, 'O').playerPlays();

        assertEquals('X', board.getCell(0, 0));
    }
}
