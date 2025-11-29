package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class Homepage extends AppCompatActivity {

    Button btnStart, btnHowtoplay, btnQuit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_homepage);

        btnStart = findViewById(R.id.btnStart);
        btnHowtoplay = findViewById(R.id.btnHowtoplay);
        btnQuit = findViewById(R.id.btnQuit);
        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);

        // Apply system window insets (for edge-to-edge layout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnStart.setOnClickListener(v -> {
            btnStart.startAnimation(click);
            Intent intent = new Intent(Homepage.this, Genre.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left); // Correct order!
        });

        btnHowtoplay.setOnClickListener(v -> {
            btnHowtoplay.startAnimation(click);
            Intent intent = new Intent(Homepage.this, InstructionsActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left); // Correct order!
        });

        btnQuit.setOnClickListener(v -> {
            btnQuit.startAnimation(click);
            FirebaseAuth.getInstance().signOut(); // Log out from Firebase
            Intent intent = new Intent(Homepage.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent); // Redirect to login screen and clear back stack
            finish();
        });
    }
}