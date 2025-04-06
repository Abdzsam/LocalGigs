package ca.dal.csci3130.g21.data.applications.impl;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.applications.IJobApplicationDataLayer;
import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;

public class JobApplicationDataLayer implements IJobApplicationDataLayer {

    public static final String APPLICATIONS_COLLECTION = "applications";
    public static final String FIELD_EMPLOYEE_ID = "employeeId";
    public static final String FIELD_JOB_ID = "jobId";
    private final FirebaseFirestore db;

    public JobApplicationDataLayer(){
        this.db = FirebaseFirestore.getInstance();
    }
    @Override
    public CompletableFuture<String> submitApplication(JobApplicationDataModel application) {
        var future = new CompletableFuture<String>();

        Map<String, Object> app = new HashMap<>();
        app.put(FIELD_EMPLOYEE_ID, application.employeeId());
        app.put(FIELD_JOB_ID, application.jobId());

        db.collection(APPLICATIONS_COLLECTION)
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

        db.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo(FIELD_JOB_ID, postId)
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

        db.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo(FIELD_EMPLOYEE_ID, userId)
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

        db.collection(APPLICATIONS_COLLECTION)
                .whereEqualTo(FIELD_JOB_ID, postId)
                .whereEqualTo(FIELD_EMPLOYEE_ID, userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        future.complete(!task.getResult().isEmpty());
                    }
                    else {
                        future.completeExceptionally(task.getException());
                    }
                });

        return future;

    }


}
