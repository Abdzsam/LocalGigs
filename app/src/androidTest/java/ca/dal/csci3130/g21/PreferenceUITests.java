package ca.dal.csci3130.g21;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.CoreMatchers.any;

import android.view.View;
import android.widget.SeekBar;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.material.slider.Slider;

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.InvocationTargetException;

import ca.dal.csci3130.g21.data.preferences.UserPreferences;
import ca.dal.csci3130.g21.data.preferences.impl.AndroidSharedPrefsDataLayer;

@RunWith(AndroidJUnit4.class)
public class PreferenceUITests {

    @Test
    public void testTextUpdating() {
        ActivityScenario.launch(PreferencesActivity.class);

        onView(withId(R.id.prefs_maxDistanceSlider))
                .perform(new SetSliderValue(62));

        onView(withId(R.id.prefs_maxDistanceText))
                .check(matches(withText("62 km")));
    }

    public static final int EXPECTED = 53;

    @Test
    public void testReadingValue(){
        var ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var settingsWriter = new AndroidSharedPrefsDataLayer(ctx);
        settingsWriter.update(new UserPreferences(EXPECTED));

        ActivityScenario.launch(PreferencesActivity.class);

        onView(withId(R.id.prefs_maxDistanceSlider))
                .check(matches(new CheckSliderValue(EXPECTED)));
    }

    private class SetSliderValue implements ViewAction {
        private int value;

        public SetSliderValue(int value) {
            this.value = value;
        }

        @Override
        public String getDescription() {
            return "";
        }

        @Override
        public Matcher<View> getConstraints() {
            return any(View.class);
        }

        @Override
        public void perform(UiController uiController, View view) {
            var slider = (SeekBar) view;
            slider.setProgress(value);

            var clz = SeekBar.class;
            for (var method : clz.getDeclaredMethods()) {
                if (method.getName().equals("onStopTrackingTouch")) {
                    method.setAccessible(true);
                    try {
                        method.invoke(slider);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    break;
                }
            }
        }
    }

    private class CheckSliderValue extends BaseMatcher<View> {
        int expected;

        public CheckSliderValue(int expected) {
            this.expected = expected;
        }

        @Override
        public boolean matches(Object item) {
            return item instanceof SeekBar && ((SeekBar) item).getProgress() == expected;
        }

        @Override
        public void describeMismatch(Object item, Description mismatchDescription) {
            mismatchDescription.appendValue(((SeekBar) item).getProgress());
        }

        @Override
        public void describeTo(Description description) {
            description.appendValue(expected);
        }
    }
}


