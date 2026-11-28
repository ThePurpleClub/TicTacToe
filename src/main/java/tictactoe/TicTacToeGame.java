package tictactoe;

import java.util.Scanner;

public class TicTacToeGame {
    private final Board board;
    private final GameChecker checker;
    private final Player first;
    private final Player second;

    public TicTacToeGame(int size, int choice) {
        this(size, choice, new Scanner(System.in));
    }

    public TicTacToeGame(int size, int choice, Scanner scanner) {
        if (size < 1) {
            throw new IllegalArgumentException("Board size must be at least 1.");
        }
        this.board = new Board(size);
        this.checker = new GameChecker(board, choice);
        // 1 human vs human, 2 human vs computer, 3 computer vs computer.
        // X always goes first.
        switch (choice) {
            case 1:
                first = new HumanPlayer(board, scanner, 'X');
                second = new HumanPlayer(board, scanner, 'O');
                break;
            case 2:
                first = new HumanPlayer(board, scanner, 'X');
                second = new ComputerPlayer(board, 'O');
                break;
            case 3:
                first = new ComputerPlayer(board, 'X');
                second = new ComputerPlayer(board, 'O');
                break;
            default:
                throw new IllegalArgumentException("Choice must be 1, 2, or 3.");
        }
    }

    public void printBoardNxN() {
        board.printBoard();
    }

    public void firstPlays() {
        first.playerPlays();
    }

    public void secondPlays() {
        second.playerPlays();
    }

    public boolean checkWinner() {
        return checker.checkWinner();
    }
}
