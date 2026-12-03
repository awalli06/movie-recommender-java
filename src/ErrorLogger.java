//import statements
import java.io.FileWriter;
//import java.io.FileNotFoundException for completeness
import java.io.IOException;
//import print writer for writing to file
import java.io.PrintWriter;
//import time libraries for timestamping
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ErrorLogger {
    
    // Attributes
    //log file path
    private final String logFilePath;
    //time formatter for timestamps
    private DateTimeFormatter timeFormatter =  DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //constructor
    //checks if logFilePath is null or empty, sets to default "errors.log"
    public ErrorLogger(String logFilePath) {
        if (logFilePath == null || logFilePath.isEmpty()) {
            this.logFilePath = "../data/errors.log";
        } else {
            this.logFilePath = logFilePath;
        }
    }

    //Method of logging an error (used in other classes)
    public void logError(String message){
        log("ERROR", message);
    }

    //Method of logging a warning (used in other classes)
    public void logWarning(String message){
        log("WARNING", message);
    }

    //Log method that writes to file with timestamp and level
    private void log(String level, String message){
        //get current timestamp
        String timestamp = LocalDateTime.now().format(timeFormatter);
        //format log line
        String line = String.format("[%s] %s: %s", timestamp, level, message);

        //write to log file, append mode
        try (PrintWriter out = new PrintWriter(new FileWriter(logFilePath, true))) {
            out.println(line);
        } catch (IOException e) {
            //Exception handling if logging fails
            System.err.println("Logging failed: " + e.getMessage());
            System.err.println(line);
        }
    }

}
