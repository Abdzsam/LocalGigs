package ca.dal.csci3130.g21;

import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceFragmentCompat;

import ca.dal.csci3130.g21.data.preferences.IPreferenceDatalayer;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;

public class PreferencesActivity extends AppCompatActivity {

    IPreferenceDatalayer preferences;

    Sli

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);
        LinearLay
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        preferences = new AndroidSharedPrefsDataLayer(getApplicationContext());
    }

}