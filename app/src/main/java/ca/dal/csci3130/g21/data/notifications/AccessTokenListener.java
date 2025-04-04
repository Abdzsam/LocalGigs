package ca.dal.csci3130.g21.data.notifications;
/**
 * A listener interface for receiving asynchronous access token responses.
 *
 * Implement this interface to handle successful token retrieval or errors
 * that may occur during the token acquisition process. Typically used with
 * authentication services that provide access tokens (e.g., Firebase, OAuth).
 *
 *
 * @see #onAccessTokenReceived(String)
 * @see #onAccessTokenError(Exception)
 */
public interface AccessTokenListener {
    /**
     * Called when an access token is successfully retrieved.
     *
     * @param token The access token as a {@link String}. This token can be used
     *              for authorized API requests. Guaranteed to be non-null.
     *
     * @implSpec Implementations should handle the token promptly (e.g., store it
     *           or use it immediately), as tokens may expire or become invalid.
     */
    void onAccessTokenReceived(String token);
    /**
     * Called when an error occurs while attempting to retrieve an access token.
     *
     * @param exception The {@link Exception} that caused the failure. Provides
     *                  details about the error (e.g., network issues, invalid credentials).
     *                  Guaranteed to be non-null.
     *
     * @implSpec Implementations should handle errors gracefully (e.g., retry logic,
     *           user notifications, or fallback behavior).
     */
    void onAccessTokenError(Exception exception);
}

