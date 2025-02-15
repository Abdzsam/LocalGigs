package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.FirebaseDatabase;

import ca.dal.csci3130.g21.data.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.JobPostingModel;
import ca.dal.csci3130.g21.data.JobPostingRepository;

public class JobViewingActivity extends AppCompatActivity {


    private IJobPostingDataLayer dataLayer;
    public static final String TARGET_POST_ID = "post_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_viewing_ui);

        JobPostingModel post = savedInstanceState.getParcelable(TARGET_POST_ID);
        TextView jobNameTextView = findViewById(R.id.job_name);
        TextView employerNameTextView = findViewById(R.id.employer_name);
        TextView jobLocationTextView = findViewById(R.id.job_location);
        TextView jobDescriptionTextView = findViewById(R.id.job_description);
        TextView typeOfJobTextView = findViewById(R.id.type_of_job);
        TextView jobRequirementsTextView = findViewById(R.id.job_requirements);
        TextView payTextView = findViewById(R.id.pay);
        TextView dateOfPostingTextView = findViewById(R.id.date_of_posting);
        TextView deadlineTextView = findViewById(R.id.deadline);

        // Hardcoded job posting details
//        JobPostingModel jobPosting = new JobPostingModel(
//                "Software Engineer",
//                "Tech Corp",
//                "Develop and maintain software solutions.",
//                "New York",
//                "Full-time",
//                "Bachelor's in Computer Science or equivalent experience.",
//                75000,
//                "2025-02-12",
//                "2025-03-01"
//        );


        // Displaying job posting details
        jobNameTextView.setText("JOB NAME: " + post.getJobName());
        employerNameTextView.setText("NAME OF EMPLOYER: " + post.getNameOfEmployer());
        jobLocationTextView.setText("LOCATION OF JOB: "+post.getLocationOfJob());
        jobDescriptionTextView.setText("JOB DESCRIPTION: "+post.getJobDescription());
        typeOfJobTextView.setText("TYPE OF JOB: " +post.getTypeOfJob());
        jobRequirementsTextView.setText("JOB REQUIREMENTS: "+post.getJobRequirements());
        payTextView.setText("PAY : $" + post.getPay());
        dateOfPostingTextView.setText("DATE OF POSTING: "+post.getDateOfPosting());
        deadlineTextView.setText("DEADLINE: "+post.getDeadline());
    }
}
