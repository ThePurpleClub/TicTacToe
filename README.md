## Tic Tac Toe Game

### Play online

**[Play online](https://tictactoe-zcdv.onrender.com)**

The free Render instance may take about 30 seconds to wake up on the first visit.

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

### Web page

The same rules are served as a page: pick a board size from 1 to 20 (default 3), pick a mode, and click the grid. Human vs computer means you are X. Computer vs computer has Step and Auto-play. The win and tie lines match the console game.

```bash
mvn -q package
java -jar target/tic-tac-toe-1.0-SNAPSHOT.jar
```

Open http://localhost:8080. The port comes from the `PORT` environment variable and defaults to 8080.

The console game is unchanged: `java -cp target/classes tictactoe.Main` after `mvn -q compile`.

### Deploy

The Dockerfile builds that jar and starts it. [Render](https://render.com) and [Railway](https://railway.com) both set `PORT` for you.

1. Push this repository to GitHub.
2. Create a new web service from the repo and choose Docker. Render and Railway detect the Dockerfile.
3. Deploy. The service URL is the game. No extra start command is required.
