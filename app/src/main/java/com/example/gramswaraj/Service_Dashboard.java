package com.example.gramswaraj;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.imageview.ShapeableImageView;

public class Service_Dashboard extends AppCompatActivity {

    CardView profile, getNotice, sentNotice, logout, complaint, my_notice, appointment_list, appointment_request, history, application_Card;
    FrameLayout adminLayout;
    TextView tvUserName, tvUserRole;
    ShapeableImageView profileImg;
    LinearLayout mainLays;

    TextView txtApp, txtComplaint, txtApReq, txtGetNotice, txtProgress, txtApList, txtSendNotice, txtMyNotice, txtProfile, txtLogout;

    DBHelper dbHelper;
    String Logeduser, UserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_service_dashboard);

        dbHelper = new DBHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Logeduser = getIntent().getStringExtra("username");
        UserRole = getIntent().getStringExtra("userRole");

        initUI();
        applyLanguageLogic();

        if (Logeduser != null) {
            loadProfileImage(Logeduser);
        }

        setupClickListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                    mainLays.setVisibility(View.VISIBLE);
                } else {
                    finish();
                }
            }
        });
    }

    private void initUI() {
        application_Card = findViewById(R.id.application_Card);
        complaint = findViewById(R.id.complaints_Card);
        appointment_request = findViewById(R.id.Appointment_request);
        getNotice = findViewById(R.id.notce_s);
        history = findViewById(R.id.history);
        appointment_list = findViewById(R.id.ap_list);
        sentNotice = findViewById(R.id.send_notice);
        my_notice = findViewById(R.id.myComplaints);
        profile = findViewById(R.id.my_profile);
        logout = findViewById(R.id.log_out);

        tvUserName = findViewById(R.id.dash_user_name_S);
        tvUserRole = findViewById(R.id.dash_user_role_S);
        profileImg = findViewById(R.id.dash_profile_img_S);

        adminLayout = findViewById(R.id.adminLayout);
        mainLays = findViewById(R.id.mainLayout);

        txtApp = findTextInsideCard(application_Card);
        txtComplaint = findTextInsideCard(complaint);
        txtApReq = findTextInsideCard(appointment_request);
        txtGetNotice = findTextInsideCard(getNotice);
        txtProgress = findTextInsideCard(history);
        txtApList = findTextInsideCard(appointment_list);
        txtSendNotice = findTextInsideCard(sentNotice);
        txtMyNotice = findTextInsideCard(my_notice);
        txtProfile = findTextInsideCard(profile);
        txtLogout = findTextInsideCard(logout);
    }

    private TextView findTextInsideCard(CardView card) {
        if (card == null) return null;
        try {
            LinearLayout layout = (LinearLayout) card.getChildAt(0);
            return (TextView) layout.getChildAt(1);
        } catch (Exception e) { return null; }
    }

    private void applyLanguageLogic() {
        tvUserName.setText(t("Welcome, ", "नमस्कार, ") + Logeduser + "!");

        String displayRole = UserRole;
        if (UserRole != null && UserRole.equalsIgnoreCase("serviceProvider")) {
            displayRole = t("Service Provider", "सेवा प्रदाता");
        }
        tvUserRole.setText(displayRole);

        if (txtApp != null) txtApp.setText(t("Manage Application", "अर्ज व्यवस्थापन"));
        if (txtComplaint != null) txtComplaint.setText(t("Complaints List", "तक्रार यादी"));
        if (txtApReq != null) txtApReq.setText(t("Appointment Request", "भेटीची विनंती"));
        if (txtGetNotice != null) txtGetNotice.setText(t("Get Notice", "सूचना मिळवा"));
        if (txtProgress != null) txtProgress.setText(t("Progress", "प्रगती पाहणे"));
        if (txtApList != null) txtApList.setText(t("Appointment List", "भेटीची यादी"));
        if (txtSendNotice != null) txtSendNotice.setText(t("Send Notice", "सूचना पाठवा"));
        if (txtMyNotice != null) txtMyNotice.setText(t("My Notice", "माझ्या सूचना"));
        if (txtProfile != null) txtProfile.setText(t("My Profile", "माझी प्रोफाइल"));
        if (txtLogout != null) txtLogout.setText(t("Log Out", "लॉग आउट"));
    }

    public String t(String en, String mr) {
        SharedPreferences prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void setupClickListeners() {
        // १. Get Notice (Admin ne pāṭhavlelyā)
        getNotice.setOnClickListener(v ->
                loadFragmentWithFlag(new GetNotice(), false));

        // २. My Notice (Swataha pāṭhavlelyā)
        my_notice.setOnClickListener(v ->
                loadFragmentWithFlag(new GetNotice(), true));

        sentNotice.setOnClickListener(v -> loadFragment(new Notice()));
        appointment_list.setOnClickListener(v -> loadFragment(new S_appoint_list()));
        appointment_request.setOnClickListener(v -> loadFragment(new appointment_list()));
        complaint.setOnClickListener(v -> loadFragment(new ViewComplaint()));
        profile.setOnClickListener(v -> loadFragment(new ProfileFragment()));
        application_Card.setOnClickListener(v -> loadFragment(new Manage_Application()));
        logout.setOnClickListener(v -> finish());
    }

    // Navin method jyet Flag pāṭhavtā yeto
    private void loadFragmentWithFlag(Fragment fragment, boolean isMyNotice) {
        mainLays.setVisibility(View.GONE);
        Bundle bundle = new Bundle();
        bundle.putString("username", Logeduser);
        bundle.putString("userRole", UserRole);
        bundle.putBoolean("isMyNotice", isMyNotice); // HA FLAG MAHATVACHA AAHE
        fragment.setArguments(bundle);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminLayout, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void loadFragment(Fragment fragment) {
        mainLays.setVisibility(View.GONE);
        Bundle bundle = new Bundle();
        bundle.putString("username", Logeduser);
        bundle.putString("userRole", UserRole);
        fragment.setArguments(bundle);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminLayout, fragment)
                .addToBackStack(null)
                .commit();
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
    // onCreate chya baher hi method taka
    @Override
    protected void onResume() {
        super.onResume();
        // Jeva user profile madhun photo badlun back yeil,
        // teva ithe to parat load kela jail.
        if ( Logeduser!= null) {
            loadProfileImage(Logeduser);
        }
    }
}