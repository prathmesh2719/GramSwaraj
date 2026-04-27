package com.example.gramswaraj;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ViewComplaint extends Fragment {

    String Logedusername;
    RecyclerView recyclerView;
    TextView tvNoData, tvHeader; // UI Elements
    DBHelper db;
    String dist, tal, vill, UserRole;
    ArrayList<String> Title;
    ArrayList<String> Path;
    ArrayList<String> location;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_view_complaint, container, false);

        // 1. UI Initialization
        recyclerView = view.findViewById(R.id.recyclerView);
        tvNoData = view.findViewById(R.id.tvNoDataComplaints); // XML madhe add kara
        tvHeader = view.findViewById(R.id.tvHeaderViewComplaint); // Header TextView

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        db = new DBHelper(getActivity());

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            UserRole = getArguments().getString("userRole");
        }

        // 2. Multi-language Header
        if (tvHeader != null) {
            tvHeader.setText(t("View Complaints", "तक्रारी पहा"));
        }

        Title = new ArrayList<>();
        Path = new ArrayList<>();
        location = new ArrayList<>();

        fetchUserLocationAndLoad();

        return view;
    }

    // Language Helper
    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void fetchUserLocationAndLoad() {
        Cursor cursor = db.getUserLocation(Logedusername);
        if (cursor != null && cursor.moveToFirst()) {
            dist = cursor.getString(0) != null ? cursor.getString(0) : "";
            tal = cursor.getString(1) != null ? cursor.getString(1) : "";
            vill = cursor.getString(2) != null ? cursor.getString(2) : "";
        } else {
            dist = tal = vill = "";
        }
        if (cursor != null) cursor.close();

        loadComplaints(dist, tal, vill);
        refreshList();
    }

    public void loadComplaints(String d, String t, String v) {
        Cursor cursor = db.getComplaintsByLocation(d, t, v);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String subject = cursor.getString(cursor.getColumnIndexOrThrow("subject"));
                String Filepath = cursor.getString(cursor.getColumnIndexOrThrow("path"));
                String uploadedBy = cursor.getString(cursor.getColumnIndexOrThrow("uploadBy"));
                // Labels translate karne (Data same rahil)
                String talukaLabel = t("Taluka: ", "तालुका: ");
                String distLabel = t("District: ", "जिल्हा: ");
                String villLabel = t("Village: ", "गाव: ");

                String talukaVal = cursor.getString(cursor.getColumnIndexOrThrow("Tal"));
                String distVal = cursor.getString(cursor.getColumnIndexOrThrow("Dist"));
                String villVal = cursor.getString(cursor.getColumnIndexOrThrow("Vill"));

                Title.add(subject);
                Path.add(Filepath);
                location.add(talukaLabel + talukaVal + ", " + distLabel + distVal + ", " + villLabel + villVal);

            } while (cursor.moveToNext());

            // UI visibility
            recyclerView.setVisibility(View.VISIBLE);
            if (tvNoData != null) tvNoData.setVisibility(View.GONE);

        } else {
            // No Data state
            recyclerView.setVisibility(View.GONE);
            if (tvNoData != null) {
                tvNoData.setVisibility(View.VISIBLE);
                tvNoData.setText(t("No complaints found for this location", "या ठिकाणी कोणतीही तक्रार आढळली नाही"));
            }
        }
        if (cursor != null) cursor.close();
    }

    public void refreshList() {
        NoticeListAdapter adapter = new NoticeListAdapter(getContext(), Title, Path);
        recyclerView.setAdapter(adapter);
    }
}