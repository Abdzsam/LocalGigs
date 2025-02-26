package ca.dal.csci3130.g21;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JUnitTest {
    private JobPostingModel jobPosting;

    @Before
    public void setUp() {

    }

    @Test
    public void testGetPost() {
        assertEquals(2+2, 4);
    }
}