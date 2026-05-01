package com.example.messdining;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class welcomeActivity extends AppCompatActivity {
    FirebaseAuth fAuth;
    FirebaseFirestore db ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);
        Button loginButton = findViewById(R.id.loginButton);
        Button regButton = findViewById(R.id.regButton);
        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if(fAuth.getCurrentUser() != null) {
            String userID = fAuth.getCurrentUser().getUid();
            DocumentReference documentReference = db.collection("users").document(userID);

            documentReference.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String role = documentSnapshot.getString("role");

                    if ("manager".equals(role)) {
                        startActivity(new Intent(this, HomeActivity.class));
                    } else if ("user".equals(role)) {
                        startActivity(new Intent(this, UserHomeActivity.class));
                    }

                    finish();
                } else {
                    Toast.makeText(this, "User document not found", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to fetch user data", Toast.LENGTH_SHORT).show();
            });
        }



        loginButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(welcomeActivity.this,LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        regButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(welcomeActivity.this,RegistrationActivity.class);
                startActivity(intent);
                finish();
            }
        });

    }
}