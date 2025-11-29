package com.example.musicquizproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;    
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.exoplayer.ExoPlayer;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.*;

public class Favorites extends AppCompatActivity {

    private ArrayList<FavoriteSong> allFavoriteSongs = new ArrayList<>();
    private FirebaseAuth mAuth;
    private ExoPlayer exoPlayer;
    private CountDownTimer playTimer;
    private String currentlyPlayingId = null;
    private boolean isPaused = false;
    private Spinner spinnerGenre;
    private LinearLayout favoritesListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        spinnerGenre = findViewById(R.id.spinnerGenre);
        favoritesListContainer = findViewById(R.id.favoritesListContainer);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in first.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[]{"All", "Pop", "Rock", "Jazz", "Classical", "Hip-Hop/Rap", "Country", "Electronic"}
        );
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);

        spinnerGenre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterFavorites();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Modern BottomNavigationView only
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_favorites);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, Genre.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_leaderboard) {
                startActivity(new Intent(this, Leaderboard.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                // Already on Favorites
                return true;
            }
            return false;
        });

        final Animation clickAnim = AnimationUtils.loadAnimation(this, R.anim.click);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoritesFromFirebase();
    }

    private void loadFavoritesFromFirebase() {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference favRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("favorites");

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                allFavoriteSongs.clear();
                for (DataSnapshot songSnap : snapshot.getChildren()) {
                    String title = songSnap.child("title").getValue(String.class);
                    String id = songSnap.child("id").getValue(String.class);
                    String genre = songSnap.child("genre").getValue(String.class);
                    String artist = songSnap.child("artist").getValue(String.class);// <-- Add this
                    if (title != null && id != null && genre != null) {
                        if (artist == null) artist = "";
                        FavoriteSong song = new FavoriteSong(id, title, genre, artist);
                        allFavoriteSongs.add(song);
                    }
                }
                if (spinnerGenre != null) spinnerGenre.setSelection(0);
                filterFavorites();
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(Favorites.this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterFavorites() {
        if (spinnerGenre.getSelectedItem() == null) return;
        String selectedGenre = spinnerGenre.getSelectedItem().toString();
        List<FavoriteSong> filtered = new ArrayList<>();
        for (FavoriteSong song : allFavoriteSongs) {
            if (selectedGenre.equals("All") || song.getGenre().equals(selectedGenre)) {
                filtered.add(song);
            }
        }
        showFavorites(filtered);
    }

    private void showFavorites(List<FavoriteSong> favorites) {
        favoritesListContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < favorites.size(); i++) {
            FavoriteSong song = favorites.get(i);
            View item = inflater.inflate(R.layout.item_favorite, favoritesListContainer, false);

            // Alternate backgrounds
            if (i % 2 == 0) {
                item.setBackgroundResource(R.drawable.favoritesbtn);
            } else {
                item.setBackgroundResource(R.drawable.favoritesbtn2);
            }

            TextView tvTitle = item.findViewById(R.id.tvTitle);
            TextView tvArtist = item.findViewById(R.id.tvArtist);
            TextView tvGenre = item.findViewById(R.id.tvGenre);
            Button btnPlay = item.findViewById(R.id.btnPlay);
            Button btnPause = item.findViewById(R.id.btnPause);
            Button btnTrash = item.findViewById(R.id.btnTrash);
            Animation click = AnimationUtils.loadAnimation(this, R.anim.click);

            tvTitle.setText(song.getTitle());
            tvArtist.setText(song.getArtist()); // <-- Set artist
            tvGenre.setText(song.getGenre() != null ? song.getGenre() : "");

            btnPlay.setOnClickListener(v -> {
                v.startAnimation(click);
                v.postDelayed(() -> playFavoriteTrack(song), click.getDuration());
            });
            btnPause.setOnClickListener(v -> {
                v.startAnimation(click);
                v.postDelayed(this::pauseFavoriteTrack, click.getDuration());
            });
            btnTrash.setOnClickListener(v -> {
                v.startAnimation(click);
                v.postDelayed(() -> {
                    View dialogView = getLayoutInflater().inflate(R.layout.dialog_delete_favorite, null);
                    androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(Favorites.this)
                            .setView(dialogView)
                            .setCancelable(true);
                    androidx.appcompat.app.AlertDialog dialog = builder.create();

                    Button btnDeleteConfirm = dialogView.findViewById(R.id.btnDeleteConfirm);
                    Button btnDeleteCancel = dialogView.findViewById(R.id.btnDeleteCancel);

                    btnDeleteConfirm.setOnClickListener(view -> {
                        view.startAnimation(click);
                        view.postDelayed(() -> {
                            dialog.dismiss();
                            unfavoriteTrack(song);
                        }, click.getDuration());
                    });

                    btnDeleteCancel.setOnClickListener(view -> {
                        view.startAnimation(click);
                        view.postDelayed(dialog::dismiss, click.getDuration());
                    });

                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                    dialog.show();
                }, click.getDuration());
            });

            // Show play/pause state
            if (song.getId().equals(currentlyPlayingId) && !isPaused) {
                btnPlay.setVisibility(View.GONE);
                btnPause.setVisibility(View.VISIBLE);
            } else {
                btnPlay.setVisibility(View.VISIBLE);
                btnPause.setVisibility(View.GONE);
            }

            favoritesListContainer.addView(item);
        }
    }

    private void unfavoriteTrack(FavoriteSong song) {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference favRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("favorites").child(song.getId());

        favRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                allFavoriteSongs.remove(song);
                filterFavorites();
                Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
                // Stop playback if currently playing this song
                if (currentlyPlayingId != null && currentlyPlayingId.equals(song.getId())) {
                    stopPlayback();
                }
            } else {
                Toast.makeText(this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void playFavoriteTrack(FavoriteSong song) {
        if (currentlyPlayingId != null && currentlyPlayingId.equals(song.getId()) && exoPlayer != null) {
            if (exoPlayer.isPlaying()) {
                exoPlayer.pause();
                isPaused = true;
            } else {
                exoPlayer.play();
                isPaused = false;
            }
            filterFavorites();
            return;
        }
        // Fetch previewUrl from Deezer API using trackId
        String url = "https://api.deezer.com/track/" + song.getId();
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(Favorites.this, "Failed to fetch track info", Toast.LENGTH_SHORT).show());
            }
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    try {
                        JSONObject json = new JSONObject(responseBody);
                        String previewUrl = json.getString("preview");
                        if (previewUrl == null || previewUrl.isEmpty()) {
                            runOnUiThread(() -> Toast.makeText(Favorites.this, "No preview available for this song.", Toast.LENGTH_SHORT).show());
                        } else {
                            runOnUiThread(() -> {
                                stopPlayback();
                                exoPlayer = new ExoPlayer.Builder(Favorites.this).build();
                                exoPlayer.addListener(new Player.Listener() {
                                    @Override
                                    public void onPlayerError(PlaybackException error) {
                                        Toast.makeText(Favorites.this, "Playback error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                });
                                MediaItem mediaItem = MediaItem.fromUri(Uri.parse(previewUrl));
                                exoPlayer.setMediaItem(mediaItem);
                                exoPlayer.prepare();
                                exoPlayer.play();

                                currentlyPlayingId = song.getId();
                                isPaused = false;
                                filterFavorites();

                                // Stop after 30 seconds
                                if (playTimer != null) playTimer.cancel();
                                playTimer = new CountDownTimer(30000, 1000) {
                                    @Override
                                    public void onTick(long millisUntilFinished) {}
                                    @Override
                                    public void onFinish() {
                                        if (exoPlayer != null && exoPlayer.isPlaying()) {
                                            exoPlayer.pause();
                                        }
                                        currentlyPlayingId = null;
                                        filterFavorites();
                                    }
                                }.start();
                            });
                        }
                    } catch (JSONException e) {
                        runOnUiThread(() -> Toast.makeText(Favorites.this, "Invalid track data", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(Favorites.this, "Track not found.", Toast.LENGTH_SHORT).show());
                }
            }
        });
        isPaused = false;
        currentlyPlayingId = song.getId();
        filterFavorites();
    }

    private void pauseFavoriteTrack() {
        if (exoPlayer != null && exoPlayer.isPlaying()) {
            exoPlayer.pause();
            isPaused = true;
            filterFavorites();
        }
    }

    private void stopPlayback() {
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
        if (playTimer != null) {
            playTimer.cancel();
            playTimer = null;
        }
        currentlyPlayingId = null;
        isPaused = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopPlayback();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopPlayback();
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        stopPlayback();
        Intent intent = new Intent(Favorites.this, Homepage.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}