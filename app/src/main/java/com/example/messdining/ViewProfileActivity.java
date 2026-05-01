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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ViewProfileActivity extends AppCompatActivity {
    RecyclerView recycler_profile;
    ArrayList<ProfileModel> profileModels = new ArrayList<>();
    FirebaseAuth fAuth;
    FirebaseFirestore db;
    String messName,role;
    float mealRate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_profile);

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
            Intent intent = new Intent(ViewProfileActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
            startActivity(intent);
            finish();
        });

        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        recycler_profile = findViewById(R.id.recycler_profile);
        recycler_profile.setLayoutManager(new LinearLayoutManager(this));

        String userID = fAuth.getCurrentUser().getUid();

        Intent intent = getIntent();
        mealRate = intent.getFloatExtra("mealrate", 0.0f);

        db.collection("users").document(userID).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                messName = snapshot.getString("mess");

                // Now run the second query only after messName is retrieved
                db.collection("users").whereEqualTo("mess", messName).get()
                        .addOnSuccessListener(queryDocumentSnapshots -> {
                            for (int i = 0; i < queryDocumentSnapshots.size(); i++) {
                                String name = queryDocumentSnapshots.getDocuments().get(i).getString("name");
                                String phone = queryDocumentSnapshots.getDocuments().get(i).getString("mobile");
                                String email = queryDocumentSnapshots.getDocuments().get(i).getString("email");
                                String role = queryDocumentSnapshots.getDocuments().get(i).getString("role");
                                long deposit = queryDocumentSnapshots.getDocuments().get(i).getLong("deposit");
                                long meal = queryDocumentSnapshots.getDocuments().get(i).getLong("meal");
                                String username = queryDocumentSnapshots.getDocuments().get(i).getString("username");

                                profileModels.add(new ProfileModel(name, role, phone, email,deposit,meal,(float) (deposit-(meal*mealRate)),username));
                            }

                            // Now update the adapter AFTER data is loaded
                            RecyclerProfileAdapter adapter = new RecyclerProfileAdapter(ViewProfileActivity.this, profileModels);
                            recycler_profile.setAdapter(adapter);
                        });
            }
        });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ViewProfileActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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
