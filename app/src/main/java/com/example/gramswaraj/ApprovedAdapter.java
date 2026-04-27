package com.example.gramswaraj;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class  ApprovedAdapter extends RecyclerView.Adapter< ApprovedAdapter.ViewHolder> {

    Context context;
    String[] name, service, date, time, notes;

    // Constructor: Yat ID chi garaj nahi karan aapan ithe kahi update karnar nahiye
    public  ApprovedAdapter(Context context, String[] name, String[] service, String[] date, String[] time, String[] notes) {
        this.context = context;
        this.name = name;
        this.service = service;
        this.date = date;
        this.time = time;
        this.notes = notes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Tuze bin-buttons wala card layout ithe vapra
        View view = LayoutInflater.from(context).inflate(R.layout.recycleview_sp_appointment_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvName.setText(name[position]);
        holder.tvService.setText("Service: " + service[position]);
        holder.tvDate.setText("Date: " + date[position]);
        holder.tvTime.setText("Time: " + time[position]);
        holder.tvNote.setText("Note: " + notes[position]);
    }

    @Override
    public int getItemCount() {
        return name.length;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvService, tvDate, tvTime, tvNote;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Layout madhle IDs barobar match kara
            tvName = itemView.findViewById(R.id.tvCitizenName);
            tvService = itemView.findViewById(R.id.tvService);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvNote = itemView.findViewById(R.id.tvNote);
        }
    }
}

