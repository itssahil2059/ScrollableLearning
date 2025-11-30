package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class WelcomeActivity extends AppCompatActivity {

    private TextView welcomeTitleTextView;
    private TextView welcomeNameTextView;
    private TextView welcomeSubtitleTextView;
    private Button startLearningButton;

    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        userManager = new UserManager(this);

        welcomeTitleTextView = findViewById(R.id.welcomeTitleTextView);
        welcomeNameTextView = findViewById(R.id.welcomeNameTextView);
        welcomeSubtitleTextView = findViewById(R.id.welcomeSubtitleTextView);
        startLearningButton = findViewById(R.id.startLearningButton);

        String fullName = userManager.getFullName();
        if (fullName.isEmpty()) {
            fullName = userManager.getUsername();  // fallback
        }

        welcomeNameTextView.setText(fullName);

        startLearningButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LearningHomeActivity.class);
            startActivity(intent);
            finish();
        });

    }
}
