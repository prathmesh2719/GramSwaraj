package com.example.gramswaraj;

import static android.app.Activity.RESULT_OK;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.github.dhaval2404.imagepicker.ImagePicker;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ComplaintFragement extends Fragment {

    private EditText txtSubjectName, letterInput;
    private Button Media, generatePDF;
    private ImageView image;
    private Uri uri;

    private String Logedusername, dist, tal, vill, UserRole;
    private DBHelper db;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private AlertDialog loadingDialog; // Custom Loading Dialog

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_complaint_fragement, container, false);

        initUI(view);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            UserRole = getArguments().getString("userRole");
        }

        db = new DBHelper(requireContext());
        fetchUserLocation();
        setupImagePicker();

        generatePDF.setOnClickListener(v -> checkWithAILawyer());

        return view;
    }

    private void initUI(View v) {
        TextView tvHeader = v.findViewById(R.id.tvComplaintHeader);

        // 2. Header Marathi kara
        if (tvHeader != null) {
            tvHeader.setText(t("Register Complaint", "तक्रार नोंदवा"));
        }
        txtSubjectName = v.findViewById(R.id.txtSubjectName);
        letterInput = v.findViewById(R.id.letterInput);
        Media = v.findViewById(R.id.media);
        generatePDF = v.findViewById(R.id.generatePDF);
        image = v.findViewById(R.id.image);
        image.setVisibility(View.GONE);

        // Multi-language Hints & Buttons
        txtSubjectName.setHint(t("Enter Subject", "विषय प्रविष्ट करा"));
        letterInput.setHint(t("Write your complaint here...", "तुमची तक्रार येथे लिहा..."));
        Media.setText(t("Add Photo/Evidence", "फोटो/पुरावा जोडा"));
        generatePDF.setText(t("Check & Generate PDF", "तपासा आणि PDF तयार करा"));
    }

    // --- Language Helper ---
    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    // --- Custom Loading Logic ---
    private void showLoading(String m) {
        if (getContext() == null) return;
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

    private void checkWithAILawyer() {
        String subject = txtSubjectName.getText().toString().trim();
        String letterText = letterInput.getText().toString().trim();

        if (subject.isEmpty() || letterText.isEmpty()) {
            Toast.makeText(requireContext(), t("Write Subject and Complaint", "विषय आणि तक्रार लिहा"), Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(t("AI Lawyer is checking, please wait...", "AI Lawyer तपासणी करत आहे, कृपया थांबा..."));

        String prompt = "Check this legal complaint for any illegal or threatening words: " + letterText;

        GeminiAIHandler.checkNoticeLegal(prompt, new GeminiAIHandler.AIResponseCallback() {
            @Override
            public void onResult(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    hideLoading();
                    String finalReply = response.trim().toUpperCase();
                    boolean isLegal = !finalReply.contains("ILLEGAL");
                    showAIResultDialog(isLegal, subject, letterText);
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
    }

    private void showAIResultDialog(boolean isLegal, String subject, String text) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View layoutView = getLayoutInflater().inflate(R.layout.custom_alert_dialog, null);
        builder.setView(layoutView);

        ImageView icon = layoutView.findViewById(R.id.alertIcon);
        TextView title = layoutView.findViewById(R.id.alertTitle);
        TextView message = layoutView.findViewById(R.id.alertMessage);
        Button btn = layoutView.findViewById(R.id.alertBtn);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        if (isLegal) {
            icon.setImageResource(R.drawable.ic_check);
            title.setText(t("AI: Accepted", "AI: मंजूर"));
            title.setTextColor(Color.GREEN);
            message.setText(t("Your complaint is valid. PDF will be generated now.", "तुमची तक्रार योग्य आहे. आता पीडीएफ तयार केली जाईल."));
            btn.setText(t("Generate PDF", "PDF तयार करा"));
            btn.setOnClickListener(v -> {
                dialog.dismiss();
                generateComplaintPDF(subject, text);
            });
        } else {
            icon.setImageResource(R.drawable.ic_error);
            title.setText(t("AI: Rejected", "AI: नामंजूर"));
            title.setTextColor(Color.RED);
            message.setText(t("Illegal words found. Please revise your complaint.", "या तक्रारीत बेकायदेशीर शब्द आढळले आहेत. कृपया बदल करा."));
            btn.setText(t("Go Back", "परत जा"));
            btn.setOnClickListener(v -> dialog.dismiss());
        }
        dialog.show();
    }

    private void generateComplaintPDF(String subject, String letterText) {
        try {
            PdfDocument pdfDocument = new PdfDocument();
            int pageWidth = 595, pageHeight = 842, margin = 40;
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            int yPosition = margin;

            Paint subjectPaint = new Paint();
            subjectPaint.setColor(Color.BLACK);
            subjectPaint.setTextSize(20);
            subjectPaint.setFakeBoldText(true);

            canvas.drawText(t("Subject: ", "विषय: ") + subject, margin, yPosition + 25, subjectPaint);
            yPosition += 60;

            TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.BLACK);
            textPaint.setTextSize(16);

            // Multiline Text Support in PDF
            String[] paragraphs = letterText.split("\n");
            for (String para : paragraphs) {
                // Navin Builder chya jagi ha Direct Constructor vapra (Saglya API sathi chalto)
                StaticLayout staticLayout = new StaticLayout(
                        para,
                        textPaint,
                        pageWidth - 2 * margin,
                        Layout.Alignment.ALIGN_NORMAL,
                        1.2f,
                        0.0f,
                        false
                );

                canvas.save();
                canvas.translate(margin, yPosition);
                staticLayout.draw(canvas);
                canvas.restore();

                yPosition += staticLayout.getHeight() + 20;
            }

            if (uri != null) {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (inputStream != null) inputStream.close();
                int usableWidth = pageWidth - 2 * margin;
                int imageHeight = (bitmap.getHeight() * usableWidth) / bitmap.getWidth();
                Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, usableWidth, imageHeight, true);
                canvas.drawBitmap(scaledBitmap, margin, yPosition, null);
            }

            pdfDocument.finishPage(page);
            File file = new File(requireContext().getExternalFilesDir(null), "Complaint_" + System.currentTimeMillis() + ".pdf");
            pdfDocument.writeTo(new FileOutputStream(file));
            pdfDocument.close();

            boolean saved = db.saveComplaits(subject, file.getAbsolutePath(), Logedusername, dist, tal, vill, UserRole);

            if (saved) {
                Toast.makeText(requireContext(), t("Complaint Saved!", "तक्रार जतन केली!"), Toast.LENGTH_SHORT).show();
                openPDF(file);
                requireActivity().getSupportFragmentManager().popBackStack();
            }

        } catch (Exception e) {
            Toast.makeText(requireContext(), t("Error: ", "त्रुटी: ") + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchUserLocation() {
        Cursor cursor = db.getUserLocation(Logedusername);
        if (cursor != null && cursor.moveToFirst()) {
            dist = cursor.getString(0) != null ? cursor.getString(0) : "";
            tal = cursor.getString(1) != null ? cursor.getString(1) : "";
            vill = cursor.getString(2) != null ? cursor.getString(2) : "";
            cursor.close();
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        uri = result.getData().getData();
                        if (uri != null) {
                            image.setImageURI(uri);
                            image.setVisibility(View.VISIBLE);
                        }
                    }
                }
        );

        Media.setOnClickListener(v -> ImagePicker.with(this)
                .crop(1f, 1f)
                .maxResultSize(1080, 1080)
                .createIntent(intent -> {
                    imagePickerLauncher.launch(intent);
                    return null;
                }));
    }

    private void openPDF(File file) {
        Uri pdfUri = FileProvider.getUriForFile(requireContext(), "com.example.gramswaraj.fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (getActivity() != null) {
            View mainLayout = getActivity().findViewById(R.id.mainlayout);
            if (mainLayout != null) {
                mainLayout.setVisibility(View.VISIBLE);
            }
        }
    }

}