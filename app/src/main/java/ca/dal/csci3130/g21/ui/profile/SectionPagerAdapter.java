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
import ca.dal.csci3130.g21.ui.postinglist.PostingListFragment;

public class SectionPagerAdapter extends FragmentStateAdapter {

    private String email;
    private String role;
    public SectionPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, String email, String role) {
        super(fragmentManager, lifecycle);
        this.email = email;
        this.role = role;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return getProfileInfoFragment();
        }
        return new ListFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    private ProfileInfoFragment getProfileInfoFragment(){
        ProfileInfoFragment frag = new ProfileInfoFragment();
        Bundle bundle = new Bundle();

        bundle.putString("email", email);
        bundle.putString("role", role);

        frag.setArguments(bundle);

        return frag;
    }
}
