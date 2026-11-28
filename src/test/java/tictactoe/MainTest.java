package tictactoe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ResourceLock("tictactoe.console")
class MainTest {

    @Test
    void createAndPlayToAWinAfterBadInput() {
        String input = String.join("\n",
                "abc",
                "0",
                "21",
                "3",
                "9",
                "1",
                "nope",
                "5 5",
                "0 0",
                "1 0",
                "1 1",
                "0 1",
                "2 2") + "\n";

        String output = runMain(input);

        assertTrue(output.contains("Player X wins!"));
        assertTrue(output.contains("try again."));
    }

    @Test
    void playToATie() {
        String input = String.join("\n",
                "3",
                "1",
                "0 0",
                "0 1",
                "0 2",
                "1 1",
                "1 0",
                "1 2",
                "2 1",
                "2 0",
                "2 2") + "\n";

        String output = runMain(input);

        assertTrue(output.contains("It's a tie."));
        assertTrue(output.contains("Board in the beginning:"));
    }

    private static String runMain(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        System.setOut(new PrintStream(buffer));
        try {
            Main.main(new String[] {});
            return buffer.toString();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}
