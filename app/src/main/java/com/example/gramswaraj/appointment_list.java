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

public class appointment_list extends Fragment {
    RecyclerView recyclerView;
    String loggeduser, dist, tal, vill;
    // 1. 'status' array ithe add kela
    String[] name, service, date, time, notes, mobile, status;
    int[] id;
    DBHelper db;
    TextView tvNoData;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_appointment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new DBHelper(getContext());
        tvNoData = view.findViewById(R.id.NoData);

        TextView tvHeader = view.findViewById(R.id.tvListHeader);
        if (tvHeader != null) {
            tvHeader.setText(t("Appointment Requests", "भेटीच्या विनंत्या"));
        }

        if (getArguments() != null) {
            loggeduser = getArguments().getString("username");
        }

        Cursor res = db.getUserData(loggeduser);
        if (res != null && res.moveToFirst()) {
            vill = res.getString(res.getColumnIndexOrThrow("vill"));
            dist = res.getString(res.getColumnIndexOrThrow("dist"));
            tal = res.getString(res.getColumnIndexOrThrow("tal"));
            res.close();
        }

        recyclerView = view.findViewById(R.id.rvAppointments);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadDataAndSetAdapter();
    }

    public void loadDataAndSetAdapter() {
        fetchData();
        if (name != null && name.length > 0) {
            if (tvNoData != null) tvNoData.setVisibility(View.GONE);

            // 2. Adapter la 9 items pathavle (status array sah)
            AppointmentAdapter adapter = new AppointmentAdapter(
                    getContext(),
                    id,
                    name,
                    service,
                    date,
                    time,
                    notes,
                    mobile,
                    status, // Ha navin array
                    new AppointmentAdapter.OnActionCompleteListener() {
                        @Override
                        public void onActionDone() {
                            loadDataAndSetAdapter();
                        }
                    }
            );
            recyclerView.setAdapter(adapter);
        } else {
            recyclerView.setAdapter(null);
            if (tvNoData != null) {
                tvNoData.setVisibility(View.VISIBLE);
                tvNoData.setText(t("No Appointments Found", "एकही नोंदणी सापडली नाही"));
            }
        }
    }

    public void fetchData() {
        if (dist == null || tal == null || vill == null) return;

        Cursor res = db.getAppointmentsByLocation(dist, tal, vill);
        int count = res.getCount();

        name = new String[count];
        service = new String[count];
        date = new String[count];
        time = new String[count];
        notes = new String[count];
        mobile = new String[count];
        status = new String[count]; // Array initialize kela
        id = new int[count];

        int i = 0;
        if (res.moveToFirst()) {
            do {
                id[i] = res.getInt(res.getColumnIndexOrThrow("id"));
                name[i] = res.getString(res.getColumnIndexOrThrow("citizen_name"));

                String serviceEn = res.getString(res.getColumnIndexOrThrow("service"));
                service[i] = translateServiceToMarathi(serviceEn);

                date[i] = res.getString(res.getColumnIndexOrThrow("date"));
                time[i] = res.getString(res.getColumnIndexOrThrow("time_slot"));
                notes[i] = res.getString(res.getColumnIndexOrThrow("notes"));
                mobile[i] = res.getString(res.getColumnIndexOrThrow("mobile"));

                // 3. Database madhun 'status' fetch kela
                status[i] = res.getString(res.getColumnIndexOrThrow("status"));

                i++;
            } while (res.moveToNext());
        }
        res.close();
    }

    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private String translateServiceToMarathi(String serviceEn) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        if (!lang.equals("mr")) return serviceEn;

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