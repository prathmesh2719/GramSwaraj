package com.example.gramswaraj;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.gramswaraj.Developements.DevlopmentDashboard;
import com.google.android.material.imageview.ShapeableImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class Citizen_dashboard extends AppCompatActivity {

    CardView Progress, complaint, application, getNotices, myComplents, appointment, my_appointment, logout, profile,my_application;
    String Logedusername, UserRole;
    LinearLayout mainLayout;

    TextView tvUserName, tvUserRole;
    ShapeableImageView profileImg;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_citizen_dashboard);

        dbHelper = new DBHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Logedusername = getIntent().getStringExtra("username");
        UserRole = getIntent().getStringExtra("userRole");

        // 1. UI Initialization
        initViews();

        // 2. Language & User Data Setup
        applyLanguageLogic();

        if (Logedusername != null) {
            loadProfileImage(Logedusername);
        }

        // 3. Setup Click Listeners
        setupClickListeners();

        // 4. Back Press Handling
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                    mainLayout.setVisibility(View.VISIBLE);
                } else {
                    finish();
                }
            }
        });
        Progress.setOnClickListener(v ->{
            Intent intent = new Intent(Citizen_dashboard.this, DevlopmentDashboard.class);
            intent.putExtra("username", Logedusername);
            intent.putExtra("userRole", UserRole);
            startActivity(intent);
        });

    }

    private void initViews() {
        mainLayout = findViewById(R.id.mainlayout);
        getNotices = findViewById(R.id.Notice_Card);
        complaint = findViewById(R.id.Complaint_card);
        application = findViewById(R.id.application_Card);
        myComplents = findViewById(R.id.MyComplaints_card);
        appointment = findViewById(R.id.appointment_Card);
        my_appointment = findViewById(R.id.My_appointment_card);
        logout = findViewById(R.id.log_card);
        profile = findViewById(R.id.Profile_Card);
        my_application=findViewById(R.id.my_applicationCard);
        Progress = findViewById(R.id.progress_card);
        tvUserName = findViewById(R.id.dash_user_name);
        tvUserRole = findViewById(R.id.dash_user_role);
        profileImg = findViewById(R.id.dash_profile_img);
    }

    private void applyLanguageLogic() {
        // Welcome Text
        tvUserName.setText(t("Welcome, ", "नमस्कार, ") + Logedusername + "!");

        // Role Translation
        String roleDisp = UserRole;
        if (UserRole != null && (UserRole.equalsIgnoreCase("citizen") || UserRole.equalsIgnoreCase("user"))) {
            roleDisp = t("Citizen", "नागरिक");
        }
        tvUserRole.setText(roleDisp);

        // Card Labels Translation (Using helper to find TextViews automatically)
        updateCardText(getNotices, t("Notice And Announcement", "सूचना आणि घोषणा"));
        updateCardText(complaint, t("File Complaint", "तक्रार नोंदवा"));
        updateCardText(application, t("Application", "अर्ज प्रक्रिया"));
        updateCardText(myComplents, t("My Complaints", "माझ्या तक्रारी"));
        updateCardText(appointment, t("Appointment", "भेट निश्चित करा"));
        updateCardText(my_appointment, t("My Appointment", "माझ्या भेटी"));
        updateCardText(profile, t("My Profile", "माझी माहिती"));
        updateCardText(logout, t("Logout", "बाहेर पडा"));
    }

    // Helper to find and set text inside CardView dynamically
    private void updateCardText(CardView card, String text) {
        if (card == null) return;
        try {
            // Card -> FrameLayout/LinearLayout -> TextView शोधतो
            ViewGroup group = (ViewGroup) card.getChildAt(0);
            for (int i = 0; i < group.getChildCount(); i++) {
                View v = group.getChildAt(i);
                if (v instanceof TextView) {
                    ((TextView) v).setText(text);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String t(String en, String mr) {
        SharedPreferences prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void setupClickListeners() {
        logout.setOnClickListener(v -> finish());
        complaint.setOnClickListener(v -> loadFragment(new ComplaintFragement()));
        myComplents.setOnClickListener(v -> loadFragment(new View_You_Are_Complaints()));
        appointment.setOnClickListener(v -> loadFragment(new Apply_for_appointment()));
        my_appointment.setOnClickListener(v -> loadFragment(new My_appointment()));
        profile.setOnClickListener(v -> loadFragment(new ProfileFragment()));
        getNotices.setOnClickListener(v -> loadFragment(new GetNotice()));
        application.setOnClickListener(v -> loadFragment(new Apply_for_certificates()));
        my_application.setOnClickListener(v -> loadFragment(new My_application()));
    }

    private void loadProfileImage(String username) {
        try {
            byte[] imageBytes = dbHelper.getUserImage(username);
            if (imageBytes != null && imageBytes.length > 0) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                profileImg.setImageBitmap(bitmap);
            } else {
                profileImg.setImageResource(R.drawable.my_profile);
            }
        } catch (Exception e) {
            profileImg.setImageResource(R.drawable.my_profile);
        }
    }

    private void loadFragment(Fragment fragment) {
        mainLayout.setVisibility(View.GONE);
        Bundle bundle = new Bundle();
        bundle.putString("username", Logedusername);
        bundle.putString("userRole", UserRole);
        fragment.setArguments(bundle);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminLayout, fragment)
                .addToBackStack(null)
                .commit();
    }
    // onCreate chya baher hi method taka
    @Override
    protected void onResume() {
        super.onResume();
        // Jeva user profile madhun photo badlun back yeil,
        // teva ithe to parat load kela jail.
        if (Logedusername != null) {
            loadProfileImage(Logedusername);
        }
    }
}