package com.example.gramswaraj;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.telephony.SmsManager;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    private Context context;
    private String[] name, service, date, time, notes, phone, status;
    private int[] id;
    private OnActionCompleteListener listener;

    public interface OnActionCompleteListener {
        void onActionDone();
    }

    public AppointmentAdapter(Context context, int[] id, String[] name, String[] service, String[] date, String[] time, String[] notes, String[] phone, String[] status, OnActionCompleteListener listener) {
        this.context = context;
        this.id = id;
        this.name = name;
        this.service = service;
        this.date = date;
        this.time = time;
        this.notes = notes;
        this.phone = phone;
        this.status = status;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvName.setText(name[position]);
        holder.tvService.setText("Service: " + service[position]);
        holder.tvDate.setText("Date: " + date[position]);
        holder.tvTime.setText("Time: " + time[position]);
        holder.tvNote.setText("Note: " + notes[position]);

        DBHelper db = new DBHelper(context);

        // Status pramane buttons hide/show karne (Crash prevent logic)
        String currentStatus = status[position];

        if (currentStatus.equalsIgnoreCase("Approved")) {
            if (holder.btnApprove != null) holder.btnApprove.setVisibility(View.GONE);
            if (holder.btnReject != null) holder.btnReject.setVisibility(View.GONE);
            if (holder.tvStatus != null) {
                holder.tvStatus.setVisibility(View.VISIBLE);
                holder.tvStatus.setText("Approved");
            }
        } else if (currentStatus.equalsIgnoreCase("Rejected")) {
            if (holder.btnApprove != null) holder.btnApprove.setVisibility(View.GONE);
            if (holder.btnReject != null) holder.btnReject.setVisibility(View.GONE);
            if (holder.tvStatus != null) {
                holder.tvStatus.setVisibility(View.VISIBLE);
                holder.tvStatus.setText("Rejected");
            }
        } else {
            if (holder.btnApprove != null) holder.btnApprove.setVisibility(View.VISIBLE);
            if (holder.btnReject != null) holder.btnReject.setVisibility(View.VISIBLE);
            if (holder.tvStatus != null) holder.tvStatus.setVisibility(View.GONE);
        }

        // --- APPROVE BUTTON ---
        if (holder.btnApprove != null) {
            holder.btnApprove.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Approve")
                        .setMessage("Are you sure?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            if (db.updateAppointmentStatus(id[position], "Approved")) {
                                sendApprovalSMS(phone[position], service[position], date[position]);
                                setSmartReminder(service[position], date[position], time[position]);
                                Toast.makeText(context, "Approved!", Toast.LENGTH_SHORT).show();
                                listener.onActionDone();
                            }
                        }).setNegativeButton("No", null).show();
            });
        }

        // --- REJECT BUTTON ---
        if (holder.btnReject != null) {
            holder.btnReject.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Reject")
                        .setMessage("Are you sure?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            if (db.updateAppointmentStatus(id[position], "Rejected")) {
                                Toast.makeText(context, "Rejected!", Toast.LENGTH_SHORT).show();
                                listener.onActionDone();
                            }
                        }).setNegativeButton("No", null).show();
            });
        }
    }

    @Override
    public int getItemCount() { return name.length; }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvService, tvDate, tvTime, tvNote, tvStatus;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCitizenName);
            tvService = itemView.findViewById(R.id.tvService);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge); // XML madhe aslyachi khatri kara
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }

    // --- SMS LOGIC ---
    private void sendApprovalSMS(String mobile, String service, String date) {
        try {
            if (mobile != null && !mobile.isEmpty()) {
                SmsManager smsManager = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ? context.getSystemService(SmsManager.class) : SmsManager.getDefault();
                smsManager.sendTextMessage(mobile, null, "Gram Swaraj: Your " + service + " appointment on " + date + " is Approved.", null, null);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- REMINDER LOGIC ---
    private void setSmartReminder(String serviceName, String dateStr, String timeStr) {
        try {
            String startTime = timeStr.split("-")[0].trim();
            SimpleDateFormat sdf = new SimpleDateFormat("d-M-yyyy HH:mm", Locale.getDefault());
            Date appointmentDate = sdf.parse(dateStr.trim() + " " + startTime);

            if (appointmentDate != null) {
                scheduleNotificationWork(serviceName, "Appointment Approved!", 5);
                long diff = (appointmentDate.getTime() - System.currentTimeMillis() - 86400000) / 1000;
                scheduleNotificationWork(serviceName, "Udya tumchi appointment aahe!", (diff <= 0) ? 30 : diff);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void scheduleNotificationWork(String title, String msg, long delay) {
        Data data = new Data.Builder().putString("serviceName", title).putString("msg", msg).build();
        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.SECONDS).setInputData(data).build();
        WorkManager.getInstance(context).enqueue(workRequest);
    }
}