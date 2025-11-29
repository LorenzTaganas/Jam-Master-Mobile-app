package com.example.musicquizproject;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import android.content.DialogInterface;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.common.Player;

import java.util.*;
import pl.droidsonroids.gif.GifImageView;

import android.widget.LinearLayout;
import android.view.View;
import android.widget.ImageButton;

public class Quiz extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView questionText, tvTimer, tvProgress;
    private Button btnFirst, btnSecond, btnThird, btnFourth, btnAdded;
    private ImageButton btnFav, btnPause;
    private ExoPlayer exoPlayer;
    private String difficulty = "Easy";
    private String correctAnswer = "";
    private int score = 0;
    private final Handler handler = new Handler();
    private String selectedGenre = "All";
    private String currentTrackId = "";
    private String currentPreviewUrl = "";
    private SongProvider songProvider;
    private List<Song> quizSongs = new ArrayList<>();
    private CountDownTimer countDownTimer;
    private int round = 0;
    private final int maxRounds = 10;
    private int playDurationMs = 30000;
    private long timeLeftMs = 0;
    private LinearLayout startScreen;
    private View gameScreen;
    private boolean gameStarted = false;
    private boolean isFav = false; // Track state

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Initialize UI for game screen
        questionText = findViewById(R.id.questionText);
        tvTimer = findViewById(R.id.tvTimer);
        tvProgress = findViewById(R.id.tvProgress);
        btnFirst = findViewById(R.id.btnFirst);
        btnSecond = findViewById(R.id.btnSecond);
        btnThird = findViewById(R.id.btnThird);
        btnFourth = findViewById(R.id.btnFourth);
        btnAdded = findViewById(R.id.btnAdded);
        btnPause = findViewById(R.id.btnPause);
        gameScreen = findViewById(R.id.gameScreen);
        startScreen = findViewById(R.id.startScreen);
        btnFav = findViewById(R.id.btnFav);
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.click);

        gameScreen.setVisibility(View.GONE);
        btnPause.setVisibility(View.GONE);

        // Option click listeners
        btnFirst.setOnClickListener(v -> checkAnswer(btnFirst.getText().toString()));
        btnSecond.setOnClickListener(v -> checkAnswer(btnSecond.getText().toString()));
        btnThird.setOnClickListener(v -> checkAnswer(btnThird.getText().toString()));
        btnFourth.setOnClickListener(v -> checkAnswer(btnFourth.getText().toString()));

        setOptionsEnabled(false);
        tvTimer.setText("");

        mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId);

        btnPause.setOnClickListener(v -> showCustomPauseDialog());

        TextView tvReadyGenre = findViewById(R.id.tvReadyGenre);
        TextView tvReadyMode = findViewById(R.id.tvReadyMode);

        // Load user settings for genre and difficulty
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    difficulty = snapshot.child("currentDifficulty").getValue(String.class);
                    selectedGenre = snapshot.child("currentGenre").getValue(String.class);

                    // Set genre and mode on the ready screen
                    tvReadyGenre.setText(selectedGenre != null ? selectedGenre : "-");
                    tvReadyMode.setText(difficulty != null ? difficulty : "-");
                    // Set color for mode
                    if ("Easy".equalsIgnoreCase(difficulty)) {
                        tvReadyMode.setTextColor(getResources().getColor(R.color.greenEasy));
                    } else if ("Medium".equalsIgnoreCase(difficulty)) {
                        tvReadyMode.setTextColor(getResources().getColor(R.color.yellowMedium));
                    } else if ("Hard".equalsIgnoreCase(difficulty)) {
                        tvReadyMode.setTextColor(getResources().getColor(R.color.redHard));
                    }
                    songProvider = new DeezerSongProvider(Quiz.this);
                } else {
                    Toast.makeText(Quiz.this, "No user settings found!", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(Quiz.this, "Failed to load user settings", Toast.LENGTH_SHORT).show();
            }
        });

        // "Click anywhere to continue" logic
        startScreen.setOnClickListener(v -> {
            startScreen.setVisibility(View.GONE);
            btnPause.setVisibility(View.GONE); // Hide pause during countdown
            showCountdownAndFetchSongs(() -> {
                gameScreen.setVisibility(View.VISIBLE);
                btnPause.setVisibility(View.VISIBLE);
                gameStarted = true;
                startQuizRound();
            });
        });

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(Quiz.this, DifficultyActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        btnFav.setImageResource(R.drawable.heart_white);
        isFav = false;

        btnFav.setOnClickListener(v -> {
            if (!isFav) {
                btnFav.setImageResource(R.drawable.heart_red);
                isFav = true;
                btnFav.setEnabled(false); // Disable further clicks

                // Store in favorites
                DatabaseReference favRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("Users").child(userId).child("favorites").child(currentTrackId);

                Map<String, Object> songData = new HashMap<>();
                songData.put("title", correctAnswer);
                songData.put("id", currentTrackId);
                songData.put("previewUrl", currentPreviewUrl);
                songData.put("genre", selectedGenre);
                favRef.setValue(songData);
            }
        });

        Animation clickAnim = AnimationUtils.loadAnimation(this, R.anim.click);

        btnFirst.setOnClickListener(v -> {
            setOptionsEnabled(false); // Disable all buttons immediately
            v.startAnimation(clickAnim);
            v.postDelayed(() -> checkAnswer(btnFirst.getText().toString()), clickAnim.getDuration());
        });
        btnSecond.setOnClickListener(v -> {
            setOptionsEnabled(false);
            v.startAnimation(clickAnim);
            v.postDelayed(() -> checkAnswer(btnSecond.getText().toString()), clickAnim.getDuration());
        });
        btnThird.setOnClickListener(v -> {
            setOptionsEnabled(false);
            v.startAnimation(clickAnim);
            v.postDelayed(() -> checkAnswer(btnThird.getText().toString()), clickAnim.getDuration());
        });
        btnFourth.setOnClickListener(v -> {
            setOptionsEnabled(false);
            v.startAnimation(clickAnim);
            v.postDelayed(() -> checkAnswer(btnFourth.getText().toString()), clickAnim.getDuration());
        });

        btnPause.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(this::showCustomPauseDialog, clickAnim.getDuration());
        });

        btnFav.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(() -> {
                if (!isFav) {
                    btnFav.setImageResource(R.drawable.heart_red);
                    isFav = true;
                    btnFav.setEnabled(false); // Disable further clicks

                    DatabaseReference favRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                        .getReference("Users").child(userId).child("favorites").child(currentTrackId);

                    Map<String, Object> songData = new HashMap<>();
                    songData.put("title", correctAnswer);
                    songData.put("id", currentTrackId);
                    songData.put("previewUrl", currentPreviewUrl);
                    songData.put("genre", selectedGenre);
                    favRef.setValue(songData);
                }
            }, clickAnim.getDuration());
        });
    }

    private void setOptionsEnabled(boolean enabled) {
        btnFirst.setEnabled(enabled);
        btnSecond.setEnabled(enabled);
        btnThird.setEnabled(enabled);
        btnFourth.setEnabled(enabled);
    }

    private void showCountdownAndFetchSongs(Runnable onFinish) {
        final android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.countdown);
        TextView countdownText = dialog.findViewById(R.id.countdownText);
        dialog.setCancelable(false);
        dialog.show();

        final boolean[] countdownDone = {false};
        final boolean[] songsReady = {false};

        // Start fetching songs for the next round during countdown
        songProvider.fetchSongs(selectedGenre, new SongProvider.SongFetchCallback() {
            @Override
            public void onSongsFetched(List<Song> songs) {
                if (songs != null && songs.size() >= 4) {
                    quizSongs = songs;
                }
                songsReady[0] = true;
                if (countdownDone[0]) {
                    dialog.dismiss();
                    onFinish.run();
                }
            }
            @Override
            public void onError(String error) {
                Toast.makeText(Quiz.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                songsReady[0] = true;
                if (countdownDone[0]) {
                    dialog.dismiss();
                    onFinish.run();
                }
            }
        });

        new CountDownTimer(3100, 1000) {
            int count = 3;
            public void onTick(long millisUntilFinished) {
                countdownText.setText(String.valueOf(count--));
            }
            public void onFinish() {
                countdownDone[0] = true;
                if (songsReady[0]) {
                    dialog.dismiss();
                    onFinish.run();
                } else {
                    countdownText.setText("Loading...");
                }
            }
        }.start();
    }

    private void startQuizRound() {
        if (round >= maxRounds) {
            goToScoreScreen();
            return;
        }
        round++;
        setOptionsEnabled(true);
        switch (difficulty.toLowerCase()) {
            case "medium": playDurationMs = 20000; break;
            case "hard": playDurationMs = 10000; break;
            default: playDurationMs = 30000;
        }
        tvProgress.setText(round + "/" + maxRounds);
        showNextQuestion();
    }

    private void showNextQuestion() {
        Collections.shuffle(quizSongs);
        List<Song> options = quizSongs.subList(0, 4);
        Song answerSong = options.get(new Random().nextInt(4));
        currentTrackId = answerSong.id;
        correctAnswer = answerSong.title;
        currentPreviewUrl = answerSong.previewUrl;

        playAudioWithTimer(answerSong.previewUrl, playDurationMs);

        List<String> titles = new ArrayList<>();
        for (Song s : options) titles.add(s.title);
        Collections.shuffle(titles);

        btnFirst.setText(titles.get(0));
        btnSecond.setText(titles.get(1));
        btnThird.setText(titles.get(2));
        btnFourth.setText(titles.get(3));

        // --- Check if song is already a favorite and update heart ---
        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference favRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("favorites").child(currentTrackId);

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    btnFav.setImageResource(R.drawable.heart_red);
                    isFav = true;
                    btnFav.setEnabled(false); // Disable if already favorite
                } else {
                    btnFav.setImageResource(R.drawable.heart_white);
                    isFav = false;
                    btnFav.setEnabled(true); // Enable if not favorite
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                btnFav.setImageResource(R.drawable.heart_white);
                isFav = false;
                btnFav.setEnabled(true);
            }
        });
    }

    private void playAudioWithTimer(String url, int durationMs) {
        playAudio(url);
        startTimer(durationMs);
    }

    private void startTimer(int durationMs) {
        if (countDownTimer != null) countDownTimer.cancel();
        timeLeftMs = durationMs;
        countDownTimer = new CountDownTimer(durationMs, 1000) {
            public void onTick(long millisUntilFinished) {
                timeLeftMs = millisUntilFinished;
                tvTimer.setText("Time left: " + (millisUntilFinished / 1000) + "s");
            }
            public void onFinish() {
                timeLeftMs = 0;
                tvTimer.setText("Time's up!");
                setOptionsEnabled(false);

                if (exoPlayer != null && exoPlayer.isPlaying()) {
                    exoPlayer.pause();
                }

                if (round >= maxRounds) {
                    goToScoreScreen();
                } else {
                    showCountdownAndFetchSongs(Quiz.this::startQuizRound);
                }
            }
        }.start();
    }

    private void checkAnswer(String selected) {
        if (countDownTimer != null) countDownTimer.cancel();
        setOptionsEnabled(false);

        if (exoPlayer != null && exoPlayer.isPlaying()) {
            exoPlayer.pause();
        }

        Button selectedButton = null;
        Button correctButton = null;
        if (btnFirst.getText().toString().equals(selected)) selectedButton = btnFirst;
        else if (btnSecond.getText().toString().equals(selected)) selectedButton = btnSecond;
        else if (btnThird.getText().toString().equals(selected)) selectedButton = btnThird;
        else if (btnFourth.getText().toString().equals(selected)) selectedButton = btnFourth;

        if (btnFirst.getText().toString().equals(correctAnswer)) correctButton = btnFirst;
        else if (btnSecond.getText().toString().equals(correctAnswer)) correctButton = btnSecond;
        else if (btnThird.getText().toString().equals(correctAnswer)) correctButton = btnThird;
        else if (btnFourth.getText().toString().equals(correctAnswer)) correctButton = btnFourth;

        int delay = 1200; // ms

        if (selected.equals(correctAnswer)) {
            int points = calculateScore((int) (timeLeftMs / 1000));
            score += points;
            Toast.makeText(this, "+" + points, Toast.LENGTH_SHORT).show();
            if (selectedButton != null) {
                selectedButton.setBackgroundColor(getResources().getColor(R.color.answerGreen));
            }
        } else {
            if (selectedButton != null) {
                selectedButton.setBackgroundColor(getResources().getColor(R.color.answerRed));
            }
            if (correctButton != null) {
                correctButton.setBackgroundColor(getResources().getColor(R.color.answerGreen));
            }
        }

        // Delay before next question or score screen
        handler.postDelayed(() -> {
            // Restore button backgrounds
            btnFirst.setBackgroundResource(R.drawable.gamebutton);
            btnSecond.setBackgroundResource(R.drawable.gamebutton);
            btnThird.setBackgroundResource(R.drawable.gamebutton);
            btnFourth.setBackgroundResource(R.drawable.gamebutton);

            if (round >= maxRounds) {
                goToScoreScreen();
            } else {
                showCountdownAndFetchSongs(this::startQuizRound);
            }
        }, delay);
    }

    private int calculateScore(int secondsLeft) {
        switch (difficulty.toLowerCase()) {
            case "easy":
                if (secondsLeft >= 25) return 1000;
                if (secondsLeft >= 15) return 600;
                if (secondsLeft >= 1)  return 300;
                break;
            case "medium":
                if (secondsLeft >= 15) return 1000;
                if (secondsLeft >= 5)  return 600;
                if (secondsLeft >= 1)  return 300;
                break;
            case "hard":
                if (secondsLeft >= 8)  return 1000;
                if (secondsLeft >= 4)  return 600;
                if (secondsLeft >= 1)  return 300;
                break;
        }
        return 0;
    }

    private void playAudio(String url) {
        if (exoPlayer != null) {
            exoPlayer.release();
        }
        exoPlayer = new ExoPlayer.Builder(this).build();
        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(url));
        exoPlayer.setMediaItem(mediaItem);
        exoPlayer.prepare();
        exoPlayer.play();

        exoPlayer.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY) {
                    gameScreen.setVisibility(View.VISIBLE);
                    findViewById(R.id.startScreen).setVisibility(View.GONE);
                    setOptionsEnabled(true);
                }
            }
        });
    }

    private void goToScoreScreen() {
        String userId = mAuth.getCurrentUser().getUid();

        DatabaseReference tempScoresRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("Users").child(userId).child("tempScores").child(difficulty);
        tempScoresRef.setValue(score);

        DatabaseReference userScoreRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
            .getReference("Users").child(userId).child("scores").child(difficulty);

        userScoreRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Integer currentUserHighScore = snapshot.getValue(Integer.class);
                if (currentUserHighScore == null || score > currentUserHighScore) {
                    userScoreRef.setValue(score);
                }

                DatabaseReference leaderboardRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("Leaderboard").child(difficulty).child(userId);

                leaderboardRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot leaderboardSnap) {
                        Integer currentLeaderboardScore = leaderboardSnap.child("score").getValue(Integer.class);
                        if (currentLeaderboardScore == null || score > currentLeaderboardScore) {
                            DatabaseReference userRef = FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                                .getReference("Users").child(userId);

                            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(DataSnapshot userSnap) {
                                    String firstName = userSnap.child("firstName").getValue(String.class);
                                    String lastName = userSnap.child("lastName").getValue(String.class);
                                    String userName = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
                                    Map<String, Object> data = new HashMap<>();
                                    data.put("name", userName.trim().isEmpty() ? "Unknown" : userName.trim());
                                    data.put("score", score);
                                    leaderboardRef.setValue(data).addOnCompleteListener(task -> {
                                        Intent intent = new Intent(Quiz.this, ScoreActivity.class);
                                        startActivity(intent);
                                        finish();
                                    });
                                }
                                @Override
                                public void onCancelled(DatabaseError error) {}
                            });
                        } else {
                            Intent intent = new Intent(Quiz.this, ScoreActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }
                    @Override
                    public void onCancelled(DatabaseError error) {
                        Intent intent = new Intent(Quiz.this, ScoreActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
            }
            @Override
            public void onCancelled(DatabaseError error) {
                Intent intent = new Intent(Quiz.this, ScoreActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (!gameStarted) {
            Intent intent = new Intent(Quiz.this, DifficultyActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        } else {
            showCustomPauseDialog();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (exoPlayer != null) {
            exoPlayer.release();
            exoPlayer = null;
        }
    }

    private void showCustomPauseDialog() {
        if (countDownTimer != null) countDownTimer.cancel();
        if (exoPlayer != null && exoPlayer.isPlaying()) exoPlayer.pause();

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_pause, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false);
        AlertDialog dialog = builder.create();

        Button btnResume = dialogView.findViewById(R.id.btnResume);
        Button btnRetry = dialogView.findViewById(R.id.btnRetry);
        Button btnExit = dialogView.findViewById(R.id.btnExit);

        Animation clickAnim = AnimationUtils.loadAnimation(this, R.anim.click);

        btnResume.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(() -> {
                dialog.dismiss();
                if (exoPlayer != null) exoPlayer.play();
                startTimer((int) timeLeftMs);
            }, clickAnim.getDuration());
        });

        btnRetry.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(() -> {
                dialog.dismiss();
                if (exoPlayer != null) {
                    exoPlayer.release();
                    exoPlayer = null;
                }
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                    countDownTimer = null;
                }
                resetQuiz();
                btnPause.setVisibility(View.GONE);
            }, clickAnim.getDuration());
        });

        btnExit.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            v.postDelayed(() -> {
                dialog.dismiss();
                if (exoPlayer != null) {
                    exoPlayer.release();
                    exoPlayer = null;
                }
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                    countDownTimer = null;
                }
                Intent intent = new Intent(Quiz.this, Homepage.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }, clickAnim.getDuration());
        });

        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }

    private void onOptionSelected(Button selectedButton) {
        btnFirst.setEnabled(false);
        btnSecond.setEnabled(false);
        btnThird.setEnabled(false);
        btnFourth.setEnabled(false);

        new Handler().postDelayed(() -> {
            btnFirst.setEnabled(true);
            btnSecond.setEnabled(true);
            btnThird.setEnabled(true);
            btnFourth.setEnabled(true);

            if (round >= maxRounds) {
                goToScoreScreen();
            } else {
                showCountdownAndFetchSongs(this::startQuizRound);
            }
        }, 1000);
    }

    private void resetQuiz() {
        round = 0;
        score = 0;
        gameStarted = false;
        gameScreen.setVisibility(View.GONE);
        startScreen.setVisibility(View.VISIBLE);
        findViewById(R.id.startGuessingText).setVisibility(View.VISIBLE);
        tvTimer.setText("");
        btnPause.setVisibility(View.GONE);
    }
}