package ca.dal.csci3130.g21.data;

import androidx.annotation.NonNull;

import java.sql.DatabaseMetaData;
import java.util.HashMap;

import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class JobPostingDataLayer {

    private FirebaseDatabase db;
    private DatabaseReference ref;
    private HashMap<String, JobPostingModel> postings;

    public JobPostingDataLayer(FirebaseDatabase db){
            this.db = db;
            this.ref = db.getReference("test");
            postings = new HashMap<String, JobPostingModel>();
    }

    public void readFromDb(){
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                postings.put("test", snapshot.getValue(JobPostingModel.class));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public JobPostingModel getJob(){
        return postings.get("test");
    }


}
