package com.example.messdining;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;

public class JoinMessActivity extends AppCompatActivity {
    EditText mess_name_input, mess_month_input;
    Button create_mess_btn, join_mess_btn;
    FirebaseFirestore db;
    FirebaseAuth fAuth;
    String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_join_mess);

        mess_name_input = findViewById(R.id.mess_name_input);
        mess_month_input = findViewById(R.id.mess_month_input);
        create_mess_btn = findViewById(R.id.create_mess_btn);
        join_mess_btn = findViewById(R.id.join_mess_btn);

        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        create_mess_btn.setOnClickListener(v -> createMess());
        join_mess_btn.setOnClickListener(v -> showJoinMessDialog());
    }

    private void showJoinMessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_jon_mess, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText dialogMessNameInput = dialogView.findViewById(R.id.dialog_mess_name_input);
        EditText dialogMessMonthInput = dialogView.findViewById(R.id.dialog_mess_month_input);
        Button dialogCancelBtn = dialogView.findViewById(R.id.dialog_cancel_btn);
        Button dialogJoinNowBtn = dialogView.findViewById(R.id.dialog_join_now_btn);

        dialogCancelBtn.setOnClickListener(v -> dialog.dismiss());

        dialogJoinNowBtn.setOnClickListener(v -> {
            String messToJoin = dialogMessNameInput.getText().toString().trim().toUpperCase();
            String monthToJoin = dialogMessMonthInput.getText().toString().trim().toLowerCase();

            if (messToJoin.isEmpty() || monthToJoin.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                joinMess(messToJoin, monthToJoin);
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void joinMess(String messName, String messMonth) {
        if (fAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        userID = fAuth.getCurrentUser().getUid();
        DocumentReference messDocRef = db.collection("mess")
                .document(messName + messMonth);

        messDocRef.get().addOnSuccessListener(document -> {
            if (document.exists()) {
                Long currentUserCount = document.getLong("user");
                if (currentUserCount == null) currentUserCount = 0L;

                messDocRef.update("user", currentUserCount + 1)
                        .addOnSuccessListener(unused -> {
                            Map<String, Object> userUpdate = new HashMap<>();
                            userUpdate.put("mess", messName);
                            userUpdate.put("role", "user");
                            userUpdate.put("month", messMonth);


                            DocumentReference userDocRef = db.collection("users")
                                    .document(userID);

                            userDocRef.update(userUpdate)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Joined mess successfully", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(getApplicationContext(), UserHomeActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                                    );
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed to increment user count", Toast.LENGTH_SHORT).show()
                        );

            } else {
                Toast.makeText(this, "Mess does not exist. Try another.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void createMess() {
        String messName = mess_name_input.getText().toString().toUpperCase().trim();
        String messMonth = mess_month_input.getText().toString().toLowerCase().trim();

        if (messName.isEmpty() || messMonth.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        userID = fAuth.getCurrentUser().getUid();
        DocumentReference messDocRef = db.collection("mess")
                 .document(messName + messMonth);

        messDocRef.get().addOnSuccessListener(document -> {
            if (document.exists()) {
                Toast.makeText(this, "Mess name already exists. Try another.", Toast.LENGTH_SHORT).show();
            } else {
                Map<String, Object> mess = new HashMap<>();
                mess.put("name", messName);
                mess.put("month", messMonth);
                mess.put("manager", userID);
                mess.put("user", 1);
                mess.put("amount", 0);
                mess.put("cost", 0);

                messDocRef.set(mess)
                        .addOnSuccessListener(aVoid -> {
                            Map<String, Object> user = new HashMap<>();
                            user.put("mess", messName);
                            user.put("role", "manager");
                            user.put("month",messMonth);

                            DocumentReference userDocRef = db.collection("users")
                                    .document(userID);

                            userDocRef.update(user)
                                    .addOnSuccessListener(aVoid1 -> {
                                        Toast.makeText(this, "Mess Created & Profile Updated", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Mess created, but failed to update profile.", Toast.LENGTH_SHORT).show()
                                    );
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed to create mess.", Toast.LENGTH_SHORT).show()
                        );
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }
}
