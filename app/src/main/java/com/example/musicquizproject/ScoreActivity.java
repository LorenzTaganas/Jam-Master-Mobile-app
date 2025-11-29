package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

public class ScoreActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView txtCurrentScore, txtBestScore, tvBestLabel;
    private ImageView btnLeaderboard, btnPlayAgain, btnMainMenu;
    private int score = 0;
    private String difficulty = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        mAuth = FirebaseAuth.getInstance();
        txtCurrentScore = findViewById(R.id.txtCurrentScore);
        txtBestScore = findViewById(R.id.txtBestScore);
        tvBestLabel = findViewById(R.id.tvBestLabel);
        btnLeaderboard = findViewById(R.id.btnLeaderboard);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnMainMenu = findViewById(R.id.btnMainMenu);

        Animation clickAnim = AnimationUtils.loadAnimation(this, R.anim.click);

        btnLeaderboard.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(this::goToLeaderboard, clickAnim.getDuration());
        });
        btnPlayAgain.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(this::restartQuiz, clickAnim.getDuration());
        });
        btnMainMenu.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(this::goToHome, clickAnim.getDuration());
        });

        // Fetch latest difficulty and score from tempScores in Firebase
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference tempScoresRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("tempScores");

        tempScoresRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                // Get the current difficulty from the user's profile
                DatabaseReference diffRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                        .getReference("Users").child(userId).child("currentDifficulty");

                diffRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot diffSnap) {
                        String currentDiff = diffSnap.getValue(String.class);
                        if (currentDiff != null && snapshot.hasChild(currentDiff)) {
                            difficulty = currentDiff;
                            Integer scoreVal = snapshot.child(currentDiff).getValue(Integer.class);
                            score = scoreVal != null ? scoreVal : 0;
                            txtCurrentScore.setText(String.valueOf(score));
                            saveScore();
                            loadBestScore();
                        } else {
                            txtCurrentScore.setText("0");
                            txtBestScore.setText("0");
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(ScoreActivity.this, "Failed to load difficulty", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ScoreActivity.this, "Failed to load score", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToLeaderboard() {
        Intent intent = new Intent(this, Leaderboard.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }

    private void restartQuiz() {
        Intent intent = new Intent(this, Quiz.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }

    private void goToHome() {
        Intent intent = new Intent(this, Genre.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }

    private void saveScore() {
        if (difficulty == null || difficulty.isEmpty()) return;
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference scoreRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users")
                .child(userId)
                .child("scores")
                .child(difficulty);

        scoreRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Integer currentHighScore = snapshot.getValue(Integer.class);
                if (currentHighScore == null || score > currentHighScore) {
                    scoreRef.setValue(score).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            tvBestLabel.setText("🎉 New High Score!");
                            tvBestLabel.setTextColor(getResources().getColor(R.color.answerGreen));
                        }
                    });
                } else {
                    tvBestLabel.setText("Best");
                    tvBestLabel.setTextColor(getResources().getColor(R.color.white));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ScoreActivity.this, "Failed to update high score", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBestScore() {
        if (difficulty == null || difficulty.isEmpty()) {
            txtBestScore.setText("0");
            return;
        }
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference scoreRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users")
                .child(userId)
                .child("scores")
                .child(difficulty);

        scoreRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Integer bestScore = snapshot.getValue(Integer.class);
                txtBestScore.setText(String.valueOf(bestScore != null ? bestScore : 0));
            }

            @Override
            public void onCancelled(DatabaseError error) {
                txtBestScore.setText("0");
            }
        });
    }
}