package com.example.messdining;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class ViewTodayMeal extends AppCompatActivity {

    TextView breakfast_txt,lunch_txt,dinner_txt;
    FirebaseFirestore db;
    String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_today_meal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intentdata=getIntent();
        role=intentdata.getStringExtra("role");
        setMenuBar();
        ImageView back_button_img=findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ViewTodayMeal.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        breakfast_txt=findViewById(R.id.breakfast_txt);
        lunch_txt=findViewById(R.id.lunch_txt);
        dinner_txt=findViewById(R.id.dinner_txt);
        db=FirebaseFirestore.getInstance();

        updateMeal();




    }

    private void updateMeal() {


        db.collection("asign_meal").document("info").get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String breakfast = documentSnapshot.getString("breakfast");
                String lunch = documentSnapshot.getString("lunch");
                String dinner = documentSnapshot.getString("dinner");
                breakfast_txt.setText(breakfast);
                lunch_txt.setText(lunch);
                dinner_txt.setText(dinner);
            }
        });
        }

    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ViewTodayMeal.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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