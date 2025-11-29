package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Leaderboard extends AppCompatActivity {

    private Spinner spinner;
    private LinearLayout leaderboardListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        spinner = findViewById(R.id.spinner);
        leaderboardListContainer = findViewById(R.id.leaderboardListContainer);

        // Spinner setup
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.difficulty_array,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String difficulty = parent.getItemAtPosition(position).toString();
                loadLeaderboard(difficulty);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Modern BottomNavigationView only
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_leaderboard);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, Genre.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_leaderboard) {
                // Already on Leaderboard
                return true;
            } else if (itemId == R.id.nav_favorites) {
                startActivity(new Intent(this, Favorites.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadLeaderboard(String difficulty) {
        DatabaseReference leaderboardRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Leaderboard");

        leaderboardListContainer.removeAllViews();

        if (difficulty.equals("All")) {
            // Merge all difficulties
            String[] diffs = {"Easy", "Medium", "Hard"};
            List<LeaderboardEntry> allEntries = new ArrayList<>();
            final int[] loaded = {0};
            for (String diff : diffs) {
                leaderboardRef.child(diff).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot userSnap : snapshot.getChildren()) {
                            String name = userSnap.child("name").getValue(String.class);
                            Integer score = userSnap.child("score").getValue(Integer.class);
                            if (name != null && score != null) {
                                allEntries.add(new LeaderboardEntry(name, score, diff));
                            }
                        }
                        loaded[0]++;
                        if (loaded[0] == diffs.length) {
                            // All loaded, now sort and display
                            Collections.sort(allEntries, (a, b) -> b.score - a.score);
                            setPodium(allEntries);
                            leaderboardListContainer.removeAllViews();
                            for (int i = 3; i < allEntries.size(); i++) {
                                LeaderboardEntry entry = allEntries.get(i);
                                View row = LayoutInflater.from(Leaderboard.this)
                                        .inflate(R.layout.item_leaderboard, leaderboardListContainer, false);

                                TextView rankText = row.findViewById(R.id.rankText);
                                TextView nameText = row.findViewById(R.id.nameText);
                                TextView scoreText = row.findViewById(R.id.scoreText);
                                TextView difficultyText = row.findViewById(R.id.difficultyText);

                                rankText.setText("#" + (i + 1));
                                nameText.setText(capitalizeFirstName(entry.name)); // <-- use first name only
                                scoreText.setText("⭐" + entry.score);
                                difficultyText.setText(entry.difficulty);
                                switch (entry.difficulty) {
                                    case "Easy":
                                        difficultyText.setTextColor(getResources().getColor(R.color.greenEasy));
                                        break;
                                    case "Medium":
                                        difficultyText.setTextColor(getResources().getColor(R.color.yellowMedium));
                                        break;
                                    case "Hard":
                                        difficultyText.setTextColor(getResources().getColor(R.color.redHard));
                                        break;
                                }

                                leaderboardListContainer.addView(row);
                            }
                            if (allEntries.size() <= 3) {
                                TextView empty = new TextView(Leaderboard.this);
                                empty.setText("No more players yet!");
                                leaderboardListContainer.addView(empty);
                            }
                        }
                    }
                    @Override
                    public void onCancelled(DatabaseError error) {}
                });
            }
        } else {
            // Single difficulty as before
            leaderboardRef.child(difficulty).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    List<LeaderboardEntry> entries = new ArrayList<>();
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        String name = userSnap.child("name").getValue(String.class);
                        Integer score = userSnap.child("score").getValue(Integer.class);
                        if (name != null && score != null) {
                            entries.add(new LeaderboardEntry(name, score, difficulty));
                        }
                    }
                    Collections.sort(entries, (a, b) -> b.score - a.score);
                    setPodium(entries);
                    leaderboardListContainer.removeAllViews();
                    for (int i = 3; i < entries.size(); i++) {
                        LeaderboardEntry entry = entries.get(i);
                        View row = LayoutInflater.from(Leaderboard.this)
                                .inflate(R.layout.item_leaderboard, leaderboardListContainer, false);

                        TextView rankText = row.findViewById(R.id.rankText);
                        TextView nameText = row.findViewById(R.id.nameText);
                        TextView scoreText = row.findViewById(R.id.scoreText);
                        TextView difficultyText = row.findViewById(R.id.difficultyText);

                        rankText.setText("#" + (i + 1));
                        nameText.setText(capitalizeFirstName(entry.name)); // <-- use first name only
                        scoreText.setText("⭐" + entry.score);
                        difficultyText.setText(entry.difficulty);
                        switch (entry.difficulty) {
                            case "Easy":
                                difficultyText.setTextColor(getResources().getColor(R.color.greenEasy));
                                break;
                            case "Medium":
                                difficultyText.setTextColor(getResources().getColor(R.color.yellowMedium));
                                break;
                            case "Hard":
                                difficultyText.setTextColor(getResources().getColor(R.color.redHard));
                                break;
                        }

                        leaderboardListContainer.addView(row);
                    }
                    if (entries.size() <= 3) {
                        TextView empty = new TextView(Leaderboard.this);
                        empty.setText("No more players yet!");
                        leaderboardListContainer.addView(empty);
                    }
                }
                @Override
                public void onCancelled(DatabaseError error) {}
            });
        }
    }

    private void setPodium(List<LeaderboardEntry> entries) {
        TextView tvName1 = findViewById(R.id.tvName1);
        TextView tvScore1 = findViewById(R.id.tvScore1);
        TextView tvRank1 = findViewById(R.id.tvRank1);
        TextView tvDifficulty1 = findViewById(R.id.tvDifficulty1);

        TextView tvName2 = findViewById(R.id.tvName2);
        TextView tvScore2 = findViewById(R.id.tvScore2);
        TextView tvRank2 = findViewById(R.id.tvRank2);
        TextView tvDifficulty2 = findViewById(R.id.tvDifficulty2);

        TextView tvName3 = findViewById(R.id.tvName3);
        TextView tvScore3 = findViewById(R.id.tvScore3);
        TextView tvRank3 = findViewById(R.id.tvRank3);
        TextView tvDifficulty3 = findViewById(R.id.tvDifficulty3);

        // 1st
        if (entries.size() > 0) {
            tvName1.setText(capitalizeFirstName(entries.get(0).name));
            tvScore1.setText("⭐" + entries.get(0).score);
            tvRank1.setText("#1");
            tvDifficulty1.setText(entries.get(0).difficulty);
            tvDifficulty1.setTextColor(getResources().getColor(R.color.white)); // Always white
        } else {
            tvName1.setText("-");
            tvScore1.setText("-");
            tvRank1.setText("#1");
            tvDifficulty1.setText("-");
            tvDifficulty1.setTextColor(getResources().getColor(R.color.white));
        }
        // 2nd
        if (entries.size() > 1) {
            tvName2.setText(capitalizeFirstName(entries.get(1).name));
            tvScore2.setText("⭐" + entries.get(1).score);
            tvRank2.setText("#2");
            tvDifficulty2.setText(entries.get(1).difficulty);
            tvDifficulty2.setTextColor(getResources().getColor(R.color.white)); // Always white
        } else {
            tvName2.setText("-");
            tvScore2.setText("-");
            tvRank2.setText("#2");
            tvDifficulty2.setText("-");
            tvDifficulty2.setTextColor(getResources().getColor(R.color.white));
        }
        // 3rd
        if (entries.size() > 2) {
            tvName3.setText(capitalizeFirstName(entries.get(2).name));
            tvScore3.setText("⭐" + entries.get(2).score);
            tvRank3.setText("#3");
            tvDifficulty3.setText(entries.get(2).difficulty);
            tvDifficulty3.setTextColor(getResources().getColor(R.color.white)); // Always white
        } else {
            tvName3.setText("-");
            tvScore3.setText("-");
            tvRank3.setText("#3");
            tvDifficulty3.setText("-");
            tvDifficulty3.setTextColor(getResources().getColor(R.color.white));
        }
    }

    private String capitalizeName(String name) {
        if (name == null || name.isEmpty()) return "";
        String[] parts = name.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.length() > 0) {
                sb.append(Character.toUpperCase(part.charAt(0)))
                  .append(part.substring(1).toLowerCase())
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }

    private String capitalizeFirstName(String name) {
        if (name == null || name.isEmpty()) return "";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0];
        return Character.toUpperCase(first.charAt(0)) + first.substring(1).toLowerCase();
    }

    // Helper class
    public static class LeaderboardEntry {
        public String name;
        public int score;
        public String difficulty;
        public LeaderboardEntry(String name, int score, String difficulty) {
            this.name = name;
            this.score = score;
            this.difficulty = difficulty;
        }
    }
}