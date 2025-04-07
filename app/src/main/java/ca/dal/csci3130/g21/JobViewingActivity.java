package ca.dal.csci3130.g21;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.applications.IJobApplicationDataLayer;
import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;
import ca.dal.csci3130.g21.data.applications.impl.JobApplicationDataLayer;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.ui.applications.ApplicationsAdapter;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;


import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class JobViewingActivity extends AppCompatActivity implements OnMapReadyCallback{
    public static final String TARGET_POST_ID = "post";
    private String postId;
    private double latitude;
    private double longitude;
    private IJobApplicationDataLayer jobApplicationDataLayer;
    private IJobPostingDataLayer jobPostingDataLayer;
    private IUserDataLayer userDataLayer;
    private RecyclerView applicationsView;
    private TextView applicationsLabel;
    private ActivityResultLauncher<Intent> activityResultLauncher;
    private PayPalConfiguration payPalConfig;
    private JobPostingModel post;


    private String formatDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date date = new Date(timestamp); // Convert long to Date
        return sdf.format(date);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.job_viewing_ui);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        JobPostingRecord postInfo = getIntent().getParcelableExtra(TARGET_POST_ID, JobPostingRecord.class);
        post = Objects.requireNonNull(postInfo).post();
        postId = postInfo.id();


        userDataLayer = DataLayerFactory.getDataLayer(DataLayerType.USERS);
        jobApplicationDataLayer = DataLayerFactory.getDataLayer(DataLayerType.APPLICATIONS);
        jobPostingDataLayer = DataLayerFactory.getDataLayer(DataLayerType.JOB_POSTINGS);

        applicationsView = findViewById(R.id.applications_recyclerview);
        applicationsLabel = findViewById(R.id.label_applications);



        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            var userFuture = userDataLayer.getUserById(user.getUid());
            Objects.requireNonNull(userFuture).thenAccept(this::setButtons);
            var otherUserFuture = userDataLayer.getUserById(post.employerId());
            Objects.requireNonNull(otherUserFuture).thenAccept(this::setEmployerName);
        }
        else {
            Button applyButton = findViewById(R.id.apply_button);
            Button finishButton = findViewById(R.id.finish_job_button);

            applyButton.setEnabled(false);
            finishButton.setVisibility(INVISIBLE);
        }

        TextView jobNameTextView = findViewById(R.id.job_name);
        TextView jobDescriptionTextView = findViewById(R.id.job_description);
        TextView tagsTextView = findViewById(R.id.tags);
        TextView payTextView = findViewById(R.id.pay);
        TextView dateOfPostingTextView = findViewById(R.id.date_of_posting);
        TextView deadlineTextView = findViewById(R.id.deadline);


        // Displaying job posting details
        jobNameTextView.setText("JOB NAME: " + post.jobName());
        jobDescriptionTextView.setText("JOB DESCRIPTION: " + post.jobDescription());
        tagsTextView.setText("TAGS: " + String.join(", ", post.tags()));
        payTextView.setText("PAY: $" + post.pay());
        dateOfPostingTextView.setText("DATE OF POSTING: " + formatDate(post.dateOfPosting()));
        deadlineTextView.setText("DEADLINE: " + formatDate(post.deadline()));
        latitude = post.latitude();
        longitude = post.longitude();

        configPayPal();
        initActivityLauncher();
    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        LatLng place = new LatLng(latitude, longitude);
        googleMap.addMarker(new MarkerOptions().position(place).title("destination"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLng(place));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(place, 15f));
    }

    private void setEmployerName(UserDataModel user){
        TextView employerIdTextView = findViewById(R.id.employer_id);

        employerIdTextView.setText("Employer Name: " + user.name());

        employerIdTextView.setOnClickListener(v -> {
            var intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("userId", user.userId());
            startActivity(intent);
        });
    }

    private void setButtons(UserDataModel user){
        Button applyButton = findViewById(R.id.apply_button);
        Button finishButton = findViewById(R.id.finish_job_button);

        if (post.complete()){
            finishButton.setVisibility(INVISIBLE);
            if (Objects.equals(user.userId(), post.assigneeId())){
                applyButton.setText(R.string.submit_review);
                applyButton.setVisibility(VISIBLE);
                userDataLayer.getUserById(post.employerId())
                        .thenAccept(this::popupRating);
            }
            else {
                applyButton.setVisibility(INVISIBLE);
            }
        }
        else if (user.role() == EUserRole.EMPLOYER) {
            applyButton.setVisibility(INVISIBLE);
            var finishFuture = jobPostingDataLayer.isUsersPost(user.userId(), postId);
            finishFuture.thenAccept(this::setupOwnerUI);
        }
        else {
            finishButton.setVisibility(INVISIBLE);
            var appFuture = jobApplicationDataLayer.hasUserApplied(user.userId(), postId);
            appFuture.thenAccept(result -> setApplyButton(result, user));
        }
    }

    private void setupOwnerUI(boolean ownedByUser)

    {
        Button finishButton = findViewById(R.id.finish_job_button);


        if (!ownedByUser){
            finishButton.setVisibility(INVISIBLE);
        } else {
            finishButton.setOnClickListener(v -> {
                processPayment();
                userDataLayer.updateMoneyPool(post.assigneeId(), UserDataModel.calculateDeposit(post.pay()));
                jobPostingDataLayer.completeJob(postId);
                userDataLayer.getUserById(post.assigneeId()).thenAccept(this::popupRating);
                finishButton.setEnabled(false);
            });

            // setup list of applications


            var applicationsDataLayer = new JobApplicationDataLayer();

            applicationsView.setLayoutManager(new LinearLayoutManager(this));

            applicationsDataLayer.getApplicationsForJob(postId)
                    .thenAccept(applications -> {
                        applicationsLabel.setVisibility(applications.isEmpty() ? GONE : VISIBLE);
                        var appArray = applications.values().toArray(new JobApplicationDataModel[0]);
                        runOnUiThread(() -> {
                            ApplicationsAdapter adapter = new ApplicationsAdapter(appArray);
                            adapter.setHireUserAction(this::onHire);
                            applicationsView.setAdapter(adapter);
                        });
                    });
        }


    }

    private void configPayPal() {
        payPalConfig = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId(BuildConfig.PAYPAL_CLIENT_ID);
    }

    private void popupRating(UserDataModel user){
        RatingDialogFragment dialog = RatingDialogFragment.newInstance(post.assigneeId(), user.name());
        dialog.show(getSupportFragmentManager(), "RatingDialog");
    }

    private void initActivityLauncher() {
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        final PaymentConfirmation confirmation = result.getData()
                                .getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION, PaymentConfirmation.class);
                        if (confirmation != null) {
                            try {
                                // Get the payment details
                                String paymentDetails = confirmation.toJSONObject().toString(4);
                                // Extract json response and display it in a text view.
                                JSONObject payObj = new JSONObject(paymentDetails);
                                String payID = payObj.getJSONObject("response").getString("id");
                                String state = payObj.getJSONObject("response").getString("state");
                                Toast.makeText(this, String.format( "Payment %s%n with payment id is %s", state, payID), Toast.LENGTH_LONG)
                                        .show();
                            } catch (JSONException e) {
                                Log.e("Error", "an extremely unlikely failure occurred: ", e);
                            }
                        }
                    }
                });
    }

    private void processPayment() {
        final double paymentAmount = post.pay();
        final PayPalPayment payPalPayment = new PayPalPayment(BigDecimal.valueOf(paymentAmount),
                "CAD", "Purchase Goods", PayPalPayment.PAYMENT_INTENT_SALE);

        final Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfig);
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
        activityResultLauncher.launch(intent);
    }

    private void onHire(String userId) {
        jobPostingDataLayer.hireUser(postId, userId)
                .thenAccept(e -> {
                    applicationsView.setVisibility(GONE);
                    applicationsLabel.setVisibility(GONE);
                })
                .exceptionally(err -> {
                    Log.e("HIRE", "Hiring failed", err);
                    return null;
                });
    }

    private void setApplyButton(boolean applied, UserDataModel user){
        Button applyButton = findViewById(R.id.apply_button);

        if (applied || post.assigneeId() != null) {
            applyButton.setEnabled(false);
            return ;
        }

        applyButton.setOnClickListener(v -> {
            JobApplicationDataModel app = new JobApplicationDataModel(user.userId(), postId);
            jobApplicationDataLayer.submitApplication(app);
            applyButton.setEnabled(false);
        });
    }
}
