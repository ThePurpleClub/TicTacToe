package tictactoe;

public class ComputerPlayer implements Player {
    private final Board board;
    private final char move;

    public ComputerPlayer(Board board, char move) {
        this.board = board;
        this.move = move;
    }

    public void playerPlays() {
        int computerMoveX;
        int computerMoveY;
        while (true) {
            computerMoveX = (int) (Math.random() * board.getBoardSize());
            computerMoveY = (int) (Math.random() * board.getBoardSize());
            if (board.isValidMove(computerMoveX, computerMoveY)) {
                break;
            }
        }
        System.out.println("*****************Computer's move*****************");
        placeMove(computerMoveX, computerMoveY, move);
    }

    private void placeMove(int x, int y, char mark) {
        if (!board.isValidMove(x, y)) {
            return;
        }
        board.placeMove(x, y, mark);
    }
}
