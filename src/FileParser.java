import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.BufferedWriter;
import java.io.FileWriter;


//responsible for loading data from movies.txt and my_ratings.txt into movieCatalog and ratingManager
public class FileParser {

    //Attribute and Constructor as errorlogger input
    private final ErrorLogger errorLogger;

    public FileParser(ErrorLogger errorLogger){
        this.errorLogger = errorLogger;
    }

    //read movies.txt and populate the movieCatalog
    public List<Movie> loadMovies(String filePath){
        //check if filepath is null or empty before trying to read and throw exception
        if(filePath == null || filePath.isEmpty()){
            System.err.println("Error: file path cannot be null or empty");
            throw new IllegalArgumentException("Invalid file path provided");
        }
        
        List<Movie> movies = new ArrayList<>();
        
        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))){
            String line;
            int lineNumber = 0;
            int successfullyParsed = 0;
            int skippedLines = 0;

            //read file one line at a time until end
            while((line = reader.readLine()) != null){
                lineNumber++;

                //skip any empty lines
                if(line.isBlank()){
                    continue;
                }

                //parse current line into a movie object
                Movie movie = parseMovie(line,lineNumber);

                //if parsing succeeded, add movie to catalog
                if (movie != null) {
                    movies.add(movie);
                    successfullyParsed++;
                } else {
                    skippedLines++;
                }
                
            }
            
            //print summary of how many movies were loaded succesfully
            System.out.println("Movie loading complete: " + successfullyParsed + " movies loaded, " + skippedLines + " lines skipped");
            
        } catch (FileNotFoundException e) {
            // movies file is required for the program
            // if not found, log error and throw exception
            String msg = "Error: movies file not found at " + filePath;
            logError(msg);
            throw new IllegalStateException("Movies file not found", e);
        } catch (IOException e) {
            //log any IO errors during file reading and throw exception
            String msg = "Error reading movies file: " + e.getMessage();
            logError(msg);
            throw new IllegalStateException("Failed to read movies file", e);
        }

        return movies;
    }

    //read my_ratings.txt and populate RatingManager
    public List<Rating> loadRatings(String filePath){
        //check if the filepath is null or empty
        //throw exception if it is
        if(filePath == null || filePath.isEmpty()){
            System.err.println("Error: file path for ratings cannot be null or empty");
            throw new IllegalArgumentException("Invalid ratings file path");
        }
        
        //Create empty list to hold loaded ratings
        List<Rating> ratings = new ArrayList<>();
        
        //try to open and read the ratings file
        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))){
            //read file one line at a time
            String line;
            int lineNumber = 0;
            int successfulRatings = 0;
            int skippedRatings = 0;

            //read file one line at a time until end
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                //skip blank lines
                if (line.isBlank()) {
                    continue;
                }

                //parse current line into a rating object
                Rating rating = parseRatingLine(line, lineNumber);
                //if parsing succeeded, add rating to list
                if (rating != null) {
                    ratings.add(rating);
                    successfulRatings++;
                } else {
                    skippedRatings++;
                }
            }
            
            //print summary of ratings loaded
            System.out.println("Rating loading complete: " + successfulRatings + " ratings loaded, " + skippedRatings + " lines skipped");
            
        } catch (FileNotFoundException e) {
            // ratings file may not exist yet (cold start)
            String msg = "No existing ratings found at " + filePath +
                    ", a new file will be created when ratings are saved.";
            //log the warning but do not throw exception
            logWarning(msg);
            System.out.println(msg);
        } catch (IOException e) {
            //log any IO errors during file reading and throw exception
            String msg = "Error reading ratings file: " + e.getMessage();
            logError(msg);
            throw new IllegalStateException("Failed to read ratings file", e);
        }

        return ratings;
    }

    //convert one line into a movie object
    private Movie parseMovie(String line, int lineNumber){
        //check if line is null to avoid null pointer exeptions
        //log warning and skip line if it is
        if(line == null){
            logWarning("Skipping movie line " + lineNumber + ": line is null");
            return null;
        }
        
        //split line into fields, with -1 keeping empty trailing fields
        String[] fields = line.split(",", -1);
        
        //if we done have exactly 7 fields, skip this line
        //log a warning about the issue
        if (fields.length != 7){
            logWarning("Skipping movie line " + lineNumber +
                    ": expected 7 fields, got " + fields.length);
            return null;
        }

        try{
            //parse and trim all fields
            int id = Integer.parseInt(fields[0].trim());
            String title = fields[1].trim();
            String director = fields[2].trim();
            int year = Integer.parseInt(fields[3].trim());
            String genresNonParsed = fields[4].trim();
            double avgRating = Double.parseDouble(fields[5].trim());
            int numRatings = Integer.parseInt(fields[6].trim());

            //check if movie ID is valid (must be positive) and log warning if not
            if(id <= 0){
                logWarning("Skipping movie line " + lineNumber +
                ": movie ID must be positive (" + id + ")");
                return null;
            }
            
            //check if title is empty which would be invalid and log warning if so
            if(title.isEmpty()){
                logWarning("Skipping movie line " + lineNumber +
                        ": movie title cannot be empty");
                return null;
            }
            
            //check if year is resonable value and log warning if not
            if(year < 1800 || year > 2100){
                logWarning("Skipping movie line " + lineNumber +
                        ": year value is unreasonable (" + year + ")");
                return null;
            }
            
            //check if average rating is in valid range and log warning if not
            if(avgRating < 0.0 || avgRating > 5.0){
                logWarning("Skipping movie line " + lineNumber +
                        ": average rating out of range (" + avgRating + ")");
                return null;
            }
            
            //check if number of ratings is negitive and log warning if so
            if(numRatings < 0){
                logWarning("Skipping movie line " + lineNumber +
                        ": number of ratings cannot be negative (" + numRatings + ")");
                return null;
            }

            //convert the not yet parsed collection of genres into a list
            List<String> genres = parseGenres(genresNonParsed);

            //create and return the movie object using the parsed values
            return new Movie(id, title, director, year, genres, avgRating, numRatings);

        } catch (NumberFormatException e){
            //if any numeric field fails to parse, skip line
            //log a warning about the issue
            logWarning("Skipping movie line " + lineNumber +
                    " (number format error: " + e.getMessage() + ")");
            return null;
        } catch (Exception e){
            //catch any other unexpected errors during movie parsing
            //log a warning about the issue
            logWarning("Skipping movie line " + lineNumber +
                    " (unexpected error: " + e.getMessage() + ")");
            return null;
        }
    }

    //parse non parsed collection of genres into a list
    private List<String> parseGenres(String genresNonParsed){
        //init empty list to hold individual genres
        List<String> genres = new ArrayList<>();

        //if if there is no genre information, return empty list
        if (genresNonParsed == null || genresNonParsed.isEmpty()){
            return genres;
        }

        try{
            //split the not parsed genres at each ";", separating individual genres
            String[] genreFields = genresNonParsed.split(";");

            //for each field in genrefields trim whitespace and to the list
            for(String genreField : genreFields){
                String genre = genreField.trim();

                //only add if not empty
                if(!genre.isEmpty()){
                    genres.add(genre);
                }
            }
        } catch(Exception e){
            //if genre parsing fails for any reason just return empty list
            //log a warning about the issue
            logWarning("Warning: error parsing genres, returning empty genre list (" +
                    e.getMessage() + ")");
        }
        
        return genres;
    }

    //parse and attach a single rating from my_ratings.txt
    private Rating parseRatingLine(String line, int lineNumber){
        //check if line is null before proccessing
        //log warning and skip line if it is
        if(line == null){
            logWarning("Skipping rating line " + lineNumber + ": line is null");
            return null;
        }

        //split line into fields
        String[] fields = line.split(",", -1);

        //if there are fewer than 2 fields, rating is invalid and unusable
        //log warning and skip line
        if(fields.length < 2){
            logWarning("Skipping rating line " + lineNumber +
                    ": expected at least 2 fields, got " + fields.length);
            return null;
        }
        try {
            //parse movieID and rating from first 2 fields 
            int movieId = Integer.parseInt(fields[0].trim());
            int score = Integer.parseInt(fields[1].trim());

            //verify rating is within bounds
            //log warning and skip line if not
            if (score < 1 || score > 5) {
                logWarning("Skipping rating line " + lineNumber +
                        ": rating out of valid range (" + score + ")");
                return null;
            }
            
            //check if movieID is negitive or zero which would be invalid
            //log warning and skip line if so
            if(movieId <= 0){
                logWarning("Skipping rating line " + lineNumber +
                        ": movie ID must be positive (" + movieId + ")");
                return null;
            }

            //apply the rating update using the ratingManager
            return new Rating(movieId, score);

        } catch (NumberFormatException e) {
            //if parsed movieID or rating fails, skip line
            //log warning about the issue
            logWarning("Skipping rating line " + lineNumber +
                    " (number format error: " + e.getMessage() + ")");
            return null;
        } catch (Exception e){
            //catch any other unexpected errors during rating parsing
            //log warning about the issue
            logWarning("Skipping rating line " + lineNumber +
                    " (unexpected error: " + e.getMessage() + ")");
            return null;
        }
    }

    //method for saving all user ratings from ratingManager back to my_ratings.txt
    public static void saveRatings(String filePath, RatingManager ratingManager) {
        //try to open the file for writing
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
    
            //write CSV header
            writer.write("movieId,rating");
            //new line after header
            writer.newLine();
    
            //write each rating as a new line in the file
            for (Rating rating : ratingManager.getAllRatings()) {
                //write movieId and score separated by comma
                writer.write(rating.getMovieId() + "," + rating.getScore());
                writer.newLine();
            }
        //catch IO exceptions during file writing
        } catch (IOException e) {
            System.err.println("Error saving ratings to file: " + e.getMessage());
        }
    }

    //Similar to CLIController logging methods
    //log error messages using errorLogger if available, else print
    private void logError(String message) {
        if (errorLogger != null) {
            errorLogger.logError(message);
        } else {
            System.err.println(message);
        }
    }

    //log warning messages using errorLogger if available, else print
    private void logWarning(String message) {
        if (errorLogger != null) {
            errorLogger.logWarning(message);
        } else {
            System.err.println(message);
        }
    }


}
