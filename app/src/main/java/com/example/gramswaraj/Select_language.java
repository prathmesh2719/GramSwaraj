package com.example.gramswaraj;

import static android.widget.Toast.LENGTH_LONG;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// *** Step 1: BaseActivity extend kara ***
public class Select_language extends BaseActivity {
    Button next_page;
    Spinner languageSpinner;
    boolean isFirstTime = true; // Refresh loop thambvanyasathi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.select_language);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        next_page = findViewById(R.id.Next);
        languageSpinner = findViewById(R.id.LanguageSelector);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.language_selector, R.layout.spinner_text);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);

        // *** Step 2: Spinner selection var lagech bhasha badla ***
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                // *** Badal: Jar user ne swata select kela asel tarach logic run kara ***
                if (isFirstTime) {
                    isFirstTime = false;
                    return;
                }

                String selectedLang = languageSpinner.getSelectedItem().toString();
                String langCode = selectedLang.equals("मराठी") ? "mr" : "en";

                SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
                String currentLang = prefs.getString("My_Lang", "en");

                if (!langCode.equals(currentLang)) {
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("My_Lang", langCode);
                    editor.apply();

                    // Language update karnyachi method call kara (BaseActivity madhli)
                    setLocale(langCode);

                    recreate(); // Activity refresh
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        next_page.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (languageSpinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(Select_language.this, "Please select a language", LENGTH_LONG).show();
                    return;
                }
                // Pudhchya page var jane
                Intent intent = new Intent(Select_language.this, Login_page.class);
                startActivity(intent);
                finish();
            }
        });
    }
}