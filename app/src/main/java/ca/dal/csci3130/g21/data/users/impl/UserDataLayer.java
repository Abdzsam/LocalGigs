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
import ca.dal.csci3130.g21.data.users.UserConstants;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class UserDataLayer implements IUserDataLayer {

    public static final String USER = "user";
    FirebaseFirestore db;

    public UserDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }

    public @Nullable CompletableFuture<UserDataModel> getUserById(@NotNull String id) {
        CompletableFuture<UserDataModel> future = new CompletableFuture<>();

        db.collection(USER).document(id).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot documentSnapshot = task.getResult();
                        if (documentSnapshot.exists()){
                            Map<String, Object> post = documentSnapshot.getData();

                            UserDataModel p;

                            if (post.get(UserConstants.RATING_TOTAL) instanceof Long) {
                                double rating = (long) post.get(UserConstants.RATING_TOTAL);

                                p = new UserDataModel(
                                        post.get("userId").toString(),
                                        post.get("email").toString(),
                                        post.get("name").toString(),
                                        EUserRole.fromString(post.get("role").toString()),
                                        rating,
                                        (long) post.get(UserConstants.RATING_COUNT));
                            }
                            else {
                                p = new UserDataModel(
                                        post.get("userId").toString(),
                                        post.get("email").toString(),
                                        post.get("name").toString(),
                                        EUserRole.fromString(post.get("role").toString()),
                                        (double) post.get(UserConstants.RATING_TOTAL),
                                        (long) post.get(UserConstants.RATING_COUNT));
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
        user.put(UserConstants.RATING_TOTAL, data.ratingTotal());
        user.put(UserConstants.RATING_COUNT, data.ratingCount());

        db.collection(USER)
                .document(data.userId())
                .set(user)
                .addOnSuccessListener(unused -> System.out.print("check"));
    }

    @Override
    public void addReview(String userID, double rating) {
        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentReference ref = db.collection(USER).document(userID);
            DocumentSnapshot snapshot = transaction.get(ref);

            double newRatingTotal = snapshot.getDouble(UserConstants.RATING_TOTAL) + rating;
            long newRatingCount = snapshot.getLong(UserConstants.RATING_COUNT) + 1;


            transaction.update(ref, UserConstants.RATING_TOTAL, newRatingTotal);
            transaction.update(ref, UserConstants.RATING_COUNT, newRatingCount);

            return null;
        }).addOnSuccessListener(unused -> Log.v("RATE", "Transaction Complete"))
                .addOnFailureListener(unused -> Log.e("RATE", "Transaction Failed", unused));
    }
}
