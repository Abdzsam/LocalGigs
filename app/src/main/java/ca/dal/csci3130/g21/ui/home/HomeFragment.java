package ca.dal.csci3130.g21.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Map;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.databinding.FragmentHomeBinding;
import ca.dal.csci3130.g21.ui.main.CustomAdapter;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    private JobPostingDataLayer _layer;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        _layer = new JobPostingDataLayer();

        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        _layer.getAllPosts()
                .thenAccept(result -> {
                    var formatted = getPostsAsArray(result);
                    RecyclerView recyclerView = root.findViewById(R.id.recycler_view);
                    recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
                    recyclerView.setAdapter(new CustomAdapter(formatted));
                });

        return root;
    }

    private static JobPostingModel[] getPostsAsArray(Map<String, JobPostingModel> p){
        return p.values().toArray(JobPostingModel[]::new);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}