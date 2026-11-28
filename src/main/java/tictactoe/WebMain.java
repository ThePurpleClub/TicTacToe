package tictactoe;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WebMain {
    private static final Map<String, WebGame> GAMES = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        createApp().start(port());
    }

    public static int port() {
        String fromEnv = System.getenv("PORT");
        if (fromEnv == null || fromEnv.isBlank()) {
            return 8080;
        }
        return Integer.parseInt(fromEnv.trim());
    }

    public static Javalin createApp() {
        Javalin app = Javalin.create(config -> config.staticFiles.add("/public"));

        app.post("/api/games", ctx -> {
            NewGameRequest request = ctx.bodyAsClass(NewGameRequest.class);
            WebGame game = new WebGame(UUID.randomUUID().toString(), request.size, request.mode);
            GAMES.put(game.id(), game);
            ctx.json(game.view());
        });

        app.get("/api/games/{id}", ctx -> ctx.json(find(ctx.pathParam("id")).view()));

        app.post("/api/games/{id}/moves", ctx -> {
            MoveRequest request = ctx.bodyAsClass(MoveRequest.class);
            WebGame game = find(ctx.pathParam("id"));
            game.humanMove(request.row, request.col);
            ctx.json(game.view());
        });

        app.post("/api/games/{id}/step", ctx -> {
            WebGame game = find(ctx.pathParam("id"));
            game.step();
            ctx.json(game.view());
        });

        app.post("/api/games/{id}/auto", ctx -> {
            WebGame game = find(ctx.pathParam("id"));
            game.autoPlay();
            ctx.json(game.view());
        });

        app.exception(IllegalArgumentException.class, (exception, ctx) ->
                ctx.status(HttpStatus.BAD_REQUEST).json(Map.of("error", exception.getMessage())));
        app.exception(MissingGame.class, (exception, ctx) ->
                ctx.status(HttpStatus.NOT_FOUND).json(Map.of("error", exception.getMessage())));
        return app;
    }

    private static WebGame find(String id) {
        WebGame game = GAMES.get(id);
        if (game == null) {
            throw new MissingGame();
        }
        return game;
    }

    public static class NewGameRequest {
        public int size = 3;
        public int mode = 1;
    }

    public static class MoveRequest {
        public int row;
        public int col;
    }

    private static final class MissingGame extends RuntimeException {
        MissingGame() {
            super("No game with that id.");
        }
    }
}
