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

public class ViewDepositActivity extends AppCompatActivity {
    RecyclerView recycler_bazar;
    ArrayList<BazarModel> bazarModels = new ArrayList<>();
    String userID, messMonth, messName,role;
    FirebaseAuth fAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_deposit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intentdata = getIntent();
        role = intentdata.getStringExtra("role");
        setMenuBar();
        ImageView back_button_img = findViewById(R.id.back_button_img);
        back_button_img.setOnClickListener(v -> {
            Intent intent = new Intent(ViewDepositActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
            startActivity(intent);
            finish();
        });

        recycler_bazar = findViewById(R.id.recycler_bazar);
        recycler_bazar.setLayoutManager(new LinearLayoutManager(this));

        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userID = fAuth.getCurrentUser().getUid();

        db.collection("users").document(userID).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                messMonth = snapshot.getString("month");
                messName = snapshot.getString("mess");

                String combinedKey = messName + messMonth;

                db.collection("deposit").whereEqualTo("mess", combinedKey).get().addOnSuccessListener(querySnapshot -> {
                    for (int i = 0; i < querySnapshot.size(); i++) {
                        String date = querySnapshot.getDocuments().get(i).getString("date");
                        String username = querySnapshot.getDocuments().get(i).getString("username");
                        String amount = String.valueOf(querySnapshot.getDocuments().get(i).get("cost"));
                        bazarModels.add(new BazarModel(date, username != null ? username : "", amount));
                    }

                    RecyclerBazarAdabter adapter = new RecyclerBazarAdabter(this, bazarModels);
                    recycler_bazar.setAdapter(adapter);
                });
            }
        });
    }
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ViewDepositActivity.this, (role.equals("manager")) ? HomeActivity.class:UserHomeActivity.class);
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