package ca.dal.csci3130.g21;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class Espresso {

    @Rule
    public ActivityScenarioRule<JobPostingDisplayActivity> activityRule =
            new ActivityScenarioRule<>(JobPostingDisplayActivity.class);

    @Test
    public void testJobPostingDetailsDisplayed() {
        onView(withId(R.id.job_name)).check(matches(withText("JOB NAME: Software Engineer")));
        onView(withId(R.id.employer_name)).check(matches(withText("NAME OF EMPLOYER: Tech Corp")));
        onView(withId(R.id.job_location)).check(matches(withText("LOCATION OF JOB: New York")));
        onView(withId(R.id.job_description)).check(matches(withText("JOB DESCRIPTION: Develop and maintain software solutions.")));
        onView(withId(R.id.type_of_job)).check(matches(withText("TYPE OF JOB: Full-time")));
        onView(withId(R.id.job_requirements)).check(matches(withText("JOB REQUIREMENTS: Bachelor's in Computer Science or equivalent experience.")));
        onView(withId(R.id.pay)).check(matches(withText("PAY : $75000")));
        onView(withId(R.id.date_of_posting)).check(matches(withText("DATE OF POSTING: 2025-02-12")));
        onView(withId(R.id.deadline)).check(matches(withText("DEADLINE: 2025-03-01")));
    }
}
