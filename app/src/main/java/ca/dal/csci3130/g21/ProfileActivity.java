package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.postinglist.PostingListFragment;
import ca.dal.csci3130.g21.ui.profile.ProfileInfoFragment;
import ca.dal.csci3130.g21.ui.profile.SectionPagerAdapter;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;

public class ProfileActivity extends AppCompatActivity {

    private UserDataLayer userDataLayer;
    private UserDataModel user;
    private String[] tabs = {"INFO", "HISTORY"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        var userId = getIntent().getParcelableExtra("userId", String.class);

        userDataLayer = new UserDataLayer();
        var future = userDataLayer.getUserById(userId);
        future.thenAccept(result -> {
            setProfileCard(result);
            setTabs();
        });
    }

    private void setProfileCard(UserDataModel user){
        this.user = user;
        ProfileCardView profileCard = (ProfileCardView) ((ViewGroup) findViewById(R.id.profile_card));
        profileCard.setUserName(user.name());
        profileCard.setRating(user.calculateReview());
    }

    private void setTabs(){
        TabLayout layout = (TabLayout) findViewById(R.id.tab_layout);
        ViewPager2 viewPager = (ViewPager2) findViewById(R.id.view_pager);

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
