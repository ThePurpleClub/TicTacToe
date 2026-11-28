package tictactoe;

public class GameChecker {
    private final Board board;
    private final int mode;

    public GameChecker(Board board, int mode) {
        this.board = board;
        this.mode = mode;
    }

    public boolean haveYouWon(char move) {
        for (int i = 0; i < board.getBoardSize(); i++) {
            if (board.isColumn(move, i) || board.isRow(move, i)) {
                return true;
            }
        }
        return board.isDiagonal(move) || board.isAntiDiagonal(move);
    }

    public boolean checkWinner() {
        if (haveYouWon('X')) {
            board.printBoard();
            System.out.println(winMessage('X'));
            return true;
        }
        if (haveYouWon('O')) {
            board.printBoard();
            System.out.println(winMessage('O'));
            return true;
        }
        if (!board.isFinished()) {
            return false;
        }
        board.printBoard();
        System.out.println("It's a tie.");
        return true;
    }

    /**
     * Mode 2 is a person (X) against the computer (O).
     * The other modes name the winner by mark, since both sides are the same kind of player.
     */
    private String winMessage(char mark) {
        if (mode == 2) {
            if (mark == 'X') {
                return "You win!";
            }
            return "Computer wins!";
        }
        return "Player " + mark + " wins!";
    }
}
