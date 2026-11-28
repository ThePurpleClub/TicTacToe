package tictactoe;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebServerTest {
    private static Javalin app;
    private static HttpClient client;
    private static ObjectMapper json;
    private static String base;

    @BeforeAll
    static void start() {
        app = WebMain.createApp();
        app.start(0);
        client = HttpClient.newHttpClient();
        json = new ObjectMapper();
        base = "http://localhost:" + app.port();
    }

    @AfterAll
    static void stop() {
        app.stop();
    }

    @Test
    void homePageIsServed() throws Exception {
        HttpResponse<String> response = get("/");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Tic Tac Toe"));
        assertTrue(response.body().contains("New game"));
        assertEquals(200, get("/app.js").statusCode());
        assertEquals(200, get("/style.css").statusCode());
    }

    @Test
    void newGameRejectsASizeOrModeOutsideTheRules() throws Exception {
        assertEquals(400, post("/api/games", "{\"size\":0,\"mode\":1}").statusCode());
        assertEquals(400, post("/api/games", "{\"size\":21,\"mode\":1}").statusCode());
        assertEquals(400, post("/api/games", "{\"size\":3,\"mode\":9}").statusCode());
    }

    @Test
    void humanGamePlaysToAWinAndATie() throws Exception {
        JsonNode game = created(3, 1);
        assertEquals("Player X's turn", game.get("message").asText());
        assertEquals(" ", game.get("board").get(0).get(0).asText());

        JsonNode won = play(game.get("id").asText(),
                new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}, {2, 2}});
        assertTrue(won.get("over").asBoolean());
        assertEquals("Player X wins!", won.get("message").asText());
        assertEquals("X", won.get("board").get(0).get(0).asText());
        assertEquals("X", won.get("board").get(2).get(2).asText());
        assertFalse(won.get("acceptsHumanMove").asBoolean());

        JsonNode tied = play(created(3, 1).get("id").asText(),
                new int[][] {{0, 0}, {0, 1}, {0, 2}, {1, 1}, {1, 0}, {1, 2}, {2, 1}, {2, 0}, {2, 2}});
        assertEquals("It's a tie.", tied.get("message").asText());
    }

    @Test
    void takenAndOffBoardMovesAreRejected() throws Exception {
        String id = created(3, 1).get("id").asText();
        assertEquals(200, post("/api/games/" + id + "/moves", "{\"row\":0,\"col\":0}").statusCode());
        HttpResponse<String> taken = post("/api/games/" + id + "/moves", "{\"row\":0,\"col\":0}");
        assertEquals(400, taken.statusCode());
        assertEquals("That square is taken.", json.readTree(taken.body()).get("error").asText());
        HttpResponse<String> off = post("/api/games/" + id + "/moves", "{\"row\":9,\"col\":0}");
        assertEquals(400, off.statusCode());
        assertEquals("That square is off the board.", json.readTree(off.body()).get("error").asText());
        assertEquals(404, get("/api/games/missing").statusCode());
    }

    @Test
    void humanVersusComputerAnswersAndCanWinOnATinyBoard() throws Exception {
        JsonNode game = created(3, 2);
        assertEquals("Your turn", game.get("message").asText());
        JsonNode after = json.readTree(post("/api/games/" + game.get("id").asText() + "/moves",
                "{\"row\":1,\"col\":1}").body());
        assertEquals("X", after.get("board").get(1).get(1).asText());
        assertEquals(1, count(after, "X"));
        assertEquals(1, count(after, "O"));
        assertEquals("Your turn", after.get("message").asText());

        JsonNode tiny = created(1, 2);
        JsonNode won = json.readTree(post("/api/games/" + tiny.get("id").asText() + "/moves",
                "{\"row\":0,\"col\":0}").body());
        assertEquals("You win!", won.get("message").asText());
    }

    @Test
    void computerVersusComputerStepsAndAutoPlays() throws Exception {
        JsonNode game = created(3, 3);
        assertEquals("Player X's turn", game.get("message").asText());
        assertFalse(game.get("acceptsHumanMove").asBoolean());
        assertEquals(400, post("/api/games/" + game.get("id").asText() + "/moves",
                "{\"row\":0,\"col\":0}").statusCode());

        JsonNode stepped = json.readTree(post("/api/games/" + game.get("id").asText() + "/step", "{}").body());
        assertEquals(1, count(stepped, "X"));
        assertEquals("Player O's turn", stepped.get("message").asText());

        JsonNode finished = json.readTree(post("/api/games/" + game.get("id").asText() + "/auto", "{}").body());
        assertTrue(finished.get("over").asBoolean());
        assertTrue(finished.get("message").asText().equals("Player X wins!")
                || finished.get("message").asText().equals("Player O wins!")
                || finished.get("message").asText().equals("It's a tie."));

        String humanId = created(3, 1).get("id").asText();
        assertEquals(400, post("/api/games/" + humanId + "/step", "{}").statusCode());
        assertEquals(400, post("/api/games/" + humanId + "/auto", "{}").statusCode());
    }

    private static JsonNode created(int size, int mode) throws Exception {
        HttpResponse<String> response = post("/api/games",
                "{\"size\":" + size + ",\"mode\":" + mode + "}");
        assertEquals(200, response.statusCode());
        return json.readTree(response.body());
    }

    private static JsonNode play(String id, int[][] moves) throws Exception {
        JsonNode latest = null;
        for (int[] move : moves) {
            HttpResponse<String> response = post("/api/games/" + id + "/moves",
                    "{\"row\":" + move[0] + ",\"col\":" + move[1] + "}");
            assertEquals(200, response.statusCode(), response.body());
            latest = json.readTree(response.body());
        }
        return latest;
    }

    private static int count(JsonNode state, String mark) {
        int marks = 0;
        for (JsonNode row : state.get("board")) {
            for (JsonNode cell : row) {
                if (mark.equals(cell.asText())) {
                    marks++;
                }
            }
        }
        return marks;
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
