package com.example.gramswaraj;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;

public class NoticeListAdapter extends RecyclerView.Adapter<NoticeListAdapter.NoticeViewHolder> {

    Context context;
    ArrayList<String> Title;
    ArrayList<String> Path;

    NoticeListAdapter(Context context, ArrayList<String> Title, ArrayList<String> Path) {
        this.context = context;
        this.Title = Title;
        this.Path = Path;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.recyclerview_shownotices, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {

        holder.title.setText(Title.get(position));

        // -------- LONG CLICK DELETE --------
        // -------- LONG CLICK DELETE --------
//        holder.title.setOnLongClickListener(v -> {
//
//            int adapterPosition = holder.getAdapterPosition();
//            if (adapterPosition == RecyclerView.NO_POSITION) return true;
//
//            String noticeTitle = Title.get(adapterPosition);
//
//            new AlertDialog.Builder(context)
//                    .setTitle("Delete Notice")
//                    .setMessage("Do you want to delete this notice?")
//                    .setPositiveButton("Yes", (dialog, which) -> {
//
//                        DBHelper db = new DBHelper(context);
//                        db.deleteNotice(noticeTitle);
//
//                        Title.remove(adapterPosition);
//                        Path.remove(adapterPosition);
//
//                        notifyItemRemoved(adapterPosition);
//                        notifyItemRangeChanged(adapterPosition, getItemCount());
//
//                        Toast.makeText(context, "Notice deleted", Toast.LENGTH_SHORT).show();
//                    })
//                    .setNegativeButton("No", null)
//                    .show();
//
//            return true;
//        });


        // -------- CLICK OPEN PDF --------
        holder.title.setOnClickListener(view -> {

            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            String filePath = Path.get(adapterPosition);
            File file = new File(filePath);

            if (!file.exists()) {
                Toast.makeText(context, "File not found!", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri pdfUri = FileProvider.getUriForFile(
                    context,
                    "com.example.gramswaraj.fileprovider",
                    file
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return Title.size();
    }

    public static class NoticeViewHolder extends RecyclerView.ViewHolder {

        TextView title;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.rv_Filename);
        }
    }
}
