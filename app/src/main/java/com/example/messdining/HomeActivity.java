package com.example.messdining;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageView drawBtn;
    private FirebaseAuth fAuth;
    private FirebaseFirestore db;
    private TextView user_name_txt, user_username_txt, user_email_txt, mess_name_txt, mess_month_txt;
    private String userID, messName, messMonth, to_day,role;
    float mealrate;

    private long mdeposit = 0, mmeal = 0, mcost = 0, udeposit = 0, umeal = 0, ubreakfast = 0, ulunch = 0, udinner = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        userID = fAuth.getCurrentUser().getUid();

        // Cards
        setNavDrawer();
        setMenuBar();
        setupCardNavigation();

        // Drawer setup
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        drawBtn = findViewById(R.id.draw_btn);

        if (drawBtn != null) {
            drawBtn.setOnClickListener(v -> {
                if (!drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
            });
        }

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupCardNavigation() {
        findViewById(R.id.add_meal_card).setOnClickListener(v -> goToActivity(TodayMealAssignActivity.class));
        findViewById(R.id.show_bazar_date).setOnClickListener(v -> goToActivity(ShowBazarViewActivity.class));
        findViewById(R.id.add_deposit_card).setOnClickListener(v -> goToActivity(AddDepositActivity.class));
        findViewById(R.id.bazar_list_card).setOnClickListener(v -> goToActivity(ShowBazarActivity.class));
        findViewById(R.id.add_bazar_money_card).setOnClickListener(v -> goToActivity(AddBazarMoneyActivity.class));
        findViewById(R.id.assign_bazar_card).setOnClickListener(v -> goToActivity(BazarAssignActivity.class) );
        findViewById(R.id.extra_cost_card).setOnClickListener(v -> goToActivity(ExtraCostActivity.class));
        findViewById(R.id.meal_onoff_card).setOnClickListener(v -> goToActivity(MealOnOffActivity.class));
        findViewById(R.id.botom_nav_add_member).setOnClickListener(v -> goToActivity(MealOnOffActivity.class));
        findViewById(R.id.botom_nav_meal).setOnClickListener(v -> goToActivity(ViewTodayMeal.class));
        findViewById(R.id.botm_nav_bazar).setOnClickListener(v -> goToActivity(ShowBazarViewActivity.class));
        findViewById(R.id.botom_nav_member).setOnClickListener(v -> goToActivity(ViewProfileActivity.class));
        findViewById(R.id.botom_nav_home).setOnClickListener(v -> {
            return;
        });
        findViewById(R.id.today_meal_card).setOnClickListener(v -> goToActivity(ViewTodayMeal.class));
        findViewById(R.id.view_member_card).setOnClickListener(v ->goToActivity( ViewProfileActivity.class));
        findViewById(R.id.view_deposit_card).setOnClickListener(v -> goToActivity(ViewDepositActivity.class));
    }

    private void setAllFieldStarted() {
        TextView mess_deposit = findViewById(R.id.mess_deposit);
        TextView mess_cost = findViewById(R.id.mess_cost);
        TextView mess_balance = findViewById(R.id.mess_balance);
        TextView mess_meal = findViewById(R.id.mess_meal);
        TextView mess_mealrate = findViewById(R.id.mess_mealrate);
        TextView user_deposit = findViewById(R.id.user_deposit);
        TextView user_balance = findViewById(R.id.user_balance);
        TextView user_meal = findViewById(R.id.user_meal);
        TextView breakfast_status = findViewById(R.id.breakfast_status);
        TextView lunch_status = findViewById(R.id.lunch_status);
        TextView dinner_status = findViewById(R.id.dinner_status);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
            to_day = today.format(formatter);
        }

        db.collection("users").document(userID).get().addOnSuccessListener(snap -> {
            if (snap.exists()) {
                udeposit = snap.getLong("deposit") != null ? snap.getLong("deposit") : 0;
                umeal = snap.getLong("meal") != null ? snap.getLong("meal") : 0;
                messName = snap.getString("mess");
                messMonth = snap.getString("month");
                role = snap.getString("role");

                db.collection("mess").document(messName + messMonth).get().addOnSuccessListener(snap2 -> {
                    if (snap2.exists()) {
                        mdeposit = snap2.getLong("amount") != null ? snap2.getLong("amount") : 0;
                        mcost = snap2.getLong("cost") != null ? snap2.getLong("cost") : 0;
                        mmeal = snap2.getLong("meal") != null ? snap2.getLong("meal") : 0;

                        mess_deposit.setText(String.valueOf(mdeposit));
                        mess_cost.setText(String.valueOf(mcost));
                        mess_balance.setText(String.valueOf(mdeposit - mcost));
                        mess_meal.setText(String.valueOf(mmeal));

                        user_deposit.setText(String.valueOf(udeposit));

                        user_meal.setText(String.valueOf(umeal));
                        if (mmeal > 0) {
                            float mealRate = (float) mcost / mmeal;
                            mealrate=mealRate;
                            mess_mealrate.setText(String.format("%.2f", mealRate));
                            float userBalance = udeposit - (umeal * mealRate);
                            user_balance.setText(String.format("%.2f", userBalance));
                        } else {
                            mess_mealrate.setText("0.00");
                            user_balance.setText(String.format("%.2f", (float) udeposit));
                        }

                    }
                });

                String sanitizedDate = to_day.replace("/", "");
                String mealDocId = userID + "_" + sanitizedDate;

                db.collection("meal_status").document(mealDocId).get().addOnSuccessListener(snap3 -> {
                    if (snap3.exists()) {
                        ubreakfast = snap3.getLong("breakfast") != null ? snap3.getLong("breakfast") : 0;
                        ulunch = snap3.getLong("lunch") != null ? snap3.getLong("lunch") : 0;
                        udinner = snap3.getLong("dinner") != null ? snap3.getLong("dinner") : 0;
                    } else {
                        ubreakfast = ulunch = udinner = 0;
                    }

                    breakfast_status.setText(ubreakfast == 1 ? "On" : "Off");
                    lunch_status.setText(ulunch == 1 ? "On" : "Off");
                    dinner_status.setText(udinner == 1 ? "On" : "Off");
                });
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show());
    }

    private void setMenuBar() {
        mess_name_txt = findViewById(R.id.mess_name_txt);
        mess_month_txt = findViewById(R.id.mess_month_txt);

        db.collection("users").document(userID).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                messName = snapshot.getString("mess");
                messMonth = snapshot.getString("month");
                mess_name_txt.setText(messName);
                mess_month_txt.setText(messMonth.toUpperCase() + " 2025");

                // Now that mess info is ready, start data fetch
                setAllFieldStarted();
            }
        });
    }

    private void setNavDrawer() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        View headerView = navigationView.getHeaderView(0);

        TextView userNameTxt = headerView.findViewById(R.id.user_name_txt);
        TextView userUsernameTxt = headerView.findViewById(R.id.user_username_txt);
        TextView userEmailTxt = headerView.findViewById(R.id.user_email_txt);

        db.collection("users").document(userID).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String name = documentSnapshot.getString("name");
                String username = documentSnapshot.getString("username");
                String email = documentSnapshot.getString("email");

                userNameTxt.setText(name);
                userUsernameTxt.setText("@" + username);
                userEmailTxt.setText(email);
            } else {
                userNameTxt.setText("User Not Found");
                userEmailTxt.setText("Please complete your profile.");
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Failed to load user data.", Toast.LENGTH_SHORT).show());
    }

    private void goToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(HomeActivity.this, targetActivity);
        intent.putExtra("mess",messName+messMonth);
        intent.putExtra("messName",messName);
        intent.putExtra("messMonth",messMonth);
        intent.putExtra("mealrate",mealrate);
        intent.putExtra("role",role);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_sign_out) {
            if (fAuth.getCurrentUser() != null) {
                fAuth.signOut();
                goToActivity(welcomeActivity.class);
                Toast.makeText(this, "Sign Out Successfully.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Sign Out Failed.", Toast.LENGTH_SHORT).show();
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
