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

public class ExtraCostActivity extends AppCompatActivity {

    EditText cost_input, reson_input, editTextDate;
    FirebaseAuth fAuth;
    FirebaseFirestore db;
    String messName, messMonth,userID;

    Button buttonSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_extra_cost);
        fAuth=FirebaseAuth.getInstance();
        db=FirebaseFirestore.getInstance();

        // Apply system bar padding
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
                Intent intent= new Intent(ExtraCostActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Find views
        cost_input = findViewById(R.id.cost_input);
        reson_input = findViewById(R.id.reson_input);
        editTextDate = findViewById(R.id.editTextDate);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        // Date picker setup for editTextDate (same as before)
        editTextDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ExtraCostActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        editTextDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        // Submit button click listener
        buttonSubmit.setOnClickListener(v -> {
            costProcess();



        });



    }

    private void costProcess() {
        String cost = cost_input.getText().toString().trim();
        String reson = reson_input.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        if (TextUtils.isEmpty(cost)) {
            Toast.makeText(this, "Please enter a cost", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(reson)) {
            Toast.makeText(this, "Please enter a reson", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please enter a date", Toast.LENGTH_SHORT).show();
            return;
        }

        userID=fAuth.getCurrentUser().getUid();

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
                bazarData.put("reson", reson);
                bazarData.put("cost", cost);
                bazarData.put("date", date);
                bazarData.put("user", userID);
                bazarData.put("type","extra");
                bazarData.put("mess", messName + messMonth);

                bazarRef.set(bazarData).addOnSuccessListener(aVoid -> {
                    db.collection("mess").document(messName + messMonth).get().addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            Long currentMessBazar = doc.getLong("cost");
                            if (currentMessBazar == null) currentMessBazar = 0L;
                            long updated = currentMessBazar + Long.parseLong(cost);
                            db.collection("mess").document(messName + messMonth).update("cost", updated).addOnSuccessListener(e1 -> {
                                Toast.makeText(this, "Extra cost added successfully", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(ExtraCostActivity.this, HomeActivity.class);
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
        Intent intent = new Intent(ExtraCostActivity.this, HomeActivity.class);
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
