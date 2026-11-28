## Tic Tac Toe Game

A console tic-tac-toe game on an N by N board. Get your mark in a full row, column, or diagonal.

You need Java 17 or newer and Maven 3.

### Build

```bash
mvn compile
```

### Run

```bash
mvn -q compile
java -cp target/classes tictactoe.Main
```

The game asks for a board size from 1 to 20, then a mode:

1. Human vs human
2. Human vs computer (you are X and go first)
3. Computer vs computer

Enter a move as two numbers, row then column, starting at 0. On a 3x3 board the top-left square is `0 0` and the bottom-right square is `2 2`. If the line is not two numbers, the square is off the board, or it is already taken, the game asks again.

### Test

```bash
mvn test
```
