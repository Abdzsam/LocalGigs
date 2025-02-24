package ca.dal.csci3130.g21;

import androidx.test.core.app.ActivityScenario;
import androidx.test.rule.GrantPermissionRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.location.Location;

@RunWith(JUnit4.class)
public class LocationTest {
    private MainActivity mainActivity;
    private Location mockLocation;

    @Rule
    public GrantPermissionRule permissionRule = GrantPermissionRule.grant(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
    );
    @Test
    public void locationRetreivalTest(){
        ActivityScenario.launch(MainActivity.class);
    mockLocation = new Location("mocked");
    mockLocation.setLongitude(0.0);
    mockLocation.setLongitude(10.0);

    onView(withId(R.id.locationButton)).perform(click());
    onView(withId(R.id.locationButton)).check(matches(isDisplayed()));

    }
}
