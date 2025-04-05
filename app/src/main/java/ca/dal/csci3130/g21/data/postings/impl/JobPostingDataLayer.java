package ca.dal.csci3130.g21.data.postings.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterImpl;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import kotlin.Triple;

public class JobPostingDataLayer implements IJobPostingDataLayer {
    private static final String POSTS_COLLECTION = "posts";
    private static final String ASSIGNEE_ID = "assigneeId";
    private static final String COMPLETED = "completed";
    private static final String DEADLINE = "deadline";
    private static final String DATE_OF_POSTING = "dateOfPosting";
    private static final String PAY = "pay";
    private static final String TAGS = "tags";
    private static final String LONGITUDE = "longitude";
    private static final String LATITUDE = "latitude";
    private static final String JOB_DESCRIPTION = "jobDescription";
    private static final String EMPLOYER_ID = "employerID";
    private static final String JOB_NAME = "jobName";

    private final FirebaseFirestore db;

    public JobPostingDataLayer(){
            this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public CompletableFuture<String> savePostToDb(JobPostingModel job) {
        var future = new CompletableFuture<String>();
        Map<String, Object> map = new HashMap<>();
        map.put(JOB_NAME, job.jobName());
        map.put(EMPLOYER_ID, job.employerId());
        map.put(JOB_DESCRIPTION, job.jobDescription());
        map.put(LATITUDE, job.latitude());
        map.put(LONGITUDE, job.longitude());
        map.put(TAGS, Arrays.asList(job.tags()));
        map.put(PAY, job.pay());
        map.put(DATE_OF_POSTING, job.dateOfPosting());
        map.put(DEADLINE, job.deadline());
        map.put(COMPLETED, job.complete());
        map.put(ASSIGNEE_ID, job.assigneeId());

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
                        JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(Objects.requireNonNull(post));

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

    @Override
    public CompletableFuture<Boolean> isUsersPost(String userId, String postId) {
        var future = new CompletableFuture<Boolean>();

        db.collection(POSTS_COLLECTION)
                .document(postId)
                .get().addOnCompleteListener(task -> {
                    var result = task.getResult();
                    future.complete(
                            Objects.equals(Objects.requireNonNull(result.getData()).get(EMPLOYER_ID), userId)
                    );
                });

        return future;
    }

    @Override
    public CompletableFuture<Boolean> deletePost(String postId) {
        var future = new CompletableFuture<Boolean>();

        db.collection(POSTS_COLLECTION)
                .document(postId)
                .delete().addOnSuccessListener(v -> future.complete(true))
                .addOnFailureListener(v -> future.complete(false));

        return future;
    }

    @Override
    public CompletableFuture<List<JobPostingRecord>> getUserHistory(String userId, EUserRole role) {
        var future = new CompletableFuture<List<JobPostingRecord>>();

        String roleType = "";
        if (role.equals(EUserRole.EMPLOYEE)){
            roleType = ASSIGNEE_ID;
        }
        else if (role.equals(EUserRole.EMPLOYER)){
            roleType = EMPLOYER_ID;
        }

        db.collection(POSTS_COLLECTION)
                .whereEqualTo(roleType, userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<JobPostingRecord> postings = new ArrayList<>();
                        for (QueryDocumentSnapshot document: task.getResult()){
                            Map<String, Object> map = document.getData();

                            String postId = document.getId();

                            map.put("id", postId);
                            JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(map);

                            postings.add(new JobPostingRecord(p, postId));
                        }

                        future.complete(postings);
                    } else {
                        future.completeExceptionally(task.getException());
                    }
                });


        return future;
    }

    @Override
    public CompletableFuture<Void> hireUser(String jobId, String userId) {
        var updateFuture = new CompletableFuture<>();
        var deleteFuture = new CompletableFuture<>();

        var ref = db.collection(POSTS_COLLECTION).document(jobId);

        // assign user
        db.runTransaction(transaction ->  {
            transaction.update(ref, ASSIGNEE_ID, userId);
            return null;
        }).addOnSuccessListener(a -> updateFuture.complete(null)).addOnFailureListener(updateFuture::completeExceptionally);

        // delete stuff
        db.collection("applications")
                .whereEqualTo("jobId", jobId)
                .get()
                .addOnSuccessListener(query -> {
                    var batch = db.batch();
                    for (var document : query.getDocuments()) {
                        batch.delete(document.getReference());
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> deleteFuture.complete(null))
                            .addOnFailureListener(deleteFuture::completeExceptionally);
                })
                .addOnFailureListener(deleteFuture::completeExceptionally);

        return CompletableFuture.allOf(updateFuture, deleteFuture);
    }

    @Override
    public void completeJob(String postId) {
        Map<String, Boolean> data = new HashMap<>();
        data.put(COMPLETED, true);

        db.collection(POSTS_COLLECTION).document(postId).set(data, SetOptions.merge());
    }

    private static List<JobPostingRecord> map2records(Map<String, JobPostingModel> input) {
        return input.entrySet().stream()
                .map(kv -> new JobPostingRecord(kv.getValue(), kv.getKey()))
                .collect(Collectors.toUnmodifiableList());
    }
    public CompletableFuture<Map<String, Triple<String, Double, Double>>> fetchJobLocations() {
        var future = new CompletableFuture<Map<String, Triple<String, Double, Double>>>();

        db.collection(POSTS_COLLECTION).get()
                .addOnCompleteListener(result -> {
                    Map<String, Triple<String, Double, Double>> locations = new HashMap<>();
                    for (QueryDocumentSnapshot document : result.getResult()) {
                        String jobName = document.getString(JOB_NAME);
                        Double longitude = document.getDouble(LONGITUDE);
                        Double latitude = document.getDouble(LATITUDE);

                        if (jobName != null && longitude != null && latitude != null) {
                            locations.put(document.getId(), new Triple<>(jobName, latitude, longitude));
                        }
                        future.complete(locations);
                    }
                })
                .addOnFailureListener(future::completeExceptionally);

        return future;
    }


}
