package com.example.gramswaraj;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class Forgot_password extends AppCompatActivity {

    private Button btnSubmit, btnResend, btnSendOtp;
    private EditText edtOtp, edtUsername, edtNewPass, edtConfPass;
    private TextView tvOtpInfo;

    private String generatedOTP;
    private final int REQUEST_SMS_CODE = 101;
    private DBHelper dbHelper;
    private String registeredMobile = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Database Initialize
        dbHelper = new DBHelper(this);

        // UI Initialization
        btnSendOtp = findViewById(R.id.reset); // Tumchya XML madhla Reset/Send OTP button
        btnResend = findViewById(R.id.ResendBtn);
        btnSubmit = findViewById(R.id.btnSubmit);
        edtUsername = findViewById(R.id.EdUsername);
        edtOtp = findViewById(R.id.edOtp);
        edtNewPass = findViewById(R.id.newPass);
        edtConfPass = findViewById(R.id.confPass);
        tvOtpInfo = findViewById(R.id.otpInfo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. OTP Pathvane (Username check karun)
        btnSendOtp.setOnClickListener(v -> {
            String user = edtUsername.getText().toString().trim();
            if (user.isEmpty()) {
                edtUsername.setError("Username टाका");
                return;
            }

            // Database madhun user cha data (Mobile) ghene
            Cursor cursor = dbHelper.fetchUserData(user);
            if (cursor != null && cursor.moveToFirst()) {
                registeredMobile = cursor.getString(cursor.getColumnIndexOrThrow("mobile"));
                cursor.close();

                if (registeredMobile != null && !registeredMobile.isEmpty()) {
                    checkPermissionAndSend();
                } else {
                    Toast.makeText(this, "या युजरसाठी मोबाईल नंबर मिळालेला नाही", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "युजर सापडला नाही", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. Resend OTP
        btnResend.setOnClickListener(v -> checkPermissionAndSend());

        // 3. Final Submit (OTP Verify ani Password Update)
        btnSubmit.setOnClickListener(v -> {
            if (validateInputs()) {
                String user = edtUsername.getText().toString().trim();
                String newPwd = edtNewPass.getText().toString().trim();

                if (dbHelper.updatePassword(user, newPwd)) {
                    Toast.makeText(this, "पासवर्ड यशस्वीरित्या बदलला आहे!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(this, Login_page.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "पासवर्ड अपडेट झाला नाही, पुन्हा प्रयत्न करा", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void checkPermissionAndSend() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendOTPMsg();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQUEST_SMS_CODE);
        }
    }

    private void sendOTPMsg() {
        try {
            // 4-Digit OTP Generate karne
            generatedOTP = String.valueOf(1000 + new Random().nextInt(9000));
            Log.d("OTP_DEBUG", "Generated OTP: " + generatedOTP);

            SmsManager smsManager;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                smsManager = this.getSystemService(SmsManager.class);
            } else {
                smsManager = SmsManager.getDefault();
            }

            String message = "GramSwaraj: Your OTP for password reset is " + generatedOTP +". Please enter this code to reset your password." +
                    ". It will expire in 5 minutes. Do not share it with anyone.\n\n\n\n\n\n\n" +
                    "This is created by Prathamesh for Learning Purpose";
            smsManager.sendTextMessage(registeredMobile, null, message, null, null);

            showFieldsAfterOTP();
            Toast.makeText(this, "OTP " + registeredMobile + " वर पाठवला आहे", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("SMS_ERROR", e.getMessage());
            Toast.makeText(this, "SMS पाठवता आला नाही", Toast.LENGTH_SHORT).show();
        }
    }

    private void showFieldsAfterOTP() {
        // OTP pathvlya nantar password set karnyache fields dakhva
        edtOtp.setVisibility(View.VISIBLE);
        edtNewPass.setVisibility(View.VISIBLE);
        edtConfPass.setVisibility(View.VISIBLE);
        btnSubmit.setVisibility(View.VISIBLE);
        btnResend.setVisibility(View.VISIBLE);
        btnSendOtp.setVisibility(View.GONE);
        tvOtpInfo.setText("मोबाईलवर आलेला OTP आणि नवीन पासवर्ड टाका");
    }

    private boolean validateInputs() {
        String otpInput = edtOtp.getText().toString().trim();
        String pass = edtNewPass.getText().toString().trim();
        String confPass = edtConfPass.getText().toString().trim();

        if (!otpInput.equals(generatedOTP)) {
            edtOtp.setError("चुकीचा OTP");
            return false;
        }
        if (pass.isEmpty() || pass.length() < 4) {
            edtNewPass.setError("पासवर्ड किमान ४ अक्षरांचा हवा");
            return false;
        }
        if (!pass.equals(confPass)) {
            edtConfPass.setError("पासवर्ड मॅच होत नाहीत");
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SMS_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendOTPMsg();
        } else {
            Toast.makeText(this, "SMS पाठवण्यासाठी परमिशन आवश्यक आहे", Toast.LENGTH_SHORT).show();
        }
    }
}
