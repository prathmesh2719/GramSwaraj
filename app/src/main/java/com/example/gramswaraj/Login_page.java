package com.example.gramswaraj;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Login_page extends BaseActivity {
    EditText Username, Password;
    TextView Forgot, Register;
    Button Login;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // *** 1. Page load honyapurbi saved bhasha load kara ***
        loadLocale();

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_page);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Username = findViewById(R.id.username);
        Password = findViewById(R.id.password);
        Forgot = findViewById(R.id.forgot);
        Register = findViewById(R.id.register);
        Login = findViewById(R.id.login);
//
//       AdminRow ad = new AdminRow(this);
//        ad.insertAdmin();

        Forgot.setOnClickListener(view -> {
            Intent i = new Intent(Login_page.this, Forgot_password.class);
            startActivity(i);
        });

        Register.setOnClickListener(view -> {
            Intent i = new Intent(Login_page.this, Select_district.class);
            startActivity(i);
        });

        Login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String u1 = Username.getText().toString().trim();
                String p1 = Password.getText().toString().trim();

                if (u1.isEmpty()) {
                    Username.setError("Enter Username");
                } else if (p1.isEmpty()) {
                    Password.setError("Enter Password");
                } else {
                    DBHelper db = new DBHelper(Login_page.this);
                    String role = db.getLogin(u1, p1);

                    // Login Button Click Logic madhe ha badal kara:
                    if (role != null) {
                        SharedPreferences sp = getSharedPreferences("UserPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putString("username", u1);
                        editor.putString("userRole", role);
                        editor.apply();

                        Intent intent;
                        if (role.equals("admin")) {
                            intent = new Intent(Login_page.this, Admin_Dashboard.class);
                        } else if (role.equals("Citizen")) {
                            intent = new Intent(Login_page.this, Citizen_dashboard.class);
                        } else if (role.equals("serviceProvider")) {
                            intent = new Intent(Login_page.this, Service_Dashboard.class);
                        } else {
                            return;
                        }

                        // *** HA BADAL KHUP MAHATVACHA AAHE ***
                        intent.putExtra("userRole", role);    // DashBoard la role pathva
                        intent.putExtra("username", u1);      // DashBoard la username pathva
                        startActivity(intent);
                        finish();
                    }else{
                        String errorMsg = t("Invalid Username or Password", "चुकीचा पासवर्ड");
                        Toast.makeText(Login_page.this, errorMsg, Toast.LENGTH_LONG).show();

                        // 2. Password field var error dakhva
                        Password.setError(t("Wrong Password", "चुकीचा पासवर्ड"));
                        Password.requestFocus();
                    }
                }
            }
        });
    }

    // *** 2. He function bhasha load karel (Purn app sathi) ***
    private void loadLocale() {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        String language = prefs.getString("My_Lang", "en"); // Default English
        setLocale(language);
    }

 public void setLocale(String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}