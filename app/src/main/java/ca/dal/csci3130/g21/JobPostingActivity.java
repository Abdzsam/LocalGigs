package ca.dal.csci3130.g21;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.RemoteMessage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ca.dal.csci3130.g21.data.notifications.AccessTokenListener;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.taginput.TagInputView;
import com.google.auth.oauth2.GoogleCredentials;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class JobPostingActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnCameraIdleListener {

    private IJobPostingDataLayer jobPostingDataLayer;
    private String userId;

    private EditText jobNameEditText;
    private EditText jobLocationEditText;
    private EditText jobDescriptionEditText;
    private EditText payEditText;
    private GoogleMap mMap;
    private Marker centerMarker;
    private LatLng selectedLocation;
    private EditText textSelectDate;
    private TagInputView tagsEditor;
    private long selectedDeadline = 0;

    private static final String CREDENTIALS_FILE_PATH = "quick-cash-g21-1efa3-ee3d06cc31e7.json";

    private static final String PUSH_NOTIFICATION_ENDPOINT ="https://fcm.googleapis.com/v1/projects/quick-cash-g21-1efa3/messages:send";

    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_posting_ui);

        jobPostingDataLayer = new JobPostingDataLayer();
        userId = Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getUid();

        initMap();
        // Binding UI elements
        jobNameEditText = findViewById(R.id.job_name_posting);
        jobLocationEditText = findViewById(R.id.job_location_posting);
        jobDescriptionEditText = findViewById(R.id.job_description_posting);
        payEditText = findViewById(R.id.pay_posting);
        textSelectDate = findViewById(R.id.date_of_posting_posting);
        textSelectDate.setOnClickListener(v -> showDatePicker());
        tagsEditor = findViewById(R.id.job_tags_posting);

        findViewById(R.id.job_post_button).setOnClickListener(v -> createJobPosting());

        requestQueue = Volley.newRequestQueue(this);
    }

    private void showDatePicker(){
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    textSelectDate.setText(formattedDate);

                    var calender = Calendar.getInstance();
                    calender.set(selectedYear, selectedMonth, selectedDay, 23, 59);
                    selectedDeadline = calender.getTimeInMillis();
                },
                year, month, day
        );
        datePickerDialog.show();
    }
    private void initMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if(mapFragment!=null){
            mapFragment.getMapAsync(this);
        }
    }

    private void createJobPosting() {
        // Getting data
        String jobName = jobNameEditText.getText().toString();
        String jobDescription = jobDescriptionEditText.getText().toString();
        double pay = Double.parseDouble(payEditText.getText().toString());
        var tags = tagsEditor.getTags();

        // Creating a new JobPostingModel instance
        JobPostingModel newJobPosting = new JobPostingModel(
                jobName,
                userId,
                jobDescription,
                selectedLocation.longitude,
                selectedLocation.latitude,
                tags,
                pay,
                System.currentTimeMillis(),
                selectedDeadline,
                false,
                null

        );

        jobPostingDataLayer.savePostToDb(newJobPosting)
                .thenAccept(result -> {
                    Toast.makeText(this, "Job Posting Created!", Toast.LENGTH_SHORT).show();

                    checkMatchingUsersAndNotify(result,newJobPosting);
                    //Redirect back to JobPostingDisplayActivity or other activity
                    finish();
                })
                .exceptionally(err -> {
                    Log.e("POSTING_CREATE", "Couldn't create job posting", err);
                    Toast.makeText(this, "Couldn't create job posting", Toast.LENGTH_SHORT).show();

                    return null;
                });
    }

    @Override
    public void onCameraIdle() {
    selectedLocation =mMap.getCameraPosition().target;
    centerMarker.setPosition(selectedLocation);
    updateLocationText();
    }

    private void updateLocationText() {
        if(selectedLocation !=null){
            String locationText = String.format(Locale.getDefault(),
                    "Lat: %.6f, Lng: %.6f",
                    selectedLocation.latitude,
                    selectedLocation.longitude);
            jobLocationEditText.setText(locationText);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        setupMapDefaults();
        mMap.setOnCameraIdleListener(this);
    }

    private void setupMapDefaults() {
        LatLng defaultLocation =new LatLng(0, 0);
        mMap.moveCamera(CameraUpdateFactory.newLatLng(defaultLocation));
        centerMarker = mMap.addMarker(new MarkerOptions().position(defaultLocation).title("Selected Location"));
        selectedLocation =defaultLocation;
      updateLocationText();
    }

    private void checkMatchingUsersAndNotify(String jodID, JobPostingModel job) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        GeoLocation jobGeo = new GeoLocation(job.latitude(), job.longitude());
        String jobGeohash = GeoFireUtils.getGeoHashForLocation(jobGeo);
        String geohashPrefix = jobGeohash.substring(0, 4); // Adjust for desired precision

        // 1. Query users in the approximate geographic area
        db.collection("user")
                .whereGreaterThanOrEqualTo("geohash", geohashPrefix)
                .whereLessThanOrEqualTo("geohash", geohashPrefix + "\uf8ff")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Log.d("Notification", "Number of users in area: " + querySnapshot.size());
                    for (DocumentSnapshot userDoc : querySnapshot) {
                        UserDataModel user = UserDataModel.fromSnapshot(userDoc);
                        if (user == null){
                            Log.d("Notification", "User is null, skipping");
                            continue;
                        }

                        // 2. Check tag overlap
                        List<String> userTags = user.preferredJobTypes();
                        if (userTags == null || Collections.disjoint(userTags, Arrays.asList(job.tags()))) {
                            Log.d("Notification", "No matching tags for user " + user.userId());
                            continue; // Skip if no tag match
                        }

                        // 3. Check distance
                        GeoPoint userLocation = user.location();
                        if (userLocation == null){
                            Log.d("Notification", "No location for user " + user.userId());
                            continue;
                        }

                        double distance = calculateDistance(
                                userLocation.getLatitude(),
                                userLocation.getLongitude(),
                                job.latitude(),
                                job.longitude()
                        );
                        Log.d("Notification", "User " + user.userId() + " distance: " + distance);

                        if (distance <= user.radius() && user.role() == EUserRole.EMPLOYEE) {
                            Log.d("Notification", "Sending notification to user " + user.userId());
                            // Retrieve the auth token then send the notification using the user's FCM token.
                            getAccessToken(this, new AccessTokenListener() {
                                @Override
                                public void onAccessTokenReceived(String authToken) {
                                    // Use the getter method for the FCM token (if available, adjust as needed)
                                    sendNotificationToEndpoint(user.getFcmToken(), authToken, job, jodID);
                                }
                                @Override
                                public void onAccessTokenError(Exception exception) {
                                    Log.e("Notification", "Error getting auth token for user " + user.userId() + ": " + exception.getMessage());
                                }
                            });
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Notification", "Error fetching users", e));
    }

    // Calculate distance between two points (in kilometers)
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        double earthRadius = 6371; // Earth's radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    private void sendNotificationToEndpoint(String fcmToken, String authToken, JobPostingModel job, String jobID) {
        try {
            JSONObject messageJSONBody = new JSONObject();
            messageJSONBody.put("token", fcmToken);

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
                        Toast.makeText(this, "Notification Sent Successfully", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Log.e("NotificationError", "Error Response: " + error.toString());
                        if (error.networkResponse != null) {
                            Log.e("NotificationError", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("NotificationError", "Error Data: " + new String(error.networkResponse.data));
                        }
                        Toast.makeText(this, "Failed to Send Notification", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void getAccessToken(Context context, AccessTokenListener listener) {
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
                Log.d("token","token"+token);
            } catch (IOException e) {
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }


}
