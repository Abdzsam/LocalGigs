package ca.dal.csci3130.g21.data.users.impl;

import android.util.Log;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Transaction;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserConstants;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class UserDataLayer implements IUserDataLayer {

    public static final String USER = "user";
    public static final String USER_ID_FIELD = "userId";
    public static final String EMAIL_FIELD = "email";
    public static final String NAME_FIELD = "name";
    public static final String ROLE_FIELD = "role";
    public static final String MONEY_FIELD = "moneyPool";
    FirebaseFirestore db;

    public UserDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }

    public CompletableFuture<UserDataModel> getUserById(@NotNull String id) {
        CompletableFuture<UserDataModel> future = new CompletableFuture<>();

        db.collection(USER).document(id).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot documentSnapshot = task.getResult();
                        if (documentSnapshot.exists()){
                            Map<String, Object> post = documentSnapshot.getData();

                            UserDataModel p;
                            List<String> preferredJobTypes = (List<String>) post.get("preferredJobTypes");
                            GeoPoint location = (GeoPoint) post.get("location");
                            Long radiusLong = (Long) post.get("radius");
                            long radius = radiusLong != null ? radiusLong : 0;
                            Long moneyPoolLong = (Long) post.get(MONEY_FIELD);
                            long moneyPool = moneyPoolLong != null ? moneyPoolLong : 0;
                            String fcmToken = (String) post.get("fcmToken");

                            if (post.get(UserConstants.RATING_TOTAL) instanceof Long) {
                                double rating = (long) post.get(UserConstants.RATING_TOTAL);

                                p = new UserDataModel(
                                        post.get(USER_ID_FIELD).toString(),
                                        post.get(EMAIL_FIELD).toString(),
                                        post.get(NAME_FIELD).toString(),
                                        EUserRole.fromString(post.get(ROLE_FIELD).toString()),
                                        rating,
                                        (long) post.get(UserConstants.RATING_COUNT),
                                        preferredJobTypes,
                                        location,
                                        radius,
                                        fcmToken,
                                        moneyPool);
                            }
                            else {
                                p = new UserDataModel(
                                        post.get(USER_ID_FIELD).toString(),
                                        post.get(EMAIL_FIELD).toString(),
                                        post.get(NAME_FIELD).toString(),
                                        EUserRole.fromString(post.get(ROLE_FIELD).toString()),
                                        (double) post.get(UserConstants.RATING_TOTAL),
                                        (long) post.get(UserConstants.RATING_COUNT),
                                        preferredJobTypes,
                                        location,
                                        radius,
                                        fcmToken,
                                        moneyPool);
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
        user.put(USER_ID_FIELD, data.userId());
        user.put(EMAIL_FIELD, data.name());
        user.put(NAME_FIELD, data.email());
        user.put(ROLE_FIELD, data.role());
        user.put(UserConstants.RATING_TOTAL, data.ratingTotal());
        user.put(UserConstants.RATING_COUNT, data.ratingCount());
        user.put("preferredJobTypes", data.preferredJobTypes());
        user.put("location", data.location());
        user.put("radius", data.radius());
        user.put("fcmToken", data.fcmToken());
        user.put("moneyPool", 0);

        db.collection(USER)
                .document(data.userId())
                .set(user);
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

    @Override
    public void updateUserLocation(String userId, GeoPoint geoPoint, String geoHash){
        db.collection("user")
                .document(userId)
                .update(
                        "location", geoPoint,
                        "geohash", geoHash
                );
    }

    @Override
    public void updateMoneyPool(String userId, long money){
        db.collection("user")
                .document(userId)
                .update("moneyPool", money);
    }
}
