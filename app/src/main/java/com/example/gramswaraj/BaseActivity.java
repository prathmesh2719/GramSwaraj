package com.example.gramswaraj;

import android.content.Context;
import android.content.res.Configuration;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class BaseActivity extends AppCompatActivity {

    // ... tuza attachBaseContext code ithe asel ...

    // --- HI METHOD ADD KARA (Error fix karnyathi) ---
    public void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        android.content.res.Resources resources = getResources();
        android.content.res.Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    public String t(String eng, String marathi) {
        String lang = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("My_Lang", "en");
        return lang.equals("mr") ? marathi : eng;
    }
}