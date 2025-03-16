package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import ca.dal.csci3130.g21.data.preferences.IPreferenceDatalayer;
import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;

public class PreferencesActivity extends AppCompatActivity {

    IPreferenceDatalayer preferences;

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
        preferences = new AndroidSharedPrefsDataLayer(getApplicationContext());
        distanceSlider = findViewById(R.id.prefs_maxDistanceSlider);
        distanceText = findViewById(R.id.prefs_maxDistanceText);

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
            }
        });

        int maxDistance = preferences.get().maxJobDistanceKm();
        distanceSlider.setProgress(maxDistance);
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