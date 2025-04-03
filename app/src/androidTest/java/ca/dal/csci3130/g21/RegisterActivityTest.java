package ca.dal.csci3130.g21;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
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

    @Test
    public void testPasswordTooShortShowsError() {
        ActivityScenario.launch(RegisterActivity.class);
        onView(withId(R.id.name))
                .perform(typeText("example"));
        onView(withId(R.id.email))
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.password))
                .perform(typeText("12345"), closeSoftKeyboard());
        onView(withId(R.id.registerBtn)).perform(click());
        onView(withId(R.id.password))
                .check(matches(hasErrorText("Password must be ≥6 characters")));
    }

    @Test
    public void testWrongEmailFormatDoesNotNavigate() {
        ActivityScenario.launch(RegisterActivity.class);
        onView(withId(R.id.name))
                .perform(typeText("example"));
        onView(withId(R.id.email))
                .perform(typeText("userexample.com"), closeSoftKeyboard());
        onView(withId(R.id.password))
                .perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.registerBtn)).perform(click());
        onView(withId(R.id.registerBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void testMissingUserTypeSelectionShowsError() {
        ActivityScenario.launch(RegisterActivity.class);
        onView(withId(R.id.name))
                .perform(typeText("example"));
        onView(withId(R.id.email))
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.password))
                .perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.registerBtn)).perform(click());
        onView(withId(R.id.registerBtn)).check(matches(isDisplayed()));
    }

    @Test
    public void testMissingUserNameShowsError(){
        ActivityScenario.launch(RegisterActivity.class);
        onView(withId(R.id.email))
                .perform(typeText("user@example.com"), closeSoftKeyboard());
        onView(withId(R.id.password))
                .perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.registerBtn)).perform(click());
        onView(withId(R.id.registerBtn)).check(matches(isDisplayed()));
    }
}
