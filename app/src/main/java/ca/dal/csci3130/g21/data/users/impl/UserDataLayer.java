package ca.dal.csci3130.g21.data.users.impl;

import android.service.autofill.UserData;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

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
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>(){
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot documentSnapshot = task.getResult();
                            if (documentSnapshot.exists()){
                                Map<String, Object> post = documentSnapshot.getData();
                                UserDataModel p = new UserDataModel(
                                        post.get("userId").toString(),
                                        post.get("email").toString(),
                                        post.get("name").toString(),
                                        EUserRole.fromString(post.get("role").toString()));

                                future.complete(p);
                            }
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

        db.collection("user")
                .document(data.userId())
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        System.out.print("check");
                    }
                });
    }
}
