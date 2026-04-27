package com.example.gramswaraj;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;

public class GetNotice extends Fragment {

    RecyclerView recy;
    TextView tvTitle, tvEmptyMsg;
    ArrayList<String> Title = new ArrayList<>();
    ArrayList<String> Path = new ArrayList<>();
    String Logedusername, LogedRole;
    boolean isMyNotice = false; // Flag check karnyasaathi

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_get_notice, container, false);

        recy = view.findViewById(R.id.recycler_view);
        tvTitle = view.findViewById(R.id.tvGetNoticeTitle);
        tvEmptyMsg = view.findViewById(R.id.tvEmptyMsg);

        recy.setLayoutManager(new LinearLayoutManager(getContext()));

        // Dashboard kadun data ghene
        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
            LogedRole = getArguments().getString("userRole");
            // Dashboard madhun pathavlela flag ghene
            isMyNotice = getArguments().getBoolean("isMyNotice", false);
        }

        updateUI();
        fetchData();
        return view;
    }

    private void updateUI() {
        if (tvTitle != null) {
            // Header title flag nusar badalne
            if (isMyNotice) {
                tvTitle.setText(t("My Sent Notices", "माझ्या पाठवलेल्या सूचना"));
            } else {
                tvTitle.setText(t("Received Notices", "मिळालेल्या सूचना"));
            }
        }
    }

    public String t(String en, String mr) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        String lang = prefs.getString("My_Lang", "en");
        return lang.equals("mr") ? mr : en;
    }

    private void fetchData() {
        DBHelper dbHelper = new DBHelper(requireContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Title.clear();
        Path.clear();

        try {
            Cursor cursor = null;

            // 1. ADMIN LOGIN (Tyala nehmich swataha upload kelelya distil)
            if (LogedRole != null && LogedRole.equalsIgnoreCase("admin")) {
                cursor = db.rawQuery("SELECT subject, path FROM NoticeData WHERE LOWER(userRole) = 'admin'", null);
            }

            // 2. SERVICE PROVIDER LOGIN (Flag pramane filter)
            else if (LogedRole != null && LogedRole.equalsIgnoreCase("serviceProvider")) {
                if (isMyNotice) {
                    // "My Notice" sathi: Fakt tyane swataha pathavlelya
                    cursor = db.rawQuery("SELECT subject, path FROM NoticeData WHERE uploadBy = ? AND LOWER(userRole) = 'serviceprovider'",
                            new String[]{Logedusername});
                } else {
                    // "Get Notice" sathi: Fakt Admin ne pathavlelya
                    cursor = db.rawQuery("SELECT subject, path FROM NoticeData WHERE LOWER(userRole) = 'admin'", null);
                }
            }

            // 3. CITIZEN LOGIN (Tyala tyachya SP chya notices distil)
            else if (LogedRole != null && (LogedRole.equalsIgnoreCase("Citizen") || LogedRole.equalsIgnoreCase("user"))) {
                Cursor loc = db.rawQuery("SELECT dist, tal, vill FROM users WHERE username=?", new String[]{Logedusername});
                if (loc != null && loc.moveToFirst()) {
                    String d = loc.getString(0);
                    String t = loc.getString(1);
                    String v = loc.getString(2);
                    loc.close();

                    Cursor sp = db.rawQuery("SELECT username FROM users WHERE role='serviceProvider' AND dist=? AND tal=? AND vill=?",
                            new String[]{d, t, v});

                    if (sp != null && sp.moveToFirst()) {
                        String spName = sp.getString(0);
                        sp.close();
                        cursor = db.rawQuery("SELECT subject, path FROM NoticeData WHERE uploadBy = ? AND LOWER(userRole) = 'serviceprovider'",
                                new String[]{spName});
                    }
                }
            }

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    Title.add(cursor.getString(0));
                    Path.add(cursor.getString(1));
                }
                cursor.close();
            }

        } catch (Exception e) {
            Log.e("GET_NOTICE", "Error: " + e.getMessage());
        } finally {
            db.close();
        }

        // List display karne
        if (Title.isEmpty()) {
            recy.setVisibility(View.GONE);
            if (tvEmptyMsg != null) {
                tvEmptyMsg.setVisibility(View.VISIBLE);
                tvEmptyMsg.setText(t("No notices available.", "कोणतीही सूचना उपलब्ध नाही."));
            }
        } else {
            recy.setVisibility(View.VISIBLE);
            if (tvEmptyMsg != null) tvEmptyMsg.setVisibility(View.GONE);
            NoticeListAdapter adapter = new NoticeListAdapter(getContext(), Title, Path);
            recy.setAdapter(adapter);
        }
    }
}