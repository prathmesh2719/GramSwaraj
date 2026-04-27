package com.example.gramswaraj;

import static androidx.core.content.ContextCompat.startActivity;
import static com.google.common.reflect.Reflection.getPackageName;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ManageApplicationAdapter extends RecyclerView.Adapter<ManageApplicationAdapter.ViewHolder> {

    Cursor cursor;
    Context context;
    DBHelper dbHelper;
    String Logedusername;

    public ManageApplicationAdapter(String Logedusername,Cursor cursor, Context context) {
        this.Logedusername=Logedusername;
        this.cursor = cursor;
        this.context = context;
        this.dbHelper = new DBHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_manage_application, parent, false);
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

            holder.tvType.setText(type);
            holder.tvName.setText("अर्जदार: " + name);
            holder.tvDate.setText("तारीख: " + date);
            holder.tvStatus.setText(status);

            // स्टेटस नुसार रंग बदलणे
            // १. स्टेटस प्रमाणे टेक्स्ट आणि कलर्स सेट करणे


            if (status.equalsIgnoreCase("Approved")) {
                holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")); // हिरवा
                // Approved असेल तर बटण लपवा
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
            }
            else if (status.equalsIgnoreCase("Rejected")) {
                holder.tvStatus.setTextColor(Color.parseColor("#C62828")); // लाल
                // Rejected असेल तर बटण लपवा
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
            }
            else {
                holder.tvStatus.setTextColor(Color.parseColor("#E65100")); // Pending साठी नारिंगी
                // Pending असेल तरच बटण दाखवा
                holder.btnApprove.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.VISIBLE);
            }

            // १. Approve बटण क्लिक
            holder.btnApprove.setOnClickListener(v -> {
                updateStatusInDB(id, "Approved", holder);
                showStatusNotification("अर्ज मंजूर!", name + " यांचा " + type + " अर्ज मंजूर केला आहे.");
                if (type.equalsIgnoreCase("Caste Certificate")) {
                    String myPdfName = "Caste_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File casteCertificate = PdfGenerator.generateCastePDF(
                            context,
                                myPdfName,
                                "Prathamesh",
                                "Ravindra",
                                "Open",
                                "Maratha",
                                "Poip",
                                "Malvan",
                                "Sidhudurga"
                                // Bride Photo Path
                    );
                    saveToApprovedTable(id, name, type, myPdfName, Logedusername);
                    openPDF(casteCertificate);
                } else if (type.equalsIgnoreCase("Domicile Certificate")) {
                    String myPdfName = "Domicile_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File domicilecertificate =PdfGenerator.generateDomicilePDF(
                            context,
                            myPdfName,
                            "Prathmesh",
                            "19/05/2005",
                            "poip",
                            "malvan",
                            "sindhudurga"
                    );
                openPDF(domicilecertificate);
                } else if (type.equalsIgnoreCase("Marriage Certificate")) {
                    String myPdfName = "Marriage_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    String[] photos = getMarriagePhotos(id);
                    String husbandPhoto = photos[0];
                    String wifePhoto = photos[1];

                    // २. जर पाथ मध्ये "file:///" असेल तर ते काढून टाका (Bitmap ला फक्त शुद्ध पाथ लागतो)
                    if (husbandPhoto != null) husbandPhoto = husbandPhoto.replace("file://", "");
                    if (wifePhoto != null) wifePhoto = wifePhoto.replace("file://", "");
                    File marriageCertificate = PdfGenerator.generateMarriageCertificatePDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "19/05/2005",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            husbandPhoto,
                            wifePhoto
                    );

                    saveToApprovedTable(id, name, type, myPdfName, Logedusername);
                    openPDF(marriageCertificate);
                } else if (type.equalsIgnoreCase("Income Certificate")) {
                    String myPdfName = "Income_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File incomeCertificate = PdfGenerator.generateIncomeCertificatePDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc"
                    );
                    openPDF(incomeCertificate);
                } else if (type.equalsIgnoreCase("Non-Creamy Certificate")) {
                    String myPdfName = "Non-Creamy_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File NonCreamyLayercertificate=PdfGenerator.generateNonCreamyLayerPDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc"
                    );
                    openPDF(NonCreamyLayercertificate);
                } else if (type.equalsIgnoreCase("Death Certificate")) {
                    String myPdfName = "Death_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File DeathCertificate=PdfGenerator.generateDeathCertificatePDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc"
                    );
                    openPDF(DeathCertificate);
                } else if (type.equalsIgnoreCase("Resident Certificate")) {
                    String myPdfName = "Resident_" + id + "_" + System.currentTimeMillis() + ".pdf";
                File ResidentCertificate=PdfGenerator.generateResidentCertificatePDF(
                        context,
                        myPdfName,
                        "abc",
                        "abc",
                        "abc",
                        "abc",
                        "abc",
                        "abc"
                );
                openPDF(ResidentCertificate);
                } else if (type.equalsIgnoreCase("Small Family Certificate")) {
                    String myPdfName = "Small Family_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File SmallFamilyCertificate=PdfGenerator.generateSmallFamilyPDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc"
                    );
                openPDF(SmallFamilyCertificate);
                } else if (type.equalsIgnoreCase("Unemployment Certificate" )) {
                    String myPdfName = "Unemploymet_" + id + "_" + System.currentTimeMillis() + ".pdf";
                    File Unemployment=PdfGenerator.generateUnemploymentPDF(
                            context,
                            myPdfName,
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc",
                            "abc"
                    );
                    openPDF(Unemployment);
                }
            });

            // २. Reject बटण क्लिक
            holder.btnReject.setOnClickListener(v -> {
               // updateStatusInDB(id, "Rejected", holder);
                //(id, name, type, myPdfName, Logedusername);

                    // १. डायलॉगचा बिल्डर तयार करा
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);

                    // २. तुझा नवीन XML लेआउट इन्फ्लेट (Inflate) करा
                    View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_reject_reason, null); // तुझ्या फाईलचे नाव इथे टाक
                    builder.setView(dialogView);

                    // ३. लेआउटमधील EditText शोधा
                    EditText etReason = dialogView.findViewById(R.id.etRejectReason);

                    builder.setPositiveButton("Reject", (dialog, which) -> {
                        String reason = etReason.getText().toString().trim();

                        if (!reason.isEmpty()) {
                            // ४. डेटाबेसमध्ये अपडेट करा (Status 'Rejected' आणि आलेले 'Reason')
                            RejectRequest(id, name, type, Logedusername, reason);
                            showStatusNotification("अर्ज नाकारला!", name + " यांचा अर्ज नाकारला आहे. कारण: " + reason);
                        } else {
                            Toast.makeText(context, "कृपया कारण लिहा!", Toast.LENGTH_SHORT).show();
                        }
                    });

                    builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

                    // ५. डायलॉग दाखवा
                    AlertDialog dialog = builder.create();
                    dialog.show();


            });

            // ३. View Documents बटण क्लिक
            holder.btnDocs.setOnClickListener(v -> {
                BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
                View sheetView = LayoutInflater.from(context).inflate(R.layout.dialog_view_docs_list, null);
                bottomSheetDialog.setContentView(sheetView);

                RecyclerView rvDocs = sheetView.findViewById(R.id.rvDocsList);
                rvDocs.setLayoutManager(new LinearLayoutManager(context));

                List<DocumentModel> docList = new ArrayList<>();
                SQLiteDatabase db = dbHelper.getReadableDatabase();

                Cursor c = db.rawQuery("SELECT doc_name, file_path FROM documents WHERE app_ref_id = ?", new String[]{id});

                if (c != null && c.moveToFirst()) {
                    do {
                        docList.add(new DocumentModel(c.getString(0), c.getString(1)));
                    } while (c.moveToNext());
                    c.close();
                }

                DocViewAdapter docAdapter = new DocViewAdapter(docList, context);
                rvDocs.setAdapter(docAdapter);
                bottomSheetDialog.show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return (cursor == null) ? 0 : cursor.getCount();
    }

    // स्टेटस अपडेट करण्यासाठी कॉमन मेथड
    private void updateStatusInDB(String id, String newStatus, ViewHolder holder) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);

        // 'id' ऐवजी जो तुझ्या डेटाबेसमध्ये प्रायमरी की कॉलम आहे तो वापरा (उदा. 'id' किंवा 'certificate_id')
        int result = db.update("certificates", values, "id = ?", new String[]{id});

        if (result > 0) {
            Toast.makeText(context, "स्टेटस बदलला: " + newStatus, Toast.LENGTH_SHORT).show();
            holder.tvStatus.setText(newStatus);

            // रंग बदलणे
            if (newStatus.equals("Approved")) {
                holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            } else {
                holder.tvStatus.setTextColor(Color.parseColor("#C62828"));
            }
        } else {
            Toast.makeText(context, "Error: अपडेट झाले नाही", Toast.LENGTH_SHORT).show();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvName, tvDate, tvStatus;
        Button btnDocs, btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.rowCertType);
            tvName = itemView.findViewById(R.id.rowApplicantName);
            tvDate = itemView.findViewById(R.id.rowDate);
            tvStatus = itemView.findViewById(R.id.rowStatus);
            btnDocs = itemView.findViewById(R.id.btnViewDocs);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject); // Reject बटण इथे ॲड केले आहे
        }
    }
    private void openPDF(File file) {
        // मॅनिफेस्टमध्ये जे नाव आहे (com.example.gramswaraj.fileprovider) तेच इथे वापरा
        Uri path = FileProvider.getUriForFile(
                context,
                "com.example.gramswaraj.fileprovider", // हा बदल केला आहे
                file
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(path, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "No PDF Viewer found!", Toast.LENGTH_SHORT).show();
        }
    }
    private void saveToApprovedTable(String appId, String name, String type, String fileName, String providerName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        String currentDate = sdf.format(new java.util.Date());

        values.put("app_id", appId);
        values.put("applicant_name", name);
        values.put("certificate_type", type);
        values.put("pdf_path", fileName);
        values.put("approved_by", providerName); // उदा. "Sarpanch" किंवा "Gramsevak"
        values.put("approval_date", currentDate);
        values.put( "rejection_reason","Approve");
        db.insert("approvedCertificates", null, values);
    }
    private void RejectRequest(String appId, String name, String type, String providerName, String reason) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        // १. 'certificates' टेबलमध्ये स्टेटस आणि कारण अपडेट करा
        values.put("status", "Rejected");
        values.put("rejection_reason", reason); // इथे आता खरं कारण जाईल

        db.update("certificates", values, "id = ?", new String[]{appId});

        // २. जर तुला नाकारलेल्या अर्जांचा रेकॉर्ड वेगळ्या टेबलमध्ये हवा असेल तर खालील INSERT राहू दे
        ContentValues approvedValues = new ContentValues();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        String currentDate = sdf.format(new java.util.Date());

        approvedValues.put("app_id", appId);
        approvedValues.put("applicant_name", name);
        approvedValues.put("certificate_type", type);
        approvedValues.put("pdf_path", "Rejected");
        approvedValues.put("approved_by", providerName);
        approvedValues.put("approval_date", currentDate);
        approvedValues.put("rejection_reason", reason);

        db.insert("approvedCertificates", null, approvedValues);
    }
    private String[] getMarriagePhotos(String appId) {
        String[] photoPaths = new String[2]; // [0] Husband, [1] Wife
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query: ya application ID che sagle documents dya
        Cursor cursor = db.rawQuery("SELECT doc_name, file_path FROM documents WHERE app_ref_id = ?", new String[]{appId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                // Index 0 mhanje 'doc_name' column
                String name = cursor.getString(0);
                // Index 1 mhanje 'file_path' column
                String path = cursor.getString(1);

                if (name.equalsIgnoreCase("Groom photo")) {
                    photoPaths[0] = path; // Groom cha path set kela
                } else if (name.equalsIgnoreCase("Bride photo")) {
                    photoPaths[1] = path; // Bride cha path set kela
                }
            }
            cursor.close();
        }
        return photoPaths;
    }
    private void showStatusNotification(String title, String message) {
        Log.d("NOTIFICATION_CHECK", "Notification Triggered: " + title + " - " + message);
        String channelId = "app_status_channel";
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // १. चॅनेल तयार करणे (Oreo आणि वरीलसाठी)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId, "Application Updates",
                    android.app.NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // २. नोटिफिकेशन बिल्ड करा
        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // इथे तुझा ॲप आयकॉन देऊ शकतोस
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // ३. नोटिफिकेशन दाखवा
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

}