package ca.dal.csci3130.g21.data;

import androidx.annotation.NonNull;

import java.sql.DatabaseMetaData;
import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class JobPostingDataLayer {

    private FirebaseDatabase db;
    public static JobPostingModel temp;

    public JobPostingDataLayer(FirebaseDatabase db){
            this.db = db;
    }

}
