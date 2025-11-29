package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Genre extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_genre);

        TextView welcomeText = findViewById(R.id.welcomeText);
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String firstName = snapshot.child("firstName").getValue(String.class);
                if (firstName != null && !firstName.isEmpty()) {
                    welcomeText.setText("Welcome, " + firstName + "!");
                } else {
                    welcomeText.setText("Welcome!");
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                welcomeText.setText("Welcome!");
            }
        });

        setGenreButton(R.id.btnAll, "All");
        setGenreButton(R.id.btnElectronic, "Electronic");
        setGenreButton(R.id.btnRock, "Rock");
        setGenreButton(R.id.btnPop, "Pop");
        setGenreButton(R.id.btnHiphop, "Hip-Hop/Rap");
        setGenreButton(R.id.btnCountry, "Country");
        setGenreButton(R.id.btnJazz, "Jazz");
        setGenreButton(R.id.btnClassical, "Classical");
        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);

        // Modern BottomNavigationView only
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Already on Genre (Home)
                return true;
            } else if (itemId == R.id.nav_leaderboard) {
                startActivity(new Intent(this, Leaderboard.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, Favorites.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            v.startAnimation(click);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right); // Add this line
        });
    }

    private void setGenreButton(int btnId, String genre) {
        View btn = findViewById(btnId);
        btn.setOnClickListener(v -> {
            btn.startAnimation(AnimationUtils.loadAnimation(this, R.anim.click));
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("Users").child(userId);
            userRef.child("currentGenre").setValue(genre).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    startActivity(new Intent(this, DifficultyActivity.class));
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    // Do NOT call finish() here!
                }
            });
        });
    }
}