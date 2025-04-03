package ca.dal.csci3130.g21;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.databinding.ActivityMainBinding;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;

public class MainActivity extends AppCompatActivity {
    private AppBarConfiguration mAppBarConfiguration;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private UserDataModel user;
    private UserDataLayer userDataLayer;

    private FusedLocationProviderClient mFusedLocationClient;
    private CompletableFuture<UserDataModel> userFuture;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();

        userDataLayer = new UserDataLayer();


        if(getUser()){
            userFuture.thenAccept(this::saveRole);
        }


        // Binding UI components using ViewBinding
        ca.dal.csci3130.g21.databinding.ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up toolbar for the activity
        setSupportActionBar(binding.appBarMain.toolbar);

        binding.appBarMain.addPost.setOnClickListener(view -> {
            if (user != null && user.role() == EUserRole.EMPLOYER){
                createJobPostingActivity();
            }
            else {
                Snackbar.make(view, "You are not an employer and cannot create job postings.", Snackbar.LENGTH_LONG)
                        .show();
            }
        });


        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

            if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            } else {
                getLocation();
            }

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

        // Listen for authentication state changes
        authStateListener = firebaseAuth -> invalidateOptionsMenu();
    }

    private void getLocation(){

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mFusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(location -> {
            if (location != null) {
                String locationMess = "latitude: " + location.getLatitude() + " longitude: " + location.getLongitude();
                Toast.makeText(MainActivity.this,locationMess,Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(MainActivity.this, "please grant permission for locaiton", Toast.LENGTH_LONG).show();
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
        MenuItem rating = menu.findItem(R.id.rating);
        MenuItem search = menu.findItem(R.id.action_search);

        prefsItem.setOnMenuItemClickListener(i -> {
            var intent = new Intent(this, PreferencesActivity.class);
            startActivity(intent);
            return true;
        });

        search.setOnMenuItemClickListener(i -> {
            var intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
            return true;
        });

        rating.setOnMenuItemClickListener(i -> {
            RatingDialogFragment dialog = RatingDialogFragment.newInstance(user.userId(), user.name());
            dialog.show(getSupportFragmentManager(), "RatingDialog");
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

    @Override
    protected void onResume() {
        super.onResume();

        if (mAuth.getCurrentUser() != null) {
            userDataLayer.getUserById(mAuth.getCurrentUser().getUid())
                    .thenAccept(this::saveRole);
        }
    }

    private void createJobPostingActivity() {
        Intent intent = new Intent(this, JobPostingActivity.class);
        startActivity(intent);
    }

    private boolean getUser(){
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null){
            return false;
        }
        String userId = currentUser.getUid();

        userFuture = userDataLayer.getUserById(userId);
        return true;
    }

    private void saveRole(UserDataModel user){
        this.user = user;
        NavigationView a = (NavigationView) this.findViewById(R.id.nav_view);
        ProfileCardView profile =  (ProfileCardView) ((ViewGroup) a.getHeaderView(0)).getChildAt(0);

        profile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("userId", user.userId());
            startActivity(intent);
        });

        profile.setUserName(user.name());
        profile.setRating(user.calculateReview());
    }
}