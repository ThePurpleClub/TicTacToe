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

    /**
     * The win or tie text for the current board, or null while the game is still going.
     * Mode 2 says "You win!" or "Computer wins!". The other modes name the player.
     */
    public String outcomeMessage() {
        if (haveYouWon('X')) {
            return winMessage('X');
        }
        if (haveYouWon('O')) {
            return winMessage('O');
        }
        if (!board.isFinished()) {
            return null;
        }
        return "It's a tie.";
    }

    public boolean checkWinner() {
        String message = outcomeMessage();
        if (message == null) {
            return false;
        }
        board.printBoard();
        System.out.println(message);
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
