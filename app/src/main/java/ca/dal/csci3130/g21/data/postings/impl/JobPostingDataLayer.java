package ca.dal.csci3130.g21.data.postings.impl;

import android.app.VoiceInteractor;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import kotlinx.coroutines.Job;

public class JobPostingDataLayer implements IJobPostingDataLayer {

    private final FirebaseFirestore db;
    private DatabaseReference ref;
    private final HashMap<String, JobPostingModel> postings;

    private final ArrayList<Runnable> runnables = new ArrayList<>();

    public JobPostingDataLayer(){
            this.db = FirebaseFirestore.getInstance();

            postings = new HashMap<String, JobPostingModel>();
    }

    @Override
    public void savePostToDb(JobPostingModel job) {
        String postId = UUID.randomUUID().toString();

        Map<String, Object> post = new HashMap<>();
        post.put("jobName", job.getJobName());
        post.put("nameOfEmployer", job.getNameOfEmployer());
        post.put("jobDescription", job.jobDescription());
        post.put("locationOfJob", job.locationOfJob());
        post.put("typeOfJob", job.typeOfJob());
        post.put("jobRequirements", job.getJobRequirements());
        post.put("pay", job.getPay());
        post.put("dateOfPosting", job.getDateOfPosting());
        post.put("deadline", job.getDeadline());

        db.collection("posts")
                .add(post)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
            @Override
            public void onSuccess(DocumentReference documentReference) {
                System.out.print("check");
            }
        });
    }

    @Override
    public CompletableFuture<Map<String, JobPostingModel>> getAllPosts(){
        CompletableFuture<Map<String, JobPostingModel>> future = new CompletableFuture<>();
        db.collection("posts")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            Map<String, JobPostingModel> postings = new HashMap<>();
                            for (QueryDocumentSnapshot document: task.getResult()){
                                Map<String, Object> map = document.getData();

                                String postId = document.getId();
                                JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(map);

                                postings.put(postId, p);
                            }

                            future.complete(postings);
                        } else {
                            System.out.print("failed");
                        }
                    }
                });

        return future;
    }
    
    @Override
    public CompletableFuture<JobPostingModel> getPost(String postId) {
        CompletableFuture<JobPostingModel> future = new CompletableFuture<>();
        db.collection("posts").document(postId)
            .get()
            .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        Map<String, Object> post = document.getData();
                        JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(post);

                        future.complete(p);
                    }
                }
            }
        });

        return future;
    }
}
