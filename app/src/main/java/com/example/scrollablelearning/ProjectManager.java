package com.example.scrollablelearning;

import android.content.Context;
import android.content.SharedPreferences;

public class ProjectManager {

    private static final String PREF_NAME = "project_prefs";
    private static final String KEY_TITLE = "project_title";
    private static final String KEY_VIDEO_LINK = "project_video_link";  // URL OR local uri string
    private static final String KEY_CHUNK_SECONDS = "chunk_seconds";

    private SharedPreferences prefs;

    public ProjectManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveCurrentProject(String title, String videoLinkOrUri, int chunkSeconds) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TITLE, title);
        editor.putString(KEY_VIDEO_LINK, videoLinkOrUri);
        editor.putInt(KEY_CHUNK_SECONDS, chunkSeconds);
        editor.apply();
    }

    public boolean hasCurrentProject() {
        return prefs.contains(KEY_TITLE) && prefs.getString(KEY_TITLE, "").length() > 0;
    }

    public String getCurrentProjectTitle() {
        return prefs.getString(KEY_TITLE, "");
    }

    public String getCurrentProjectVideoSource() {
        return prefs.getString(KEY_VIDEO_LINK, "");
    }

    public int getChunkSeconds() {
        return prefs.getInt(KEY_CHUNK_SECONDS, 30); // default 30 seconds per chunk
    }
}
