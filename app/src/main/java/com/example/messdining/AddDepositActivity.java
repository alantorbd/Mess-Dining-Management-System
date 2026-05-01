package com.example.messdining;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;

public class AddDepositActivity extends AppCompatActivity {

    EditText username_input, amount_input, editTextDate;
    Button buttonSubmit;
    FirebaseFirestore db;
    String userID;
    String messName, month;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_deposit);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setMenuBar();
        ImageView back_button_img = findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(v -> {
            Intent intent = new Intent(AddDepositActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        db = FirebaseFirestore.getInstance();
        username_input = findViewById(R.id.username_input);
        amount_input = findViewById(R.id.amount_input);
        editTextDate = findViewById(R.id.editTextDate);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        buttonSubmit.setOnClickListener(v -> takeSubmitAction());

        editTextDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddDepositActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        editTextDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

    }

    private void takeSubmitAction() {
        String person = username_input.getText().toString().trim();
        String depositCost = amount_input.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();

        if (TextUtils.isEmpty(person)) {
            username_input.setError("Enter person name");
            return;
        }
        if (TextUtils.isEmpty(depositCost)) {
            amount_input.setError("Enter bazar cost");
            return;
        }
        if (TextUtils.isEmpty(date)) {
            editTextDate.setError("Select date");
            return;
        }

        db.collection("users").whereEqualTo("username", person).get().addOnSuccessListener(snap -> {
            if (!snap.isEmpty()) {
                userID = snap.getDocuments().get(0).getId();
                messName = snap.getDocuments().get(0).getString("mess");
                month = snap.getDocuments().get(0).getString("month");

                DocumentReference userRef = db.collection("users").document(userID);
                DocumentReference messRef = db.collection("mess").document(messName + month);
                DocumentReference depositRef = db.collection("deposit").document();

                HashMap<String, Object> depositData = new HashMap<>();
                depositData.put("username", person);
                depositData.put("cost", depositCost);
                depositData.put("date", date);
                depositData.put("userID", userID);
                depositData.put("mess",messName + month);


                userRef.get().addOnSuccessListener(snap2 -> {
                    if (snap2.exists()) {
                        Long deposit = snap2.getLong("deposit");
                        if (deposit == null) deposit = 0L;
                        long updated = deposit + Long.parseLong(depositCost);
                        userRef.update("deposit", updated);

                        depositRef.set(depositData).addOnSuccessListener(unused -> {
                            messRef.get().addOnSuccessListener(snap3 -> {
                                if (snap3.exists()) {
                                    Long messDeposit = snap3.getLong("amount");
                                    if (messDeposit == null) messDeposit = 0L;
                                    long newMessDeposit = messDeposit + Long.parseLong(depositCost);
                                    messRef.update("amount", newMessDeposit);
                                }
                            });

                            Toast.makeText(this, "Deposit added successfully", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(AddDepositActivity.this, HomeActivity.class);
                            startActivity(intent);
                            finish();
                        }).addOnFailureListener(e -> {
                            Toast.makeText(this, "Error saving deposit", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            } else {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to fetch user", Toast.LENGTH_SHORT).show();
        });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AddDepositActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
    private void setMenuBar() {
        TextView mess_name_txt = findViewById(R.id.mess_name_txt);
        TextView mess_month_txt = findViewById(R.id.mess_month_txt);
        Intent intent = getIntent();
        intent.getStringExtra("messName");
        intent.getStringExtra("messMonth");
        mess_name_txt.setText(intent.getStringExtra("messName"));
        mess_month_txt.setText(intent.getStringExtra("messMonth").toUpperCase() + " 2025");
    }

}
