package ca.dal.csci3130.g21.data.users;

import org.jetbrains.annotations.NotNull;

/**
 * Represents some access to the storage of user objects in Firebase
 */
public interface IUserDataLayer {

    /**
     * Inserts a user into the database
     * @param data The user object to be stored in the database
     * @throws IllegalArgumentException if there is a user already in the database with the same ID
     */
    void createUser(@NotNull UserDataModel data);

    void addReview(String userID, double review);
}
