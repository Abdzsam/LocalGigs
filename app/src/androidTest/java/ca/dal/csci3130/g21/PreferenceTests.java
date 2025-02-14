package ca.dal.csci3130.g21;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;

@RunWith(AndroidJUnit4.class)
public class PreferenceTests {

    @Test
    public void androidSharedPrefs_maxDistance_correctDefault() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var layer = new AndroidSharedPrefsDataLayer(appContext);

        // reset
        layer.reset();

        assertEquals(AndroidSharedPrefsDataLayer.MAX_DISTANCE_KM_DEFAULT, layer.get().maxJobDistanceKm(), 0.0001);

    }

    @Test
    public void androidSharedPrefs_canReadSetValues() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var layer = new AndroidSharedPrefsDataLayer(appContext);

        layer.update(new UserPreferences(15));

        assertEquals(15, layer.get().maxJobDistanceKm(), 0.0001);
    }

    @Test
    public void androidSharedPrefs_throwsWhenUpdatingWithNull() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var layer = new AndroidSharedPrefsDataLayer(appContext);

        assertThrows(NullPointerException.class, () -> {
            layer.update(null);
        });
    }
}
