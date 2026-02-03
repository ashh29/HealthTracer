
 package com.example.group_project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;


import androidx.appcompat.app.AppCompatActivity;

public class AboutUsActivity extends AppCompatActivity {

    TextView tvAppUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.about_us);

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setTitle("HealthTracer");
        setSupportActionBar(toolbar);

// Enable back arrow
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

// Back (UNDO) action
        toolbar.setNavigationOnClickListener(v -> finish());


        tvAppUrl = findViewById(R.id.tvAppUrl);

        // Open GitHub page when clicked
        tvAppUrl.setOnClickListener(v -> {
            String url = "https://github.com/ashh29/HealthTracer-"; // replace with your actual GitHub URL
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
    }
}
