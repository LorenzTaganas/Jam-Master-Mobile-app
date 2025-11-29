package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DifficultyActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private LinearLayout startScreen;
    private View gameScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // Use LinearLayout for the difficulty cards
        LinearLayout easyCard = findViewById(R.id.btnEasy);
        LinearLayout mediumCard = findViewById(R.id.btnMedium);
        LinearLayout hardCard = findViewById(R.id.btnHard);
        Button btnBack = findViewById(R.id.btnBack);

        TextView easyScoreText = findViewById(R.id.easyScoreText);
        TextView mediumScoreText = findViewById(R.id.mediumScoreText);
        TextView hardScoreText = findViewById(R.id.hardScoreText);
        TextView tvCurrentGenre = findViewById(R.id.tvCurrentGenre);
        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);

        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference scoresRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("scores");

        scoresRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                Integer easyScore = snapshot.child("Easy").getValue(Integer.class);
                Integer mediumScore = snapshot.child("Medium").getValue(Integer.class);
                Integer hardScore = snapshot.child("Hard").getValue(Integer.class);

                easyScoreText.setText("High Score: " + (easyScore != null ? easyScore : 0));
                mediumScoreText.setText("High Score: " + (mediumScore != null ? mediumScore : 0));
                hardScoreText.setText("High Score: " + (hardScore != null ? hardScore : 0));
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                // Optionally handle error
            }
        });

        DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId);

        userRef.child("currentGenre").addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                String genre = snapshot.getValue(String.class);
                if (genre != null && !genre.isEmpty()) {
                    tvCurrentGenre.setText(genre);
                } else {
                    tvCurrentGenre.setText("Genre: -");
                }
            }

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {
                tvCurrentGenre.setText("Genre: -");
            }
        });

        // Set click listeners for the cards
        easyCard.setOnClickListener(v -> {
            v.startAnimation(click);
            v.postDelayed(() -> saveDifficultyAndStartQuiz("Easy"), click.getDuration());
        });
        mediumCard.setOnClickListener(v -> {
            v.startAnimation(click);
            v.postDelayed(() -> saveDifficultyAndStartQuiz("Medium"), click.getDuration());
        });
        hardCard.setOnClickListener(v -> {
            v.startAnimation(click);
            v.postDelayed(() -> saveDifficultyAndStartQuiz("Hard"), click.getDuration());
        });
        btnBack.setOnClickListener(v -> {
            btnBack.startAnimation(click);
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Remove navigation buttons logic (not in XML anymore)
        // Button btnFavorites = findViewById(R.id.btnFavorites);
        // Button btnLeaderboard = findViewById(R.id.btnLeaderboard);
        // findViewById(R.id.btnHome).setOnClickListener(v -> {});
        // btnFavorites.setOnClickListener(...);
        // btnLeaderboard.setOnClickListener(...);
    }

    private void saveDifficultyAndStartQuiz(String difficulty) {
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId);
        userRef.child("currentDifficulty").setValue(difficulty).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                startActivity(new Intent(this, Quiz.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left); // Add this line
                finish();
            }
        });
    }
}