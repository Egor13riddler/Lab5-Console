package Managers;

import Managers.MovieCreation.ValidationException;
import Model.Movie;
import Model.Person;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;

/**
 * Manages the collection of Movie objects.
 * Handles all core operations including adding, removing, filtering,
 * and executing file I/O operations (saving and loading).
 */
public class CollectionManager {

    private final Set<Movie> myMovies;
    private final String filePath;
    private final LocalDateTime initializationDate;

    /**
     * Constructs a new CollectionManager.
     *
     * @param filePath The environmental variable path to the CSV file used for storage.
     */
    public CollectionManager(String filePath) {
        myMovies = new LinkedHashSet<>();
        this.filePath = filePath;
        initializationDate = LocalDateTime.now();
    }

    /**
     * Loads the movie collection from the CSV file specified at initialization.
     * Corrupted lines or formatting errors are skipped and logged to the console.
     */
    public void load() {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("File not found. Starting with an empty collection.");
            return;
        }

        processFile(file);
    }

    private void processFile(File file) {
        try (Scanner fileScanner = new Scanner(new FileReader(file))) {
            int count = 0;
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                count++;
                parseANDaddMovie(line, count);
            }
            System.out.println("Successfully loaded " + myMovies.size() + " out of " + count + " movies.");
        } catch (FileNotFoundException fnfe) {
            System.out.println("Error reading the file: " + fnfe.getMessage());
        }
    }

    private void parseANDaddMovie(String line, int lineNumber){
        try {
            Movie movie = Movie.fromCSV(line);
            myMovies.add(movie);
        }catch (ValidationException | ArrayIndexOutOfBoundsException iae){
            System.out.println("Skipped line " + lineNumber + ": " + iae.getMessage());
        }
    }

    /**
     * Saves the current movie collection back to the CSV file.
     *
     * @throws IOException If an I/O error occurs during the writing process.
     */
    public void save() throws IOException{
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
            for (Movie movie : myMovies) {

                String line = movie.toCSV() + "\n";

                byte[] bytes = line.getBytes(StandardCharsets.UTF_8);

                bos.write(bytes);
            }
        }
    }

    /**
     * Adds a new movie to the collection.
     *
     * @param movie The movie to add.
     */
    public void add(Movie movie){
        myMovies.add(movie);
    }

    /**
     * Prints metadata about the collection, including its type,
     * initialization date, and current number of elements.
     */
    public void info(){
        System.out.println("Type of collection used: " + getCollectionType());
        System.out.println("Initialization date: [YYYY-MM-DD HH:MM:SS] " + getInitializationDate());
        System.out.println("Current size of collection: " + getSize());
    }

    /**
     * Clears the entire collection and resets the global passport ID registry.
     */
    public void clear(){
        myMovies.clear();
        Person.restorePassportIdForAll();
    }

    /**
     * Prints the string representation for every movie currently in the collection.
     */
    public void show(){
        myMovies.forEach(System.out::println);
    }

    /**
     * Removes a specific movie from the collection and frees its associated passport ID.
     *
     * @param movie The movie object to remove.
     */
    public void remove(Movie movie){
        if (movie.getOperator().getPassportId() != null) {
            Person.restorePassportId(movie.getOperator().getPassportId());
        }

        myMovies.remove(movie);

    }

    /**
     * Updates the movie, maintaining the original ID.
     *
     * @param id    The ID of the movie being updated.
     * @param movie The new movie object containing the updated data.
     */
    public void updateId(Long id, Movie movie){
        myMovies.removeIf((Movie m) -> Objects.equals(m.getId(), id));
        myMovies.add(movie);
    }

    /**
     * Finds and prints the movie with the lowest Oscar count.
     */
    public void minByOscarsCount(){
        Optional<Movie> minMovie = myMovies.stream().min(Comparator.comparingInt(Movie::getOscarsCount));
        minMovie.ifPresent(System.out::println);
    }

    /**
     * Adds a movie to the collection only if its natural order (Oscar count)
     * is strictly less than the current smallest movie in the collection.
     *
     * @param movie The movie to evaluate and potentially add.
     * @return True if the movie was added, false otherwise.
     */
    public boolean addIfMin(Movie movie){
        Optional<Movie> minMovie = myMovies.stream().min(Movie::compareTo);
        if (minMovie.isEmpty() || movie.compareTo(minMovie.get()) < 0) {
            myMovies.add(movie);
            return true;
        }
        return false;
    }

    /**
     * Removes all movies from the collection that are strictly greater than the provided movie.
     * Automatically frees up the passport IDs of the removed movies.
     *
     * @param movieSubject The baseline movie for comparison.
     * @return The total number of elements removed.
     */
    public int removeGreater(Movie movieSubject){
        int initialSize = myMovies.size();
        myMovies.removeIf(m -> {
            boolean isGreater = m.compareTo(movieSubject) > 0;
            if (isGreater) Person.restorePassportId(m.getOperator().getPassportId());
            return isGreater;
        });
        int updatedSize = myMovies.size();
        return initialSize - updatedSize;
    }

    /**
     * Removes all movies from the collection that are strictly less than the provided movie.
     * Automatically frees up the passport IDs of the removed movies.
     *
     * @param movieSubject The baseline movie for comparison.
     * @return The total number of elements removed.
     */
    public int removeLower(Movie movieSubject){
        int initialSize =  myMovies.size();
        myMovies.removeIf(m -> {
            boolean isLower = m.compareTo(movieSubject) < 0;
            if (isLower) Person.restorePassportId(m.getOperator().getPassportId());
            return isLower;
        });
        int updatedSize = myMovies.size();
        return initialSize - updatedSize;
    }

    /**
     * Filters the collection and prints only the movies whose names start with the specified substring.
     *
     * @param providedName The substring to check against movie names.
     */
    public void filterStartsWithName(String providedName){
        myMovies.stream().filter(m -> m.getName().startsWith(providedName))
                .forEach(System.out::println);
    }

    /**
     * Prints all movies in the collection sorted by their natural ascending order (Oscar count).
     */
    public void printAscending(){
        myMovies.stream().sorted(Movie::compareTo).forEach(System.out::println);
    }

    /** @return True if the collection has zero elements, false otherwise. */
    public boolean isEmptyCollection() {
        return myMovies.isEmpty();
    }

    /** @return The formatted date and time when this manager was initialized. */
    public String getInitializationDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return initializationDate.format(formatter);
    }

    /** @return The current number of movies in the collection. */
    public int getSize(){
        return myMovies.size();
    }

    /** @return The simple class name of the underlying collection. */
    public String getCollectionType(){
        return myMovies.getClass().getSimpleName();
    }

    /**
     * Searches the collection for a movie matching the specified ID.
     *
     * @param id The ID to search for.
     * @return The matching Movie object, or null if not found.
     */
    public Movie findById(long id) {
        return myMovies.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

}
