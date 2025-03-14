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

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;

public class RatingDialogFragment extends DialogFragment {
    private String userId;
    private String userName;
    private UserDataLayer layer;


    public RatingDialogFragment() {
        layer = new UserDataLayer();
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

        submitButton.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            saveRating(userId, rating);
        });

        builder.setView(view);
        return builder.create();
    }

    public void saveRating(String personId, float rating) {
        layer.addReview(personId, rating);
    }


        //write this code below to call this fragment from other activities.
//    String userId = "Enf31jJQ19hF88RihDqUkYADc4A3";  // Replace with actual user ID
//    String userName = "test6@dal.ca";  // Replace with actual name
//
//    RatingDialogFragment dialog = RatingDialogFragment.newInstance(userId, userName);
//        dialog.show(getSupportFragmentManager(), "RatingDialog");

}
