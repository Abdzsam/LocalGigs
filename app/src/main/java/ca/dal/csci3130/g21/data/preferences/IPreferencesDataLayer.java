package ca.dal.csci3130.g21.data.preferences;

import java.util.List;

public interface IPreferencesDataLayer {

    /**
     * Loads the current user's preferences from Firebase, and passes the results to a provided listener
     * @param listener will be called with the resulting radius and selected tags for the current user
     */
    void loadFromFirestore(OnLoadListener listener);

    /**
     * Updates the list of tags the current wants to be notified for
     */
    void updateTags(List<String> tags, OnCompleteListener listener);

    /**
     * Updates the radius of which the current user wants to be notified of jobs in
     */
    void updateRadius(int radius, OnCompleteListener listener);

    // Callbacks interfaces
    interface OnLoadListener {
        void onLoaded(Integer radius, List<String> tags);
        void onError(Exception e);
    }

    interface OnCompleteListener {
        void onSuccess();
        void onFailure(Exception e);
    }
}
