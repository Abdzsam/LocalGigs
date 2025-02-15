package ca.dal.csci3130.g21;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import ca.dal.csci3130.g21.data.JobPostingModel;
import ca.dal.csci3130.g21.data.JobPostingRepository;

@RunWith(AndroidJUnit4.class)
public class Espresso {

    @Rule
    public ActivityScenarioRule<JobViewingActivity> activityRule = new ActivityScenarioRule<>(JobViewingActivity.class);
    @Rule
    public ActivityScenarioRule<JobPostingActivity> activityRule2 = new ActivityScenarioRule<>(JobPostingActivity.class);

    private JobPostingRepository jobPostingRepository;

    @Before
    public void setUp() {
        jobPostingRepository = new JobPostingRepository();
    }

    @Test
    public void testJobPostingDetailsDisplayed() {
        var activity = new ActivityScenarioRule<>(new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(),
                JobViewingActivity.class)
                .putExtra(JobViewingActivity.TARGET_POST_ID, JobPostingRepository.getJobPosting()
                ));
        activity.getScenario();
        JobPostingModel jobPosting = JobPostingRepository.getJobPosting();
        onView(withId(R.id.job_name)).check(matches(withText("JOB NAME: " + jobPosting.getJobName())));
        onView(withId(R.id.employer_name)).check(matches(withText("NAME OF EMPLOYER: " + jobPosting.getNameOfEmployer())));
        onView(withId(R.id.job_location)).check(matches(withText("LOCATION OF JOB: " + jobPosting.getLocationOfJob())));
        onView(withId(R.id.job_description)).check(matches(withText("JOB DESCRIPTION: " + jobPosting.getJobDescription())));
        onView(withId(R.id.type_of_job)).check(matches(withText("TYPE OF JOB: " + jobPosting.getTypeOfJob())));
        onView(withId(R.id.job_requirements)).check(matches(withText("JOB REQUIREMENTS: " + jobPosting.getJobRequirements())));
        onView(withId(R.id.pay)).check(matches(withText("PAY : $" + jobPosting.getPay())));
        onView(withId(R.id.date_of_posting)).check(matches(withText("DATE OF POSTING: " + jobPosting.getDateOfPosting())));
        onView(withId(R.id.deadline)).check(matches(withText("DEADLINE: " + jobPosting.getDeadline())));

    }

    @Test
    public void testCreateJobPosting() {
        ActivityScenario.launch(JobPostingActivity.class);
        onView(withId(R.id.job_name_posting)).perform(typeText("Software Engineer"));
        onView(withId(R.id.employer_name_posting)).perform(typeText("ABC Corp"));
        onView(withId(R.id.job_location_posting)).perform(typeText("New York"));
        onView(withId(R.id.job_description_posting)).perform(typeText("Develop software applications."));
        onView(withId(R.id.type_of_job_posting)).perform(typeText("Full-time"));
        onView(withId(R.id.job_requirements_posting)).perform(typeText("3 years experience"));
        onView(withId(R.id.pay_posting)).perform(typeText("100000"));
        onView(withId(R.id.date_of_posting_posting)).perform(typeText("2025-01-01"));
        onView(withId(R.id.deadline_posting)).perform(typeText("2025-02-01"));

        onView(withId(R.id.job_post_button)).perform(click());

//        onView(withText("Job Posting Created!")).check(matches(isDisplayed()));
    }
}
