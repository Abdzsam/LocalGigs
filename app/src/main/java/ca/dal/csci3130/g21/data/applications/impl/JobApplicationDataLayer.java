package ca.dal.csci3130.g21.data.applications.impl;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.applications.IJobApplicationDataLayer;
import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;

public class JobApplicationDataLayer implements IJobApplicationDataLayer {

    private final FirebaseFirestore db;

    public JobApplicationDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }
    @Override
    public CompletableFuture<String> submitApplication(JobApplicationDataModel application) {
        var future = new CompletableFuture<String>();

        Map<String, Object> app = new HashMap<>();
        app.put("employeeId", application.employeeId());
        app.put("jobId", application.jobId());

        db.collection("applications")
                .add(app)
                .addOnCompleteListener(result -> {
                    if (result.isSuccessful()){
                        future.complete(result.getResult().getId());
                    }
                    else {
                        future.completeExceptionally(result.getException());
                    }
                });

        return future;
    }

    @Override
    public CompletableFuture<Map<String, JobApplicationDataModel>> getApplicationsForJob(String postId) {
        var future = new CompletableFuture<Map<String, JobApplicationDataModel>>();

        db.collection("applications")
                .whereEqualTo("jobId", postId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Map<String, JobApplicationDataModel> applications = new HashMap<>();

                        for (QueryDocumentSnapshot document: task.getResult()){
                            Map<String, Object> map = document.getData();

                            String appId = document.getId();

                            var app = JobApplicationDataModel.createApplicationFromHash(map);

                            applications.put(appId, app);
                        }

                        future.complete(applications);
                    }
                    else {
                        future.completeExceptionally(task.getException());
                    }
                });

        return future;
    }
    public CompletableFuture<Map<String, JobApplicationDataModel>> getApplicationsOfEmployee(String userId) {
        var future = new CompletableFuture<Map<String, JobApplicationDataModel>>();

        db.collection("applications")
                .whereEqualTo("employeeId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Map<String, JobApplicationDataModel> applications = new HashMap<>();

                        for (QueryDocumentSnapshot document: task.getResult()){
                            Map<String, Object> map = document.getData();

                            String appId = document.getId();

                            var app = JobApplicationDataModel.createApplicationFromHash(map);

                            applications.put(appId, app);
                        }

                        future.complete(applications);
                    }
                    else {
                        future.completeExceptionally(task.getException());
                    }
                });

        return future;
    }

    public CompletableFuture<Boolean> hasUserApplied(String userId, String postId) {
        var future = new CompletableFuture<Boolean>();

        db.collection("applications")
                .whereEqualTo("jobId", postId)
                .whereEqualTo("employeeId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()){
                            future.complete(false);
                        }
                        else {
                            future.complete(true);
                        }
                    }
                    else {
                        future.completeExceptionally(task.getException());
                    }
                });

        return future;

    }


}
