package com.example.gramswaraj;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class My_appointment extends Fragment {

    RecyclerView recyclerView;
    DBHelper db;
    String loggeduser;
    String[] service, date, time, status;
    TextView tvHeader, tvNoData;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_appointment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            loggeduser = getArguments().getString("username");
        }

        db = new DBHelper(getContext());

        // UI Initialization
        tvHeader = view.findViewById(R.id.tvMyAppointmentHeader);
        tvNoData = view.findViewById(R.id.tvNoDataCitizen);
        recyclerView = view.findViewById(R.id.rvCitizenAppointments);

        if (tvHeader != null) {
            tvHeader.setText(t("My Appointments", "माझ्या भेटी (Appointments)"));
        }

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            fetchData();
        }
    }

    public void fetchData() {
        // IMPORTANT: खात्री करा की DBHelper मध्ये 'getCitizenAppointments' मधून 'AND status=Pending' काढले आहे.
        Cursor res = db.getCitizenAppointments(loggeduser);

        if (res != null && res.getCount() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("d-M-yyyy", Locale.getDefault());

            // Aajchi date set kara (filtering sathi)
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date todayMidnight = cal.getTime();

            ArrayList<String> serviceList = new ArrayList<>();
            ArrayList<String> dateList = new ArrayList<>();
            ArrayList<String> timeList = new ArrayList<>();
            ArrayList<String> statusList = new ArrayList<>();

            while (res.moveToNext()) {
                String appDateStr = res.getString(res.getColumnIndexOrThrow("date"));
                String statusEn = res.getString(res.getColumnIndexOrThrow("status"));

                try {
                    Date appointmentDate = sdf.parse(appDateStr.trim());

                    // ✅ FIX: Pending असो वा Approved, जर तारीख आजची किंवा पुढची असेल तर दिसेल!
                    if (appointmentDate != null && !appointmentDate.before(todayMidnight)) {

                        // Service Translate करा
                        String serviceEn = res.getString(res.getColumnIndexOrThrow("service"));
                        serviceList.add(translateService(serviceEn));

                        // Status Translate करा (Approved/Pending/Rejected)
                        statusList.add(translateStatus(statusEn));

                        dateList.add(appDateStr);
                        timeList.add(res.getString(res.getColumnIndexOrThrow("time_slot")));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            res.close();

            if (!serviceList.isEmpty()) {
                if (tvNoData != null) tvNoData.setVisibility(View.GONE);

                service = serviceList.toArray(new String[0]);
                date = dateList.toArray(new String[0]);
                time = timeList.toArray(new String[0]);
                status = statusList.toArray(new String[0]);

                CitizenAppointmentAdapter adapter = new CitizenAppointmentAdapter(getContext(), service, date, time, status);
                recyclerView.setAdapter(adapter);
            } else {
                showNoData();
            }
        } else {
            showNoData();
        }
    }

    private void showNoData() {
        if (tvNoData != null) {
            tvNoData.setVisibility(View.VISIBLE);
            tvNoData.setText(t("No upcoming appointments found.", "एकही येणारी नोंदणी सापडली नाही."));
        }
        if (recyclerView != null) recyclerView.setAdapter(null);
    }

    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private String translateStatus(String statusEn) {
        if (statusEn == null) return "Pending";

        String lang = t("en", "mr");
        if (lang.equals("mr")) {
            if (statusEn.equalsIgnoreCase("pending")) return "प्रलंबित";
            if (statusEn.equalsIgnoreCase("approved") || statusEn.equalsIgnoreCase("accepted")) return "मंजूर";
            if (statusEn.equalsIgnoreCase("rejected")) return "नाकारले";
        }
        return statusEn;
    }

    private String translateService(String serviceEn) {
        if (!t("en", "mr").equals("mr")) return serviceEn;

        switch (serviceEn) {
            case "Birth Certificate": return "जन्म दाखला";
            case "Death Certificate": return "मृत्यू दाखला";
            case "Income Certificate": return "उत्पन्नाचा दाखला";
            case "Caste Certificate": return "जातीचा दाखला";
            case "Residence Certificate": return "रहिवासी दाखला";
            case "Water Issue": return "पाण्याची समस्या";
            case "Electricity Problem": return "वीज समस्या";
            case "Road Issue": return "रस्त्याची समस्या";
            case "Garbage Issue": return "कचरा समस्या";
            case "Street Light Problem": return "पथदिव्यांची समस्या";
            case "Pension Service": return "पेन्शन सेवा";
            case "Scholarship Help": return "शिष्यवृत्ती मदत";
            case "Ration Card Service": return "रेशन कार्ड सेवा";
            case "Government Scheme Help": return "सरकारी योजना मदत";
            case "General Inquiry": return "सामान्य चौकशी";
            case "Meeting with Officer": return "अधिकाऱ्यांसोबत भेट";
            case "Document Verification": return "कागदपत्र पडताळणी";
            case "Application Follow-up": return "अर्जाचा पाठपुरावा";
            case "Other Service": return "इतर सेवा";
            default: return serviceEn;
        }
    }
}