package com.example.gramswaraj;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

public class My_application extends Fragment {

    RecyclerView rvUserApplications;
    DBHelper dbHelper;
    String loggedUser;
    UserStatusAdapter adapter;

    public My_application() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // १. XML लेआउट इन्फ्लेट करा
        View view = inflater.inflate(R.layout.fragment_my_application, container, false);

        // २. लॉगिन असलेल्या युझरचे नाव मिळवा
        if (getArguments() != null) {
            loggedUser = getArguments().getString("username");
        }

        // ३. RecyclerView आणि Database सेटअप
        rvUserApplications = view.findViewById(R.id.rvUserApplications);
        rvUserApplications.setLayoutManager(new LinearLayoutManager(getContext()));
        dbHelper = new DBHelper(getContext());

        // ४. डेटा लोड करणे
        loadUserApplications();

        return view;
    }

    private void loadUserApplications() {
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            // फक्त लॉगिन केलेल्या युझरचे अर्ज काढण्यासाठी SQL क्वेरी
            // ORDER BY id DESC मुळे नवीन अर्ज सर्वात वर दिसतील
            Cursor cursor = db.rawQuery(
                    "SELECT id, service_type, full_name, applied_at, status, rejection_reason FROM certificates WHERE user_name = ? ORDER BY id DESC",
                    new String[]{loggedUser});

            if (cursor != null && cursor.getCount() > 0) {
                // ५. अडॅप्टरला डेटा जोडा
                adapter = new UserStatusAdapter(cursor, getContext());
                rvUserApplications.setAdapter(adapter);
            } else {
                // जर डेटा नसेल तर मेसेज दाखवा
                Toast.makeText(getContext(), "तुम्ही अद्याप कोणताही अर्ज केलेला नाही.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "डेटा लोड करताना त्रुटी आली!", Toast.LENGTH_SHORT).show();
        }
    }
}