package com.example.messdining;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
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

public class MealOnOffActivity extends AppCompatActivity {

    EditText editTextDate;
    CheckBox checkBoxBreakfast, checkBoxLunch, checkBoxDinner;
    Button buttonSubmit;
    FirebaseFirestore db;
    FirebaseAuth fAuth;
    String messName, messMonth,role;
    long total = 0;
    int day, month, year;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_meal_on_off);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intentdata= getIntent();
        role=intentdata.getStringExtra("role");
        setMenuBar();

        ImageView back_button_img = findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(v -> {
            Intent intent = new Intent(MealOnOffActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
            startActivity(intent);
            finish();
        });

        db = FirebaseFirestore.getInstance();
        fAuth = FirebaseAuth.getInstance();

        editTextDate = findViewById(R.id.editTextDate);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        checkBoxBreakfast = findViewById(R.id.checkBoxBreakfast);
        checkBoxLunch = findViewById(R.id.checkBoxLunch);
        checkBoxDinner = findViewById(R.id.checkBoxDinner);

        editTextDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            year = calendar.get(Calendar.YEAR);
            month = calendar.get(Calendar.MONTH);
            day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    MealOnOffActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        editTextDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });

        buttonSubmit.setOnClickListener(v -> inputProcess());


    }

    private void inputProcess() {
        String date = editTextDate.getText().toString().trim();
        boolean breakfast = checkBoxBreakfast.isChecked();
        boolean lunch = checkBoxLunch.isChecked();
        boolean dinner = checkBoxDinner.isChecked();

        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please enter a date", Toast.LENGTH_SHORT).show();
            return;
        }

        total = 0;
        if (breakfast) total++;
        if (lunch) total++;
        if (dinner) total++;

        String userID = fAuth.getCurrentUser().getUid();
        String sanitizedDate = date.replace("/", ""); // Fix: store as clean string
        String mealDocId = userID + "_" + sanitizedDate;

        DocumentReference userRef = db.collection("users").document(userID);
        DocumentReference mealRef = db.collection("meal_status").document(mealDocId);

        userRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                messName = documentSnapshot.getString("mess");
                messMonth = documentSnapshot.getString("month");

                mealRef.get().addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Toast.makeText(this, "You have already submitted meal for this date.", Toast.LENGTH_LONG).show();
                    } else {
                        Long currentMeal = documentSnapshot.getLong("meal");
                        if (currentMeal == null) currentMeal = 0L;
                        long updatedMeal = currentMeal + total;

                        Map<String, Object> userUpdates = new HashMap<>();
                        userUpdates.put("meal", updatedMeal);
                        userRef.update(userUpdates);

                        if (messName != null && messMonth != null) {
                            DocumentReference messRef = db.collection("mess").document(messName + messMonth);
                            messRef.get().addOnSuccessListener(messSnap -> {
                                if (messSnap.exists()) {
                                    Long currentMessMeal = messSnap.getLong("meal");
                                    if (currentMessMeal == null) currentMessMeal = 0L;
                                    long updatedMessMeal = currentMessMeal + total;

                                    Map<String, Object> messUpdates = new HashMap<>();
                                    messUpdates.put("meal", updatedMessMeal);
                                    messRef.update(messUpdates);
                                }
                            }).addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to update mess meal", Toast.LENGTH_SHORT).show();
                            });
                        }

                        Map<String, Object> mealData = new HashMap<>();
                        mealData.put("breakfast", breakfast ? 1 : 0);
                        mealData.put("lunch", lunch ? 1 : 0);
                        mealData.put("dinner", dinner ? 1 : 0);
                        mealData.put("user", userID);
                        mealData.put("mess", messName + messMonth);
                        mealData.put("date", date); // Original format

                        mealRef.set(mealData).addOnSuccessListener(e -> {
                            Toast.makeText(this, "Meal status updated successfully", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MealOnOffActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
                            startActivity(intent);
                            finish();
                        }).addOnFailureListener(e -> {
                            Toast.makeText(this, "Failed to update meal status", Toast.LENGTH_SHORT).show();
                        });
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Error checking meal status", Toast.LENGTH_SHORT).show();
                });
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to retrieve user data", Toast.LENGTH_SHORT).show();
        });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(MealOnOffActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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
