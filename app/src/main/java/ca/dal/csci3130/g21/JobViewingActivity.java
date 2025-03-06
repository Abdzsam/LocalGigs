package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class JobViewingActivity extends AppCompatActivity implements OnMapReadyCallback{
    public static final String TARGET_POST_ID = "post_id";
    private MapView mapView;
    private GoogleMap googleMap;
    private double latitude, longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_viewing_ui);

        JobPostingModel post = getIntent().getParcelableExtra(TARGET_POST_ID);

        TextView jobNameTextView = findViewById(R.id.job_name);
        TextView employerIdTextView = findViewById(R.id.employer_id);
        TextView jobDescriptionTextView = findViewById(R.id.job_description);
        TextView tagsTextView = findViewById(R.id.tags);
        TextView payTextView = findViewById(R.id.pay);
        TextView dateOfPostingTextView = findViewById(R.id.date_of_posting);
        TextView deadlineTextView = findViewById(R.id.deadline);


        // Displaying job posting details
        jobNameTextView.setText("JOB NAME: " + post.jobName());
        employerIdTextView.setText("EMPLOYER ID: " + post.employerId());
        jobDescriptionTextView.setText("JOB DESCRIPTION: " + post.jobDescription());
        tagsTextView.setText("TAGS: " + String.join(", ", post.tags()));
        payTextView.setText("PAY: $" + post.pay());
        dateOfPostingTextView.setText("DATE OF POSTING: " + post.dateOfPosting());
        deadlineTextView.setText("DEADLINE: " + post.deadline());
        latitude = post.latitude();
        longitude = post.longitude();
    }
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        LatLng jobLocation = new LatLng(latitude, longitude);
        googleMap.addMarker(new MarkerOptions().position(jobLocation).title("Job Location"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jobLocation, 15f));
    }
}
