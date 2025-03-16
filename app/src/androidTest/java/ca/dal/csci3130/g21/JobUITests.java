package ca.dal.csci3130.g21;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;
import android.os.Parcelable;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import ca.dal.csci3130.g21.util.JobPostingRepository;

@RunWith(AndroidJUnit4.class)
public class JobUITests {
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static String formatDate(long date) {
        return sdf.format(new Date(date));
    }

    @Test
    public void testJobPostingDetailsDisplayed() {
        ActivityScenario.launch(new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), JobViewingActivity.class)
                .putExtra(JobViewingActivity.TARGET_POST_ID, (Parcelable) new JobPostingRecord(JobPostingRepository.getJobPosting(), "id")));
        var jobPosting = JobPostingRepository.getJobPosting();

        onView(withId(R.id.job_name)).check(matches(withText("JOB NAME: " + jobPosting.jobName())));
        onView(withId(R.id.job_description)).check(matches(withText("JOB DESCRIPTION: " + jobPosting.jobDescription())));
        onView(withId(R.id.pay)).check(matches(withText("PAY: $" + jobPosting.pay())));
        onView(withId(R.id.date_of_posting)).check(matches(withText("DATE OF POSTING: " + formatDate(jobPosting.dateOfPosting()))));
        onView(withId(R.id.deadline)).check(matches(withText("DEADLINE: " + formatDate(jobPosting.dateOfPosting()))));
    }
}
