package ca.dal.csci3130.g21.data.postings.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterImpl;
import ca.dal.csci3130.g21.data.filtering.impl.FilterUtil;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JobPostingDataLayer implements IJobPostingDataLayer {
    private final FirebaseFirestore db;

    public JobPostingDataLayer(){
            this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public CompletableFuture<String> savePostToDb(JobPostingModel job) {
        var future = new CompletableFuture<String>();
        Map<String, Object> map = new HashMap<>();
        map.put("jobName", job.jobName());
        map.put("employerID", job.employerId());
        map.put("jobDescription", job.jobDescription());
        map.put("longitude", job.longitude());
        map.put("latitude", job.latitude());
        ArrayList<String> list = new ArrayList<>(Arrays.asList(job.tags()));
        map.put("tags", list);
        map.put("pay", job.pay());
        map.put("dateOfPosting", job.dateOfPosting());
        map.put("deadline", job.deadline());

        db.collection("posts")
                .add(map)
                .addOnCompleteListener(result -> {
                    if (result.isSuccessful()) {
                        future.complete(result.getResult().getId());
                    } else {
                        future.completeExceptionally(result.getException());
                    }
                });

        return future;
    }

    @Override
    public CompletableFuture<Map<String, JobPostingModel>> getAllPosts(){
        CompletableFuture<Map<String, JobPostingModel>> future = new CompletableFuture<>();
        db.collection("posts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Map<String, JobPostingModel> postings = new HashMap<>();
                        for (QueryDocumentSnapshot document: task.getResult()){
                            Map<String, Object> map = document.getData();

                            String postId = document.getId();

                            map.put("id", postId);
                            JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(map);

                            postings.put(postId, p);
                        }

                        future.complete(postings);
                    } else {
                        future.completeExceptionally(task.getException());
                    }
                });

        return future;
    }
    
    @Override
    public CompletableFuture<JobPostingModel> getPost(String postId) {
        CompletableFuture<JobPostingModel> future = new CompletableFuture<>();
        db.collection("posts").document(postId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        Map<String, Object> post = document.getData();
                        JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(post);

                        future.complete(p);
                    }
                } else {
                    future.completeExceptionally(task.getException());
                }
            });

        return future;
    }

    @Override
    public Future<List<JobPostingModel>> filterPosts(FilterParameters params) {
        return getAllPosts()
                .thenApply(result -> FilterImpl.filterIterable(result.values(), params));
    }
}
