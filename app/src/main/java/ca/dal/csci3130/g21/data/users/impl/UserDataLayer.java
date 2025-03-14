package ca.dal.csci3130.g21.data.users.impl;

import android.service.autofill.UserData;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class UserDataLayer implements IUserDataLayer {

    FirebaseFirestore db;

    public UserDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }

    public @Nullable CompletableFuture<UserDataModel> getUserById(@NotNull String id) {
        CompletableFuture<UserDataModel> future = new CompletableFuture<>();

        db.collection("user").document(id).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot documentSnapshot = task.getResult();
                        if (documentSnapshot.exists()){
                            Map<String, Object> post = documentSnapshot.getData();

                            UserDataModel p;

                            if (post.get("ratingTotal") instanceof Long) {
                                double rating = (long) post.get("ratingTotal");

                                p = new UserDataModel(
                                        post.get("userId").toString(),
                                        post.get("email").toString(),
                                        post.get("name").toString(),
                                        EUserRole.fromString(post.get("role").toString()),
                                        rating,
                                        (long) post.get("ratingCount"));
                            }
                            else {
                                p = new UserDataModel(
                                        post.get("userId").toString(),
                                        post.get("email").toString(),
                                        post.get("name").toString(),
                                        EUserRole.fromString(post.get("role").toString()),
                                        (double) post.get("ratingTotal"),
                                        (long) post.get("ratingCount"));
                            }

                            future.complete(p);
                        }
                    }
                });

        return future;
    }

    @Override
    public void createUser(@NotNull UserDataModel data) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", data.userId());
        user.put("email", data.email());
        user.put("name", data.email());
        user.put("role", data.role());
        user.put("ratingTotal", data.ratingTotal());
        user.put("ratingCount", data.ratingCount());

        db.collection("user")
                .document(data.userId())
                .set(user)
                .addOnSuccessListener(unused -> System.out.print("check"));
    }

    @Override
    public void addReview(String userID, double rating) {
        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentReference ref = db.collection("users").document(userID);
            DocumentSnapshot snapshot = transaction.get(ref);

            double newRatingTotal = snapshot.getDouble("ratingTotal") + rating;
            long newRatingCount = snapshot.getLong("ratingCount") + 1;


            transaction.update(ref, "ratingTotal", newRatingTotal);
            transaction.update(ref, "ratingCount", newRatingCount);

            return null;
        }).addOnSuccessListener(unused -> Log.v("RATE", "Transaction Complete"))
                .addOnFailureListener(unused -> Log.v("RATE", "Transaction Failed"));
    }
}
