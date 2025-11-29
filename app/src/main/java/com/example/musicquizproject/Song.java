package com.example.musicquizproject;

public class Song {
    public String id;
    public String title;
    public String artist;
    public String previewUrl;

    public Song(String id, String title, String artist, String previewUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.previewUrl = previewUrl;
    }
}