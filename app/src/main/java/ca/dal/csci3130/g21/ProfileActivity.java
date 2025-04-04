package ca.dal.csci3130.g21;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.profile.SectionPagerAdapter;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;

public class ProfileActivity extends AppCompatActivity {

    private UserDataModel user;
    private final String[] tabs = {"INFO", "HISTORY"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        var userId = getIntent().getParcelableExtra("userId", String.class);

        UserDataLayer userDataLayer = new UserDataLayer();
        if (userId != null) {
            var future = userDataLayer.getUserById(userId);
            future.thenAccept(result -> {
                setProfileCard(result);
                setTabs();
            });
        }
    }

    private void setProfileCard(UserDataModel user){
        this.user = user;
        ProfileCardView profileCard = findViewById(R.id.profile_card);
        profileCard.setUserName(user.name());
        profileCard.setRating(user.calculateReview());
        profileCard.setId(user.userId());
    }

    private void setTabs(){
        TabLayout layout = findViewById(R.id.tab_layout);
        ViewPager2 viewPager = findViewById(R.id.view_pager);

        viewPager.setAdapter(new SectionPagerAdapter(getSupportFragmentManager(), getLifecycle(), user));
        new TabLayoutMediator(layout, viewPager, ((tab, position) -> {
            if (position == 0){
                tab.setText(tabs[(position)]);
            }
            else if (position == 1){
                tab.setText(tabs[(position)]);
            }

        })).attach();
    }



}
