package ca.dal.csci3130.g21;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Map;

public class RatingDialogFragment extends DialogFragment {
    private String userId;
    private String userName;
    private FirebaseFirestore db;
    private String dbURL = "https://quick-cash-g21-1efa3-default-rtdb.firebaseio.com";


    public RatingDialogFragment() {
        // Required empty constructor
    }

    public static RatingDialogFragment newInstance(String userId, String userName) {
        RatingDialogFragment fragment = new RatingDialogFragment();
        Bundle args = new Bundle();
        args.putString("userId", userId);
        args.putString("userName", userName);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userId = getArguments().getString("userId");
            userName = getArguments().getString("userName");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.rating_popup, null);

        TextView nameTextView = view.findViewById(R.id.person_name);
        RatingBar ratingBar = view.findViewById(R.id.rating_bar);
        Button submitButton = view.findViewById(R.id.submit_button);

        nameTextView.setText(userName);
        db = FirebaseFirestore.getInstance();

        submitButton.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            saveRating(userId, rating);
        });

        builder.setView(view);
        return builder.create();
    }

    public void saveRating(String personId, float rating) {
        Log.d("FirestoreDebug", "Updating user: " + personId);
        DocumentReference userRef = db.collection("user").document(personId);

        Log.d("FirestoreDebug", "Checking user existence: " + personId);
        db.collection("user").document(personId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Log.d("FirestoreDebug", "User exists in Firestore");
                    } else {
                        Log.e("FirestoreDebug", "User does NOT exist in Firestore");
                    }
                })
                .addOnFailureListener(e -> Log.e("FirestoreDebug", "Error fetching user", e));

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(userRef);

            if (!snapshot.exists()) {
                Log.e("FirestoreError", "User not found in Firestore");
                throw new FirebaseFirestoreException("User not found", FirebaseFirestoreException.Code.NOT_FOUND);
            }

            // Log retrieved values
            Double currentTotal = snapshot.getDouble("ratingTotal");
            Long currentCount = snapshot.getLong("ratingCount");

            // Handle null values safely
            double newTotal = (currentTotal != null ? currentTotal : 0) + rating;
            long newCount = (currentCount != null ? currentCount : 0) + 1;

            // Update Firestore
            Map<String, Object> updates = new HashMap<>();
            updates.put("ratingTotal", newTotal);
            updates.put("ratingCount", newCount);

            transaction.update(userRef, updates);
            return null;
        }).addOnSuccessListener(aVoid -> {
            if (isAdded()) {  // Ensure fragment is attached before using context
                Toast.makeText(requireContext(), "Rating submitted successfully", Toast.LENGTH_SHORT).show();
                dismiss();  // Dismiss only after showing the toast
            }
        }).addOnFailureListener(e -> {
            if (isAdded()) {  // Ensure fragment is attached before using context
                Log.e("FirestoreError", "Error fetching user", e);
                Toast.makeText(requireContext(), "Failed to submit rating", Toast.LENGTH_SHORT).show();
            }
        });
    }


        //write this code below to call this fragment from other activities.
//    String userId = "Enf31jJQ19hF88RihDqUkYADc4A3";  // Replace with actual user ID
//    String userName = "test6@dal.ca";  // Replace with actual name
//
//    RatingDialogFragment dialog = RatingDialogFragment.newInstance(userId, userName);
//        dialog.show(getSupportFragmentManager(), "RatingDialog");

}
