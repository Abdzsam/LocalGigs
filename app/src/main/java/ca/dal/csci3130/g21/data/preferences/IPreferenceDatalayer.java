package ca.dal.csci3130.g21.data.preferences;

public interface IPreferenceDatalayer {
    /**
     * Get the current global user preferences object
     * @return the current preferences, or null if it hasn't been loaded yet
     */
    UserPreferences get();

    /**
     * Update the stored preferences with a new set
     * @param newPrefs the new preferences object to use
     * @throws NullPointerException if newPrefs is null
     */
    void update(UserPreferences newPrefs);

    /**
     * Resets all preferences to default values
     */
    void reset();
}
