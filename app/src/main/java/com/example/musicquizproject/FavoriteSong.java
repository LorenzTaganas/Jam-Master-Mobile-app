package com.example.musicquizproject;

public class FavoriteSong {
    public String id;
    public String title;
    public String genre;
    public String artist; // <-- Add this

    public FavoriteSong() {}

    public FavoriteSong(String id, String title, String genre, String artist) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.artist = artist;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getArtist() { return artist; } // <-- Add this
}