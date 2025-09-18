import static spark.Spark.*;
import com.google.gson.Gson;
import java.util.*;

public class MoviePortal {

    static class Movie {
        int id;
        String title;
        String image;
        boolean[][] classicSeats;
        boolean[] reclinerSeats;

        Movie(int id, String title, String image) {
            this.id = id;
            this.title = title;
            this.image = image;
            this.classicSeats = new boolean[11][15]; // each movie has its own
            this.reclinerSeats = new boolean[13];
        }
    }

    static class SeatsResponse {
        boolean[][] classic;
        boolean[] recliner;

        SeatsResponse(boolean[][] classic, boolean[] recliner) {
            this.classic = classic;
            this.recliner = recliner;
        }
    }

    private static List<Movie> movies = new ArrayList<>();

    public static void main(String[] args) {
        port(4567);
        staticFiles.location("public");

        movies = Arrays.asList(
                new Movie(1, "The First Adventure", "paste your image link here"),
                new Movie(2, "Space Chronicles", "paste your image link here"),
                new Movie(3, "Mystery of the Lake", "paste your image link here"),
                new Movie(4, "The Last Stand", "paste your image link here")
        );

        Gson gson = new Gson();

        // API: list movies
        get("/api/movies", (req, res) -> {
            res.type("application/json");
            return gson.toJson(movies);
        });

        // API: get seats for a movie
        get("/api/movies/:id/seats", (req, res) -> {
            res.type("application/json");
            int id = Integer.parseInt(req.params(":id"));
            Movie movie = findMovieById(id);
            if (movie == null) {
                res.status(404);
                return "Movie not found";
            }
            return gson.toJson(new SeatsResponse(movie.classicSeats, movie.reclinerSeats));
        });

        // API: book seats
        post("/api/movies/:id/book", (req, res) -> {
            res.type("application/json");
            int id = Integer.parseInt(req.params(":id"));
            Movie movie = findMovieById(id);
            if (movie == null) {
                res.status(404);
                return "Movie not found";
            }

            Map body = gson.fromJson(req.body(), Map.class);
            List<String> cl = (List<String>) body.getOrDefault("classic", new ArrayList<>());
            List<String> rec = (List<String>) body.getOrDefault("recliner", new ArrayList<>());

            // Update classic seats
            for (String seat : cl) {
                char rowChar = seat.charAt(0); // e.g. 'A'
                int rowIndex = 'K' - rowChar;  // K=0, J=1, ..., A=10
                int num = Integer.parseInt(seat.substring(1));
                int colIndex = 15 - num;       // seat 15→0, ... 1→14
                if (rowIndex >= 0 && rowIndex < 11 && colIndex >= 0 && colIndex < 15) {
                    movie.classicSeats[rowIndex][colIndex] = true;
                }
            }

            // Update recliner seats (L13..L01)
            for (String seat : rec) {
                int num = Integer.parseInt(seat.substring(1));
                int index = 13 - num; // L13 -> 0, L01 -> 12
                if (index >= 0 && index < 13) {
                    movie.reclinerSeats[index] = true;
                }
            }

            return gson.toJson(new SeatsResponse(movie.classicSeats, movie.reclinerSeats));
        });

        // Route: booking page
        get("/movie/:id", (req, res) -> {
            res.redirect("/seat.html?id=" + req.params(":id"));
            return null;
        });

        get("/health", (req, res) -> "ok");
    }

    private static Movie findMovieById(int id) {
        return movies.stream().filter(m -> m.id == id).findFirst().orElse(null);
    }
}
