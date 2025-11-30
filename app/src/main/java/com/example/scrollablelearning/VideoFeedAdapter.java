package com.example.scrollablelearning;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.VideoView;
import android.widget.MediaController;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VideoFeedAdapter extends RecyclerView.Adapter<VideoFeedAdapter.VideoViewHolder> {

    private Context context;
    private List<Uri> videoUris;

    public VideoFeedAdapter(Context context, List<Uri> videoUris) {
        this.context = context;
        this.videoUris = videoUris;
    }

    public void setVideoUris(List<Uri> newUris) {
        this.videoUris = newUris;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_video_page, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Uri uri = videoUris.get(position);
        holder.bind(uri);
    }

    @Override
    public int getItemCount() {
        return videoUris == null ? 0 : videoUris.size();
    }

    @Override
    public void onViewRecycled(@NonNull VideoViewHolder holder) {
        super.onViewRecycled(holder);
        holder.stopUpdates();
    }

    class VideoViewHolder extends RecyclerView.ViewHolder {

        private VideoView videoView;
        private TextView timerTextView;
        private TextView progressTextView;

        private Handler handler = new Handler(Looper.getMainLooper());
        private Runnable updateRunnable;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.itemVideoView);
            timerTextView = itemView.findViewById(R.id.timerTextView);
            progressTextView = itemView.findViewById(R.id.progressTextView);

            MediaController controller = new MediaController(context);
            controller.setAnchorView(videoView);
            videoView.setMediaController(controller);

            updateRunnable = new Runnable() {
                @Override
                public void run() {
                    if (videoView != null && videoView.isPlaying()) {
                        int current = videoView.getCurrentPosition();
                        int total = videoView.getDuration();

                        timerTextView.setText(formatTime(current) + " / " + formatTime(total));

                        if (total > 0) {
                            int percent = (int) ((current * 100L) / total);
                            progressTextView.setText(percent + "%");
                        } else {
                            progressTextView.setText("0%");
                        }
                    }
                    handler.postDelayed(this, 500);
                }
            };
        }

        void bind(Uri uri) {
            stopUpdates();

            videoView.setVideoURI(uri);

            videoView.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                videoView.start();
                timerTextView.setText("00:00 / " + formatTime(mp.getDuration()));
                progressTextView.setText("0%");
                startUpdates();
            });

            videoView.setOnClickListener(v -> {
                if (videoView.isPlaying()) {
                    videoView.pause();
                } else {
                    videoView.start();
                }
            });

            videoView.setOnErrorListener((mp, what, extra) -> {
                timerTextView.setText("Error");
                progressTextView.setText("--");
                return true;
            });
        }

        private void startUpdates() {
            handler.removeCallbacks(updateRunnable);
            handler.post(updateRunnable);
        }

        void stopUpdates() {
            handler.removeCallbacks(updateRunnable);
        }

        private String formatTime(int millis) {
            int totalSeconds = millis / 1000;
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            String m = (minutes < 10 ? "0" : "") + minutes;
            String s = (seconds < 10 ? "0" : "") + seconds;
            return m + ":" + s;
        }
    }
}
