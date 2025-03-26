package ca.dal.csci3130.g21.data.postings;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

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

    /**
     * Filters all the posts in the database
     *
     * @param params
     * @return
     */
    CompletableFuture<List<JobPostingRecord>> filterPosts(FilterParameters params);

    /**
     * Returns boolean if specified user and specified post
     * @param userId is id of specified user
     * @param postId is id of specified post
     * @return future containing boolean
     */
    CompletableFuture<Boolean> isUsersPost(String userId, String postId);

    /**
     * Deletes specified post
     * @param postId is id of specified post
     * @return future containing boolean based on if post deleted successfully
     */
    CompletableFuture<Boolean> deletePost(String postId);
}
