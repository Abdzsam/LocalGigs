package ca.dal.csci3130.g21.ui.profile;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.databinding.FragmentPostingsBinding;
import ca.dal.csci3130.g21.ui.postinglist.PostingAdapter;

public class ProfileInfoFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState){
        View root = inflater.inflate(R.layout.fragment_profile_details, container);
        var email = getArguments().getString("email");
        var role = getArguments().getString("role");

        setInfo(email, role, root);

        return root;
    }

    private void setInfo(String email, String role, View root){
        var emailText = (TextView) root.findViewById(R.id.email_profile);
        var roleText = (TextView) root.findViewById(R.id.role_profile);

        emailText.setText("Email: " + email);
        roleText.setText("Role: " + role);
    }
}
