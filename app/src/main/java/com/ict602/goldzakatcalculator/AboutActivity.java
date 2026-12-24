package com.ict602.goldzakatcalculator;


import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AboutActivity extends AppCompatActivity {

    // Replace with your actual GitHub URL
    private static final String GITHUB_URL = "https://github.com/yourusername/GoldZakatCalculator";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Set up Toolbar with a Back Arrow
        Toolbar toolbar = findViewById(R.id.aboutToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Make the GitHub URL look underlined and open in browser when tapped
        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        tvGithubUrl.setText(GITHUB_URL);
        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvGithubUrl.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL));
            startActivity(browserIntent);
        });
    }

    // Handle the Back Arrow click on the Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}