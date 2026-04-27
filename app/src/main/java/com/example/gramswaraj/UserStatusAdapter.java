package com.example.gramswaraj;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;

public class UserStatusAdapter extends RecyclerView.Adapter<UserStatusAdapter.ViewHolder> {

    Cursor cursor;
    Context context;
    DBHelper dbHelper; // डेटाबेससाठी

    public UserStatusAdapter(Cursor cursor, Context context) {
        this.cursor = cursor;
        this.context = context;
        this.dbHelper = new DBHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_my_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor.moveToPosition(position)) {

            final String id = cursor.getString(0);
            String type = cursor.getString(1);
            String name = cursor.getString(2);
            String date = cursor.getString(3);
            String status = cursor.getString(4);
            String reason = cursor.getString(5); // रिझन इंडेक्स ५ वर आहे

            holder.tvType.setText(type);
            holder.tvName.setText("अर्जदार: " + name);
            holder.tvDate.setText("तारीख: " + date);
            holder.tvStatus.setText(status);
            holder.uRowStatus.setText(status);

            // १. स्टेटसप्रमाणे रंग, बटन आणि रिझनची Visibility सेट करणे
            if (status.equalsIgnoreCase("Approved")) {
                holder.uRowStatus.setBackgroundColor(Color.parseColor("#2E7D32")); // हिरवा
                holder.btnOpenCert.setVisibility(View.VISIBLE); // सर्टिफिकेट दाखवा
                holder.tvRejectReasonDisplay.setVisibility(View.GONE); // रिझन लपवा
            }
            else if (status.equalsIgnoreCase("Rejected")) {
                holder.uRowStatus.setBackgroundColor(Color.parseColor("#C62828")); // लाल
                holder.btnOpenCert.setVisibility(View.GONE); // सर्टिफिकेट लपवा

                // रिझन दाखवा
                holder.tvRejectReasonDisplay.setVisibility(View.VISIBLE);
                if (reason != null && !reason.isEmpty() && !reason.equalsIgnoreCase("Approve")) {
                    holder.tvRejectReasonDisplay.setText("नाकारण्याचे कारण: " + reason);
                } else {
                    holder.tvRejectReasonDisplay.setText("नाकारण्याचे कारण: कागदपत्रे अपूर्ण किंवा अस्पष्ट आहेत.");
                }
            }
            else { // Pending साठी
                holder.uRowStatus.setBackgroundColor(Color.parseColor("#E65100")); // नारिंगी
                holder.btnOpenCert.setVisibility(View.GONE);
                holder.tvRejectReasonDisplay.setVisibility(View.GONE);
            }

            // २. बटन क्लिक केल्यावर PDF ओपन करणे
            holder.btnOpenCert.setOnClickListener(v -> {
                String pdfFileName = getPdfNameFromDB(id);
                if (pdfFileName != null) {
                    File file = new File(context.getExternalFilesDir(null), pdfFileName);
                    if (file.exists()) {
                        openPDF(file);
                    } else {
                        Toast.makeText(context, "सर्टिफिकेट फाईल सापडली नाही!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "सर्टिफिकेट डेटाबेसमध्ये नोंदवलेले नाही!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // ३. नवीन टेबलमधून PDF चं नाव मिळवण्यासाठी मेथड
    private String getPdfNameFromDB(String appId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT pdf_path FROM approvedCertificates WHERE app_id = ?", new String[]{appId});
        String fileName = null;
        if (c != null && c.moveToFirst()) {
            fileName = c.getString(0);
            c.close();
        }
        return fileName;
    }

    // ४. PDF ओपन करण्यासाठी मेथड
    private void openPDF(File file) {
        if (!file.exists()) {
            Toast.makeText(context, "फाईल सापडली नाही!", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri path = FileProvider.getUriForFile(context, "com.example.gramswaraj.fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(path, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "PDF Viewer सापडला नाही!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return (cursor == null) ? 0 : cursor.getCount();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvName, tvDate, tvStatus,uRowStatus, tvRejectReasonDisplay;
        Button btnOpenCert; // बटन ॲड केले

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.uRowCertType);
            tvName = itemView.findViewById(R.id.uRowName);
            tvDate = itemView.findViewById(R.id.uRowDate);
            tvStatus = itemView.findViewById(R.id.uRowStatus);
            uRowStatus = itemView.findViewById(R.id.uRowStatus);
            tvRejectReasonDisplay = itemView.findViewById(R.id.tvRejectReasonDisplay);
            btnOpenCert = itemView.findViewById(R.id.btnOpenCert); // XML मधील नवीन ID
        }
    }
}