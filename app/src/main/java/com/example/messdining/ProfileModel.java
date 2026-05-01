package com.example.messdining;

import android.annotation.SuppressLint;

public class ProfileModel {
    String name;
    String role;
    String phone;
    String email;

    String deposit,meal, balance,username;
    @SuppressLint("DefaultLocale")
    public ProfileModel(String name, String role, String phone, String email, long deposit, long meal, float balance,String username) {
        this.name = name;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.balance=String.format("%.2f", balance);
        this.deposit=String.valueOf(deposit);
        this.meal=String.valueOf(meal);
        this.username=username;
    }
}
