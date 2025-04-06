package ca.dal.csci3130.g21.data.notifications;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.maps.model.LatLng;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ca.dal.csci3130.g21.data.filtering.impl.FilterUtil;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.UserDataModel;

public class NotificationDataLayer {
    public static final String NOTIFICATION_LOG = "Notification";
    public static final String TOKEN = "token";
    public static final String NOTIFICATION_ERROR_LOG = "NotificationError";
    private final RequestQueue requestQueue;
    private final Context context;
    private static final String PUSH_NOTIFICATION_ENDPOINT ="https://fcm.googleapis.com/v1/projects/quick-cash-g21-1efa3/messages:send";
    private static final String CREDENTIALS_FILE_PATH = "quick-cash-g21-1efa3-ee3d06cc31e7.json";


    public NotificationDataLayer(RequestQueue requestQueue, Context context) {
        this.requestQueue = requestQueue;
        this.context = context;
    }

    public void checkMatchingUsersAndNotify(String jodID, JobPostingModel job) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        GeoLocation jobGeo = new GeoLocation(job.latitude(), job.longitude());
        String jobGeohash = GeoFireUtils.getGeoHashForLocation(jobGeo);
        String geohashPrefix = jobGeohash.substring(0, 4);

        // 1. Query users in the approximate geographic area
        db.collection("user")
                .whereGreaterThanOrEqualTo("geohash", geohashPrefix)
                .whereLessThanOrEqualTo("geohash", geohashPrefix + "\uf8ff")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Log.d(NOTIFICATION_LOG, "Number of users in area: " + querySnapshot.size());
                    for (DocumentSnapshot userDoc : querySnapshot) {
                        UserDataModel user = UserDataModel.fromSnapshot(userDoc);
                        if (user == null){
                            Log.d(NOTIFICATION_LOG, "User is null, skipping");
                            continue;
                        }

                        // 2. Check tag overlap
                        List<String> userTags = user.preferredJobTypes();
                        if (userTags == null || Collections.disjoint(userTags, Arrays.asList(job.tags()))) {
                            Log.d(NOTIFICATION_LOG, "No matching tags for user " + user.userId());
                            continue; // Skip if no tag match
                        }

                        // 3. Check distance
                        GeoPoint userLocation = user.location();
                        if (userLocation == null){
                            Log.d(NOTIFICATION_LOG, "No location for user " + user.userId());
                            continue;
                        }

                        double distance = FilterUtil.distanceKm(new LatLng(userLocation.getLatitude(), userLocation.getLongitude()), new LatLng(job.latitude(), job.longitude()));
                        Log.d(NOTIFICATION_LOG, "User " + user.userId() + " distance: " + distance);

                        if (distance <= user.radius() && user.role() == EUserRole.EMPLOYEE) {
                            final String fcmToken = user.fcmToken();
                            final String targetUserId = user.userId();

                            Log.d(NOTIFICATION_LOG, "Sending notification to user " + targetUserId);

                            // Retrieve the auth token then send the notification using the user's FCM token.
                            getAccessToken(new AccessTokenListener() {
                                @Override
                                public void onAccessTokenReceived(String authToken) {
                                    // Use the getter method for the FCM token (if available, adjust as needed)
                                    sendNotificationToEndpoint(fcmToken, authToken, job, jodID);
                                }
                                @Override
                                public void onAccessTokenError(Exception exception) {
                                    Log.e(NOTIFICATION_LOG, "Error getting auth token for user " + targetUserId + ": " + exception.getMessage());

                                }
                            });
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(NOTIFICATION_LOG, "Error fetching users", e));
    }

    private void sendNotificationToEndpoint(String fcmToken, String authToken, JobPostingModel job, String jobID) {
        try {
            JSONObject messageJSONBody = new JSONObject();
            messageJSONBody.put(TOKEN, fcmToken);

            JSONObject notificationJSONBody = new JSONObject();
            notificationJSONBody.put("title", "New Job Alert!");
            notificationJSONBody.put("body", "A new job matches your preferences: " + job.jobName());
            messageJSONBody.put("notification", notificationJSONBody);

            JSONObject dataJSONBody = new JSONObject();
            dataJSONBody.put("job_id", jobID);
            dataJSONBody.put("jobName", job.jobName());
            dataJSONBody.put("employerId", job.employerId());
            dataJSONBody.put("jobDescription", job.jobDescription());

            // Convert numbers to strings
            dataJSONBody.put("longitude", String.valueOf(job.longitude()));
            dataJSONBody.put("latitude", String.valueOf(job.latitude()));

            // Convert array to comma-separated string
            dataJSONBody.put("tags", TextUtils.join(",", job.tags()));

            // Convert numbers to strings
            dataJSONBody.put("pay", String.valueOf(job.pay()));
            dataJSONBody.put("dateOfPosting", String.valueOf(job.dateOfPosting()));
            dataJSONBody.put("deadline", String.valueOf(job.deadline()));
            dataJSONBody.put("complete", String.valueOf(job.complete()));

            // Handle nullable field
            if (job.assigneeId() != null) {
                dataJSONBody.put("assigneeId", job.assigneeId());
            }

            messageJSONBody.put("data", dataJSONBody);

            JSONObject pushNotificationJSONBody = new JSONObject();
            pushNotificationJSONBody.put("message", messageJSONBody);

            Log.d("NotificationPayload", pushNotificationJSONBody.toString());

            // Create the Volley request
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    PUSH_NOTIFICATION_ENDPOINT,
                    pushNotificationJSONBody,
                    response -> {
                        Log.d("NotificationResponse", "Response: " + response.toString());
                        Toast.makeText(context, "Notification Sent Successfully", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Log.e(NOTIFICATION_ERROR_LOG, "Error Response: " + error.toString());
                        if (error.networkResponse != null) {
                            Log.e(NOTIFICATION_ERROR_LOG, "Status Code: " + error.networkResponse.statusCode);
                            Log.e(NOTIFICATION_ERROR_LOG, "Error Data: " + new String(error.networkResponse.data));
                        }
                        Toast.makeText(context, "Failed to Send Notification", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    headers.put("Authorization", "Bearer " + authToken);
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e) {
            Log.e("NotificationJSONException", "Error creating notification JSON: " + e.getMessage());
            Toast.makeText(context, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void getAccessToken(AccessTokenListener listener) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            try {
                InputStream serviceAccountStream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials googleCredentials = GoogleCredentials
                        .fromStream(serviceAccountStream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));

                googleCredentials.refreshIfExpired(); // This will refresh the token if it's expired
                String token = googleCredentials.getAccessToken().getTokenValue();
                listener.onAccessTokenReceived(token);
                Log.d(TOKEN, TOKEN +token);
            } catch (IOException e) {
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }
}
