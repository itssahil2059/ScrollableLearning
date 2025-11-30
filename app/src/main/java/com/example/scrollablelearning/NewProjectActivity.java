package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class NewProjectActivity extends AppCompatActivity {

    private static final int REQUEST_SELECT_VIDEO = 1001;

    private EditText projectTitleEditText;
    private EditText videoLinkEditText;
    private EditText chunkLengthEditText;
    private Button selectVideoButton;
    private Button saveProjectButton;

    private ProjectManager projectManager;
    private String selectedVideoUriString = "";   // store local video Uri as string

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_project);

        projectManager = new ProjectManager(this);

        projectTitleEditText = findViewById(R.id.projectTitleEditText);
        videoLinkEditText = findViewById(R.id.videoLinkEditText);
        chunkLengthEditText = findViewById(R.id.chunkLengthEditText);
        selectVideoButton = findViewById(R.id.selectVideoButton);
        saveProjectButton = findViewById(R.id.saveProjectButton);

        // Pick local video
        selectVideoButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("video/*");
            startActivityForResult(intent, REQUEST_SELECT_VIDEO);
        });

        // Save project
        saveProjectButton.setOnClickListener(v -> {
            String title = projectTitleEditText.getText().toString().trim();
            String videoLink = videoLinkEditText.getText().toString().trim();
            String chunkText = chunkLengthEditText.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(NewProjectActivity.this,
                        "Please enter a project title",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (videoLink.isEmpty() && selectedVideoUriString.isEmpty()) {
                Toast.makeText(NewProjectActivity.this,
                        "Please add a video link or select a local video",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int chunkSeconds = 30; // default
            if (!chunkText.isEmpty()) {
                try {
                    chunkSeconds = Integer.parseInt(chunkText);
                } catch (NumberFormatException e) {
                    Toast.makeText(NewProjectActivity.this,
                            "Invalid chunk length, using 30 seconds",
                            Toast.LENGTH_SHORT).show();
                }
            }

            // Prefer local video if selected, otherwise use link
            String source = !selectedVideoUriString.isEmpty() ? selectedVideoUriString : videoLink;

            projectManager.saveCurrentProject(title, source, chunkSeconds);

            Toast.makeText(NewProjectActivity.this,
                    "Project saved!",
                    Toast.LENGTH_SHORT).show();

            finish(); // goes back to home, which will now show "Continue"
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_SELECT_VIDEO && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                selectedVideoUriString = uri.toString();
                Toast.makeText(this, "Video selected!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
