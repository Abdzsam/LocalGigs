package ca.dal.csci3130.g21;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.util.FakeJobPostingDataLayer;

public class JUnitTest {
    private FakeJobPostingDataLayer fakeDataLayer;
    private JobPostingModel jobPosting;

    @Before
    public void setUp() {
        fakeDataLayer = new FakeJobPostingDataLayer();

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
    public void testJobViewing() {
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

    @Test
    public void testJobPosting() {
        fakeDataLayer.savePostToDb(jobPosting);
        HashMap<String, JobPostingModel> allPosts = fakeDataLayer.getAllPosts();
        assertEquals(1, fakeDataLayer.getAllPosts().size());
        assertTrue(allPosts.containsKey("1"));
    }

    @Test
    public void testGetPost() {
        JobPostingModel job = new JobPostingModel(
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

        fakeDataLayer.savePostToDb(job);

        JobPostingModel retrievedPost = fakeDataLayer.getPost("1");
        assertNotNull(retrievedPost);
        assertEquals("Software Engineer", retrievedPost.getJobName());
    }

    @Test
    public void testGetAllPosts() {
        JobPostingModel job1 = new JobPostingModel(
                "Software Engineer",
                "ABC Corp",
                "Develop software applications.",
                "New York",
                "Full-time",
                "3 years experience",
                100000,
                "2025-01-01",
                "2025-02-01"
        );

        JobPostingModel job2 = new JobPostingModel(
                "Data Scientist",
                "XYZ Ltd",
                "Analyze data to provide insights.",
                "San Francisco",
                "Full-time",
                "2 years experience",
                120000,
                "2025-01-15",
                "2025-02-15"
        );

        fakeDataLayer.savePostToDb(job1);
        fakeDataLayer.savePostToDb(job2);

        HashMap<String, JobPostingModel> allPosts = fakeDataLayer.getAllPosts();
        assertEquals(2, allPosts.size());
        assertTrue(allPosts.containsKey("1"));
        assertTrue(allPosts.containsKey("2"));
    }
}

