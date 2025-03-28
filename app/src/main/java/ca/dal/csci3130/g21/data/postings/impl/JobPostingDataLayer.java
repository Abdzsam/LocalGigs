package ca.dal.csci3130.g21.data.postings.impl;

import android.util.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterImpl;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import kotlin.Triple;

public class JobPostingDataLayer implements IJobPostingDataLayer {
    public static final String POSTS_COLLECTION = "posts";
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

        db.collection(POSTS_COLLECTION)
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
        db.collection(POSTS_COLLECTION)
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
        db.collection(POSTS_COLLECTION).document(postId)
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
    public CompletableFuture<List<JobPostingRecord>> filterPosts(FilterParameters params) {
        return getAllPosts()
                .thenApply(result -> FilterImpl.filterIterable(map2records(result), params));
    }

    private static List<JobPostingRecord> map2records(Map<String, JobPostingModel> input) {
        return input.entrySet().stream()
                .map(kv -> new JobPostingRecord(kv.getValue(), kv.getKey()))
                .collect(Collectors.toUnmodifiableList());
    }
    public CompletableFuture<Map<String, Triple<String, Double, Double>>> fetchJobLocations() {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, Triple<String, Double, Double>> locations = new HashMap<>();
            Task<QuerySnapshot> task = db.collection(POSTS_COLLECTION).get();

            try {
                Tasks.await(task); // Synchronously wait for the Firestore call to complete

                if (task.isSuccessful() && task.getResult() != null) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        String jobName = document.getString("jobName");
                        Double longitude = document.getDouble("longitude");
                        Double latitude = document.getDouble("latitude");

                        if (jobName != null && longitude != null && latitude != null) {
                            locations.put(document.getId(), new Triple<>(jobName, latitude, longitude));
                        }
                    }
                } else {
                    throw task.getException(); // Propagate the exception if failed
                }
            } catch (Exception e) {
                throw new CompletionException(e); // Wrap exceptions properly
            }

            return locations;
        });
    }


}
