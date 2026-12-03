import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class MovieCatalog {

    // Attributes
    // Stores all movies at startup
    private final Map<Integer, Movie> moviesById;

    //Constructor
    public MovieCatalog() {
        this.moviesById = new HashMap<>();
    }

    //Methods

    //Adds a new Movie to the catalog.
    public void addMovie(Movie movie) {
        if (movie == null) {
            return; 
        }
        moviesById.put(movie.getId(), movie);
    }

    //Getter for a Movie by its ID.
    public Movie getMovieById(int id) {
        return moviesById.get(id);
    }

    //Returns a collection of all Movies in the catalog in a list.
    public Collection<Movie> getAllMovies() {
        return moviesById.values();
    }
}
