package com.example.musicquizproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import java.util.List;

public class FavoriteAdapter extends ArrayAdapter<FavoriteSong> {
    public interface OnFavoriteActionListener {
        void onPlay(FavoriteSong song, int position);
        void onPause(FavoriteSong song, int position);
        void onRemove(FavoriteSong song, int position);
    }

    private List<FavoriteSong> favoriteSongs;
    private OnFavoriteActionListener actionListener;
    private String currentlyPlayingId = null;
    private boolean paused = false;

    public FavoriteAdapter(Context context, List<FavoriteSong> songs, OnFavoriteActionListener listener) {
        super(context, 0, songs);
        this.favoriteSongs = songs;
        this.actionListener = listener;
    }

    public void setCurrentlyPlayingId(String id, boolean paused) {
        this.currentlyPlayingId = id;
        this.paused = paused;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        FavoriteSong song = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_favorite, parent, false);
        }

        TextView tvTitle = convertView.findViewById(R.id.tvTitle);
        TextView tvArtist = convertView.findViewById(R.id.tvArtist);
        TextView tvGenre = convertView.findViewById(R.id.tvGenre);
        Button btnPlay = convertView.findViewById(R.id.btnPlay);
        Button btnPause = convertView.findViewById(R.id.btnPause);
        Button btnTrash = convertView.findViewById(R.id.btnTrash);

        if (song != null) {
            tvTitle.setText(song.getTitle() != null ? song.getTitle() : "");
            tvArtist.setText(song.getArtist() != null ? song.getArtist() : "");
            tvGenre.setText(song.getGenre() != null ? song.getGenre() : "");

            boolean isPlaying = currentlyPlayingId != null && song.getId().equals(currentlyPlayingId);

            // Show play or pause button
            if (isPlaying && !paused) {
                btnPlay.setVisibility(View.GONE);
                btnPause.setVisibility(View.VISIBLE);
            } else {
                btnPlay.setVisibility(View.VISIBLE);
                btnPause.setVisibility(View.GONE);
            }

            btnPlay.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onPlay(song, position);
            });

            btnPause.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onPause(song, position);
            });

            btnTrash.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onRemove(song, position);
            });
        }

        return convertView;
    }

    public void updateList(List<FavoriteSong> newList) {
        favoriteSongs.clear();
        favoriteSongs.addAll(newList);
        notifyDataSetChanged();
    }
}