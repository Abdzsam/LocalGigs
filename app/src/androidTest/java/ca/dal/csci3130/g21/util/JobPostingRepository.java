package ca.dal.csci3130.g21.util;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JobPostingRepository {
//    private static JobPostingModel jobPosting = new JobPostingModel(
//                "Software Engineer",
//                "Tech Corp",
//                "Develop and maintain software solutions.",
//                "New York",
//                "Full-time",
//                "Bachelor's in Computer Science or equivalent experience.",
//                75000,
//                "2025-02-12",
//                "2025-03-01"
//        );

    public static JobPostingModel getJobPosting() {
        return new JobPostingModel(
                "Software Engineer",
                "Tech Company",
                "San Francisco, CA",
                "Develop awesome apps.",
                "Full-time",
                "Bachelor's in CS, 2 years experience",
                100000.0,
                "2025-02-12",
                "2025-03-01",
                "fakeid"
        );
    }
}
