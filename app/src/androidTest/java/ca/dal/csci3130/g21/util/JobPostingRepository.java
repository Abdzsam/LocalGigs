package ca.dal.csci3130.g21.util;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JobPostingRepository {
    public static JobPostingModel getJobPosting() {
        return new JobPostingModel(
                "Software Engineer",
                "Tech Company",
                "San Francisco, CA",
                0,
                0,
                new String[] {"thing", "thing2"},
                10.0,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                false,
                null
        );
    }
}
