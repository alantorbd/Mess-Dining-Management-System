package com.example.messdining;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RecyclerProfileAdapter extends RecyclerView.Adapter<RecyclerProfileAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<ProfileModel> profileDataList;

    public RecyclerProfileAdapter(Context context, ArrayList<ProfileModel> profileDataList) {
        this.context = context;
        this.profileDataList = profileDataList;
    }

    @NonNull
    @Override
    public RecyclerProfileAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.profile_layout_module, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerProfileAdapter.ViewHolder holder, int position) {
        holder.txtname.setText(profileDataList.get(position).name);
        holder.txtrole.setText(profileDataList.get(position).role);
        holder.txtphone.setText(profileDataList.get(position).phone);
        holder.txtemail.setText(profileDataList.get(position).email);
        holder.txtdeposit.setText(profileDataList.get(position).deposit);
        holder.txtmeal.setText(profileDataList.get(position).meal);
        holder.txtbalance.setText(profileDataList.get(position).balance);
        holder.txtusername.setText(profileDataList.get(position).username);

        // Example: holder.profileNameTextView.setText(currentProfile);
    }

    @Override
    public int getItemCount() {
        return profileDataList != null ? profileDataList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Example: TextView profileNameTextView;
        TextView txtname,txtrole,txtphone,txtemail,txtdeposit,txtmeal,txtbalance,txtusername;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtname = itemView.findViewById(R.id.profile_name_txt);
            txtrole = itemView.findViewById(R.id.profile_role_txt);
            txtphone = itemView.findViewById(R.id.profile_phone_txt);
            txtemail = itemView.findViewById(R.id.profile_email_txt);
            txtdeposit = itemView.findViewById(R.id.profile_deposit_txt);
            txtmeal = itemView.findViewById(R.id.profile_meal_txt);
            txtbalance = itemView.findViewById(R.id.profile_balance_txt);
            txtusername = itemView.findViewById(R.id.profile_username_txt);

        }
    }
}