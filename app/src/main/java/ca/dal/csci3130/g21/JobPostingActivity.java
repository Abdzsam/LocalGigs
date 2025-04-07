package ca.dal.csci3130.g21;

import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.notifications.NotificationDataLayer;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.ui.taginput.TagInputView;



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
    private NotificationDataLayer notificationDataLayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        RequestQueue requestQueue;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_posting_ui);

        jobPostingDataLayer = DataLayerFactory.getDataLayer(DataLayerType.JOB_POSTINGS);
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
        notificationDataLayer = new NotificationDataLayer(requestQueue, this);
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
                selectedLocation.latitude,
                selectedLocation.longitude,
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

                    notificationDataLayer.checkMatchingUsersAndNotify(result,newJobPosting);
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
        selectedLocation = mMap.getCameraPosition().target;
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

        setMapView(defaultLocation, 0f);

        var locationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationClient.getLastLocation()
                .addOnCompleteListener(location -> {
                   var result = location.getResult();
                   setMapView(
                           new LatLng(result.getLatitude(), result.getLongitude()),
                           15
                   );
                });
    }

    private void setMapView(LatLng location, float zoom) {
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, zoom));
        centerMarker = mMap.addMarker(new MarkerOptions().position(location).title("Selected Location"));
        selectedLocation = location;
        updateLocationText();
    }

}
