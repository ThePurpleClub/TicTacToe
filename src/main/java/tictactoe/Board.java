package tictactoe;

public class Board {
    /** Largest board that still fits comfortably in a console window. */
    public static final int MAX_SIZE = 20;

    private final char[][] board;
    private final int boardSize;

    public Board(int boardSize) {
        if (boardSize < 1 || boardSize > MAX_SIZE) {
            throw new IllegalArgumentException("Board size must be from 1 to " + MAX_SIZE + ".");
        }
        this.boardSize = boardSize;
        this.board = new char[boardSize][boardSize];
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                this.board[i][j] = ' ';
            }
        }
    }

    public int getBoardSize() {
        return boardSize;
    }

    public char getCell(int x, int y) {
        return board[x][y];
    }

    /**
     * A move is valid when the square is on the board and still empty.
     */
    public boolean isValidMove(int x, int y) {
        if (x < 0 || y < 0 || x >= boardSize || y >= boardSize) {
            return false;
        }
        return board[x][y] == ' ';
    }

    public void placeMove(int x, int y, char move) {
        if (move != 'X' && move != 'O') {
            throw new IllegalArgumentException("Mark must be X or O.");
        }
        if (!isValidMove(x, y)) {
            throw new IllegalArgumentException("That square is not open.");
        }
        board[x][y] = move;
    }

    public void printBoard() {
        StringBuilder displayBoard = new StringBuilder();
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                displayBoard.append(board[i][j]);
                if (j != boardSize - 1) {
                    displayBoard.append('|');
                }
            }
            if (i != boardSize - 1) {
                displayBoard.append('\n');
                for (int j = 0; j < boardSize; j++) {
                    displayBoard.append('-');
                    if (j != boardSize - 1) {
                        displayBoard.append('+');
                    }
                }
                displayBoard.append('\n');
            }
        }
        System.out.println(displayBoard);
    }

    public boolean isDiagonal(char move) {
        for (int row = 0; row < board.length; row++) {
            if (board[row][row] != move) {
                return false;
            }
        }
        return true;
    }

    public boolean isAntiDiagonal(char move) {
        for (int row = 0; row < board.length; row++) {
            if (board[row][boardSize - row - 1] != move) {
                return false;
            }
        }
        return true;
    }

    public boolean isColumn(char move, int j) {
        for (int row = 0; row < board.length; row++) {
            if (board[row][j] != move) {
                return false;
            }
        }
        return true;
    }

    public boolean isRow(char move, int i) {
        for (int col = 0; col < board.length; col++) {
            if (board[i][col] != move) {
                return false;
            }
        }
        return true;
    }

    public boolean isFinished() {
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] != 'X' && board[i][j] != 'O') {
                    return false;
                }
            }
        }
        return true;
    }
}
