package tictactoe;

public class ComputerPlayer implements Player {
    private final Board board;
    private final char move;

    public ComputerPlayer(Board board, char move) {
        this.board = board;
        this.move = move;
    }

    public void playerPlays() {
        int size = board.getBoardSize();
        int computerMoveX = -1;
        int computerMoveY = -1;
        for (int row = 0; row < size && computerMoveX < 0; row++) {
            for (int col = 0; col < size; col++) {
                if (board.isValidMove(row, col)) {
                    computerMoveX = row;
                    computerMoveY = col;
                    break;
                }
            }
        }
        if (computerMoveX < 0) {
            return;
        }
        for (int attempt = 0; attempt < size * size; attempt++) {
            int x = (int) (Math.random() * size);
            int y = (int) (Math.random() * size);
            if (board.isValidMove(x, y)) {
                computerMoveX = x;
                computerMoveY = y;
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
