package ca.dal.csci3130.g21;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class RegisterActivityTest {


    @Test
    public void testLoginLinkNavigatesToLoginActivity() {
        ActivityScenario.launch(RegisterActivity.class);
        onView(withId(R.id.loginLink)).perform(click());
        onView(withId(R.id.loginBtn))
                .check(matches(isDisplayed()));
    }
}
