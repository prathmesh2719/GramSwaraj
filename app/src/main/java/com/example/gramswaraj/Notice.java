package com.example.gramswaraj;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Notice extends Fragment {

    EditText txtFilename, letterInput;
    TextView tvNoticeTitle; // Title sathi
    DBHelper databaseHelper;
    String role = "unknown", username = "unknown", dist = "", tal = "", vill = "";
    private static final String TAG = "NoticeFragment";
    private AlertDialog loadingDialog;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notice, container, false);

        // 1. Views Initialize kara
        Button generateBtn = view.findViewById(R.id.generatePdfBtn);
        letterInput = view.findViewById(R.id.letterInput);
        txtFilename = view.findViewById(R.id.txtFileName);
        tvNoticeTitle = view.findViewById(R.id.tvNoticeTitle); // XML madhe ha ID asava
        databaseHelper = new DBHelper(requireContext());

        // 2. Language pramane UI badla (Title, Hints, Button)
        updateUI(generateBtn);

        // 3. Arguments bhetat aahet ka te check karne
        if (getArguments() != null) {
            role = getArguments().getString("userRole", "unknown");
            username = getArguments().getString("username", "unknown");

            if (!username.equals("unknown")) {
                Cursor cursor = databaseHelper.getUserLocation(username);
                if (cursor != null && cursor.moveToFirst()) {
                    dist = cursor.getString(0);
                    tal = cursor.getString(1);
                    vill = cursor.getString(2);
                    cursor.close();
                }
            }
        }

        // 4. Button Click Logic
        generateBtn.setOnClickListener(v -> {
            String text = letterInput.getText().toString().trim();
            String filename = txtFilename.getText().toString().trim();

            if (text.isEmpty() || filename.isEmpty()) {
                Toast.makeText(getContext(), t("Please fill all details", "कृपया संपूर्ण माहिती भरा"), Toast.LENGTH_SHORT).show();
                return;
            }

            if (role.equals("unknown")) {
                Toast.makeText(getContext(), t("User Role missing. Login again.", "युजर रोल सापडला नाही, पुन्हा लॉगिन करा."), Toast.LENGTH_LONG).show();
                return;
            }

            // Custom Loading dakhva
            showLoading(t("AI Lawyer checking notice...", "AI Lawyer नोटीसची तपासणी करत आहे..."));

            GeminiAIHandler.checkNoticeLegal(text, new GeminiAIHandler.AIResponseCallback() {
                @Override
                public void onResult(String response) {
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        hideLoading();
                        boolean isLegal = !response.trim().toUpperCase().contains("ILLEGAL");
                        showAIResultDialog(isLegal, text, filename);
                    });
                }
                @Override
                public void onError(Throwable t) {
                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        hideLoading();
                        Toast.makeText(getContext(), "AI Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        return view;
    }

    // --- Localization Logic ---
    private void updateUI(Button btn) {
        // Title Marathi karne
        if (tvNoticeTitle != null) {
            tvNoticeTitle.setText(t("NOTICE", "सूचना"));
        }

        // App Bar Title badalne (Optional)
        if (getActivity() != null) {
            getActivity().setTitle(t("NOTICE", "सूचना"));
        }

        txtFilename.setHint(t("Enter File Name", "फाईलचे नाव टाका"));
        letterInput.setHint(t("Write notice content here...", "येथे नोटीसचा मजकूर लिहा..."));
        btn.setText(t("Check & Generate PDF", "तपासा आणि PDF तयार करा"));
    }

    public String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    // --- Loading & Dialogs ---
    private void showLoading(String m) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.loading_dialog, null);
        TextView tv = view.findViewById(R.id.loadingText);
        if (tv != null) tv.setText(m);
        builder.setView(view);
        builder.setCancelable(false);
        loadingDialog = builder.create();
        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        loadingDialog.show();
    }

    private void hideLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    private void showAIResultDialog(boolean isLegal, String text, String filename) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View layoutView = getLayoutInflater().inflate(R.layout.custom_alert_dialog, null);
        builder.setView(layoutView);

        TextView title = layoutView.findViewById(R.id.alertTitle);
        TextView message = layoutView.findViewById(R.id.alertMessage);
        Button btn = layoutView.findViewById(R.id.alertBtn);
        ImageView alertIcon = layoutView.findViewById(R.id.alertIcon);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        if (isLegal) {
            title.setText(t("AI: Accepted", "AI: मंजूर"));
            title.setTextColor(Color.GREEN);
            alertIcon.setImageResource(R.drawable.ic_check);
            message.setText(t("Legally valid. You can generate PDF.", "कायदेशीररित्या योग्य. तुम्ही PDF तयार करू शकता."));
            btn.setText(t("Create PDF", "PDF तयार करा"));
            btn.setOnClickListener(v -> {
                dialog.dismiss();
                createAndSavePDF(text, filename);
            });
        } else {
            title.setText(t("AI: Rejected", "AI: नाकारले"));
            title.setTextColor(Color.RED);
            message.setTextColor(Color.RED);
            alertIcon.setImageResource(R.drawable.ic_error);
            message.setText(t("Illegal content detected. Record not saved.", "बेकायदेशीर मजकूर आढळला. रेकॉर्ड जतन केला जाणार नाही."));
            btn.setText(t("Go Back", "परत जा"));
            btn.setOnClickListener(v -> dialog.dismiss());
        }
        dialog.show();
    }

    // --- PDF & Save Logic ---
    private void createAndSavePDF(String text, String filename) {
        PdfDocument pdfDocument = new PdfDocument();
        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(16);

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        StaticLayout staticLayout = new StaticLayout(text, paint, 515, Layout.Alignment.ALIGN_NORMAL, 1.3f, 0.5f, false);

        Canvas canvas = page.getCanvas();
        canvas.translate(40, 40);
        staticLayout.draw(canvas);
        pdfDocument.finishPage(page);

        String fullFileName = filename + "_" + System.currentTimeMillis() + ".pdf";
        File file = new File(requireContext().getExternalFilesDir(null), fullFileName);

        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            pdfDocument.close();

            String saveRole = role.toLowerCase().trim();
            boolean isSaved = databaseHelper.saveNotice(fullFileName, file.getAbsolutePath(), username, saveRole, dist, tal, vill, 1);

            if (isSaved) {
                Toast.makeText(getContext(), t("Notice Saved Successfully", "सूचना यशस्वीरित्या जतन केली"), Toast.LENGTH_SHORT).show();
                openPDF(file);
            }
        } catch (IOException e) {
            Log.e(TAG, "PDF Error: " + e.getMessage());
        }
    }

    private void openPDF(File file) {
        Uri pdfUri = FileProvider.getUriForFile(requireContext(), "com.example.gramswaraj.fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
        if (getActivity() != null) {
            View mainLayout = getActivity().findViewById(R.id.mainlayout);
            if (mainLayout != null) mainLayout.setVisibility(View.VISIBLE);
        }
    }
}