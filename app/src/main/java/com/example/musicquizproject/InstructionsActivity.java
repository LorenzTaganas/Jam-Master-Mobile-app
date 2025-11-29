package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class InstructionsActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructions);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);
        // Add this code to handle the Back button
        Button btnReady = findViewById(R.id.btnReady);
        btnReady.setOnClickListener(v -> {
            btnReady.startAnimation(click);
            startActivity(new Intent(this, Homepage.class));
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right); // Add this line
        });
    }
}