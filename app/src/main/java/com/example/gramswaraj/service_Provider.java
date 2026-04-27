package com.example.gramswaraj;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class service_Provider extends Fragment {

    private EditText user_S, email_S, mobile_S, password_S, ConPass_S;
    private Spinner spinnerDistrict, spinnerTaluka, spinnerVillage;
    private Button submit;
    private Admin_Dashboard activity;

    private static final String TAG = "GramSwarajDebug";
    private final String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_service__provider, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        activity = (Admin_Dashboard) getActivity();

        // १. Initialization
        user_S = view.findViewById(R.id.userS);
        email_S = view.findViewById(R.id.emailS);
        mobile_S = view.findViewById(R.id.mobileS);
        password_S = view.findViewById(R.id.passwordS);
        ConPass_S = view.findViewById(R.id.Con_Pass_S);
        spinnerDistrict = view.findViewById(R.id.Select_district);
        spinnerTaluka = view.findViewById(R.id.Select_taluka);
        spinnerVillage = view.findViewById(R.id.Select_village);
        submit = view.findViewById(R.id.submit_S);

        setupUIStrings(view);
        setupSpinners();

        // Submit Button Click
        submit.setOnClickListener(v -> registerServiceProvider());
    }

    private void setupUIStrings(View view) {
        if (activity != null) {
            ((TextView) view.findViewById(R.id.form_header)).setText(activity.t("Add Service Provider", "सेवा प्रदाता जोडा"));
            user_S.setHint(activity.t("Enter username", "वापरकर्ता नाव टाका"));
            email_S.setHint(activity.t("Enter email", "ईमेल टाका"));
            mobile_S.setHint(activity.t("Enter mobile", "मोबाईल नंबर टाका"));
            submit.setText(activity.t("Submit", "सादर करा"));
        }
    }
    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_success, null);
        builder.setView(view);

        TextView tvMessage = view.findViewById(R.id.success_msg);
        Button btnOk = view.findViewById(R.id.btn_ok);

        if (tvMessage != null) {
            tvMessage.setText(activity.t("Service Provider Registered Successfully!", "सेवा प्रदाता नोंदणी यशस्वी झाली!"));
        }
        btnOk.setText(activity.t("OK", "ठीक आहे"));

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.setCancelable(false);
        btnOk.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
    private void setupSpinners() {
        ArrayAdapter<CharSequence> districtAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.district_list, R.layout.spinner_item);
        districtAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDistrict.setAdapter(districtAdapter);

        spinnerDistrict.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int talukaResId = 0;
                if (position == 1) talukaResId = R.array.taluka_raigad;
                else if (position == 2) talukaResId = R.array.taluka_ratnagiri;
                else if (position == 3) talukaResId = R.array.taluka_sindhudrg;

                if (talukaResId != 0) {
                    ArrayAdapter<CharSequence> talukaAdapter = ArrayAdapter.createFromResource(requireContext(),
                            talukaResId, R.layout.spinner_item);
                    talukaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTaluka.setAdapter(talukaAdapter);
                } else {
                    spinnerTaluka.setAdapter(null);
                    spinnerVillage.setAdapter(null);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTaluka.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    spinnerVillage.setAdapter(null);
                    return;
                }
                int distPos = spinnerDistrict.getSelectedItemPosition();
                int villageResId = 0;

                if (distPos == 1) { // Raigad
                    if (position == 1) villageResId = R.array.village_roha;
                    else if (position == 2) villageResId = R.array.village_mangaon;
                    else if (position == 3) villageResId = R.array.village_mahad;
                    else if (position == 4) villageResId = R.array.village_poladpur;
                } else if (distPos == 2) { // Ratnagiri
                    if (position == 1) villageResId = R.array.village_khed;
                    else if (position == 2) villageResId = R.array.village_guhagar;
                    else if (position == 3) villageResId = R.array.village_chiplun;
                    else if (position == 4) villageResId = R.array.village_rajapur;
                } else if (distPos == 3) { // Sindhudurg
                    if (position == 1) villageResId = R.array.village_devgad;
                    else if (position == 2) villageResId = R.array.village_malvan;
                    else if (position == 3) villageResId = R.array.village_kudal;
                    else if (position == 4) villageResId = R.array.village_vengurla;
                    else if (position == 5) villageResId = R.array.village_sawantwadi;
                }

                if (villageResId != 0) {
                    ArrayAdapter<CharSequence> villageAdapter = ArrayAdapter.createFromResource(requireContext(),
                            villageResId, R.layout.spinner_item);
                    villageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerVillage.setAdapter(villageAdapter);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void registerServiceProvider() {
        if (!checkUserForm()) return;

        try {
            int dPos = spinnerDistrict.getSelectedItemPosition();
            int tPos = spinnerTaluka.getSelectedItemPosition();
            int vPos = spinnerVillage.getSelectedItemPosition();

// Database sathi English values ghene
            String distEn = getEnglishString(R.array.district_list, dPos);

// Taluka array konta vapraycha te tharva
            int talArrayId = (dPos == 1) ? R.array.taluka_raigad : (dPos == 2) ? R.array.taluka_ratnagiri : R.array.taluka_sindhudrg;
            String talEn = getEnglishString(talArrayId, tPos);

// Village array sathi (tuzyakade asleli setupSpinners madhli logic vapra)
            int villArrayId = getVillageArrayByPosition(dPos, tPos);
            String villEn = getEnglishString(villArrayId, vPos);


            String username = user_S.getText().toString().trim();
            String email = email_S.getText().toString().trim();
            String mobileNo = mobile_S.getText().toString().trim();
            String password = password_S.getText().toString().trim();
            String district = spinnerDistrict.getSelectedItem().toString();
            String taluka = (spinnerTaluka.getSelectedItem() != null) ? spinnerTaluka.getSelectedItem().toString() : "";
            String village = (spinnerVillage.getSelectedItem() != null) ? spinnerVillage.getSelectedItem().toString() : "";

            DBHelper db = new DBHelper(requireContext());

            boolean insertData = db.insertuser(username, "serviceProvider", password, email, mobileNo, distEn, talEn, villEn);

            if (insertData) {
                showSuccessDialog(); // Success Dialog Call
                clearFields();
            } else {
                Toast.makeText(requireContext(), activity.t("Registration Failed", "नोंदणी अयशस्वी"), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }

    private int getVillageArrayByPosition(int dPos, int tPos) {
        if (dPos == 1) { // Raigad
            if (tPos == 1) return R.array.village_roha;
            if (tPos == 2) return R.array.village_mangaon;
            if (tPos == 3) return R.array.village_mahad;
            if (tPos == 4) return R.array.village_poladpur;
        } else if (dPos == 2) { // Ratnagiri
            if (tPos == 1) return R.array.village_khed;
            if (tPos == 2) return R.array.village_guhagar;
            if (tPos == 3) return R.array.village_chiplun;
            if (tPos == 4) return R.array.village_rajapur;
        } else if (dPos == 3) { // Sindhudurg
            if (tPos == 1) return R.array.village_devgad;
            if (tPos == 2) return R.array.village_malvan;
            if (tPos == 3) return R.array.village_kudal;
            if (tPos == 4) return R.array.village_vengurla;
            if (tPos == 5) return R.array.village_sawantwadi;
        }
        return 0;
    }

    private boolean checkUserForm() {
        String username = user_S.getText().toString().trim();
        String email = email_S.getText().toString().trim();
        String mobileNo = mobile_S.getText().toString().trim();
        String password = password_S.getText().toString().trim();
        String confirmPass = ConPass_S.getText().toString().trim();

        // १. Username Check
        if (username.isEmpty()) {
            user_S.setError(activity.t("Required", "नाव आवश्यक आहे"));
            user_S.requestFocus();
            return false;
        }

        // २. Email Check
        if (email.isEmpty() || !email.matches(emailPattern)) {
            email_S.setError(activity.t("Invalid", "वैध ईमेल टाका"));
            email_S.requestFocus();
            return false;
        }

        // ३. Mobile Check
        if (mobileNo.length() != 10) {
            mobile_S.setError(activity.t("10-digits", "१० अंकी मोबाईल नंबर टाका"));
            mobile_S.requestFocus();
            return false;
        }

        // ४. Password Check
        if (password.length() < 4) {
            password_S.setError(activity.t("Min 4 chars", "किमान ४ अक्षरे"));
            // जर setError दिसत नसेल तर Toast मुळे युझरला समजेल
            Toast.makeText(requireContext(), activity.t("Password too short", "पासवर्ड खूप लहान आहे"), Toast.LENGTH_SHORT).show();
            password_S.requestFocus();
            return false;
        }

// ५. Confirm Password Check
        if (!password.equals(confirmPass)) {
            ConPass_S.setError(activity.t("Mismatch", "पासवर्ड जुळत नाही"));
            Toast.makeText(requireContext(), activity.t("Passwords don't match", "पासवर्ड जुळत नाहीत"), Toast.LENGTH_SHORT).show();
            ConPass_S.requestFocus();
            return false;
        }

        // ६. Spinner Checks
        if (spinnerDistrict.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), activity.t("Select District", "कृपया जिल्हा निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerTaluka.getAdapter() == null || spinnerTaluka.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), activity.t("Select Taluka", "कृपया तालुका निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerVillage.getAdapter() == null || spinnerVillage.getSelectedItemPosition() == 0) {
            Toast.makeText(requireContext(), activity.t("Select Village", "कृपया गाव निवडा"), Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void clearFields() {
        user_S.setText(""); email_S.setText(""); mobile_S.setText("");
        password_S.setText(""); ConPass_S.setText("");
        spinnerDistrict.setSelection(0);
        spinnerTaluka.setAdapter(null);
        spinnerVillage.setAdapter(null);
    }
    private String getEnglishString(int arrayId, int position) {
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(Locale.ENGLISH); // Forcefully English locale ughadne
        Context localizedContext = requireContext().createConfigurationContext(config);
        return localizedContext.getResources().getStringArray(arrayId)[position];
    }
}