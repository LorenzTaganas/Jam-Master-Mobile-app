package com.example.musicquizproject;

import java.util.List;

public interface SongProvider {
    void fetchSongs(String genre, SongFetchCallback callback);

    interface SongFetchCallback {
        void onSongsFetched(List<Song> songs);
        void onError(String error);
    }
}