package tictactoe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One web game. Moves go through Board, wins through GameChecker,
 * and computer turns through ComputerPlayer.
 */
public class WebGame {
    private final String id;
    private final int mode;
    private final Board board;
    private final GameChecker checker;
    private final ComputerPlayer computerX;
    private final ComputerPlayer computerO;
    private char turn = 'X';

    public WebGame(String id, int size, int mode) {
        if (mode < 1 || mode > 3) {
            throw new IllegalArgumentException("Choice must be 1, 2, or 3.");
        }
        this.id = id;
        this.mode = mode;
        this.board = new Board(size);
        this.checker = new GameChecker(board, mode);
        this.computerX = new ComputerPlayer(board, 'X');
        this.computerO = new ComputerPlayer(board, 'O');
    }

    public String id() {
        return id;
    }

    public synchronized void humanMove(int row, int col) {
        if (mode == 3) {
            throw new IllegalArgumentException("The computers play this game.");
        }
        if (isOver()) {
            throw new IllegalArgumentException("The game is over.");
        }
        if (mode == 2 && turn != 'X') {
            throw new IllegalArgumentException("It is the computer's turn.");
        }
        placeHuman(row, col);
        if (mode == 2 && !isOver()) {
            computerO.playerPlays();
            advanceIfStillGoing();
        }
    }

    public synchronized void step() {
        if (mode != 3) {
            throw new IllegalArgumentException("Step is for computer vs computer.");
        }
        if (isOver()) {
            throw new IllegalArgumentException("The game is over.");
        }
        if (turn == 'X') {
            computerX.playerPlays();
        } else {
            computerO.playerPlays();
        }
        advanceIfStillGoing();
    }

    public synchronized void autoPlay() {
        if (mode != 3) {
            throw new IllegalArgumentException("Auto-play is for computer vs computer.");
        }
        int guard = board.getBoardSize() * board.getBoardSize();
        while (!isOver() && guard > 0) {
            if (turn == 'X') {
                computerX.playerPlays();
            } else {
                computerO.playerPlays();
            }
            advanceIfStillGoing();
            guard--;
        }
    }

    public synchronized Map<String, Object> view() {
        List<List<String>> cells = new ArrayList<>();
        for (int row = 0; row < board.getBoardSize(); row++) {
            List<String> line = new ArrayList<>();
            for (int col = 0; col < board.getBoardSize(); col++) {
                line.add(String.valueOf(board.getCell(row, col)));
            }
            cells.add(line);
        }
        String outcome = checker.outcomeMessage();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", id);
        body.put("size", board.getBoardSize());
        body.put("mode", mode);
        body.put("board", cells);
        body.put("over", outcome != null);
        body.put("message", outcome != null ? outcome : turnMessage());
        body.put("acceptsHumanMove", outcome == null && mode != 3 && (mode != 2 || turn == 'X'));
        return body;
    }

    private void placeHuman(int row, int col) {
        if (!board.isValidMove(row, col)) {
            if (row < 0 || col < 0 || row >= board.getBoardSize() || col >= board.getBoardSize()) {
                throw new IllegalArgumentException("That square is off the board.");
            }
            throw new IllegalArgumentException("That square is taken.");
        }
        board.placeMove(row, col, turn);
        advanceIfStillGoing();
    }

    private void advanceIfStillGoing() {
        if (!isOver()) {
            turn = turn == 'X' ? 'O' : 'X';
        }
    }

    private boolean isOver() {
        return checker.outcomeMessage() != null;
    }

    private String turnMessage() {
        if (mode == 2) {
            return turn == 'X' ? "Your turn" : "Computer's turn";
        }
        return "Player " + turn + "'s turn";
    }
}
