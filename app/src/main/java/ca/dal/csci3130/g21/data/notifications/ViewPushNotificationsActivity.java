//package ca.dal.csci3130.g21.data.notifications;
//
//import android.os.Bundle;
//import android.widget.TextView;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import ca.dal.csci3130.g21.R;
//
//public class ViewPushNotificationActivity extends AppCompatActivity {
//
//    private TextView titleTV;
//    private TextView bodyTV;
//    private TextView jobIdTV;
//    private TextView jobLocationTV;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.job_viewing_ui);
//        init();
//        setData();
//    }
//
//    private void init() {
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
//
//    private void setData() {
//        //whatever data is received in the push notification, the variables are being set to that
//        final Bundle extras = getIntent().getExtras();
//        final String title = extras.getString("title");
//        final String body = extras.getString("body");
//        final String jobId = extras.getString("job_id");
//        final String jobLocation = extras.getString("jobLocation");
//
//        titleTV.setText(title);
//        bodyTV.setText(body);
//        jobIdTV.setText(jobId);
//        jobLocationTV.setText(jobLocation);
//    }
//}
