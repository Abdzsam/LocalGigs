package ca.dal.csci3130.g21.data.preferences;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class PreferencesDataLayer implements IPreferenceDatalayer {
    private static final String FIREBASE_LOG = "FIREBASE";
    private final FirebaseFirestore db;
    private final DocumentReference userRef;

    public PreferencesDataLayer() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("User must be logged in");
        }
        db = FirebaseFirestore.getInstance();
        userRef = db.collection("user").document(user.getUid());
    }

    /** Load radius and tags from Firestore into callbacks */
    public void loadFromFirestore(OnLoadListener listener) {
        userRef.get()
                .addOnSuccessListener(snapshot -> {
                    Long radius = snapshot.getLong("radius");
                    @SuppressWarnings("unchecked")
                    List<String> tags = (List<String>) snapshot.get("preferredJobTypes");
                    listener.onLoaded(
                            radius != null ? radius.intValue() : null,
                            tags
                    );
                })
                .addOnFailureListener(e -> {
                    Log.e(FIREBASE_LOG, "Error loading preferences", e);
                    listener.onError(e);
                });
    }

    /** Update tags list in Firestore */
    public void updateTags(List<String> tags, OnCompleteListener listener) {
        Log.d(FIREBASE_LOG, "Attempting to update tags: " + tags);
        userRef.update("preferredJobTypes", tags)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e));
    }

    /** Update radius in Firestore */
    public void updateRadius(int radius, OnCompleteListener listener) {
        userRef.update("radius", radius)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e));
    }

    // Callbacks interfaces
    public interface OnLoadListener {
        void onLoaded(Integer radius, List<String> tags);
        void onError(Exception e);
    }

    public interface OnCompleteListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    // The IPreferenceDatalayer methods for local prefs remain unchanged:
    @Override public UserPreferences get() { /* your existing code */ return null; }
    @Override public void update(UserPreferences prefs) { /* your existing code */ }

    @Override
    public void reset() {

    }
}
