package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.profile.SectionPagerAdapter;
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
        TabLayout layout = (TabLayout) findViewById(R.id.tab_layout);
        ViewPager viewPager = (ViewPager) findViewById(R.id.view_pager);

        layout.addTab(layout.newTab().setText("Tab 1"));
        layout.addTab(layout.newTab().setText("Tab 2"));

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager()));
        layout.setupWithViewPager(viewPager);

    }

    private void setProfileCard(UserDataModel user){
        ProfileCardView profileCard = (ProfileCardView) ((ViewGroup) findViewById(R.id.profile_card));
        profileCard.setUserName(user.name());
        profileCard.setRating(user.calculateReview());
    }

}
