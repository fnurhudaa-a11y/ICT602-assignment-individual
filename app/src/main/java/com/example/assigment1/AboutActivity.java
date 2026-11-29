package com.example.assigment1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    // Bottom navigation
    private TextView navCalculator;
    private TextView navHistory;
    private TextView navAbout;

    // GitHub website
    private TextView textGithub;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Edge-to-Edge display
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_about);

        // Handle Android system bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.aboutMain), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });


        // Connect XML components
        navCalculator = findViewById(R.id.navCalculator);
        navHistory = findViewById(R.id.navHistory);
        navAbout = findViewById(R.id.navAbout);

        textGithub = findViewById(R.id.textGithub);


        // Enlarge navigation icons
        enlargeNavigationIcon(navCalculator);
        enlargeNavigationIcon(navHistory);
        enlargeNavigationIcon(navAbout);


        // Open Calculator page
        navCalculator.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AboutActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
            finish();
        });


        // Open History page
        navHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AboutActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
            finish();
        });


        // About page is already open
        navAbout.setOnClickListener(v -> {
            // No action needed
        });


        // Open GitHub repository
        textGithub.setOnClickListener(v -> {

            String website =
                    "https://github.com/fnurhudaa-a11y/ICT602-assignment-individual";

            Intent browserIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(website)
            );

            startActivity(browserIntent);
        });

    }


    // Enlarge navigation icons
    private void enlargeNavigationIcon(TextView navigation) {

        String text = navigation.getText().toString();

        SpannableString spannable = new SpannableString(text);

        int newlinePosition = text.indexOf("\n");

        if (newlinePosition != -1) {

            spannable.setSpan(
                    new RelativeSizeSpan(1.8f),
                    0,
                    newlinePosition,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        navigation.setText(spannable);
    }

}