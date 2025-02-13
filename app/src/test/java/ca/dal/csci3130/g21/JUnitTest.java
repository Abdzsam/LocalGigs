package ca.dal.csci3130.g21;

import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;
import ca.dal.csci3130.g21.data.JobPostingModel;

public class JUnitTest {

    private JobPostingModel jobPosting;

    @Before
    public void setUp() {
        jobPosting = new JobPostingModel(
                "Software Engineer",
                "Tech Corp",
                "Develop and maintain software solutions.",
                "New York",
                "Full-time",
                "Bachelor's in Computer Science or equivalent experience.",
                75000.0,
                "2025-02-12",
                "2025-03-01"
        );
    }

    @Test
    public void testJobPostingDetails() {
        assertEquals("Software Engineer", jobPosting.getJobName());
        assertEquals("Tech Corp", jobPosting.getNameOfEmployer());
        assertEquals("New York", jobPosting.getLocationOfJob());
        assertEquals("Develop and maintain software solutions.", jobPosting.getJobDescription());
        assertEquals("Full-time", jobPosting.getTypeOfJob());
        assertEquals("Bachelor's in Computer Science or equivalent experience.", jobPosting.getJobRequirements());
        assertEquals(75000.0, jobPosting.getPay(), .001);
        assertEquals("2025-02-12", jobPosting.getDateOfPosting());
        assertEquals("2025-03-01", jobPosting.getDeadline());
    }
}

