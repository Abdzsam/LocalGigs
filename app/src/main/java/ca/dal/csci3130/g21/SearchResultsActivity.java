package ca.dal.csci3130.g21;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import ca.dal.csci3130.g21.JobViewingActivity;
import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
import ca.dal.csci3130.g21.ui.postinglist.PostingAdapter;

public class SearchResultsActivity extends AppCompatActivity {

    private JobPostingDataLayer jobPostingDataLayer;
    private PostingAdapter adapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout refreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);

        jobPostingDataLayer = new JobPostingDataLayer();
        recyclerView = findViewById(R.id.recycler_view);
        refreshLayout = findViewById(R.id.refresh_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Commented out the intent part
        // Intent intent = getIntent();
        // FilterParameters filters = (FilterParameters) intent.getSerializableExtra("FILTER_PARAMS");

        // Hardcoded filter parameters to match all job postings
        Set<String> allTags = new HashSet<>();  // Empty set means no tag filtering
        double maxDistance = Double.MAX_VALUE;  // No distance limit
        double minPay = 11;  // No minimum pay restriction
        String keywords = null;  // No keyword restriction
        EFilterSorting sorting = EFilterSorting.RELEVANCE;  // Default sorting
        // Remove the hard coded part if not needed, Used it just for testing

        // Create test FilterParameters that match all postings
        FilterParameters filters = new FilterParameters(allTags, null, maxDistance, minPay, keywords, sorting);

        refreshLayout.setOnRefreshListener(() -> fetchFilteredJobs(filters));

        fetchFilteredJobs(filters);
    }


    private void fetchFilteredJobs(FilterParameters filters) {
        refreshLayout.setRefreshing(true);

        jobPostingDataLayer.getAllPosts().thenAccept(result -> {
            var filteredPosts = filterJobs(result, filters);
            adapter = new PostingAdapter(filteredPosts, post -> {
                Log.v("CLICK", "You clicked on job: " + post.id());

                Intent intent = new Intent(this, JobViewingActivity.class);
                intent.putExtra("TARGET_POST_ID", post);
                startActivity(intent);
            });

            recyclerView.setAdapter(adapter);
            refreshLayout.setRefreshing(false);
        }).exceptionally(ex -> {
            Log.e("SEARCH_RESULTS", "Error fetching jobs", ex);
            return null;
        });
    }

    private JobPostingRecord[] filterJobs(Map<String, JobPostingModel> allPosts, FilterParameters filters) {
        return allPosts.entrySet().stream()
                .filter(entry -> applyFilters(entry.getValue(), filters))
                .map(entry -> new JobPostingRecord(entry.getValue(), entry.getKey()))
                .toArray(JobPostingRecord[]::new);
    }

    private boolean applyFilters(JobPostingModel job, FilterParameters filters) {
        // Check minimum pay
        if (filters.minimumPay() > 0 && job.pay() < filters.minimumPay()) return false;

        // Check keywords in job name or description
        if (filters.keywords() != null) {
            String jobText = job.jobName().toLowerCase() + " " + job.jobDescription().toLowerCase();
            if (!jobText.contains(filters.keywords().toLowerCase())) return false;
        }

        // Check tags
        if (filters.tags() != null && !filters.tags().isEmpty()) {
            Set<String> jobTags = new HashSet<>(Arrays.asList(job.tags())); // Convert job's list to a set
            if (jobTags.stream().noneMatch(filters.tags()::contains)) return false;
        }

        return true;
    }
}
