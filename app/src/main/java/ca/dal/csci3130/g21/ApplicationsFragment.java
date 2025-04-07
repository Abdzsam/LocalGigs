package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;
import ca.dal.csci3130.g21.data.applications.impl.JobApplicationDataLayer;
import ca.dal.csci3130.g21.ui.application.JobApplicationsAdapter;

public class ApplicationsFragment extends Fragment {
    RecyclerView recyclerView;
    private JobApplicationsAdapter adapter;
    private JobApplicationDataLayer dataLayer;
    private String userId;

    public ApplicationsFragment(){
        if (FirebaseAuth.getInstance().getCurrentUser() != null){
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.employee_applications_ui, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        dataLayer = new JobApplicationDataLayer();
        fetchApplications();
    }

    private void fetchApplications() {
        CompletableFuture<Map<String, JobApplicationDataModel>> future = dataLayer.getApplicationsOfEmployee(userId);
        future.thenAccept(applicationsMap -> {
            List<JobApplicationDataModel> applications = new ArrayList<>(applicationsMap.values());
            requireActivity().runOnUiThread(() -> {
                adapter = new JobApplicationsAdapter(applications);
                recyclerView.setAdapter(adapter);
                });
        }).exceptionally(e -> {
            requireActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Error",Toast.LENGTH_SHORT).show());
            return null;
        });
    }
}


