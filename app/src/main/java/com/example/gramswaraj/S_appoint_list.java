package com.example.gramswaraj;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

public class S_appoint_list extends Fragment {

    RecyclerView recyclerView;
    DBHelper db;
    String loggedUser = "admin", dist = "", tal = "", vill = "";
    String[] name, service, date, time, notes;
    TextView tvCurrentFilterDate, tvNoData;
    Button btnDateFilter;
    ImageButton btnClearFilter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_s_appoint_list, container, false);

        db = new DBHelper(getContext());
        recyclerView = view.findViewById(R.id.rvAppointments);
        tvCurrentFilterDate = view.findViewById(R.id.tvCurrentFilterDate);
        btnDateFilter = view.findViewById(R.id.btnDateFilter);
        btnClearFilter = view.findViewById(R.id.btnClearFilter);
        tvNoData = view.findViewById(R.id.NoDataAppointments); // XML madhe add kara

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (getArguments() != null && getArguments().getString("username") != null) {
            loggedUser = getArguments().getString("username");
        }

        // --- Multi-language UI Setup ---
        btnDateFilter.setText(t("Select Date", "तारीख निवडा"));
        tvCurrentFilterDate.setText(t("Showing: All", "सर्व भेटी दाखवत आहे"));

        fetchProviderLocation();
        loadApprovedData(null);

        btnDateFilter.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(getContext(), (view1, year, month, day) -> {
                String selectedDate = day + "-" + (month + 1) + "-" + year;
                tvCurrentFilterDate.setText(t("Date: ", "तारीख: ") + selectedDate);
                btnClearFilter.setVisibility(View.VISIBLE);
                loadApprovedData(selectedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnClearFilter.setOnClickListener(v -> {
            tvCurrentFilterDate.setText(t("Showing: All", "सर्व भेटी दाखवत आहे"));
            btnClearFilter.setVisibility(View.GONE);
            loadApprovedData(null);
        });

        return view;
    }

    // Language Helper Method
    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void fetchProviderLocation() {
        Cursor res = db.getUserData(loggedUser);
        if (res != null && res.moveToFirst()) {
            dist = res.getString(res.getColumnIndexOrThrow("dist"));
            tal = res.getString(res.getColumnIndexOrThrow("tal"));
            vill = res.getString(res.getColumnIndexOrThrow("vill"));
            res.close();
        } else {
            Toast.makeText(getContext(), t("Location not found", "ठिकाण सापडले नाही"), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadApprovedData(String filterDate) {
        Cursor res;
        String d = (dist == null) ? "" : dist;
        String t = (tal == null) ? "" : tal;
        String v = (vill == null) ? "" : vill;

        if (filterDate == null) {
            res = db.getApprovedAppointments(d, t, v);
        } else {
            res = db.getApprovedAppointmentsByDate(d, t, v, filterDate);
        }

        if (res != null && res.getCount() > 0) {
            // Data sapadla
            recyclerView.setVisibility(View.VISIBLE);
            tvNoData.setVisibility(View.GONE);

            int count = res.getCount();
            name = new String[count];
            service = new String[count];
            date = new String[count];
            time = new String[count];
            notes = new String[count];

            int i = 0;
            while (res.moveToNext()) {
                name[i] = res.getString(res.getColumnIndexOrThrow("citizen_name"));
                service[i] = res.getString(res.getColumnIndexOrThrow("service"));
                date[i] = res.getString(res.getColumnIndexOrThrow("date"));
                time[i] = res.getString(res.getColumnIndexOrThrow("time_slot"));
                notes[i] = res.getString(res.getColumnIndexOrThrow("notes"));
                i++;
            }
            res.close();

            ApprovedAdapter adapter = new ApprovedAdapter(getContext(), name, service, date, time, notes);
            recyclerView.setAdapter(adapter);
        } else {
            // Data nahiye (Empty State)
            recyclerView.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
            tvNoData.setText(t("No approved appointments found", "कोणत्याही मंजूर भेटी आढळल्या नाहीत"));
        }
    }
}