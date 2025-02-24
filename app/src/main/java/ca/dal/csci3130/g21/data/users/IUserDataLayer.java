package ca.dal.csci3130.g21.data.users;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents some access to the storage of user objects in Firebase
 */
public interface IUserDataLayer {
    /**
     * Get a single user by their ID
     * @param id the identifier of the user
     * @return the located user, or null if there is no user by that id
     */
    @Nullable UserDataModel getUserById(@NotNull String id);

    /**
     * Inserts a user into the database
     * @param data The user object to be stored in the database
     * @throws IllegalArgumentException if there is a user already in the database with the same ID
     */
    void createUser(@NotNull UserDataModel data);
}
