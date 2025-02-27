package ca.dal.csci3130.g21.data.postings;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface IJobPostingDataLayer {
    /**
     * Takes a JobPostingModel and stores on the firebase database.
     * @param job the job to be saved
     * @return future that will be completed with the new ID for that post
     */
    CompletableFuture<String> savePostToDb(JobPostingModel job);

    /**
     * Gets all posts currently stored in JobPostingDataLayer.
     * @return Returns HashMap containing jobs stored in JobPostingDataLayer.
     */
    CompletableFuture<Map<String, JobPostingModel>> getAllPosts();

    /**
     * Takes a ID of a post and returns the corresponding job posting stored in JobPostingDataLayer
     * @param postId
     * @return Returns job stored in JobPostingDataLayer matching the postId
     */
    CompletableFuture<JobPostingModel> getPost(String postId);
}
