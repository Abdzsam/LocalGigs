package ca.dal.csci3130.g21.data.applications;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.applications.impl.JobApplicationDataLayer;


public interface IJobApplicationDataLayer {
    /**
     * Takes a JobApplicationDataModel and saves it to the firebase database.
     * @param application the application to be saved
     * @return future that will be completed returning the new ID for that application
     */
    CompletableFuture<String> submitApplication(JobApplicationDataModel application);

    /**
     * Takes a post ID and retrieves the applications associated with said post
     * @param postId the post ID to find associated applications
     * @return future that will be completed returning a map of the applications and associated ID
     */
    CompletableFuture<Map<String, JobApplicationDataModel>> getApplicationsForJob(String postId);
    /**
     * Takes a post ID and retrieves the applications associated with said post
     * @param userId the user ID to find associated applications
     * @return future that will be completed returning a map of the applications and associated userID
     */
    CompletableFuture<Map<String, JobApplicationDataModel>> getApplicationsOfEmployee(String userId);
    /**
     * Returns a boolean based on if the user has applied to a job.
     * @param userId is the id of the user being checked
     * @param postId is the id of the post being applied to.
     * @return true if user has applied and false if otherwise.
     */
    CompletableFuture<Boolean> hasUserApplied(String userId, String postId);
}
