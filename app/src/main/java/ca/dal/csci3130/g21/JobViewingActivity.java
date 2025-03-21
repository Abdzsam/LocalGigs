//package ca.dal.csci3130.g21;
//
//import android.os.Bundle;
//import android.widget.TextView;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.google.android.gms.maps.CameraUpdateFactory;
//import com.google.android.gms.maps.GoogleMap;
//import com.google.android.gms.maps.OnMapReadyCallback;
//import com.google.android.gms.maps.SupportMapFragment;
//import com.google.android.gms.maps.model.LatLng;
//import com.google.android.gms.maps.model.MarkerOptions;
//
//import ca.dal.csci3130.g21.data.postings.JobPostingModel;
//import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;
//
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.Locale;
//
//public class JobViewingActivity extends AppCompatActivity implements OnMapReadyCallback{
//    public static final String TARGET_POST_ID = "post";
//    private double latitude;
//    private double longitude;
//    String[] tags = {"React", "Node.js", "JavaScript", "Internship", "Web Development"};
//
//    private String formatDate(long timestamp) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
//        Date date = new Date(timestamp); // Convert long to Date
//        return sdf.format(date);
//    }
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.job_viewing_ui);
//        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
//                .findFragmentById(R.id.map);
//        mapFragment.getMapAsync(this);
//
//        JobPostingRecord postInfo = getIntent().getParcelableExtra(TARGET_POST_ID, JobPostingRecord.class);
//        JobPostingModel post = postInfo.post();
//
//        TextView jobNameTextView = findViewById(R.id.job_name);
//        TextView employerIdTextView = findViewById(R.id.employer_id);
//        TextView jobDescriptionTextView = findViewById(R.id.job_description);
//        TextView tagsTextView = findViewById(R.id.tags);
//        TextView payTextView = findViewById(R.id.pay);
//        TextView dateOfPostingTextView = findViewById(R.id.date_of_posting);
//        TextView deadlineTextView = findViewById(R.id.deadline);
//
//
//        // Displaying job posting details
//        jobNameTextView.setText("JOB NAME: " + post.jobName());
//        employerIdTextView.setText("EMPLOYER ID: " + post.employerId());
//        jobDescriptionTextView.setText("JOB DESCRIPTION: " + post.jobDescription());
//        tagsTextView.setText("TAGS: " + String.join(", ", post.tags()));
//        payTextView.setText("PAY: $" + post.pay());
//        dateOfPostingTextView.setText("DATE OF POSTING: " + formatDate(post.dateOfPosting()));
//        deadlineTextView.setText("DEADLINE: " + formatDate(post.deadline()));
//        latitude = post.latitude();
//        longitude = post.longitude();
//    }
//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        LatLng place = new LatLng(latitude, longitude);
//        googleMap.addMarker(new MarkerOptions().position(place).title("destination"));
//        googleMap.moveCamera(CameraUpdateFactory.newLatLng(place));
//        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(place, 15f));
//    }
//}
package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JobViewingActivity extends AppCompatActivity implements OnMapReadyCallback{
    public static final String TARGET_POST_ID = "post_id";
    private double latitude, longitude;
    String[] tags = {"React", "Node.js", "JavaScript", "Internship", "Web Development"};

    private String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date date = new Date(timestamp); // Convert long to Date
        return sdf.format(date);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_viewing_ui);


        JobPostingRecord postInfo = getIntent().getParcelableExtra(TARGET_POST_ID, JobPostingRecord.class);
        JobPostingModel post = postInfo.post();
        Log.v("post", post.toString());

        latitude = post.latitude();
        longitude = post.longitude();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        TextView jobNameTextView = findViewById(R.id.job_name);
        TextView employerIdTextView = findViewById(R.id.employer_id);
        TextView jobDescriptionTextView = findViewById(R.id.job_description);
        TextView tagsTextView = findViewById(R.id.tags);
        TextView payTextView = findViewById(R.id.pay);
        TextView dateOfPostingTextView = findViewById(R.id.date_of_posting);
        TextView deadlineTextView = findViewById(R.id.deadline);
        TextView locationTextView = findViewById(R.id.longitude);
        TextView latTextView = findViewById(R.id.latitude);


        // Displaying job posting details
        jobNameTextView.setText("JOB NAME: " + post.jobName());
        employerIdTextView.setText("EMPLOYER ID: " + post.employerId());
        jobDescriptionTextView.setText("JOB DESCRIPTION: " + post.jobDescription());
        tagsTextView.setText("TAGS: " + String.join(", ", post.tags()));
        payTextView.setText("PAY: $" + post.pay());
        dateOfPostingTextView.setText("DATE OF POSTING: " + formatDate(post.dateOfPosting()));
        deadlineTextView.setText("DEADLINE: " + formatDate(post.deadline()));
        locationTextView.setText("LONGITUDE: " + longitude);
        latTextView.setText("LATITUDE: " + latitude);

    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        LatLng place = new LatLng(latitude, longitude);
        googleMap.addMarker(new MarkerOptions().position(place).title("destination"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLng(place));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(place, 15f));
    }
}