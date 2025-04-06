package ca.dal.csci3130.g21.data.postings;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import kotlin.Triple;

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

    /**
     * Returns history of posts from a given user.
     * @param userId is id of user you want to retrieve history of
     * @param role the role of the user
     * @return future of history
     */
    CompletableFuture<List<JobPostingRecord>> getUserHistory(String userId, EUserRole role);

    /**
     * Hire the given user for the given job
     * This will remove all applications for that job
     *
     * @param jobId  target job
     * @param userId target employee
     * @return the updated job
     */
    CompletableFuture<Void> hireUser(String jobId, String userId);

    /**
     * Completes a job post
     * @param postId target job
     */
    void completeJob(String postId);

    /**
     * Fetches a list of the locations of all open jobs for display on a map.
     * @return Map of job id -> Triple of (name, lat, long)
     */
    CompletableFuture<Map<String, Triple<String, Double, Double>>> fetchJobLocations();
}
