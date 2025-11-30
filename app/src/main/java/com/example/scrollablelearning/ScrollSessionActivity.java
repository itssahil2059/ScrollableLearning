package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ScrollSessionActivity extends AppCompatActivity {

    private static final int REQUEST_SELECT_VIDEOS = 2001;

    private Button selectVideosButton;
    private RecyclerView videoRecyclerView;
    private VideoFeedAdapter videoFeedAdapter;
    private ArrayList<Uri> videoUris = new ArrayList<>();

    // LayoutManager as a field so we can ask it which item is visible
    private LinearLayoutManager layoutManager;

    // Bottom bar
    private TextView sessionTimerTextView;
    private Button notesButton;
    private Button aiHelperButton;

    // Timer
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private long sessionStartTimeMillis;   // when this session started
    private boolean timerRunning = false;

    // This runnable updates the timer label every second
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!timerRunning) return;

            long now = System.currentTimeMillis();
            long elapsedMillis = now - sessionStartTimeMillis;

            int totalSeconds = (int) (elapsedMillis / 1000);
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            String m = (minutes < 10 ? "0" : "") + minutes;
            String s = (seconds < 10 ? "0" : "") + seconds;

            sessionTimerTextView.setText("Session time: " + m + ":" + s);

            // schedule next update
            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scroll_session);

        // Find views
        selectVideosButton = findViewById(R.id.selectVideosButton);
        videoRecyclerView = findViewById(R.id.videoRecyclerView);

        sessionTimerTextView = findViewById(R.id.sessionTimerTextView);
        notesButton = findViewById(R.id.notesButton);
        aiHelperButton = findViewById(R.id.aiHelperButton);

        // TikTok-style vertical full-screen feed
        layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        videoRecyclerView.setLayoutManager(layoutManager);

        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(videoRecyclerView);

        videoFeedAdapter = new VideoFeedAdapter(this, videoUris);
        videoRecyclerView.setAdapter(videoFeedAdapter);

        // Button: select up to 5 videos
        selectVideosButton.setOnClickListener(v -> openVideoPicker());

        // Button: open notes for currently visible video
        notesButton.setOnClickListener(v -> openNotesForCurrentVideo());

        // Button: open AI helper screen
        aiHelperButton.setOnClickListener(v -> {
            Intent intent = new Intent(ScrollSessionActivity.this, AiHelperActivity.class);
            startActivity(intent);
        });

        // ✅ Set session start time ONCE when this activity is created
        sessionStartTimeMillis = System.currentTimeMillis();
    }

    private void openVideoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, REQUEST_SELECT_VIDEOS);
    }

    private void openNotesForCurrentVideo() {
        if (videoUris.isEmpty()) {
            Toast.makeText(this,
                    "Please load some videos first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int position = layoutManager.findFirstVisibleItemPosition();
        if (position == RecyclerView.NO_POSITION || position >= videoUris.size()) {
            Toast.makeText(this,
                    "Couldn't detect current video.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Uri currentUri = videoUris.get(position);
        String uriString = currentUri.toString();

        Intent intent = new Intent(ScrollSessionActivity.this, NotesActivity.class);
        intent.putExtra(NotesActivity.EXTRA_VIDEO_URI_STRING, uriString);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_SELECT_VIDEOS && resultCode == RESULT_OK && data != null) {

            videoUris.clear();

            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                int max = Math.min(count, 5);

                for (int i = 0; i < max; i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    videoUris.add(uri);
                }

                Toast.makeText(this,
                        "Loaded " + videoUris.size() + " videos. Swipe up/down to scroll.",
                        Toast.LENGTH_SHORT).show();

            } else if (data.getData() != null) {
                Uri uri = data.getData();
                videoUris.add(uri);
                Toast.makeText(this,
                        "Loaded 1 video.",
                        Toast.LENGTH_SHORT).show();
            }

            videoFeedAdapter.setVideoUris(videoUris);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!timerRunning) {
            timerRunning = true;
            timerHandler.post(timerRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop updating while in background / on another screen
        timerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
    }
}
