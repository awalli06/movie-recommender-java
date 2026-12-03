import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CLIController {
    
    //Attributes for managers /scanner /error logger
    private final RatingManager ratingManager;
    private final RecommendationInterface recommend;
    private final Scanner scannerinput;
    private final ErrorLogger errorLogger;
    private final MovieCatalog movieCatalog;

    //Constructor
    public CLIController(RatingManager ratingManager, RecommendationInterface recommend, ErrorLogger errorLogger, MovieCatalog movieCatalog) {
        //check if ratingManager is null to prevent null pointer exeptions
        if(ratingManager == null){
            System.err.println("Error: Rating manager cannot be null");
            //throws illegal argument exception
            throw new IllegalArgumentException("Rating manager cannot be null");
        }
        
        //check if recommend interface is null
        if(recommend == null){
            System.err.println("Error: Recommendation interface cannot be null");
            //throws illegal argument exception
            throw new IllegalArgumentException("Recommendation interface cannot be null");
        }
        
        this.ratingManager = ratingManager;
        this.recommend = recommend;
        this.scannerinput = new Scanner(System.in);
        this.movieCatalog = movieCatalog;
        this.errorLogger = errorLogger;
    }

    //Start method
    public void start() {

        //Welcome message and instructions
        System.out.println("Welcome to the Movie Recommendation System!");
        System.out.println("Type `help` to see available commands.");
        System.out.println("Type `exit` to quit the application.");

        while(true){
            try{
                //Prompt for input
                System.out.print("> ");

                //Check if there is a next line
                if(!scannerinput.hasNextLine()){
                    System.out.println("Input stream closed. Exiting application.");
                    break;
                }

                //Read and trim the input line
                String line = scannerinput.nextLine().trim();

                //Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                //Exit command check
                if (line.equalsIgnoreCase("Exit") || line.equalsIgnoreCase("Quit")) {
                    System.out.println("Exiting the application. Goodbye!");
                    break;
                }

                //Process the command using the line variable created above
                processCommand(line);
                
            } catch(Exception e){
                //catch any unexpected errors during command processing
                //get message from exception and log it
                logError("Unexpected error in CLI start loop: " + e.getMessage());
                System.out.println("An unexpected error occurred.");
                System.out.println("Please try again or type 'help' for available commands.");
            }
        }
        
        //close the scanner to prevent resource leaks
        try {
            scannerinput.close();
        } catch (Exception e) {
            //logs any errors during scanner closing
            logWarning("Error closing scanner: " + e.getMessage());
        }
    }

    //Process command method
    public void processCommand(String commandLine) {
        //check if commandLine is null or empty
        if(commandLine == null || commandLine.isEmpty()){
            System.out.println("Error: command cannot be empty");
            return;
        }

        //Split command line into parts using Regex for whitespace
        String[] parts = commandLine.trim().split("\\s+");

        //Check if parts length is 0 and if so return nothing
        if (parts.length == 0) {
            return;
        }

        //Convert the command in lowercase
        String command = parts[0].toLowerCase();

        //Switch case for commands to handle different commands
        switch(command){

            // UpdateRating and AddRating case
            case "updaterating":
            case "addrating":

                // Check if there are enough parts for movieId and score
                if (parts.length < 3){
                    // Print usage message if not enough parts (edited later for error logging)
                    System.out.println("Usage: updateRating <movieId> <score>");
                    System.out.println("Example: updateRating 42 5");
                    return;
                }

                try {
                    //try to parse movieId and score from command parts
                    int movieID = Integer.parseInt(parts[1]);
                    int score = Integer.parseInt(parts[2]);
                    //call handleUpdateRating method
                    handleUpdateRating(movieID, score);
                } catch (NumberFormatException e) {
                    //catch number format exceptions for invalid integers
                    //log the error and print message to user
                    System.out.println("Invalid movie ID or score. Please enter numeric values.");
                    System.out.println("Example: updateRating 42 5");
                    logWarning("Number format error in updateRating command: " + commandLine);
                } catch (Exception e){
                    //catch any other unexpected errors and log them
                    logError("Error updating rating: " + e.getMessage());
                    System.out.println("Error updating rating. Please try again.");
                }
                break;

            // Recommend case for recommendation engine
            case "recommend":
                int Maxrec = 10; // default max value for recommendations
                //check if the number of parts is enough to parse the max recommendations
                if (parts.length >= 2) {
                    //try to parse the max recommendations from the second part
                    //if it fails, print an error message and use the default value
                    try {
                        Maxrec = Integer.parseInt(parts[1]);
                        //check if maxrec is negitive or zero
                        if(Maxrec <= 0){
                            System.out.println("Number of recommendations must be positive. Using default value of 10.");
                            Maxrec = 10;
                        }
                        //check if maxrec is unreasonably large
                        if(Maxrec > 100){
                            System.out.println("Number of recommendations is too large (max 100). Using 100.");
                            Maxrec = 100;
                        }
                    } catch (NumberFormatException e) {
                        //catch number format exceptions for invalid integers and log them
                        System.out.println("Invalid number for recommendations. Using default value of 10.");
                        System.out.println("Example: recommend 5");
                        logWarning("Number format error in recommend command: " + commandLine);
                    }
                }
                //call handleRecommend method with try-catch
                try{
                    handleRecommend(Maxrec);
                } catch(Exception e){
                    //catch any unexpected errors and log them
                    logError("Error getting recommendations: " + e.getMessage());
                    System.out.println("Error getting recommendations. Please try again.");
                }
                break;

            // ListMovies and List case
            case "listmovies":
            case "list":
                try {
                    //call handleListMovies method
                    handleListMovies();
                //catch any exceptions and log them
                } catch (Exception e) {
                    logError("Error listing movies: " + e.getMessage());
                    System.out.println("An error occurred while listing movies.");
                }
                break;

            // Help case to call printHelp method which prints available commands
            case "help":
                printHelp();
                break;

            // Default case for unknown commands + help suggestion
            default:
                //print unknown command message and suggest help
                //log the unknown command
                System.out.println("Unknown command: " + parts[0]);
                System.out.println("Type 'help' for a list of commands.");
                logWarning("Unknown command: " + commandLine);
                break;

        }

    }

     
    //Handle update rating method
    public void handleUpdateRating(int movieId, int score) {
        // parse score range
        // If score is less than 1 or greater than 5 print error message and return
        if (score < 1 || score > 5) {
            System.out.println("Rating must be between 1 and 5.");
            System.out.println("Please provide a rating between 1 (worst) and 5 (best).");
            return;
        }
        
        //check if movieId is valid (positive number)
        if(movieId <= 0){
            System.out.println("Movie ID must be a positive number.");
            System.out.println("Please check the movie ID and try again.");
            return;
        }
    
        try {
            // Update the rating
            ratingManager.updateRating(movieId, score);
    
            // Look up movie details
            Movie movie = null;
            if (movieCatalog != null) {
                movie = movieCatalog.getMovieById(movieId);
            }
    
            //if movie is null, print fallback message
            if (movie == null) {
                // Fallback if movie not found in catalog
                System.out.println("Rating updated for movie id " + movieId + " with score " + score + ".");
            } else {
                // Print full movie info
                System.out.println("Rating updated successfully!");
                System.out.println("Movie details:");
                System.out.println("  ID: " + movie.getId());
                System.out.println("  Title: " + movie.getTitle());
                System.out.println("  Director: " + movie.getDirector());
                System.out.println("  Year: " + movie.getYear());
                System.out.println("  Genres: " + String.join(", ", movie.getGenres()));
                System.out.println("Your rating: " + score);
                System.out.println("Average rating: " + movie.getAvgRating() +
                                   " (" + movie.getNumRatings() + " ratings)");
            }
    
            //If illegal argument exception occurs, log it and inform user
        } catch (IllegalArgumentException e) {
            logWarning("Error from RatingManager: " + e.getMessage());
            System.out.println("The movie ID " + movieId + " may not exist in the system.");
            //if any other exception occurs, log it and inform user
        } catch (Exception e) {
            logError("Error updating rating for movie " + movieId + ": " + e.getMessage());
            System.out.println("Error updating rating. Please try again later.");
        }
    }

    //Handle recommend method
    public void handleRecommend(int maxResults) {

        //Check if maxResults is less than or equal to 0, set it to default value of 10
        if (maxResults <= 0) {
            System.out.println("Invalid number of recommendations requested. Using default value of 10.");
            maxResults = 10;
        }
        
        //check if maxResults is unreasonably large
        if(maxResults > 100){
            System.out.println("Number of recommendations is too large. Using maximum of 100.");
            maxResults = 100;
        }

        try{
            //Create a list of Movie objects to hold recommendations
            //Calls getRecommendations method from recommend object

            List<Movie> recommendations = recommend.getRecommendations(maxResults);

            //Check if recommendations list is null or empty, print message and return
            if (recommendations == null || recommendations.isEmpty()) {
                System.out.println("No recommendations available.");
                System.out.println("Try rating some movies first to get personalized recommendations.");
                return;
            }

            //Print recommended movies
            //for each movie in recommendations list, print movie id and title
            System.out.println("Recommended movies (top " + recommendations.size() + "):");
            int count = 0;
            for (Movie movie : recommendations) {
                //check if movie object is not null before printing and if it is log a warning
                if(movie != null){
                    count++;
                    System.out.println(count + ". " + movie.getId() + " - " + movie.getTitle());
                } else{
                    logWarning("Encountered null movie in recommendations list.");                }
            }
            
            //if no valid movies were printed warn the user
            if(count == 0){
                System.out.println("No valid recommendations could be generated.");
                System.out.println("Please try rating more movies or check system configuration.");
            }
            
        } catch(IllegalStateException e){
            //catch errors related to system state and log them
            logError("Error from recommendation system: " + e.getMessage());
            System.out.println("The recommendation system may not be properly initialized.");
        } catch(Exception e){
            //catch any other errors from recommendation engine and log them
            logError("Error generating recommendations: " + e.getMessage());
            System.out.println("An error occurred while generating recommendations.");
        }
    }

    //Handler for listing all movies with respective ratings
    public void handleListMovies(){
        //Check if movieCatalog is null
        if (movieCatalog == null) {
            System.out.println("Movie catalog is not available.");
            return;
        }
        //Get all movies from the catalog and sort them by ID in a list
        List<Movie> movies = new ArrayList<>(movieCatalog.getAllMovies());
        movies.sort((a, b) -> Integer.compare(a.getId(), b.getId()));

        //Check if movies list is empty
        if(movies.isEmpty()){
            System.out.println("No movies available in the catalog.");
            return;
        }

        //Print message and list each movie with its rating
        System.out.println("Available movies:");

        //For each movie, get its rating from ratingManager and print details
        for (Movie movie : movies) {
            if (movie == null) {
                continue;
            }
    
            Rating rating = ratingManager.getRating(movie.getId());
            //Uses getScore method from Rating class to get score
            //Checks if rating is null and prints "No rating" if so
            String userRating = (rating != null)
                    ? String.valueOf(rating.getScore())
                    : "No rating";
    
            //Print movie details with user rating
            System.out.println(
                movie.getId() + " - " + movie.getTitle() +
                " (" + movie.getYear() + ")" +
                " | Your rating: " + userRating
            );
        }
    }
    
    //Print help method
    //Prints available commands
    private void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  updateRating <movieId> <score>  - Add or update your rating (score 1–5)");
        System.out.println("  addRating <movieId> <score>     - Same as updateRating");
        System.out.println("  recommend [n]                   - Show up to n recommended movies (default 10)");
        System.out.println("  listMovies                      - List all movies with your rating status");
        System.out.println("  help                            - Show this help message");
        System.out.println("  exit                            - Exit the application");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  updateRating 42 5     - Rate movie with ID 42 as 5 stars");
        System.out.println("  recommend 5           - Get top 5 movie recommendations");
        System.out.println("Error log can be found in the data folder");
    }

    //Logging helper methods
    //Log error method helps log errors using errorLogger if available
    private void logError(String message) {
        if (errorLogger != null) {
            errorLogger.logError(message);
        } else {
            System.err.println(message);
        }
    }

    //Log warning method helps log warnings using errorLogger if available
    private void logWarning(String message) {
        if (errorLogger != null) {
            errorLogger.logWarning(message);
        } else {
            System.err.println(message);
        }
    }

}
