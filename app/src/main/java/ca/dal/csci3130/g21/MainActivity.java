package ca.dal.csci3130.g21;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Map;
import java.util.Objects;

import ca.dal.csci3130.g21.data.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.JobPostingModel;
import ca.dal.csci3130.g21.databinding.ActivityMainBinding;
import ca.dal.csci3130.g21.ui.main.CustomAdapter;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private FirebaseDatabase db;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private String dbURL = "https://quick-cash-g21-1efa3-default-rtdb.firebaseio.com";
    private String userRole;
    private JobPostingDataLayer postingDataLayer;

    FusedLocationProviderClient mFusedLocationClient;
    TextView locationTextView;
    Button locationButton;

    int LOCATION_PERMISSION_REQUEST_CODE=1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Binding UI components using ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up toolbar for the activity
        setSupportActionBar(binding.appBarMain.toolbar);

        // Floating Action Button click listener (currently a placeholder)
        binding.appBarMain.addPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (userRole != null && userRole.equals("Employer")){
                    createJobPostingActivity();
                }
                else {
                    Snackbar.make(view, "You are not an employer and cannot create job postings.", Snackbar.LENGTH_LONG)
                            .show();
                }
            }
        });

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        locationButton= findViewById(R.id.locationButton);

        locationTextView = findViewById(R.id.locationTextView);
        locationButton = findViewById(R.id.locationButton);

        locationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
                } else {
                    getLocation();
                }
            }
        });


        // Setup navigation drawer
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_gallery, R.id.nav_slideshow)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // Initialize Firebase database connection
        db = FirebaseDatabase.getInstance(dbURL);
        mAuth = FirebaseAuth.getInstance();

        // Listen for authentication state changes
        authStateListener = firebaseAuth -> invalidateOptionsMenu();

        // Gets current user role
        getUserRole();

        postingDataLayer = new JobPostingDataLayer(db);

        /*Handler handler = new Handler();
        handler.postDelayed(() -> , 5000);*/
        postingDataLayer.getAllPostsFromDb();

        postingDataLayer.addPostChangeListener(() -> {
            var posts = getPosts();
            createPosts(posts);
        });
    }

    private void getLocation(){

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mFusedLocationClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {
                    String locationMess = "latitude: " + location.getLatitude() + " longitude: " + location.getLongitude();
                    locationButton.setText(locationMess);
                    Toast.makeText(MainActivity.this,locationMess,Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MainActivity.this, "please grant permission for locaiton", Toast.LENGTH_LONG).show();
                }
            }
        });
    }


    @Override
    protected void onStart() {
        super.onStart();
        // Attach auth state listener
        mAuth.addAuthStateListener(authStateListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Remove auth state listener to prevent memory leaks
        mAuth.removeAuthStateListener(authStateListener);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu (adds login/logout option in the toolbar)
        getMenuInflater().inflate(R.menu.main, menu);
        MenuItem loginItem = menu.findItem(R.id.action_login);

        MenuItem prefsItem = menu.findItem(R.id.action_settings);
        prefsItem.setOnMenuItemClickListener((i) -> {
            var intent = new Intent(this, PreferencesActivity.class);
            startActivity(intent);
            return true;
        });

        // Update menu title based on authentication state
        if (mAuth.getCurrentUser() != null) {
            loginItem.setTitle("Logout");
        } else {
            loginItem.setTitle("Login");
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        // Handle login/logout action
        if (id == R.id.action_login) {
            if (mAuth.getCurrentUser() != null) {
                mAuth.signOut();
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    public boolean onSupportNavigateUp() {
        // Handle navigation for the action bar
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void createJobPostingActivity() {
        Intent intent = new Intent(this, JobPostingActivity.class);
        startActivity(intent);
    }

    private JobPostingModel[] getPosts(){
        var posts = postingDataLayer.getAllPosts();
        var postsArray = new JobPostingModel[posts.entrySet().toArray().length];
        int i = 0;

        for (var post : posts.values()){
            postsArray[i] = post;
            ++i;
        }

        return postsArray;
    }

    private void createPosts(JobPostingModel[] posts){
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new CustomAdapter(posts));
    }

    private void getUserRole(){
        try{
            FirebaseUser user = mAuth.getCurrentUser();
            String userId = user.getUid();

            DatabaseReference ref = db.getReference("users").child(userId).child("role");

            ref.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    userRole = snapshot.getValue(String.class);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });
        }
        catch (Exception e) {

        }
    }
}