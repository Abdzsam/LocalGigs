package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.preferences.IPreferencesDataLayer;
import ca.dal.csci3130.g21.data.preferences.impl.FirebasePreferencesDataLayer;
import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.ui.taginput.TagInputView;

public class PreferencesActivity extends AppCompatActivity {

    public static final String FIREBASE_LOG = "FIREBASE";
    IPreferencesDataLayer preferencesDataLayer;
    SeekBar distanceSlider;
    TextView distanceText;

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

        preferencesDataLayer = DataLayerFactory.getDataLayer(DataLayerType.PREFERENCES);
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
                updateText(newPrefs.maxJobDistanceKm());
                updateFirestoreRadius(newPrefs.maxJobDistanceKm());
            }
        });
    }

    private void loadUserPreferences() {
        preferencesDataLayer.loadFromFirestore(new FirebasePreferencesDataLayer.OnLoadListener() {
            @Override
            public void onLoaded(Integer radius, List<String> tags) {
                if (radius != null) distanceSlider.setProgress(radius);
                if (tags != null) {
                    TagInputView tagInputView = findViewById(R.id.tagInputView);
                    tagInputView.setTags(tags, true);
                }
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(
                        PreferencesActivity.this,
                        "Failed to load preferences: " + e.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void updateFirestoreTags(List<String> tags) {
        preferencesDataLayer.updateTags(tags, new FirebasePreferencesDataLayer.OnCompleteListener() {
            @Override public void onSuccess() {
                Log.d(FIREBASE_LOG, "Tags updated successfully");
            }
            @Override public void onFailure(Exception e) {
                Log.e(FIREBASE_LOG, "Error updating tags", e);
                Toast.makeText(
                        PreferencesActivity.this,
                        "Save failed: " + e.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void updateFirestoreRadius(int radius) {
        preferencesDataLayer.updateRadius(radius, new FirebasePreferencesDataLayer.OnCompleteListener() {
            @Override public void onSuccess() { /* no-op */ }
            @Override public void onFailure(Exception e) {
                Log.e(FIREBASE_LOG, "Error updating radius", e);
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