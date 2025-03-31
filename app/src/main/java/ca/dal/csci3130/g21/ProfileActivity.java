package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;

public class ProfileActivity extends AppCompatActivity {

    private UserDataLayer userDataLayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        var userId = getIntent().getParcelableExtra("userId", String.class);

        userDataLayer = new UserDataLayer();
        var future = userDataLayer.getUserById(userId);
        future.thenAccept(this::setProfileCard);
    }

    private void setProfileCard(UserDataModel user){
        ProfileCardView profileCard = (ProfileCardView) ((ViewGroup) findViewById(R.id.profile_card));
        profileCard.setUserName(user.name());
        profileCard.setRating(user.calculateReview());
    }

}
