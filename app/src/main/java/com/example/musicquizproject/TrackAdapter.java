package com.example.musicquizproject;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class TrackAdapter {

    public void addToFavorites(String trackId, String trackTitle, String trackGenre, String trackArtist) {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference favRef = FirebaseDatabase.getInstance()
            .getReference("Users")
            .child(currentUserId)
            .child("favorites")
            .child(trackId);

        Map<String, Object> favData = new HashMap<>();
        favData.put("id", trackId);
        favData.put("title", trackTitle);
        favData.put("genre", trackGenre);
        favData.put("artist", trackArtist);

        favRef.setValue(favData);
    }
}
