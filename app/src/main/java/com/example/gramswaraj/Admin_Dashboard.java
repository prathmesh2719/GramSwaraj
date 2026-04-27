package com.example.gramswaraj;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Admin_Dashboard extends BaseActivity {

    FrameLayout AdminPage;
    GridLayout gd;
    TextView t1;

    // Data variables
    String LogedRole, Username;
    CardView user_List, myNotice, service_provider, Notice, service_pro_list, Exit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        // System Bars Padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- 1. MAPPING ---
        gd = findViewById(R.id.gridview1);
        t1 = findViewById(R.id.txt1);
        AdminPage = findViewById(R.id.adminLayout);
        user_List = findViewById(R.id.userListCard);
        myNotice = findViewById(R.id.MyNoticeCard);
        service_provider = findViewById(R.id.serviceProviderCard);
        service_pro_list = findViewById(R.id.service_Provider_ListCard);
        Notice = findViewById(R.id.noticeCard);
        Exit = findViewById(R.id.exitsCard);

        // --- 2. DATA LOADING (INTENT + BACKUP SHARED PREFS) ---
        // Login page kadun data ghene
        LogedRole = getIntent().getStringExtra("userRole");
        Username = getIntent().getStringExtra("username");

        // JAR INTENT NULL ASEL TAR SHARED PREFS MADHUN FETCH KARA
        if (LogedRole == null || Username == null) {
            SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            LogedRole = sp.getString("userRole", "admin"); // Default "admin"
            Username = sp.getString("username", "Admin");
        }

        // --- 3. UI UPDATES ---
        t1.setText(t("ADMIN DASHBOARD", "प्रशासक डॅशबोर्ड"));
        updateCardTexts();

        // --- 4. CLICK LISTENERS ---
        user_List.setOnClickListener(v -> loadFragment(new user_List()));

        myNotice.setOnClickListener(v -> loadFragment(new GetNotice()));

        service_provider.setOnClickListener(v -> loadFragment(new service_Provider()));

        service_pro_list.setOnClickListener(v -> loadFragment(new service_provider_list()));

        Notice.setOnClickListener(v -> loadFragment(new Notice()));

        Exit.setOnClickListener(v -> {
            Intent intent = new Intent(Admin_Dashboard.this, Login_page.class);
            startActivity(intent);
            finish();
        });

        // --- 5. BACK BUTTON HANDLING ---
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                    // Dashboard parat dakhavne
                    gd.setVisibility(View.VISIBLE);
                    t1.setVisibility(View.VISIBLE);
                    Exit.setVisibility(View.VISIBLE);
                } else {
                    showExitDialog();
                }
            }
        });
    }

    // Language switch karnyachi method
    private void updateCardTexts() {
        try {
            ((TextView) findViewById(R.id.txt_userlist)).setText(t("User List", "वापरकर्ता यादी"));
            ((TextView) findViewById(R.id.txt_splist)).setText(t("Service Provider List", "सेवा प्रदाता यादी"));
            ((TextView) findViewById(R.id.txt_sp)).setText(t("Service Provider", "सेवा प्रदाता"));
            ((TextView) findViewById(R.id.txt_notice)).setText(t("Add Notice", "सूचना जोडा"));
            ((TextView) findViewById(R.id.txt_mynotice)).setText(t("My Notice", "माझ्या सूचना"));
            ((TextView) findViewById(R.id.txt_exit)).setText(t("Exit", "बाहेर पडा"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Fragment load karnyachi method (Data pass karnyashah)
    private void loadFragment(androidx.fragment.app.Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("userRole", LogedRole); // Ata null janar nahi
        bundle.putString("username", Username);
        fragment.setArguments(bundle);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminLayout, fragment)
                .addToBackStack(null)
                .commit();

        // Dashboard hide karne
        gd.setVisibility(View.GONE);
        Exit.setVisibility(View.GONE);
        t1.setVisibility(View.GONE);
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(t("Exit App", "बाहेर पडा"))
                .setMessage(t("Are you sure you want to exit?", "तुम्हाला खात्री आहे की तुम्ही बाहेर पडू इच्छिता?"))
                .setPositiveButton(t("YES", "हो"), (dialog, which) -> finishAffinity())
                .setNegativeButton(t("Cancel", "रद्द करा"), null)
                .show();
    }
}