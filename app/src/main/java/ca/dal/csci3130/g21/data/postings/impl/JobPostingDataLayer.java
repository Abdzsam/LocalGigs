package ca.dal.csci3130.g21.data.postings.impl;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JobPostingDataLayer implements IJobPostingDataLayer {

    private FirebaseFirestore db;
    private DatabaseReference ref;
    private HashMap<String, JobPostingModel> postings;

    private HashMap<String, HashMap<String, JobPostingModel>> tester;
    private ArrayList<Runnable> runnables = new ArrayList<>();

    public JobPostingDataLayer(FirebaseDatabase db){
            /*this.db = db;
            this.ref = db.getReference("posts");*/

            this.db = FirebaseFirestore.getInstance();

            postings = new HashMap<String, JobPostingModel>();
    }

    @Override
    public void savePostToDb(JobPostingModel job) {
        String postId = UUID.randomUUID().toString();

        Map<String, Object> post = new HashMap<>();
        post.put("jobTitle", job.getJobName());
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
        //ref.child(postId).setValue(job);
    }

    @Override
    public void getAllPostsFromDb(){
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<JobPostingModel> list = new ArrayList<>();
                
                for (DataSnapshot ds : snapshot.getChildren()){
                    //Gets post from db in form of HashMap
                    GenericTypeIndicator<HashMap<String, Object>> t = new GenericTypeIndicator<HashMap<String, Object>>() {};
                    HashMap<String, Object> b = (HashMap<String, java.lang.Object>) ds.getValue(t);
                   
                    //Converts HashMap post into JobPostingModel
                    String postId = ds.getKey();
                    JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(b);
                    
                    //Puts post into postings HashMap for retrieval
                    postings.put(postId, p);
                }

                for (Runnable runnable : runnables){
                    runnable.run();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    
    @Override
    public void getAPostFromDb(String postId){
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                GenericTypeIndicator<HashMap<String, Object>> t = new GenericTypeIndicator<HashMap<String, Object>>() {};
                HashMap<String, Object> b = snapshot.child(postId).getValue(t);
                
                JobPostingModel p = JobPostingModel.createJobPostingModelFromHash(b);
                
                postings.put(postId, p);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public Map<String, JobPostingModel> getAllPosts(){
        return Map.copyOf(postings);
    }
    
    @Override
    public JobPostingModel getPost(String postId) {
        if (postings.get(postId) == null) {
            return null;
        }
        
        return postings.get(postId); 
    }

    public void addPostChangeListener(Runnable runnable){
        runnables.add(runnable);
    }
}
