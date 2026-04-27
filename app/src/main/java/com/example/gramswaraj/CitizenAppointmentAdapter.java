package com.example.gramswaraj;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CitizenAppointmentAdapter extends RecyclerView.Adapter<CitizenAppointmentAdapter.ViewHolder> {

    Context context;
    String[] service, date, time, status;

    public CitizenAppointmentAdapter(Context context, String[] service, String[] date, String[] time, String[] status) {
        this.context = context;
        this.service = service;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Tumcha card layout yeth inflate kela aahe
        View view = LayoutInflater.from(context).inflate(R.layout.recycleview_my_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvService.setText(service[position]);
        holder.tvDate.setText(t("Date: ", "तारीख: ") + date[position]);
        holder.tvTime.setText(t("Slot: ", "वेळ: ") + time[position]);
        holder.tvStatus.setText(t("Status: ", "स्थिती: ") + status[position]);

        // Status pramane color logic
        if (status[position].equalsIgnoreCase("Approved")) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
        } else if (status[position].equalsIgnoreCase("Rejected")) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F44336")); // Red
        } else {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F39C12")); // Orange
        }
    }
    private String t(String en, String mr) {
        SharedPreferences prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    @Override
    public int getItemCount() {
        return service.length;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvService, tvDate, tvTime, tvStatus;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvService = itemView.findViewById(R.id.tvCitizenService);
            tvDate = itemView.findViewById(R.id.tvCitizenDate);
            tvTime = itemView.findViewById(R.id.tvCitizenTime);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge);
        }
    }
}