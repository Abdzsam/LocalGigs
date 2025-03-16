package ca.dal.csci3130.g21;

import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.hamcrest.CoreMatchers.is;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.EspressoKey;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;

@RunWith(AndroidJUnit4.class)
public class SearchUITest {
    @Rule
    public ActivityScenarioRule<SearchActivity> activityRule =
            new ActivityScenarioRule<>(SearchActivity.class);

    @Test
    public void defaultSortingIsAny() {
        onView(withId(R.id.search_sorting_input))
                .check(matches(withSpinnerText("UNSPECIFIED")));
    }

    @Test
    public void testPaySlider() {
        onView(withId(R.id.minimum_pay_input))
                .perform(new PreferenceUITests.SetSliderValue(50));
        onView(withId(R.id.minimum_pay_display))
                .check(matches(withText("$25.00")));
    }

    @Test
    public void simpleTestCreateParams() {
        onView(withId(R.id.minimum_pay_input))
                .perform(new PreferenceUITests.SetSliderValue(50));
        onView(withId(R.id.input_keywords))
                .perform(typeText("Test"));
        onView(withId(R.id.tag_input_text))
                .perform(typeText("tag1"))
                .perform(ViewActions.pressImeActionButton());

        onView(withId(R.id.search_sorting_input))
                .perform(click());
        onData(is(EFilterSorting.AGE))
                .perform(click());

        SearchActivity act = (SearchActivity) getCurrentActivity();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        var params = act.getFilterParams();

        Assert.assertEquals("Test", params.keywords());
        Assert.assertEquals(25.0, params.minimumPay(), 0.001);
        Assert.assertEquals(1, params.tags().size());
        Assert.assertEquals("tag1",  params.tags().iterator().next());
        Assert.assertEquals(EFilterSorting.AGE, params.sorting());



    }

    private static Activity getCurrentActivity() {
        final Activity[] activity = new Activity[1];

        onView(isRoot()).check((view, noViewFoundException) -> {

            View checkedView = view;

            while (checkedView instanceof ViewGroup && ((ViewGroup) checkedView).getChildCount() > 0) {

                checkedView = ((ViewGroup) checkedView).getChildAt(0);

                if (checkedView.getContext() instanceof Activity) {
                    activity[0] = (Activity) checkedView.getContext();
                    return;
                }
            }
        });
        return activity[0];
    }

}
