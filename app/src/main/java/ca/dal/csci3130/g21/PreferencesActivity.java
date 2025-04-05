package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import ca.dal.csci3130.g21.data.preferences.IPreferenceDatalayer;
import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;
import ca.dal.csci3130.g21.ui.taginput.TagInputView;

public class PreferencesActivity extends AppCompatActivity {

    IPreferenceDatalayer preferences;

    SeekBar distanceSlider;
    TextView distanceText;
    private FirebaseFirestore db;
    private DocumentReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish(); // Handle user not logged in
            return;
        }
        db = FirebaseFirestore.getInstance();
        userRef = db.collection("user").document(user.getUid());

        preferences = new AndroidSharedPrefsDataLayer(getApplicationContext());
        distanceSlider = findViewById(R.id.prefs_maxDistanceSlider);
        distanceText = findViewById(R.id.prefs_maxDistanceText);

        loadUserPreferences();

        TagInputView tagInputView = findViewById(R.id.tagInputView);
        tagInputView.setOnTagsChangedListener(this::updateFirestoreTags);

        distanceSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateText(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // unneeded
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                var newPrefs = new UserPreferences(seekBar.getProgress());
                preferences.update(newPrefs);
                updateText(newPrefs.maxJobDistanceKm());
                updateFirestoreRadius(newPrefs.maxJobDistanceKm());
            }
        });

        int maxDistance = preferences.get().maxJobDistanceKm();
        distanceSlider.setProgress(maxDistance);
    }

    private void loadUserPreferences() {
        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                // Load radius
                Long radius = documentSnapshot.getLong("radius");
                if (radius != null) distanceSlider.setProgress(radius.intValue());

                // Load tags
                List<String> tags = (List<String>) documentSnapshot.get("preferredJobTypes");
                if (tags != null) {
                    TagInputView tagInputView = findViewById(R.id.tagInputView);
                    tagInputView.setTags(tags, true);
                }
            }
        });
    }

    private void updateFirestoreTags(List<String> tags) {
        Log.d("FIREBASE", "Attempting to update tags: " + tags);
        userRef.update("preferredJobTypes", tags)
                .addOnSuccessListener(unused ->
                        Log.d("FIREBASE", "Tags updated successfully"))
                .addOnFailureListener(e -> {
                    Log.e("FIREBASE", "Error updating tags", e);
                    Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateFirestoreRadius(int radius) {
        userRef.update("radius", radius)
                .addOnFailureListener(e -> Log.e("Firestore", "Error updating radius", e));
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private void updateText(int amount) {
        distanceText.setText(getString(R.string.preferences_max_distance_number, amount));
    }
}