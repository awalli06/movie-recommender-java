import java.util.List;

public class App {

    // === Attributes for managers / parsers / recommenders / controllers / loggers ===
    private MovieCatalog movieCatalog;
    private RatingManager ratingManager;
    private FileParser fileParser;
    private RecommendationInterface recommender;
    private CLIController cliController;
    private ErrorLogger errorLogger;

    // === File path attributes ===
    private final String moviesFilePath;
    private final String ratingsFilePath;

    // Default log file path for the ErrorLogger
    private static final String DEFAULT_LOG_FILE = "../data/errors.log";

    // === Main constructor ===
    public App(String moviesFilePath, String ratingsFilePath) {

        // Set file paths
        this.moviesFilePath = moviesFilePath;
        this.ratingsFilePath = ratingsFilePath;

        // Initialize logger and parser
        this.errorLogger = new ErrorLogger(DEFAULT_LOG_FILE);
        this.fileParser = new FileParser(errorLogger);

        // Initialize empty managers
        this.movieCatalog = new MovieCatalog();
        this.ratingManager = new RatingManager();
    }

    // Startup and load all the movie and rating data
    public void initializeData() {

        // Create a movie list and load movies from file
        List<Movie> movies = fileParser.loadMovies(moviesFilePath);

        // Add each movie to the catalog one by one
        for (Movie movie : movies) {
            movieCatalog.addMovie(movie);
        }

        // Create a rating list and load ratings from file
        List<Rating> ratings = fileParser.loadRatings(ratingsFilePath);

        // Add each rating to the rating manager one by one
        for (Rating rating : ratings) {
            ratingManager.addRating(rating);
        }
    }

    // Start the recommendation algorithm
    public void initializeRecommender() {
        this.recommender = new RecommendationAlgorithm(movieCatalog, ratingManager);
    }

    // Start the CLI controller
    public void initializeCLI() {
        this.cliController = new CLIController(ratingManager, recommender, errorLogger, movieCatalog);
    }

    // Run the program
    public void runProgram() {

        // Startup sequence
        initializeData();
        initializeRecommender();
        initializeCLI();

        // Start the CLI allowing for user input
        cliController.start();
    }

    // Main method
    public static void main(String[] args) {

        // Default file paths
        String moviesFilePath = "../data/movies.txt";
        String ratingsFilePath = "../data/my_ratings.txt";

        // Check for command line arguments to override default file paths
        if (args.length >= 2) {
            moviesFilePath = args[0];
            ratingsFilePath = args[1];
        }

        // Create app instance and run program
        App application = new App(moviesFilePath, ratingsFilePath);
        application.runProgram();
    }
}
