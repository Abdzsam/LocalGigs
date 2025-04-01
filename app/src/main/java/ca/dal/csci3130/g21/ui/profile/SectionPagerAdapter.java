package ca.dal.csci3130.g21.ui.profile;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.fragment.app.ListFragment;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import ca.dal.csci3130.g21.ProfileActivity;
import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.ui.postinglist.PostingListFragment;

public class SectionPagerAdapter extends FragmentStateAdapter {

    private final UserDataModel user;

    public SectionPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, UserDataModel user) {
        super(fragmentManager, lifecycle);
        this.user = user;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return getProfileInfoFragment();
        }
        return getProfileHistoryFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    private ProfileInfoFragment getProfileInfoFragment(){
        ProfileInfoFragment frag = new ProfileInfoFragment();
        Bundle bundle = new Bundle();

        bundle.putString("email", user.email());
        bundle.putString("role", user.role().toString());

        frag.setArguments(bundle);

        return frag;
    }

    private HistoryListFragment getProfileHistoryFragment(){
        HistoryListFragment frag = new HistoryListFragment();
        Bundle bundle = new Bundle();

        bundle.putString("userId", user.userId());
        bundle.putString("role", user.role().toString());

        frag.setArguments(bundle);

        return frag;
    }
}
