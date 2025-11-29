package com.example.musicquizproject;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity {

    TextView tvLogin;
    EditText etrFirstName, etrLastName, etrEmail, etrPassword, etrCpassword;
    Button btnRegister;
    Context c = this;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null && user.isEmailVerified()) {
            startActivity(new Intent(Register.this, Homepage.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        initialize();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainScroll), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initialize() {
        tvLogin = findViewById(R.id.tvLogin);
        etrFirstName = findViewById(R.id.etrFirstName);
        etrLastName = findViewById(R.id.etrLastName);
        etrEmail = findViewById(R.id.etrEmail);
        etrPassword = findViewById(R.id.etrPassword);
        etrCpassword = findViewById(R.id.etrCpassword);
        btnRegister = findViewById(R.id.btnRegister);
        Animation click = AnimationUtils.loadAnimation(this, R.anim.click);

        tvLogin.setOnClickListener(v -> {
            tvLogin.startAnimation(click);
            Intent intent = new Intent(Register.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            String email = etrEmail.getText().toString().trim();
            String pass = etrPassword.getText().toString().trim();
            String confirmPass = etrCpassword.getText().toString().trim();
            String fName = etrFirstName.getText().toString().trim();
            String lName = etrLastName.getText().toString().trim();
            btnRegister.startAnimation(click);

            if (fName.isEmpty()) {
                etrFirstName.setError("First name is required");
                etrFirstName.requestFocus();
            } else if (lName.isEmpty()) {
                etrLastName.setError("Last name is required");
                etrLastName.requestFocus();
            } else if (email.isEmpty()) {
                etrEmail.setError("Email is required");
                etrEmail.requestFocus();
            } else if (pass.length() < 6) {
                etrPassword.setError("Password must be at least 6 characters");
                etrPassword.requestFocus();
            } else if (confirmPass.isEmpty()) {
                etrCpassword.setError("Please confirm your password");
                etrCpassword.requestFocus();
            } else if (!pass.equals(confirmPass)) {
                etrCpassword.setError("Passwords do not match");
                etrCpassword.requestFocus();
            } else {
                firebaseAuth.createUserWithEmailAndPassword(email, pass)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user1 = firebaseAuth.getCurrentUser();
                                if (user1 != null) {
                                    user1.sendEmailVerification()
                                            .addOnCompleteListener(verifyTask -> {
                                                if (verifyTask.isSuccessful()) {
                                                    Toast.makeText(this, "Verification email sent! Please check your inbox.", Toast.LENGTH_LONG).show();
                                                } else {
                                                    Toast.makeText(this, "Failed to send verification email.", Toast.LENGTH_SHORT).show();
                                                }
                                                // Continue with saving user data and redirecting to login
                                                Map<String, Object> userMap = new HashMap<>();
                                                userMap.put("firstName", fName);
                                                userMap.put("lastName", lName);

                                                FirebaseDatabase.getInstance("https://musicquizproject-8f42d-default-rtdb.asia-southeast1.firebasedatabase.app/")
                                                        .getReference("Users")
                                                        .child(user1.getUid())
                                                        .setValue(userMap)
                                                        .addOnCompleteListener(task1 -> {
                                                            if (task1.isSuccessful()) {
                                                                startActivity(new Intent(this, MainActivity.class));
                                                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                                                                finish();
                                                            } else {
                                                                Toast.makeText(this, "Failed to save user data", Toast.LENGTH_SHORT).show();
                                                            }
                                                        });
                                            });
                                }
                            } else {
                                Toast.makeText(c, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });
    }
}