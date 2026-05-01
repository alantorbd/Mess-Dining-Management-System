package com.example.messdining;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ShowBazarViewActivity extends AppCompatActivity {
    RecyclerView recycler_bazar;
    ArrayList<AssignBazarModel> bazarModels = new ArrayList<>();
    String userID, messMonth, mess,role;
    FirebaseAuth fAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_show_bazar_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        recycler_bazar = findViewById(R.id.recycler_bazar);
        recycler_bazar.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();
        Intent intentdata=getIntent();
        mess=intentdata.getStringExtra("mess");
        role=intentdata.getStringExtra("role");
        setMenuBar();

        ImageView back_button_img = findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(v -> {
            Intent intent = new Intent(ShowBazarViewActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
            startActivity(intent);
            finish();
        });

        db.collection("bazar_assign").whereEqualTo("mess", mess).get().addOnSuccessListener(querySnapshot -> {
            for (int i = 0; i < querySnapshot.size(); i++) {
                String date = querySnapshot.getDocuments().get(i).getString("date");
                String name = querySnapshot.getDocuments().get(i).getString("name");
                bazarModels.add(new AssignBazarModel(date, name));
            }
            RecyclerAssignBazarAdapter adapter = new RecyclerAssignBazarAdapter(this, bazarModels);
            recycler_bazar.setAdapter(adapter);
        });




    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ShowBazarViewActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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