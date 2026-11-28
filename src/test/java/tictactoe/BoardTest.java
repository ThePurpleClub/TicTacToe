package tictactoe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    @Test
    void rejectsASizeOutsideThePlayableRange() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0));
        assertThrows(IllegalArgumentException.class, () -> new Board(-1));
        assertThrows(IllegalArgumentException.class, () -> new Board(Board.MAX_SIZE + 1));
    }

    @Test
    void placeMoveRejectsABadMarkOrAClosedSquare() {
        Board board = new Board(3);

        assertThrows(IllegalArgumentException.class, () -> board.placeMove(0, 0, 'A'));
        assertThrows(IllegalArgumentException.class, () -> board.placeMove(3, 0, 'X'));
        board.placeMove(0, 0, 'X');
        assertThrows(IllegalArgumentException.class, () -> board.placeMove(0, 0, 'O'));
        assertEquals('X', board.getCell(0, 0));
    }

    @Test
    void emptySquareIsAValidMove() {
        Board board = new Board(3);

        assertTrue(board.isValidMove(0, 0));
        assertTrue(board.isValidMove(2, 2));
    }

    @Test
    void takenSquareIsNotAValidMove() {
        Board board = new Board(3);
        board.placeMove(1, 1, 'X');

        assertFalse(board.isValidMove(1, 1));
        assertEquals('X', board.getCell(1, 1));
    }

    @Test
    void moveOffTheBoardIsNotValid() {
        Board board = new Board(3);

        assertFalse(board.isValidMove(-1, 0));
        assertFalse(board.isValidMove(0, -1));
        assertFalse(board.isValidMove(3, 0));
        assertFalse(board.isValidMove(0, 3));
    }

    @Test
    void boardIsFinishedOnlyWhenEverySquareIsFilled() {
        Board board = new Board(2);
        assertFalse(board.isFinished());

        board.placeMove(0, 0, 'X');
        board.placeMove(0, 1, 'O');
        board.placeMove(1, 0, 'O');
        assertFalse(board.isFinished());

        board.placeMove(1, 1, 'X');
        assertTrue(board.isFinished());
    }

    @Test
    void findsFullRowColumnAndBothDiagonals() {
        Board board = new Board(3);
        board.placeMove(1, 0, 'X');
        board.placeMove(1, 1, 'X');
        board.placeMove(1, 2, 'X');
        assertTrue(board.isRow('X', 1));
        assertFalse(board.isColumn('X', 0));

        Board column = new Board(3);
        column.placeMove(0, 2, 'O');
        column.placeMove(1, 2, 'O');
        column.placeMove(2, 2, 'O');
        assertTrue(column.isColumn('O', 2));

        Board diagonal = new Board(3);
        diagonal.placeMove(0, 0, 'X');
        diagonal.placeMove(1, 1, 'X');
        diagonal.placeMove(2, 2, 'X');
        assertTrue(diagonal.isDiagonal('X'));

        Board anti = new Board(3);
        anti.placeMove(0, 2, 'O');
        anti.placeMove(1, 1, 'O');
        anti.placeMove(2, 0, 'O');
        assertTrue(anti.isAntiDiagonal('O'));
    }
}
