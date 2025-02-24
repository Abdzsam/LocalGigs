package ca.dal.csci3130.g21.util;

import java.util.HashMap;

import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class FakeJobPostingDataLayer implements IJobPostingDataLayer {

    private HashMap<String, JobPostingModel> postings;

    public FakeJobPostingDataLayer() {
        this.postings = new HashMap<>();
    }

    @Override
    public void savePostToDb(JobPostingModel job) {
        String postId = String.valueOf(postings.size() + 1); // Generate a simple post ID based on the size
        postings.put(postId, job);
    }

    @Override
    public void getAllPostsFromDb() {
        // Not implemented for this fake data layer
    }

    @Override
    public void getAPostFromDb(String postId) {
        // Not implemented for this fake data layer
    }

    @Override
    public HashMap<String, JobPostingModel> getAllPosts() {
        return postings;
    }

    @Override
    public JobPostingModel getPost(String postId) {
        return postings.get(postId);
    }

    @Override
    public void addPostChangeListener(Runnable runnable) {

    }
}
