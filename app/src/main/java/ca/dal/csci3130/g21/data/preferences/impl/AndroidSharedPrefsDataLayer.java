package ca.dal.csci3130.g21.data.preferences.impl;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Objects;

import ca.dal.csci3130.g21.data.preferences.IPreferenceDatalayer;
import ca.dal.csci3130.g21.data.preferences.UserPreferences;

public class AndroidSharedPrefsDataLayer implements IPreferenceDatalayer {
    public static final String USER_PREFS_LOCATION = "ca.dal.csci3130.g21.userPrefs";
    public static final String MAX_DISTANCE_KM = "maxDistanceKm";
    public static final float MAX_DISTANCE_KM_DEFAULT = 50;
    private static UserPreferences _instance;
    private Context context;

    public AndroidSharedPrefsDataLayer(Context ctx) {
        context = ctx;

        ensureLoaded();
    }

    private static UserPreferences createPrefsFromFile(SharedPreferences prefs) {
        var result = new UserPreferences(
                prefs.getFloat(MAX_DISTANCE_KM, MAX_DISTANCE_KM_DEFAULT)
        );

        return result;
    }

    private void ensureLoaded() {
        var prefs = context.getSharedPreferences(USER_PREFS_LOCATION, Context.MODE_PRIVATE);

        if (_instance == null) {
            _instance = createPrefsFromFile(prefs);
        }
    }

    private void save() {
        var prefs = context.getSharedPreferences(USER_PREFS_LOCATION, Context.MODE_PRIVATE);

        var editor = prefs.edit();
        editor.putFloat(MAX_DISTANCE_KM, _instance.maxJobDistanceKm());
        editor.apply();
    }

    @Override
    public UserPreferences get() {
        return _instance;
    }

    @Override
    public void update(UserPreferences newPrefs) {
        Objects.requireNonNull(newPrefs);

        _instance = newPrefs;

        save();
    }

    @Override
    public void reset() {
        update(new UserPreferences(MAX_DISTANCE_KM_DEFAULT));
    }
}
