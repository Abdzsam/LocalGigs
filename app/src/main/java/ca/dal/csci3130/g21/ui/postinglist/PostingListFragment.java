package ca.dal.csci3130.g21.ui.postinglist;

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

import ca.dal.csci3130.g21.JobViewingActivity;
import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.databinding.FragmentPostingsBinding;

public class PostingListFragment extends Fragment {

    public static final String FILTER_ARGUMENT_ID = "FILTER";
    private FragmentPostingsBinding binding;
    private PostingAdapter adapter;
    private IJobPostingDataLayer layer;

    /**
     * Creates a PostingListFragment with the given filtering parameters
     */
    public static PostingListFragment withFiltering(FilterParameters parameters) {
        var frag = new PostingListFragment();
        var bundle = new Bundle();
        bundle.putParcelable(FILTER_ARGUMENT_ID, parameters);
        frag.setArguments(bundle);
        return frag;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        layer = DataLayerFactory.getDataLayer(DataLayerType.JOB_POSTINGS);

        binding = FragmentPostingsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        FilterParameters params2 = FilterParameters.DEFAULT;
        if (getArguments() != null && getArguments().containsKey(FILTER_ARGUMENT_ID)) {
            params2 = getArguments().getParcelable(FILTER_ARGUMENT_ID, FilterParameters.class);
        }

        setFilterParameters(params2);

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

        layer.filterPosts(FilterParameters.DEFAULT)
                .thenAccept(result -> adapter.setPosts(result.toArray(JobPostingRecord[]::new)));
    }

    /**
     * Set the filter parameters for visible jobs
     * @param params
     */
    public void setFilterParameters(final FilterParameters params) {
        binding.refreshView.setOnRefreshListener(() -> layer.filterPosts(params)
                .thenAccept(result -> {
                    adapter.setPosts(result.toArray(JobPostingRecord[]::new));
                    binding.refreshView.setRefreshing(false);
                }));
        layer.filterPosts(params)
                .thenAccept(result -> {
                    var formatted = result.toArray(JobPostingRecord[]::new);
                    RecyclerView recyclerView = binding.recyclerView;
                    recyclerView.setLayoutManager(new LinearLayoutManager(this.getContext()));
                    adapter = new PostingAdapter(formatted, params, model -> {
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
    }
}