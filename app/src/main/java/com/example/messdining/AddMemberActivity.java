package com.example.messdining;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddMemberActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_member);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ImageView back_button_img=findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(AddMemberActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        CardView botom_nav_add_member=findViewById(R.id.botom_nav_add_member);
        CardView botom_nav_home=findViewById(R.id.botom_nav_home);
        CardView botom_nav_meal=findViewById(R.id.botom_nav_meal);
        CardView botm_nav_bazar=findViewById(R.id.botm_nav_bazar);
        CardView botom_nav_member=findViewById(R.id.botom_nav_member);

        botom_nav_add_member.setOnClickListener(v ->{
            Intent intent= new Intent(AddMemberActivity.this, AddMemberActivity.class);
            startActivity(intent);
            finish();
        });

        botom_nav_home.setOnClickListener(v ->{
            Intent intent= new Intent(AddMemberActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });
    }
}