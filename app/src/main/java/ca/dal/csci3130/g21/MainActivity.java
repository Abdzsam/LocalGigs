package ca.dal.csci3130.g21;

import static android.view.View.GONE;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.messaging.FirebaseMessaging;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postfields.ECompleted;
import ca.dal.csci3130.g21.data.postfields.FilterID;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.users.EUserRole;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.databinding.ActivityMainBinding;
import ca.dal.csci3130.g21.ui.postinglist.PostingListFragment;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;
import kotlin.Triple;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private AppBarConfiguration mAppBarConfiguration;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private UserDataModel user;
    private UserDataLayer userDataLayer;

    private FusedLocationProviderClient mFusedLocationClient;
    private CompletableFuture<UserDataModel> userFuture;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap mMap;
    private FirebaseFirestore db;
    private JobPostingDataLayer jobPostingDataLayer;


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
                R.id.nav_home, R.id.nav_gallery)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);


        // Listen for authentication state changes
        authStateListener = firebaseAuth -> invalidateOptionsMenu();
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.home_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        db = FirebaseFirestore.getInstance();
        jobPostingDataLayer = new JobPostingDataLayer();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
//        mMap.addMarker(new MarkerOptions().position(new LatLng(37.7749, -122.4194)).title("Test Marker"));
        Log.d("MainActivity", "Map is ready.");
        fetchAndDisplayJobLocations();
    }

    private void fetchAndDisplayJobLocations() {
        jobPostingDataLayer.fetchJobLocations()
                .thenAccept(locations -> runOnUiThread(() -> {
                    Log.d("JobLocation", "Total locations fetched: " + locations.size());
                    if (mMap == null) {
                        Log.e("MapError", "Google Map is not initialized.");
                        return;
                    }

                    // Clear previous markers before adding new ones
                    mMap.clear();

                    // Add markers for each job location
                    for (Triple<String, Double, Double> entry : locations.values()) {
                        Log.d("JobLocation", "Fetched job: " + entry.getFirst() + ", Lat: " + entry.getSecond() + ", Long: " + entry.getThird());
                        String jobName = entry.getFirst();
                        double latitude = entry.getSecond();
                        double longitude = entry.getThird();

                        LatLng jobLocation = new LatLng(latitude, longitude);

                        // Add marker to Google Map
                        mMap.addMarker(new MarkerOptions()
                                .position(jobLocation)
                                .title(jobName)); // Set job name as title
                    }

                    // Optional: Move camera to the first job location
                    if (!locations.isEmpty()) {
                        Triple<String, Double, Double> firstEntry = locations.values().iterator().next();
                        LatLng firstLocation = new LatLng(firstEntry.getSecond(), firstEntry.getThird());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstLocation, 2));
                    }

                }))
                .exceptionally(e -> {
                    Log.e("Firestore Error", "Failed to fetch job locations", e);
                    return null;
                });
    }



    private void getLocation(){

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mFusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(location -> {
            if (location != null) {
                String locationMess = "latitude: " + location.getLatitude() + " longitude: " + location.getLongitude();
                Toast.makeText(MainActivity.this,locationMess,Toast.LENGTH_LONG).show();
                //update user location
                String userId = mAuth.getCurrentUser().getUid();
                GeoPoint geoPoint = new GeoPoint(location.getLatitude(), location.getLongitude());
                String geohash = GeoFireUtils.getGeoHashForLocation(
                        new GeoLocation(geoPoint.getLatitude(), geoPoint.getLongitude())
                );

                FirebaseFirestore.getInstance()
                        .collection("user")
                        .document(userId)
                        .update(
                                "location", geoPoint,
                                "geohash", geohash
                        );
            } else {
                Toast.makeText(MainActivity.this, "please grant permission for location", Toast.LENGTH_LONG).show();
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
        MenuItem withdrawItem = menu.findItem(R.id.withdraw_button);
        MenuItem rating = menu.findItem(R.id.rating);
        MenuItem search = menu.findItem(R.id.action_search);

        prefsItem.setOnMenuItemClickListener(i -> {
            var intent = new Intent(this, PreferencesActivity.class);
            startActivity(intent);
            return true;
        });

        withdrawItem.setOnMenuItemClickListener(i -> {
            var intent = new Intent(this, WithdrawActivity.class);
            intent.putExtra("userId", user.userId());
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

        profile.setUserName(user.name());
        profile.setRating(user.calculateReview());
        profile.setId(user.userId());

        if (user.role() == EUserRole.EMPLOYER) {
            ((DrawerLayout) mAppBarConfiguration.getOpenableLayout())
                    .findViewById(R.id.nav_gallery)
                    .setVisibility(GONE);

            ((PostingListFragment) getForegroundFragment())
                    .setFilterParameters(new FilterParameters(
                            null,
                            null,
                            0,
                            0,
                            null,
                            EFilterSorting.AGE,
                            ECompleted.NOTCOMPLETED,
                            FilterID.custom(user.userId()),
                            FilterID.ANY
                    ));
        }
    }

    private Fragment getForegroundFragment(){
        Fragment navHostFragment = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main);
        return navHostFragment == null ? null : navHostFragment.getChildFragmentManager().getFragments().get(0);
    }
}