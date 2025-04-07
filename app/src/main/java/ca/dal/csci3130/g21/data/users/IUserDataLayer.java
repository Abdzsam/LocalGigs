package ca.dal.csci3130.g21.data.users;

import com.google.firebase.firestore.GeoPoint;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Represents some access to the storage of user objects in Firebase
 */
public interface IUserDataLayer {

    /**
     * Gets a single user from the database by their ID
     * @param id target user
     * @return a future that will resolve to a model for the user, or throw an exeception if that user
     * does not exist
     */
    CompletableFuture<UserDataModel> getUserById(@NotNull String id);

    /**
     * Inserts a user into the database
     * @param data The user object to be stored in the database
     * @throws IllegalArgumentException if there is a user already in the database with the same ID
     */
    void createUser(@NotNull UserDataModel data);

    /**
     * Add a review to a given user
     * @param userID target user id
     * @param review number of stars, valid values range between 1-5 (inclusive)
     */
    void addReview(String userID, double review);

    /**
     * Updates user location
     * @param userId id of user who's location needs to be updated
     * @param geoPoint geo point of user
     * @param geoHash geo hash of user
     */
    void updateUserLocation(String userId, GeoPoint geoPoint, String geoHash);

    /**
     * Updates moneyPool
     * @param userId id of user whose moneyPool is to be updated
     * @param money value of money in cents
     */
    public void updateMoneyPool(String userId, long money);
}
