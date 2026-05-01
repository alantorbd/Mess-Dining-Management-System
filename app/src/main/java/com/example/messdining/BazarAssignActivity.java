package com.example.messdining;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;

public class BazarAssignActivity extends AppCompatActivity {

    EditText editTextDate, person_name_input;
    Button buttonSubmit;
    FirebaseFirestore db;
    String messName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bazar_assign);

        // Apply system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setMenuBar();

        buttonSubmit = findViewById(R.id.buttonSubmit);
        ImageView back_button_img = findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(v -> {
            Intent intent = new Intent(BazarAssignActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        Intent intentdata = getIntent();
        messName = intentdata.getStringExtra("mess");

        person_name_input = findViewById(R.id.person_name_input);
        editTextDate = findViewById(R.id.editTextDate);
        db = FirebaseFirestore.getInstance();

        // Set Date Picker
        editTextDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    BazarAssignActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                        editTextDate.setText(selectedDate);
                    },
                    year, month, day
            );

            datePickerDialog.show();
        });

        buttonSubmit.setOnClickListener(v -> {
            onSubmitAction();
        });


    }

    private void onSubmitAction() {
        String personName = person_name_input.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();

        if (personName.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> data = new HashMap<>();
        data.put("name", personName);
        data.put("date", date);
        data.put("mess", messName);

        // Store in subcollection under each mess, using date as document ID
        db.collection("bazar_assign")
                .document()
                .set(data)
                .addOnSuccessListener(task -> {
                    Toast.makeText(this, "Assigned Successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(BazarAssignActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to assign: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(BazarAssignActivity.this, HomeActivity.class);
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
