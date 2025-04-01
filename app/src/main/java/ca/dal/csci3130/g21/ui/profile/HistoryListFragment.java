package ca.dal.csci3130.g21.ui.profile;

import static ca.dal.csci3130.g21.JobViewingActivity.TARGET_POST_ID;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import ca.dal.csci3130.g21.JobViewingActivity;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.databinding.FragmentPostingsBinding;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import ca.dal.csci3130.g21.ui.postinglist.PostingAdapter;
import ca.dal.csci3130.g21.ui.postinglist.PostingListFragment;

public class HistoryListFragment extends Fragment {

    private FragmentPostingsBinding binding;
    private HistoryAdapter adapter;
    private JobPostingDataLayer jobPostingDataLayer;
    private String userId;
    private String userRole;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        jobPostingDataLayer = new JobPostingDataLayer();

        binding = FragmentPostingsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        userId = getArguments().getString("userId");
        userRole = getArguments().getString("role");

        EUserRole role;
        if (userRole != null && userRole.equals(EUserRole.EMPLOYEE.toString())){
            role = EUserRole.EMPLOYEE;
        } else {
            role = EUserRole.EMPLOYER;
        }


        binding.refreshView.setOnRefreshListener(() -> jobPostingDataLayer.getUserHistory(userId, role)
                .thenAccept(result -> {
                    adapter.setPosts(result.toArray(JobPostingRecord[]::new));
                    binding.refreshView.setRefreshing(false);
                }));
        jobPostingDataLayer.getUserHistory(userId, role)
                .thenAccept(result -> {
                    var formatted = result.toArray(JobPostingRecord[]::new);
                    RecyclerView recyclerView = binding.recyclerView;
                    recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
                    adapter = new HistoryAdapter(formatted, model -> {
                        Log.v("CLICK", "You have clicked the job: " + model.id());

                        var context = getContext();
                        Intent intent = new Intent(context, JobViewingActivity.class);
                        intent.putExtra(TARGET_POST_ID, model);
                        startActivity(intent);
                    });
                    recyclerView.setAdapter(adapter);
                })
                .exceptionally(ex -> {
                    Log.e("POSTING_FRAGMENT", "Couldn't load posts", ex);
                    return null;
                });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onResume(){
        super.onResume();

        var layer = new JobPostingDataLayer();
        layer.getUserHistory(userId, EUserRole.fromString(userRole))
                .thenAccept(result -> {
                    adapter.setPosts(result.toArray(JobPostingRecord[]::new));
                    binding.refreshView.setRefreshing(false);
                });
    }
}