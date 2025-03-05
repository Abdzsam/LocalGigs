package ca.dal.csci3130.g21.ui.postinglist;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Map;

import ca.dal.csci3130.g21.JobViewingActivity;
import ca.dal.csci3130.g21.MainActivity;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.databinding.FragmentPostingsBinding;

public class PostingListFragment extends Fragment {

    private FragmentPostingsBinding binding;

    private JobPostingDataLayer _layer;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        _layer = new JobPostingDataLayer();

        binding = FragmentPostingsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        _layer.getAllPosts()
                .thenAccept(result -> {
                    var formatted = getPostsAsArray(result);
                    RecyclerView recyclerView = binding.recyclerView;
                    recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
                    recyclerView.setAdapter(new PostingAdapter(formatted, new PostingAdapter.OnItemClickListener() {
                        @Override
                        public void onItemClick(JobPostingRecord model) {
                            Log.v("CLICK", "You have clicked the job: " + model.id());

                            var context = getContext();
                            Intent intent = new Intent(context, JobViewingActivity.class);
                            intent.putExtra("post", model);
                            startActivity(intent);
                        }
                    }));
                })
                .exceptionally(ex -> {
                    Log.e("POSTING_FRAGMENT", "Couldn't load posts", ex);
                    return null;
                });

        return root;
    }

    private static JobPostingRecord[] getPostsAsArray(Map<String, JobPostingModel> p){
        return p.entrySet().stream()
                .map(e -> new JobPostingRecord(e.getValue(), e.getKey()))
                .toArray(JobPostingRecord[]::new);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}