import java.util.List;

public class Movie {

    //Attributes
    private final int id;
    private final String title;
    private final String director;
    private final int year;
    private final List<String> genres;
    private final double avgRating;
    private final int numRatings;

    //main constructor
    public Movie(int id, String title, String director, int year,
                 List<String> genres, double avgRating, int numRatings) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.year = year;
        this.genres = genres;
        this.avgRating = avgRating;
        this.numRatings = numRatings;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public int getYear() {
        return year;
    }

    public List<String> getGenres() {
        return genres;
    }

    public double getAvgRating() {
        return avgRating;
    }

    public int getNumRatings() {
        return numRatings;
    }

}
