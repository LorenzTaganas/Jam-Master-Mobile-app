package com.example.musicquizproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class GetStarted extends AppCompatActivity {

    Button btnStart;
    TextView btnSignIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_started);

        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null && user.isEmailVerified()) {
            startActivity(new Intent(GetStarted.this, Homepage.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        initialize();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Animation expand = AnimationUtils.loadAnimation(this, R.anim.expand);
        btnStart.startAnimation(expand);
    }

    private void initialize() {
        btnStart = findViewById(R.id.btnStart);
        btnSignIn = findViewById(R.id.btnSignIn);

        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);
        Animation expand = AnimationUtils.loadAnimation(this, R.anim.expand);
        btnStart.startAnimation(expand);

        btnStart.setOnClickListener(v -> {
            btnStart.startAnimation(click);
            Intent intent = new Intent(GetStarted.this, Register.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        btnSignIn.setOnClickListener(v -> {
            btnSignIn.startAnimation(click);
            Intent intent = new Intent(GetStarted.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }
}