package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class LearningHomeActivity extends AppCompatActivity {

    private LinearLayout noProjectContainer;
    private LinearLayout currentProjectContainer;
    private Button startFirstProjectButton;
    private Button newProjectButton;
    private Button continueProjectButton;
    private TextView currentProjectTitleTextView;

    private ProjectManager projectManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learning_home);

        projectManager = new ProjectManager(this);

        noProjectContainer = findViewById(R.id.noProjectContainer);
        currentProjectContainer = findViewById(R.id.currentProjectContainer);
        startFirstProjectButton = findViewById(R.id.startFirstProjectButton);
        newProjectButton = findViewById(R.id.newProjectButton);
        continueProjectButton = findViewById(R.id.continueProjectButton);
        currentProjectTitleTextView = findViewById(R.id.currentProjectTitleTextView);

        updateUI();

        // When user taps "Start new learning project" (first-time)
        startFirstProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(LearningHomeActivity.this, NewProjectActivity.class);
            startActivity(intent);
        });

        // New Project from top-right button
        newProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(LearningHomeActivity.this, NewProjectActivity.class);
            startActivity(intent);
        });

        // Continue previous project
        continueProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(LearningHomeActivity.this, ScrollSessionActivity.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        // In case user created a new project and came back
        updateUI();
    }

    private void updateUI() {
        if (projectManager.hasCurrentProject()) {
            // Show current project info
            String title = projectManager.getCurrentProjectTitle();
            currentProjectTitleTextView.setText(title);

            currentProjectContainer.setVisibility(View.VISIBLE);
            noProjectContainer.setVisibility(View.GONE);
        } else {
            // No project yet
            currentProjectContainer.setVisibility(View.GONE);
            noProjectContainer.setVisibility(View.VISIBLE);
        }
    }
}
