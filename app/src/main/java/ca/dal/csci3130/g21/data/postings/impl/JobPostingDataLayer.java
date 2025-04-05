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
        map.put("latitude", job.latitude());
        map.put("longitude", job.longitude());
//        ArrayList<String> list = new ArrayList<>(Arrays.asList(job.tags()));
        map.put("tags", Arrays.asList(job.tags()));
        map.put("pay", job.pay());
        map.put("dateOfPosting", job.dateOfPosting());
        map.put("deadline", job.deadline());
        map.put("completed", job.complete());
        map.put("assigneeId", job.assigneeId());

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
                    if (Objects.equals(Objects.requireNonNull(result.getData()).get("employerID"), userId)) {
                        future.complete(true);
                    }
                    else {
                        future.complete(false);
                    }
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
            roleType = "assigneeId";
        }
        else if (role.equals(EUserRole.EMPLOYER)){
            roleType = "employerID";
        }

        db.collection("posts")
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
            transaction.update(ref, "assigneeId", userId);
            return null;
        }).addOnSuccessListener((a) -> {
            updateFuture.complete(null);
        }).addOnFailureListener(updateFuture::completeExceptionally);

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
        data.put("completed", true);

        db.collection("posts").document(postId).set(data, SetOptions.merge());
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
