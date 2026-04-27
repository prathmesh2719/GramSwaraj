package com.example.gramswaraj;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Random;

public class Register_page extends BaseActivity {

    String userRole = "Citizen";
    EditText txtUser, MobileNumber, txtEmail, txtPass, txtConfPass;
    Button btnRegister;
    TextView account;
    String generatedOTP; // Global Variable

    DBHelper db;
    private final int REQUEST_SMS_CODE = 101;

    String emailPattern = "^[a-zA-Z0-9_+&-]+(?:\\.[a-zA-Z0-9_+&-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    String mobileNumberPattern = "^[0-9]{10}$";


    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Language set kara
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String currentLang = prefs.getString("My_Lang", "en");
        setLocale(currentLang);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_page);



        // 2. Views Initialize (HE ADHI PAHIJE)
        txtUser = findViewById(R.id.fullC);
        MobileNumber = findViewById(R.id.mobC);
        txtEmail = findViewById(R.id.EmailC);
        txtPass = findViewById(R.id.passwprdC);
        txtConfPass = findViewById(R.id.confpasswprdC);
        btnRegister = findViewById(R.id.registerC);
        account = findViewById(R.id.txtAccount);

        db = new DBHelper(Register_page.this);

        // 3. UI Update kara (HE FINDVIEWBYID CHYA NANTAR PAHIJE)
        updateUI();

        // ... baki logic (Intent, ClickListener) ...


        // Intent Data (District, Taluka, Village)
        Intent intent = getIntent();
        String Dist = intent.getStringExtra("dist");
        String Tal = intent.getStringExtra("tal");
        String Vill = intent.getStringExtra("vill");

        // Register Button Click
        btnRegister.setOnClickListener(v -> {
            if (checkUserForm()) {
                checkPermissionAndSendOTP(Dist, Tal, Vill);
            }
        });

        // Already have an account login
        account.setOnClickListener(v -> {
            startActivity(new Intent(Register_page.this, Login_page.class));
        });
    }

    private void updateUI() {
        // EditTexts chya Hints
        txtUser.setHint(t("Full Name", "पूर्ण नाव"));
        MobileNumber.setHint(t("Mobile Number", "मोबाईल नंबर"));
        txtEmail.setHint(t("Email Address", "ईमेल पत्ता"));
        txtPass.setHint(t("Password", "पासवर्ड"));
        txtConfPass.setHint(t("Confirm Password", "पासवर्डची पुष्टी करा"));

        // Buttons ani TextViews
        btnRegister.setText(t("Register", "नोंदणी करा"));
        account.setText(t("Already have an account? Login", "आधीच खाते आहे? लॉगिन करा"));
    }

    // --- SMS Permission Check ---
    private void checkPermissionAndSendOTP(String dist, String tal, String vill) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendSmsAndShowDialog(dist, tal, vill);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQUEST_SMS_CODE);
        }
    }

    // --- Pahila SMS Pathvane ani Dialog dakhvne ---
    private void sendSmsAndShowDialog(String dist, String tal, String vill) {
        try {
            String mobileNo = MobileNumber.getText().toString().trim();

            // OTP Generate kara ani variable madhe save kara
            generatedOTP = String.valueOf(1000 + new Random().nextInt(9000));

            // *** KHUP MAVAICHE: Logcat madhe OTP dakhvne ***
            Log.d("OTP_DEBUG", "Sent OTP: " + generatedOTP);

            SmsManager smsManager;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = this.getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }

            String message = "GramSwaraj: Your OTP is " + generatedOTP + ". Thank you!";
            smsManager.sendTextMessage(mobileNo, null, message, null, null);

            showOtpDialog(dist, tal, vill);
            Toast.makeText(this, "OTP " + mobileNo + " वर पाठवला आहे", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e("SMS_ERROR", e.getMessage());
            Toast.makeText(this, "SMS failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // --- OTP Verify Dialog ---
    private void showOtpDialog(String Dist, String Tal, String Vill) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.custom_otp_dialog, null);
        builder.setView(view);

        EditText otpInput = view.findViewById(R.id.otp_input);
        Button btnVerify = view.findViewById(R.id.btn_verify);
        TextView tvResend = view.findViewById(R.id.tv_resend_otp);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.setCancelable(false);

        // Resend Logic
        tvResend.setOnClickListener(v -> {
            sendSmsAndShowDialog_ForResend(Dist, Tal, Vill);
        });

        btnVerify.setOnClickListener(v -> {
            String enteredOtp = otpInput.getText().toString().trim();
            if (enteredOtp.equals(generatedOTP)) {
                dialog.dismiss();
                saveDataToDB(Dist, Tal, Vill);
            } else {
                otpInput.setError("चुकीचा OTP!");
            }
        });
        dialog.show();
    }

    // --- Resend OTP Logic ---
    private void sendSmsAndShowDialog_ForResend(String dist, String tal, String vill) {
        try {
            String mobileNo = MobileNumber.getText().toString().trim();

            // Navin OTP update kara
            this.generatedOTP = String.valueOf(1000 + new Random().nextInt(9000));

            Log.d("OTP_DEBUG", "Resent OTP: " + generatedOTP);

            SmsManager smsManager = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ?
                    this.getSystemService(SmsManager.class) : SmsManager.getDefault();

            String message = "GramSwaraj: Your New Registration OTP is " + generatedOTP + "This is created by Prathamesh for Learning Purpose";
            smsManager.sendTextMessage(mobileNo, null, message, null, null);

            Toast.makeText(this, "OTP पुन्हा पाठवला आहे", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveDataToDB(String Dist, String Tal, String Vill) {
        String name = txtUser.getText().toString().trim();
        String mobile = MobileNumber.getText().toString().trim();
        String email = txtEmail.getText().toString().trim();
        String pass = txtPass.getText().toString().trim();

        // 1. Adhi check kara ki user adhi pasun aahe ka
        if (db.checkExitsUsername(mobile)) {
            Toast.makeText(this, t("Mobile number already registered!", "मोबाईल नंबर आधीच नोंदणीकृत आहे!"), Toast.LENGTH_LONG).show();
            return; // Ithech thamba, database madhe insert karu naka
        }

        // 2. Jar navin asel tarach insert kara
        boolean datainserted = db.insertuser(name, userRole, pass, email, mobile, Dist, Tal, Vill);

        if (datainserted) {
            showSuccessDialog();
        } else {
            Toast.makeText(this, t("Registration Failed!", "नोंदणी अपयशी झाली!"), Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_success, null);
        builder.setView(view);

        // 1. Views initialize kara
        TextView tvMessage = view.findViewById(R.id.success_msg); // Tuza XML madhla ID vapra
        Button btnOk = view.findViewById(R.id.btn_ok);

        // 2. Language pramane text set kara
        if (tvMessage != null) {
            tvMessage.setText(t("Registration Successful!", "नोंदणी यशस्वी झाली!"));
        }
        btnOk.setText(t("OK", "ठीक आहे"));

        AlertDialog dialog = builder.create();

        // Background transparent karne (custom design sathi)
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.setCancelable(false); // Baher click kelyavar dialog band hou naye mhanun

        btnOk.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, Login_page.class));
            finish();
        });

        dialog.show();
    }

    // --- Full Form Validation ---
    public boolean checkUserForm() {
        String name = txtUser.getText().toString().trim();
        String mobile = MobileNumber.getText().toString().trim();
        String email = txtEmail.getText().toString().trim();
        String pass = txtPass.getText().toString().trim();
        String confPass = txtConfPass.getText().toString().trim();

        // 1. Name Validation
        if (name.isEmpty()) {
            txtUser.setError(t("Please enter name", "कृपया नाव टाका"));
            return false;
        }

        // 2. Mobile Validation
        if (mobile.isEmpty() || !mobile.matches(mobileNumberPattern)) {
            MobileNumber.setError(t("Enter 10-digit mobile number", "१० अंकी मोबाईल नंबर टाका"));
            return false;
        }

        // 3. Email Validation
        if (email.isEmpty() || !email.matches(emailPattern)) {
            txtEmail.setError(t("Enter valid email", "योग्य ईमेल टाका"));
            return false;
        }

        // 4. Password Validation
        if (pass.length() < 4) {
            txtPass.setError(t("Password must be at least 4 characters", "पासवर्ड किमान ४ अक्षरांचा हवा"));
            return false;
        }

        // 5. Confirm Password Validation
        if (!pass.equals(confPass)) {
            txtConfPass.setError(t("Passwords do not match", "पासवर्ड जुळत नाही"));
            return false;
        }

        return true;
    }
}