package com.example.scrollablelearning;

import android.content.Context;
import android.content.SharedPreferences;

public class NotesManager {

    private static final String PREF_NAME = "notes_prefs";

    private SharedPreferences prefs;

    public NotesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Save notes for a given video (key = video URI string)
    public void saveNotesForVideo(String videoUriString, String notes) {
        if (videoUriString == null) return;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(videoUriString, notes);
        editor.apply();
    }

    // Load notes for a given video
    public String getNotesForVideo(String videoUriString) {
        if (videoUriString == null) return "";
        return prefs.getString(videoUriString, "");
    }
}
