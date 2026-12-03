import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class RatingManager {

    // Attribute
    // Connects each movieId to the user's Rating for that movie using a HashMap
    private final Map<Integer, Rating> ratingsByMovieId;

    // COnstructor
    public RatingManager() {
        this.ratingsByMovieId = new HashMap<>();
    }

    // Methods

    //Inserts a new Rating if the movieId has not been rated before.
    public void addRating(Rating rating) {
        if (rating == null) {
            return; // ignore null ratings
        }
        int movieId = rating.getMovieId();
        // Add or update the rating
        ratingsByMovieId.put(movieId, rating);

        // Save updated ratings to file
        FileParser.saveRatings("../data/my_ratings.txt", this);
    }

    //Updates the existing rating for the given movieId by setting a new score.
    //If no rating exists yet, a new one is created.
     
    public void updateRating(int movieId, int score) {
        Rating newRating = new Rating(movieId, score);
        ratingsByMovieId.put(movieId, newRating);
        // Save updated ratings to file
        FileParser.saveRatings("../data/my_ratings.txt", this);
    }

    // Returns the Rating for the given movieId, or null if no rating exists.
    public Rating getRating(int movieId) {
        return ratingsByMovieId.get(movieId);
    }

    //Checks if a rating exists for the given movieId.
    public boolean hasRating(int movieId) {
        return ratingsByMovieId.containsKey(movieId);
    }

    //Returns a collection of all Ratings.
    public Collection<Rating> getAllRatings() {
    return ratingsByMovieId.values();
}
}
