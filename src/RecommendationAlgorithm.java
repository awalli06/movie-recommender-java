import java.util.*;



/*

This recommendation algorithm uses a content-based filtering approach (following ideas from task sheet).

It follows the planned implementation from the SDD, tweaking only when necessary. 
The system finds which movies the user likes to get the user's preferences (creating genre profile).
If the user has no ratings yet, the algorithm instead recommends the most popular movies overall (cold-start).
otherwise, it computes a similarity score based on genre profiles. 

All the movies are sorted in descending order of similarity & the top results are returned as recommendations.

Notes:

In the event of a tie, the algorithm uses popularity as a determining factor. 
 

*/

public class RecommendationAlgorithm implements RecommendationInterface {


    private final MovieCatalog movieCatalog;
    private final RatingManager ratingManager;



    public RecommendationAlgorithm(MovieCatalog movieCatalog, RatingManager ratingManager) {
        this.movieCatalog = movieCatalog;
        this.ratingManager = ratingManager;
    }

    @Override
    public List<Movie> getRecommendations(int maxResults) {
        List<Movie> movies = new ArrayList<>(movieCatalog.getAllMovies());
        //becuase moviecatalog is a collection, would need to change type

        List<Movie> likedMovies = new ArrayList<>();

        // step 1: find the liked movies (criteria is rating ≥ 4)
        for (Movie movie : movies) {
            if (ratingManager.hasRating(movie.getId())) {
                Rating rating = ratingManager.getRating(movie.getId());
                if (rating.getScore() >= 4) {
                    likedMovies.add(movie);
                }
            }
        }

        // step 2: if there are no liked movies, do the cold start  (just popular movies)
        if (likedMovies.isEmpty()) {
            return getTopPopularMovies(movies, maxResults);
        }

        // step 3: build genre preference profile
        Map<String, Integer> genrePreference = new HashMap<>(); //map as decided in the SDD
        for (Movie movie : likedMovies) {
            for (String genre : movie.getGenres()) {
                genrePreference.put(
                        genre,
                        genrePreference.getOrDefault(genre, 0) + 1
                        //if the map doesn't have the genre yet, set the count to 0 (before adding the 1 for the new like)
                );
            }
        }

        // step 4:  score all the unrated movies by genre similarity
        List<MovieScore> options = new ArrayList<>();

        for (Movie movie : movies) {
            if (ratingManager.hasRating(movie.getId())) {
                continue; // skip rated movies
            }

            int score = 0;
            for (String genre : movie.getGenres()) {
                if (genrePreference.containsKey(genre)) {
                    score += genrePreference.get(genre);
                }
            }

            if (score > 0) {
                options.add(new MovieScore(movie, score));
            }
        }

        // step 5: sort options in descending order (see SDD for more details) 
        // score -> avgRating -> numRatings 
         options.sort((a, b) -> {
            if (b.score != a.score) {
                return Integer.compare(b.score, a.score);
            }
            if (Double.compare(b.movie.getAvgRating(), a.movie.getAvgRating()) != 0) {
                return Double.compare(b.movie.getAvgRating(), a.movie.getAvgRating());
            }
            return Integer.compare(b.movie.getNumRatings(), a.movie.getNumRatings());
        });

        // step 6: return the top results
        List<Movie> recommendations = new ArrayList<>();
        int count = Math.min(maxResults, options.size()); //limit size in case

        for (int i = 0; i < count; i++) {
            recommendations.add(options.get(i).movie);
        }

        return recommendations;
    }

    // function that gets the top popular movies for the cold start 
    private List<Movie> getTopPopularMovies(List<Movie> movies, int maxResults) {
        List<Movie> sorted = new ArrayList<>(movies);

        //comparator to sort movies by avgRating
        sorted.sort((a, b) -> { 
            if (Double.compare(b.getAvgRating(), a.getAvgRating()) != 0) {
                return Double.compare(b.getAvgRating(), a.getAvgRating());
            }
            return Integer.compare(b.getNumRatings(), a.getNumRatings());
        });

        return sorted.subList(0, Math.min(maxResults, sorted.size()));
    }

    // class to store the similarity scores
    private static class MovieScore {
        Movie movie;
        int score;

        MovieScore(Movie movie, int score) { 
            this.movie = movie;
            this.score = score;
        }
    }
}
