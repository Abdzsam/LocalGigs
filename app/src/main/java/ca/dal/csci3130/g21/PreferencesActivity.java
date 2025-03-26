package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.dal.csci3130.g21.data.preferences.IPreferenceDatalayer;
import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;

public class PreferencesActivity extends AppCompatActivity {

    IPreferenceDatalayer preferences;

    SeekBar distanceSlider;
    TextView distanceText;
    private ChipGroup chipGroup;
    private TextInputEditText tagInput;
    private List<String> tags = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        preferences = new AndroidSharedPrefsDataLayer(getApplicationContext());
        distanceSlider = findViewById(R.id.prefs_maxDistanceSlider);
        distanceText = findViewById(R.id.prefs_maxDistanceText);

        // Initialize tag components
        chipGroup = findViewById(R.id.chipGroup);
        tagInput = findViewById(R.id.tagInput);

        // Load existing tags from Firestore
        loadExistingTags();

        // Handle tag input
        tagInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTagFromInput();
                return true;
            }
            return false;
        });

        tagInput.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP) {
                addTagFromInput();
                return true;
            }
            return false;
        });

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

                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser != null) {
                    String userId = currentUser.getUid();
                    Map<String, Object> prefs = new HashMap<>();
                    prefs.put("preferredJobTypes", tags);
                    prefs.put("radius", seekBar.getProgress()); // Use slider value
                    FirebaseFirestore.getInstance()
                            .collection("user")
                            .document(userId)
                            .update(prefs)
                            .addOnSuccessListener(aVoid -> Log.d("Firestore", "Preferences updated"))
                            .addOnFailureListener(e -> Log.e("Firestore", "Error updating prefs", e));
                }
            }
        });

        int maxDistance = preferences.get().maxJobDistanceKm();
        distanceSlider.setProgress(maxDistance);
    }

    private void addTagFromInput() {
        String tagText = tagInput.getText().toString().trim().toLowerCase();
        if (!tagText.isEmpty()) {
            addTagToGroup(tagText);
            tagInput.setText("");
        }
    }

    private void addTagToGroup(String tagText) {
        if (tags.contains(tagText)) {
            Toast.makeText(this, "Tag already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        Chip chip = new Chip(this);
        chip.setText(tagText);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            chipGroup.removeView(chip);
            tags.remove(tagText);
            updateTagsInFirestore();
        });

        tags.add(tagText);
        chipGroup.addView(chip);
        updateTagsInFirestore();
    }

    private void updateTagsInFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> update = new HashMap<>();
        update.put("preferredJobTypes", tags);

        FirebaseFirestore.getInstance()
                .collection("user")
                .document(user.getUid())
                .update(update)
                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Tags updated"))
                .addOnFailureListener(e -> Log.e("Firestore", "Error updating tags", e));
    }

    private void loadExistingTags() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("user")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> savedTags = (List<String>) documentSnapshot.get("preferredJobTypes");
                        if (savedTags != null) {
                            // Clear any locally stored tags to avoid duplicates
                            tags.clear();
                            chipGroup.removeAllViews();
                            // Normalize the tags before displaying
                            for (String tag : savedTags) {
                                String normalizedTag = tag.toLowerCase();
                                // Directly add the tag to both the local list and the chipGroup without calling updateTagsInFirestore()
                                tags.add(normalizedTag);
                                Chip chip = new Chip(this);
                                chip.setText(normalizedTag);
                                chip.setCloseIconVisible(true);
                                chip.setOnCloseIconClickListener(v -> {
                                    chipGroup.removeView(chip);
                                    tags.remove(normalizedTag);
                                    updateTagsInFirestore();
                                });
                                chipGroup.addView(chip);
                            }
                        }
                    }
                });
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