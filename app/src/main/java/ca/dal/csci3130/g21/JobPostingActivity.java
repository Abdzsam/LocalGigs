package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import ca.dal.csci3130.g21.data.FakeJobPostingDataLayer;
import ca.dal.csci3130.g21.data.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.JobPostingModel;

public class JobPostingActivity extends AppCompatActivity {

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
    private String dbURL = "https://quick-cash-g21-1efa3-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_posting_ui);

        // Initializing the Fake Data Layer
        dataLayer = new JobPostingDataLayer(FirebaseDatabase.getInstance(dbURL));

        // Binding UI elements
        jobNameEditText = findViewById(R.id.job_name_posting);
        employerNameEditText = findViewById(R.id.employer_name_posting);
        jobLocationEditText = findViewById(R.id.job_location_posting);
        jobDescriptionEditText = findViewById(R.id.job_description_posting);
        typeOfJobEditText = findViewById(R.id.type_of_job_posting);
        jobRequirementsEditText = findViewById(R.id.job_requirements_posting);
        payEditText = findViewById(R.id.pay_posting);
        dateOfPostingEditText = findViewById(R.id.date_of_posting_posting);
        deadlineEditText = findViewById(R.id.deadline_posting);

        findViewById(R.id.job_post_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createJobPosting();
            }
        });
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

        // Save the new job posting to the fake data layer
        dataLayer.savePostToDb(newJobPosting);

        Toast.makeText(this, "Job Posting Created!", Toast.LENGTH_SHORT).show();

        // Optionally, redirect back to JobPostingDisplayActivity or other activity
//        finish();
    }
}
