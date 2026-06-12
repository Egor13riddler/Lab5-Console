package Model;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a Person, acting as the operator for a Movie.
 */
public class Person {

    private static final Set<String> usedPassports = new HashSet<>();

    private String name; //Cannot be null, cannot be empty
    private String passportID; //Value of this field has to be unique, length <= 39, can be null
    private EyeColor eyeColor; //Can be null
    private HairColor hairColor; //Can be null

    /**
     * Constructs a new Person.
     *
     * @param name       The name of the person. Cannot be null or empty.
     * @param passportID The unique passport ID. Can be null.
     * @param eyeColor   The eye color of the person. Can be null.
     * @param hairColor  The hair color of the person. Can be null.
     */
    public Person(String name, String passportID, EyeColor eyeColor, HairColor hairColor) {
        this.name = name;
        this.passportID = passportID;
        this.eyeColor = eyeColor;
        this.hairColor = hairColor;

        if (passportID != null) {
            usedPassports.add(passportID);
        }
    }

    /**
     * Checks if a given passport ID is already registered in the system.
     *
     * @param passportID The passport ID to check.
     * @return True if the passport ID is currently in use, false otherwise.
     */
    public static boolean isPassportTaken(String passportID) {
        return passportID != null && usedPassports.contains(passportID);
    }

    /**
     * Frees up a passport ID, removing it from the used registry.
     *
     * @param passportID The passport ID to remove.
     */
    public static void restorePassportId(String passportID) {
        if (passportID != null) usedPassports.remove(passportID);
    }

    /**
     * Clears all stored passport IDs from the global registry.
     */
    public static void restorePassportIdForAll() {
        usedPassports.clear();
    }

    /**
     * Explicitly registers a passport ID into the global registry.
     *
     * @param passportId The passport ID to store.
     */
    public static void storePassportId(String passportId) {
        usedPassports.add(passportId);
    }

    /** @return The person's passport ID. */
    public String getPassportId() {
        return passportID;
    }

    /** @return The person's eye color. */
    public EyeColor getEyeColor() {
        return eyeColor;
    }

    /** @return The person's hair color. */
    public HairColor getHairColor() {
        return hairColor;
    }

    /** @return The person's name. */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        StringBuilder data = new StringBuilder("Name: " + name);
        if (passportID != null) data.append(", ID: ").append(passportID);
        if (eyeColor != null) data.append(", Eye Color: ").append(eyeColor);
        if (hairColor != null) data.append(", Hair Color: ").append(hairColor);
        return data.toString();
    }
}
