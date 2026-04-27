package com.example.gramswaraj;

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
import android.widget.TextView;

import java.util.ArrayList;

public class View_You_Are_Complaints extends Fragment {

    RecyclerView recy;
    TextView tvNoData, tvHeader;
    ArrayList<String> Title;
    ArrayList<String> Path;
    String Logedusername, UserRole;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_view__you__are__complaints, container, false);

        // UI Initialization
        recy = view.findViewById(R.id.recycler_view);
        tvNoData = view.findViewById(R.id.NoDataComplaints); // XML madhe ha ID add kara
        tvHeader = view.findViewById(R.id.ComplaintHeader);   // Header cha ID

        recy.setLayoutManager(new LinearLayoutManager(getContext()));

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            UserRole = getArguments().getString("userRole");
        }

        // Multi-language Header
        if (tvHeader != null) {
            tvHeader.setText(t("My Complaints ", "माझ्या तक्रारी "));
        }

        Title = new ArrayList<>();
        Path = new ArrayList<>();

        fetchAndStoreUsers();
        refreshList();

        return view;
    }

    // Language Helper
    private String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void fetchAndStoreUsers() {
        DBHelper dbHelper = new DBHelper(requireContext());
        Cursor cursor = null;

        // Goal: Database madhun English data ghene (Jo aapan save kela hota)
        try {
            if (UserRole.equals("Citizen")) {
                cursor = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT subject, path FROM ComplaintData WHERE uploadBy = ?",
                        new String[]{Logedusername});
            } else if (UserRole.equals("serviceProvider")) {
                cursor = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT subject, path FROM NoticeData WHERE uploadBy = ?",
                        new String[]{Logedusername});
            } else if (UserRole.equals("admin")) {
                cursor = dbHelper.getReadableDatabase().rawQuery(
                        "SELECT subject, path FROM NoticeData WHERE uploadBy = ?",
                        new String[]{Logedusername});
            }

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String titleValue = cursor.getString(cursor.getColumnIndexOrThrow("subject"));
                    String pathValue = cursor.getString(cursor.getColumnIndexOrThrow("path"));

                    // Display sathi translation garajiche asel tar ithe translateService vapru shakto
                    Title.add(titleValue);
                    Path.add(pathValue);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            dbHelper.close();
        }

        // Handle Empty State
        if (Title.isEmpty()) {
            recy.setVisibility(View.GONE);
            if (tvNoData != null) {
                tvNoData.setVisibility(View.VISIBLE);
                tvNoData.setText(t("No Records Found", "काहीही आढळले नाही"));
            }
        } else {
            recy.setVisibility(View.VISIBLE);
            if (tvNoData != null) tvNoData.setVisibility(View.GONE);
        }
    }

    public void refreshList() {
        ViewYourComplaintAdopter adapter = new ViewYourComplaintAdopter(
                getContext(),
                Title,
                Path
        );
        recy.setAdapter(adapter);
    }
}