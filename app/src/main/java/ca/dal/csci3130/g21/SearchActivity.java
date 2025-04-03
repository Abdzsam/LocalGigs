package ca.dal.csci3130.g21;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;

import java.util.Set;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postfields.ECompleted;
import ca.dal.csci3130.g21.data.postfields.FilterAssignee;
import ca.dal.csci3130.g21.data.postfields.FilterID;
import ca.dal.csci3130.g21.ui.taginput.TagInputView;

public class SearchActivity extends AppCompatActivity {

    private EditText keywordsInput;

    private TextView payDisplay;
    private SeekBar paySeeker;

    private TagInputView tagsInput;

    private Spinner sortingSpinner;

    private LatLng location;

    ArrayAdapter<EFilterSorting> adapter;

    private static final double MAX_MIN_PAY = 50.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Search for Posts");
        }

        keywordsInput = findViewById(R.id.input_keywords);

        payDisplay = findViewById(R.id.minimum_pay_display);
        paySeeker = findViewById(R.id.minimum_pay_input);

        tagsInput = findViewById(R.id.search_tags_input);

        sortingSpinner = findViewById(R.id.search_sorting_input);

        Button searchButton = findViewById(R.id.search_commit_button);
        searchButton.setOnClickListener(l -> {
            var intent = new Intent(SearchActivity.this, SearchResultsActivity.class);
            intent.putExtra("FILTER", getFilterParams());
            startActivity(intent);
        });

        paySeeker.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updatePayText(getMinPay());
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                updatePayText(getMinPay());
            }
        });

        updatePayText(getMinPay());

        adapter = new ArrayAdapter<EFilterSorting>(this, R.layout.spinner_item, R.id.itemTextView, EFilterSorting.values());
        sortingSpinner.setAdapter(adapter);

        sortingSpinner.setSelection(adapter.getPosition(EFilterSorting.UNSPECIFIED));

        var client = LocationServices.getFusedLocationProviderClient(this);

        location = new LatLng(0, 0);

        if (!(ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)) {
            client.getLastLocation().addOnSuccessListener(l -> {
                if (l == null) {
                    return;
                }
                location = new LatLng(l.getLatitude(), l.getLongitude());
            });
        }


    }


    private double getMinPay() {
        var value = paySeeker.getProgress();

        return ((float) value / 100.0) * MAX_MIN_PAY;
    }

    private void updatePayText(double pay) {
        payDisplay.setText(String.format("$%.2f", pay));

    }

    public FilterParameters getFilterParams() {
        var keywords = keywordsInput.getText().toString();
        var tags = Set.of(this.tagsInput.getTags());
        var sorting = adapter.getItem(sortingSpinner.getSelectedItemPosition());

        return new FilterParameters(
                tags,
                location,
                10000.0,
                getMinPay(),
                keywords,
                sorting,
                ECompleted.NOTCOMPLETED,
                FilterID.ANY,
                FilterAssignee.NONE
        );

    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}