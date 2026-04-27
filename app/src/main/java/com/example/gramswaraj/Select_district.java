package com.example.gramswaraj;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;

import java.util.Locale;

public class Select_district extends BaseActivity {

    // Tuze original IDs
    Spinner district, taluka, village;
    Button next_page;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_district);

        district = findViewById(R.id.Select_district);
        taluka = findViewById(R.id.Select_taluka);
        village = findViewById(R.id.Select_village);
        next_page = findViewById(R.id.Next_page);

        // 1. District Spinner Setup
        ArrayAdapter<CharSequence> districtAdapter = ArrayAdapter.createFromResource(this,
                R.array.district_list, R.layout.spinner_item);
        districtAdapter.setDropDownViewResource(R.layout.spinner_item);
        district.setAdapter(districtAdapter);

        // 2. District Selection Logic
        district.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int talukaArray = 0;
                if (position == 1) talukaArray = R.array.taluka_raigad;
                else if (position == 2) talukaArray = R.array.taluka_ratnagiri;
                else if (position == 3) talukaArray = R.array.taluka_sindhudrg;

                if (talukaArray != 0) {
                    ArrayAdapter<CharSequence> talukaAdapter = ArrayAdapter.createFromResource(
                            Select_district.this, talukaArray, R.layout.spinner_item);
                    talukaAdapter.setDropDownViewResource(R.layout.spinner_item);
                    taluka.setAdapter(talukaAdapter);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 3. Taluka Selection Logic
        taluka.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int distPos = district.getSelectedItemPosition();
                int villageArray = getVillageArrayByPosition(distPos, position);

                if (villageArray != 0) {
                    ArrayAdapter<CharSequence> villageAdapter = ArrayAdapter.createFromResource(
                            Select_district.this, villageArray, R.layout.spinner_item);
                    villageAdapter.setDropDownViewResource(R.layout.spinner_item);
                    village.setAdapter(villageAdapter);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 4. Next Button - Ithe English Data pathvne
        next_page.setOnClickListener(v -> {
            if (!checkData()) return;

            int dPos = district.getSelectedItemPosition();
            int tPos = taluka.getSelectedItemPosition();
            int vPos = village.getSelectedItemPosition();

            // English arrays madhun values kadhne (Database sathi)
            String distEn = getEnglishString(R.array.district_list, dPos);
            String talEn = getEnglishTaluka(dPos, tPos);
            String villEn = getEnglishVillage(dPos, tPos, vPos);

            Intent intent = new Intent(Select_district.this, Register_page.class);
            intent.putExtra("dist", distEn);
            intent.putExtra("tal", talEn);
            intent.putExtra("vill", villEn);
            startActivity(intent);
        });
    }

    // --- LOGIC FOR ENGLISH STRINGS (DATABASE SATHI) ---

    private String getEnglishString(int arrayId, int position) {
        // Temporarily English locale vaprun string array ghene
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(Locale.ENGLISH);
        Context localizedContext = createConfigurationContext(config);
        return localizedContext.getResources().getStringArray(arrayId)[position];
    }

    private String getEnglishTaluka(int dPos, int tPos) {
        int arrayId = 0;
        if (dPos == 1) arrayId = R.array.taluka_raigad;
        else if (dPos == 2) arrayId = R.array.taluka_ratnagiri;
        else if (dPos == 3) arrayId = R.array.taluka_sindhudrg;
        return (arrayId != 0) ? getEnglishString(arrayId, tPos) : "";
    }

    private String getEnglishVillage(int dPos, int tPos, int vPos) {
        int arrayId = getVillageArrayByPosition(dPos, tPos);
        return (arrayId != 0) ? getEnglishString(arrayId, vPos) : "";
    }

    // --- UI HELPER ---

    private int getVillageArrayByPosition(int distPos, int talukaPos) {
        if (distPos == 1) { // Raigad
            if (talukaPos == 1) return R.array.village_roha;
            if (talukaPos == 2) return R.array.village_mangaon;
            if (talukaPos == 3) return R.array.village_mahad;
            if (talukaPos == 4) return R.array.village_poladpur;
        } else if (distPos == 2) { // Ratnagiri
            if (talukaPos == 1) return R.array.village_khed;
            if (talukaPos == 2) return R.array.village_guhagar;
            if (talukaPos == 3) return R.array.village_chiplun;
            if (talukaPos == 4) return R.array.village_dapoli;
            if (talukaPos == 5) return R.array.village_rajapur;
        } else if (distPos == 3) { // Sindhudurg
            if (talukaPos == 1) return R.array.village_devgad;
            if (talukaPos == 2) return R.array.village_malvan;
            if (talukaPos == 3) return R.array.village_kudal;
            if (talukaPos == 4) return R.array.village_vengurla;
            if (talukaPos == 5) return R.array.village_sawantwadi;
        }
        return 0;
    }

    public boolean checkData() {
        if (district.getSelectedItemPosition() == 0) {
            Toast.makeText(this, t("Select District", "कृपया जिल्हा निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (taluka.getSelectedItemPosition() == 0) {
            Toast.makeText(this, t("Select Taluka", "कृपया तालुका निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (village.getSelectedItemPosition() == 0) {
            Toast.makeText(this, t("Select Village", "कृपया गाव निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    // BaseActivity madhle language helper function asave
    public String t(String en, String mr) {
        // SharedPrefs madhun language check kara
        return mr; // Defaulting for Marathi here
    }
}