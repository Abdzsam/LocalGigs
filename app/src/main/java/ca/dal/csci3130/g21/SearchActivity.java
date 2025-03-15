package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.appcompat.app.AppCompatActivity;

public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_ui);

        AutoCompleteTextView searchBar = findViewById(R.id.search_bar);
        String[] suggestions = {
                "Software Engineer", "Data Analyst", "Frontend Developer",
                "Backend Developer", "Product Manager", "Google", "Amazon", "Microsoft"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggestions);
        searchBar.setAdapter(adapter);
    }
}

