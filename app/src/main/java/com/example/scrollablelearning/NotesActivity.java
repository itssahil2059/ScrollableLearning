package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class NotesActivity extends AppCompatActivity {

    public static final String EXTRA_VIDEO_URI_STRING = "extra_video_uri_string";

    private TextView notesTitleTextView;
    private TextView videoInfoTextView;
    private EditText notesEditText;
    private Button saveNotesButton;

    private NotesManager notesManager;
    private String videoUriString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        notesTitleTextView = findViewById(R.id.notesTitleTextView);
        videoInfoTextView = findViewById(R.id.videoInfoTextView);
        notesEditText = findViewById(R.id.notesEditText);
        saveNotesButton = findViewById(R.id.saveNotesButton);

        notesManager = new NotesManager(this);

        // Which video is this notes page for?
        videoUriString = getIntent().getStringExtra(EXTRA_VIDEO_URI_STRING);
        if (videoUriString == null) {
            videoUriString = "";
        }

        // Show a short version of the URI
        String shortInfo = videoUriString;
        if (shortInfo.length() > 40) {
            shortInfo = shortInfo.substring(0, 40) + "...";
        }
        videoInfoTextView.setText("Linked to video: " + shortInfo);

        // Load existing notes
        String existingNotes = notesManager.getNotesForVideo(videoUriString);
        notesEditText.setText(existingNotes);

        saveNotesButton.setOnClickListener(v -> {
            String notes = notesEditText.getText().toString().trim();
            notesManager.saveNotesForVideo(videoUriString, notes);
            Toast.makeText(NotesActivity.this,
                    "Notes saved for this video.",
                    Toast.LENGTH_SHORT).show();
            finish(); // Go back to scroll page
        });
    }
}
