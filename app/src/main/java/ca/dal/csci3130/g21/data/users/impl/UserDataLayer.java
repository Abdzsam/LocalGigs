package ca.dal.csci3130.g21.data.users.impl;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class UserDataLayer implements IUserDataLayer {

    FirebaseFirestore db;

    public UserDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }

    @Override
    public @Nullable UserDataModel getUserById(@NotNull String id) {
        return null;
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
