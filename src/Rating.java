public class Rating {

    // Attributes
    private final int movieId;
    private final int score;

    // Main Constructpr
    public Rating(int movieId, int score) {
        this.movieId = movieId;
        this.score = score;
    }

    // Getter
    public int getMovieId() {
        return movieId;
    }

    public int getScore() {
        return score;
    }

}
