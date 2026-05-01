package com.example.messdining;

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

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class TodayMealAssignActivity extends AppCompatActivity {
    private EditText breakfast_input, lunch_input, dinner_input;
    private Button submit_button;
    private  String role;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_today_meal_assign);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intentdata= getIntent();
        role=intentdata.getStringExtra("role");
        setMenuBar();
        ImageView back_button_img=findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TodayMealAssignActivity.this, (role.equals("manager")) ? HomeActivity.class : UserHomeActivity.class);
                startActivity(intent);
            }
        });

        breakfast_input=findViewById(R.id.breakfast_input);
        lunch_input=findViewById(R.id.lunch_input);
        dinner_input=findViewById(R.id.dinner_input);
        submit_button=findViewById(R.id.submit_button);
        db= FirebaseFirestore.getInstance();

        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                updateMeal();

            }
        });



    }

    private void updateMeal() {
        String breakfast = breakfast_input.getText().toString().trim();
        String lunch = lunch_input.getText().toString().trim();
        String dinner = dinner_input.getText().toString().trim();
        Map<String, Object> meal = new HashMap<>();
        meal.put("breakfast", breakfast);
        meal.put("lunch", lunch);
        meal.put("dinner", dinner);
        DocumentReference mealRef = db.collection("asign_meal").document("info");
        mealRef.set(meal).addOnSuccessListener(task -> {
            Toast.makeText(this, "Meal updated successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(TodayMealAssignActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to update meal", Toast.LENGTH_SHORT).show();
        });








    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(TodayMealAssignActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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