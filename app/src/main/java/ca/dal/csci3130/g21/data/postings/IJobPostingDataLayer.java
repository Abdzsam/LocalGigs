package ca.dal.csci3130.g21.data.postings;

import java.util.Map;

public interface IJobPostingDataLayer {
    /**
     * Takes a JobPostingModel and stores on the firebase database.
     * @param job
     */
    void savePostToDb(JobPostingModel job);

    /**
     * Gets all the posts from the firebase database and stores them in objects postings hash map.
     * Can retrieve posts from getAllPosts().
     */
    void getAllPostsFromDb();

    /**
     * Takes a id of a post and pulls the corresponding job posting from the database.
     * @param postId
     */
    void getAPostFromDb(String postId);

    /**
     * Gets all posts currently stored in JobPostingDataLayer.
     * @return Returns HashMap containing jobs stored in JobPostingDataLayer.
     */
    Map<String, JobPostingModel> getAllPosts();

    /**
     * Takes a ID of a post and returns the corresponding job posting stored in JobPostingDataLayer
     * @param postId
     * @return Returns job stored in JobPostingDataLayer matching the postId
     */
    JobPostingModel getPost(String postId);

    void addPostChangeListener(Runnable runnable);
}
