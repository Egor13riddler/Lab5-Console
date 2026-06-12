package Model;

import Managers.MovieCreation.MovieValidator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Represents a Movie stored in the collection.
 * This class implements natural ordering primarily based on the number of Oscars.
 */
public class Movie implements Comparable<Movie> {

    private final Long id; //Can't be null, > 0, unique, generated automatically
    private String name; //Can't be null, cannot be empty
    private Coordinates coordinates; //Can't be null
    private java.time.LocalDateTime creationDate; //Can't be null, generated automatically
    private int oscarsCount; //Field value has to be > 0
    private Integer length; //Can't be null, > 0
    private MovieGenre genre; //Can be null
    private MpaaRating mpaaRating; //Can't be null
    private Person operator; //Can't be null

    private static long nextId = 1;

    /**
     * Generates the next available unique ID for a movie.
     *
     * @return The newly generated ID.
     */
    private static long generateId() {
        return nextId++;
    }

    /**
     * Private constructor utilized by the Builder to instantiate a Movie.
     *
     * @param builder The Builder containing the movie data.
     */
    private Movie(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.coordinates = builder.coordinates;
        this.oscarsCount = builder.oscarsCount;
        this.length = builder.length;
        this.genre = builder.movieGenre;
        this.mpaaRating = builder.rating;
        this.operator = builder.operator;
        this.creationDate = builder.creationDate;
    }




    /**
     * Builder class for constructing Movie instances.
     */
    public static class Builder {
        private Long id;
        private String name;
        private Coordinates coordinates;
        private int oscarsCount;
        private Integer length;
        private MovieGenre movieGenre;
        private MpaaRating rating;
        private Person operator;
        private LocalDateTime creationDate;

        public Builder id() {this.id = generateId(); return this;}
        // ↓ made explicitly for manual id setting, be that through file loading or element updating
        public Builder id(Long id) {this.id = id;
            if (id >= nextId) {
                nextId = id + 1;
            } return this;}
        public Builder name(String name) { this.name = name; return this; }
        public Builder coordinates(Coordinates c) { this.coordinates = c; return this; }
        public Builder oscars(int count) { this.oscarsCount = count; return this; }
        public Builder length(Integer length) { this.length = length; return this; }
        public Builder genre(MovieGenre genre) { this.movieGenre = genre; return this; }
        public Builder rating(MpaaRating rating) { this.rating = rating; return this;}
        public Builder operator(Person operator) { this.operator = operator; return this;}
        public Builder creationDate() {this.creationDate = LocalDateTime.now(); return this;}
        public Builder creationDate(LocalDateTime ldt) {this.creationDate = ldt; return this;}

        /**
         * Finalizes construction and returns the newly mounded Movie.
         *
         * @return The constructed Movie object.
         */
        public Movie build() {
            return new Movie(this);
        }
    }

    /**
     * Parses a CSV string and converts it into a Movie object.
     *
     * @param line A single line from the CSV file containing movie data.
     * @return A fully constructed Movie object.
     * @throws IllegalArgumentException If the data is corrupted or fails validation.
     * @throws ArrayIndexOutOfBoundsException If the CSV line is missing required columns.
     */
    public static Movie fromCSV(String line) {
        String[] movieFields = line.split("\\s*,\\s*");

        try {
            return new Builder()
                    .id(MovieValidator.checkIdParsing(movieFields[0]))
                    .name(movieFields[1])
                    .coordinates(new Coordinates(MovieValidator.checkXCoordinateParsing(movieFields[2]),
                            MovieValidator.checkYCoordinateParsing(movieFields[3])))
                    .oscars(MovieValidator.checkOscarCountParsing(movieFields[4]))
                    .length(MovieValidator.checkLengthParsing(movieFields[5]))
                    .genre(MovieValidator.checkMovieGenreParsing(movieFields[6]))
                    .rating(MovieValidator.checkMpaaRatingParsing(movieFields[7]))
                    .operator(new Person(movieFields[8],
                            MovieValidator.checkPassportIdParsing(movieFields[9]),
                            MovieValidator.checkEyeColorParsing(movieFields[10]),
                            MovieValidator.checkHairColorParsing(movieFields[11])))
                    .creationDate(MovieValidator.checkCreationDateParsing(movieFields[12]))
                    .build();
        } catch (IllegalArgumentException iae){
            throw new IllegalArgumentException("corrupted data - " + iae.getMessage());
        }  catch (ArrayIndexOutOfBoundsException aioobe){
            throw new ArrayIndexOutOfBoundsException("line wrong format - " + Arrays.toString(movieFields));
        }
    }

    /**
     * Converts the Movie object into a CSV formatted string.
     *
     * @return A CSV-style string representing the movie's attributes.
     */
    public String toCSV() {
        String operatorName = operator.getName();
        String passportId = (operator.getPassportId() != null) ? operator.getPassportId() : "";
        String eyeColor = (operator.getEyeColor() != null) ? operator.getEyeColor().name() : "";
        String hairColor = (operator.getHairColor() != null) ? operator.getHairColor().name() : "";

        String movieGenre = (genre != null) ? genre.name() : "";

        // Order: id, name, x, y, oscars, length, genre, rating, op_name, op_passport, op_eye, op_hair
        return String.format("%d,%s,%d,%f,%d,%d,%s,%s,%s,%s,%s,%s,%s",
                id,
                name,
                coordinates.getX(),
                coordinates.getY(),
                oscarsCount,
                length,
                movieGenre,
                mpaaRating.name(),
                operatorName,
                passportId,
                eyeColor,
                hairColor,
                creationDate.toString()
        );
    }

    /**
     * Compares this movie with another movie for ordering.
     * Sorts primarily by Oscar count. If the Oscar counts are identical,
     * it falls back to the unique ID.
     *
     * @param movie The movie to be compared against.
     * @return A negative integer, zero, or a positive integer as this object
     * is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(Movie movie){
        int oscarCompare = Integer.compare(this.oscarsCount, movie.getOscarsCount());
        if (oscarCompare == 0) {
            return this.id.compareTo(movie.getId());
        }
        return oscarCompare;
    }

    /** @return The unique identifier of the movie. */
    public Long getId() {
        return id;
    }

    /** @return The number of Oscars won by the movie. */
    public int getOscarsCount(){
        return oscarsCount;
    }

    /** @return The name of the movie. */
    public String getName(){
        return name;
    }

    /** @return The operator assigned for the movie. */
    public Person getOperator() {
        return operator;
    }

    @Override
    public String toString(){
        String separator = System.lineSeparator();
        String end = "\n----------------------------------------------------";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm");
        return "id: " + id  + separator +
                "Movie name: " + name + separator +
                "Oscars count: " + oscarsCount + separator +
                "Coordinates: " + coordinates + separator +
                "Movie length: " + length + separator +
                "Movie genre: " + genre + separator +
                "Mpaa rating: " + mpaaRating + separator +
                "Operator: " + operator + separator +
                "Creation date: " + creationDate.format(formatter) + end;
    } //@AB57LionKing  @" + String.format("%02x", (id^0xAC5D)<<2).toUpperCase()

    @Override
    public boolean equals(Object o){
        return (o instanceof Movie) && (Objects.equals(((Movie) o).getId(), this.id));
    }

    @Override
    public int hashCode(){
        return id.hashCode();
    }

}
