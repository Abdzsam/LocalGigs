package ca.dal.csci3130.g21;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Test
    public void testEmptyEmailShowsError() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.loginPassword))
                .perform(typeText("123456"), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        onView(withId(R.id.loginEmail))
                .check(matches(hasErrorText("Email is required")));
    }

    @Test
    public void testEmptyPasswordShowsError() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.loginEmail))
                .perform(typeText("test@example.com"), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        onView(withId(R.id.loginPassword))
                .check(matches(hasErrorText("Password is required")));
    }

    @Test
    public void testPasswordTooShortShowsError() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.loginEmail))
                .perform(typeText("test@example.com"), closeSoftKeyboard());
        onView(withId(R.id.loginPassword))
                .perform(typeText("123"), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        onView(withId(R.id.loginPassword))
                .check(matches(hasErrorText("Password must be ≥6 characters")));
    }

    @Test
    public void testRegisterLinkNavigatesToRegisterActivity() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.registerLink)).perform(click());
        onView(withId(R.id.registerBtn))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSuccessfulLoginRedirectsToHomePage() {
        Intents.init();
        ActivityScenario.launch(LoginActivity.class);

        onView(withId(R.id.loginEmail))
                .perform(typeText("testuser@example.com"), closeSoftKeyboard());
        onView(withId(R.id.loginPassword))
                .perform(typeText("password"), closeSoftKeyboard());

        onView(withId(R.id.loginBtn)).perform(click());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        onView(withId(R.id.action_login)).perform(click());
        onView(withId(R.id.loginBtn)).check(matches(isDisplayed()));


        intended(hasComponent(MainActivity.class.getName()));
        Intents.release();
    }

    @Test
    public void testWrongEmailFormatDoesNotLogin() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.loginEmail))
                .perform(typeText("userexample.com"), closeSoftKeyboard());
        onView(withId(R.id.loginPassword))
                .perform(typeText("password"), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        onView(withId(R.id.loginBtn)).check(matches(isDisplayed()));
    }

}
