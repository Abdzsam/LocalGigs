package ca.dal.csci3130.g21;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.Locale;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;


public class JobPostingActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnCameraIdleListener {

    private JobPostingDataLayer dataLayer;

    private EditText jobNameEditText;
    private EditText employerNameEditText;
    private EditText jobLocationEditText;
    private EditText jobDescriptionEditText;
    private EditText typeOfJobEditText;
    private EditText jobRequirementsEditText;
    private EditText payEditText;
    private EditText dateOfPostingEditText;
    private EditText deadlineEditText;
    private FirebaseDatabase db;
    private GoogleMap mMap;
    private Marker centerMarker;
    private LatLng selectedLocation;
    private TextView textSelectDate;
    private String dbURL = "https://quick-cash-g21-1efa3-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_posting_ui);

        // Initializing the Fake Data Layer
        dataLayer = new JobPostingDataLayer();
        initMap();
        // Binding UI elements
        jobNameEditText = findViewById(R.id.job_name_posting);
        employerNameEditText = findViewById(R.id.employer_name_posting);
        jobLocationEditText = findViewById(R.id.job_location_posting);
        jobDescriptionEditText = findViewById(R.id.job_description_posting);
        typeOfJobEditText = findViewById(R.id.type_of_job_posting);
        jobRequirementsEditText = findViewById(R.id.job_requirements_posting);
        payEditText = findViewById(R.id.pay_posting);
        dateOfPostingEditText = findViewById(R.id.date_of_posting_posting);
        textSelectDate = findViewById(R.id.date_of_posting_posting);
        textSelectDate.setOnClickListener(v -> showDatePicker());

        findViewById(R.id.job_post_button).setOnClickListener(v -> createJobPosting());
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
        String employerName = employerNameEditText.getText().toString();
        String jobLocation = jobLocationEditText.getText().toString();
        String jobDescription = jobDescriptionEditText.getText().toString();
        String typeOfJob = typeOfJobEditText.getText().toString();
        String jobRequirements = jobRequirementsEditText.getText().toString();
        double pay = Double.parseDouble(payEditText.getText().toString());
        String dateOfPosting = dateOfPostingEditText.getText().toString();
        String deadline = deadlineEditText.getText().toString();

        // Creating a new JobPostingModel instance
        JobPostingModel newJobPosting = new JobPostingModel(
                jobName,
                employerName,
                jobDescription,
                jobLocation,
                typeOfJob,
                jobRequirements,
                pay,
                dateOfPosting,
                deadline
        );

        dataLayer.savePostToDb(newJobPosting)
                .thenAccept(result -> {
                    Toast.makeText(this, "Job Posting Created!", Toast.LENGTH_SHORT).show();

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
        LatLng defaultLocation =new LatLng(LocationData.getLat(),LocationData.getLon());
        mMap.moveCamera(CameraUpdateFactory.newLatLng(defaultLocation));
        centerMarker = mMap.addMarker(new MarkerOptions().position(defaultLocation).title("Selected Location"));
        selectedLocation =defaultLocation;
      updateLocationText();
    }
}
