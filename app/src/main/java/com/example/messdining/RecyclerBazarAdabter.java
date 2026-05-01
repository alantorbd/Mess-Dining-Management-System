package com.example.messdining;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecyclerBazarAdabter extends RecyclerView.Adapter<RecyclerBazarAdabter.ViewHolder> {

    private final ArrayList<BazarModel> bazarModels;
    private final Context context;

    public RecyclerBazarAdabter(Context context, ArrayList<BazarModel> bazarModels) {
        this.context = context;
        this.bazarModels = bazarModels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.bazar_layout_module, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BazarModel model = bazarModels.get(position);
        holder.date.setText(model.date);
        holder.type.setText(model.type);
        holder.amount.setText(model.amount);
    }

    @Override
    public int getItemCount() {
        return bazarModels != null ? bazarModels.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView date, type, amount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.date_txt);
            type = itemView.findViewById(R.id.type_txt);
            amount = itemView.findViewById(R.id.amount_txt);
        }
    }
}
