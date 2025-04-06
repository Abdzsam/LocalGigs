package ca.dal.csci3130.g21.data.preferences;

import java.util.List;

public interface IPreferencesDataLayer {
    void loadFromFirestore(OnLoadListener listener);

    void updateTags(List<String> tags, OnCompleteListener listener);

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
