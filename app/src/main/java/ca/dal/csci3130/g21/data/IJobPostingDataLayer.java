package ca.dal.csci3130.g21.data;

import java.util.HashMap;

public interface IJobPostingDataLayer {
    void savePostToDb(JobPostingModel job);

    void getAllPostsFromDb();

    void getAPostFromDb(String postId);

    HashMap<String, JobPostingModel> getAllPosts();

    JobPostingModel getPost(String postId);
}
