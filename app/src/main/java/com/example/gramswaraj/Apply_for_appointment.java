package com.example.gramswaraj;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Apply_for_appointment extends Fragment {

    Spinner spCategory, spService;
    EditText etDate, etNotes;
    GridLayout gridTimeSlots;
    Button btnBook;
    TextView tvName, tvMobile, tvVillage, tvHeader;

    DBHelper db;
    String selectedSlot = "";
    String loggeduser, village, mobile;

    String[] slots = {
            "10:00 - 10:30", "10:30 - 11:00", "11:00 - 11:30",
            "11:30 - 12:00", "12:00 - 12:30"
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_apply_for_appointment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            loggeduser = getArguments().getString("username");
        }

        initUI(view);
        db = new DBHelper(requireContext());
        loadUserDetails();
        setupCategorySpinner();

        etDate.setOnClickListener(v -> showDatePicker());
        btnBook.setOnClickListener(v -> bookAppointment());
    }

    private void initUI(View v) {
        // 1. Basic Views
        spCategory = v.findViewById(R.id.Select_category);
        spService = v.findViewById(R.id.select_service);
        etDate = v.findViewById(R.id.date);
        etNotes = v.findViewById(R.id.reason);
        gridTimeSlots = v.findViewById(R.id.gridTimeSlots);
        btnBook = v.findViewById(R.id.book);
        tvName = v.findViewById(R.id.name);
        tvMobile = v.findViewById(R.id.mobile_number);
        tvVillage = v.findViewById(R.id.village);
        TextView tvFormHeader = v.findViewById(R.id.form_header);

        // 2. Translation logic vaprun Labels set karne
        // Header
        tvFormHeader.setText(t("Appointment Booking", "भेट निश्चित करा"));

        // All Labels
        ((TextView) v.findViewById(R.id.lbl_category)).setText(t("Select Category : ", "श्रेणी निवडा : "));
        ((TextView) v.findViewById(R.id.lbl_service)).setText(t("Select Service : ", "सेवा निवडा : "));
        ((TextView) v.findViewById(R.id.lbl_date)).setText(t("Select Date : ", "तारीख निवडा : "));
        ((TextView) v.findViewById(R.id.lbl_time_slot)).setText(t("Select Time Slot : ", "वेळ निवडा : "));
        ((TextView) v.findViewById(R.id.lbl_applicant_details)).setText(t("Applicant Details : ", "अर्जदाराचा तपशील : "));
        ((TextView) v.findViewById(R.id.lbl_notes)).setText(t("Notes / Reason : ", "टीप / कारण : "));

        // 3. Hints and Button Text
        etDate.setHint(t("DD-MM-YYYY", "दिनांक-महिना-वर्ष"));
        etNotes.setHint(t("Enter Reason", "कारण प्रविष्ट करा"));
        btnBook.setText(t("Book Appointment", "निश्चित करा"));

        gridTimeSlots.setColumnCount(3);
    }

    // Language change logic (Helper)
    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    // Dropdown sathi English text uclhnyasathi (Database logic)
    private String getEnglishString(int arrayId, int position) {
        Configuration config = new Configuration(getResources().getConfiguration());
        config.setLocale(Locale.ENGLISH);
        Context localizedContext = requireContext().createConfigurationContext(config);
        return localizedContext.getResources().getStringArray(arrayId)[position];
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.categories, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        spCategory.setAdapter(adapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int serviceArrayResId = 0;
                switch (position) {
                    case 1: serviceArrayResId = R.array.certificate_services; break;
                    case 2: serviceArrayResId = R.array.complaint_services; break;
                    case 3: serviceArrayResId = R.array.welfare_services; break;
                    case 4: serviceArrayResId = R.array.other_services; break;
                }

                if (serviceArrayResId != 0) {
                    ArrayAdapter<CharSequence> sAdapter = ArrayAdapter.createFromResource(
                            requireContext(), serviceArrayResId, R.layout.spinner_item);
                    sAdapter.setDropDownViewResource(R.layout.spinner_item);
                    spService.setAdapter(sAdapter);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void bookAppointment() {
        if (spCategory.getSelectedItemPosition() == 0 ||
                spService.getSelectedItemPosition() == 0 ||
                etDate.getText().toString().isEmpty() ||
                selectedSlot.isEmpty()) {

            Toast.makeText(getContext(), t("Fill all fields", "सर्व माहिती भरा"), Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Category cha English naav index varun ghene
        int catPos = spCategory.getSelectedItemPosition();
        String categoryEn = getEnglishString(R.array.categories, catPos);

        // 2. Service cha English naav index varun ghene
        int serPos = spService.getSelectedItemPosition();
        int serviceArrayId = 0;

        // Category index nusar konta array vapraycha te tharva
        switch (catPos) {
            case 1: serviceArrayId = R.array.certificate_services; break;
            case 2: serviceArrayId = R.array.complaint_services; break;
            case 3: serviceArrayId = R.array.welfare_services; break;
            case 4: serviceArrayId = R.array.other_services; break;
        }

        String serviceEn = "";
        if (serviceArrayId != 0) {
            // MAHTVACHE: Spinner cha current text naka gheu, array madhla English text ghya
            serviceEn = getEnglishString(serviceArrayId, serPos);
        }

        // 3. Database madhe insert kara (Ata ithe categoryEn ani serviceEn pathva)
        boolean inserted = db.insertAppointment(
                loggeduser,
                mobile,
                village, // Village jar DB madhe English pahije asel tar ithe pan translation logic lagel
                categoryEn,
                serviceEn,
                etDate.getText().toString(),
                selectedSlot,
                etNotes.getText().toString()
        );

        if (inserted) {
            Toast.makeText(getContext(), t("Appointment Booked!", "भेट यशस्वीरित्या निश्चित झाली!"), Toast.LENGTH_SHORT).show();
            clearFields();
        }
    }
    private void loadUserDetails() {
        Cursor res = db.getUserData(loggeduser);
        if (res != null && res.moveToFirst()) {
            village = res.getString(res.getColumnIndexOrThrow("vill"));
            mobile = res.getString(res.getColumnIndexOrThrow("mobile"));
            res.close();
        }
        tvName.setText(t("Name : ", "नाव : ") + loggeduser);
        tvMobile.setText(t("Mobile Number : ", "मोबाईल नंबर : ") + mobile);
        tvVillage.setText(t("Village : ", "गाव : ") + village);
    }


    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dp = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
            String selectedDate = d + "-" + (m + 1) + "-" + y;
            etDate.setText(selectedDate);
            setupTimeSlots(selectedDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dp.show();
    }

    private void setupTimeSlots(String date) {
        gridTimeSlots.removeAllViews();
        selectedSlot = "";

        // MAHTVACHE: Ithe 'village' pathva, jyamule provider-wise slots distil
        List<String> bookedSlots = db.getBookedSlots(date, village);

        for (String s : slots) {
            Button btn = new Button(requireContext());
            btn.setText(s);
            btn.setTextSize(12);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            btn.setLayoutParams(params);

            // Jar tyach gavacha (village) slot book asel tarach to disabled hoil
            if (bookedSlots != null && bookedSlots.contains(s)) {
                btn.setBackgroundColor(Color.parseColor("#E57373")); // Red - Booked
                btn.setEnabled(false);
            } else {
                btn.setBackgroundColor(Color.parseColor("#BDBDBD")); // Grey - Available
                btn.setOnClickListener(v -> {
                    selectedSlot = s;
                    highlightSelectedSlot(btn);
                });
            }
            gridTimeSlots.addView(btn);
        }
    }
    private void highlightSelectedSlot(Button selectedBtn) {
        for (int i = 0; i < gridTimeSlots.getChildCount(); i++) {
            View v = gridTimeSlots.getChildAt(i);
            if (v instanceof Button && v.isEnabled()) {
                v.setBackgroundColor(Color.parseColor("#BDBDBD"));
            }
        }
        selectedBtn.setBackgroundColor(Color.parseColor("#4CAF50"));
    }

    private void clearFields() {
        spCategory.setSelection(0);
        etDate.setText("");
        etNotes.setText("");
        gridTimeSlots.removeAllViews();
        selectedSlot = "";
    }
}