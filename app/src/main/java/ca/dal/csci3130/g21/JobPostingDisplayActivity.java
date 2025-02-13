package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import ca.dal.csci3130.g21.data.JobPostingModel;
import ca.dal.csci3130.g21.data.JobPostingRepository;

public class JobPostingDisplayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_viewing_ui);

        JobPostingModel jobPosting = JobPostingRepository.getJobPosting();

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
        jobNameTextView.setText("JOB NAME: " + jobPosting.getJobName());
        employerNameTextView.setText("NAME OF EMPLOYER: " + jobPosting.getNameOfEmployer());
        jobLocationTextView.setText("LOCATION OF JOB: "+jobPosting.getLocationOfJob());
        jobDescriptionTextView.setText("JOB DESCRIPTION: "+jobPosting.getJobDescription());
        typeOfJobTextView.setText("TYPE OF JOB: " +jobPosting.getTypeOfJob());
        jobRequirementsTextView.setText("JOB REQUIREMENTS: "+jobPosting.getJobRequirements());
        payTextView.setText("PAY : $" + jobPosting.getPay());
        dateOfPostingTextView.setText("DATE OF POSTING: "+jobPosting.getDateOfPosting());
        deadlineTextView.setText("DEADLINE: "+jobPosting.getDeadline());
    }
}
