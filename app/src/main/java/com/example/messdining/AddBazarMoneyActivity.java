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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddBazarMoneyActivity extends AppCompatActivity {

    EditText person_input, cost_input, editTextDate;
    Button buttonSubmit;
    String userID;
    String messName, messMonth;
    FirebaseAuth fAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_bazar_money);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setMenuBar();

        ImageView back_button_img=findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AddBazarMoneyActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userID = fAuth.getCurrentUser().getUid();
        person_input = findViewById(R.id.person_input);
        cost_input = findViewById(R.id.cost_input);
        editTextDate = findViewById(R.id.editTextDate);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        editTextDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddBazarMoneyActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        editTextDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        buttonSubmit.setOnClickListener(v -> {
            bazarProcess();
        });


    }

    private void bazarProcess() {
        String person = person_input.getText().toString().trim().toUpperCase();
        String cost = cost_input.getText().toString();
        String date = editTextDate.getText().toString();
        String sanitizedDate = date.replace("/", "");

        if (TextUtils.isEmpty(person) || TextUtils.isEmpty(cost) || TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(userID).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                messName = documentSnapshot.getString("mess");
                messMonth = documentSnapshot.getString("month");

                if (messName == null || messMonth == null) {
                    Toast.makeText(this, "Mess info not found.", Toast.LENGTH_SHORT).show();
                    return;
                }

                DocumentReference bazarRef = db.collection("bazar").document();
                Map<String, Object> bazarData = new HashMap<>();
                bazarData.put("person", person);
                bazarData.put("cost", cost);
                bazarData.put("date", date);
                bazarData.put("user", userID);
                bazarData.put("type","bazar");
                bazarData.put("mess", messName + messMonth);

                bazarRef.set(bazarData).addOnSuccessListener(aVoid -> {
                    db.collection("mess").document(messName + messMonth).get().addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            Long currentMessBazar = doc.getLong("cost");
                            if (currentMessBazar == null) currentMessBazar = 0L;
                            long updated = currentMessBazar + Long.parseLong(cost);
                            db.collection("mess").document(messName + messMonth).update("cost", updated).addOnSuccessListener(e1 -> {
                                Toast.makeText(this, "Bazar added successfully", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(AddBazarMoneyActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish();
                            });
                        }
                    });
                });
            } else {
                Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to get user data.", Toast.LENGTH_SHORT).show();
        });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AddBazarMoneyActivity.this,HomeActivity.class);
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