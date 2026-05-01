package com.example.messdining;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class RecyclerAssignBazarAdapter extends RecyclerView.Adapter<RecyclerAssignBazarAdapter.ViewHolder> {

    private final ArrayList<AssignBazarModel> assignBazarModels;
    private final Context context;

    public RecyclerAssignBazarAdapter(Context context, ArrayList<AssignBazarModel> assignBazarModels) {
        this.context = context;
        this.assignBazarModels = assignBazarModels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.show_assign_bazar_module, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AssignBazarModel model = assignBazarModels.get(position);
        holder.date.setText(model.date);
        holder.name.setText(model.name);
    }

    @Override
    public int getItemCount() {
        return assignBazarModels != null ? assignBazarModels.size() : 0;
    }

    // ViewHolder class
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView date, name;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.date_txt);
            name = itemView.findViewById(R.id.name_txt);
        }
    }
}
