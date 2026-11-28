package tictactoe;

public class Board {
    private final char[][] board;
    private final int boardSize;

    public Board(int boardSize) {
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
        board[x][y] = move;
    }

    public void printBoard() {
        String displayBoard = "";
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (j == boardSize - 1) {
                    displayBoard += board[i][j];
                } else {
                    displayBoard += board[i][j] + "|";
                }
            }
            if (i != boardSize - 1) {
                displayBoard += "\n";
                for (int j = 0; j < boardSize; j++) {
                    if (j == boardSize - 1) {
                        displayBoard += "-";
                    } else {
                        displayBoard += "-+";
                    }
                }
                displayBoard += "\n";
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
