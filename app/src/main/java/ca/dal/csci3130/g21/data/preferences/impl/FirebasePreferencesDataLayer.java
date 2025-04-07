package ca.dal.csci3130.g21.data.preferences.impl;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import ca.dal.csci3130.g21.data.preferences.IPreferencesDataLayer;

public class FirebasePreferencesDataLayer implements IPreferencesDataLayer {
    private static final String FIREBASE_LOG = "FIREBASE";
    private final FirebaseFirestore db;
    private final DocumentReference userRef;

    public FirebasePreferencesDataLayer() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            throw new IllegalStateException("User must be logged in");
        }
        db = FirebaseFirestore.getInstance();
        userRef = db.collection("user").document(user.getUid());
    }

    /** Load radius and tags from Firestore into callbacks */
    @Override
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
    @Override
    public void updateTags(List<String> tags, OnCompleteListener listener) {
        Log.d(FIREBASE_LOG, "Attempting to update tags: " + tags);
        userRef.update("preferredJobTypes", tags)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e));
    }

    /** Update radius in Firestore */
    @Override
    public void updateRadius(int radius, OnCompleteListener listener) {
        userRef.update("radius", radius)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e));
    }

}
