package com.example.gramswaraj;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView; // हा बरोबर आहे
import android.widget.EditText;

import android.widget.TextView;

import com.google.android.material.chip.ChipGroup;

public class Manage_Application extends Fragment {

    RecyclerView rvApplications;
    TextView txtNoData;
    DBHelper dbHelper;
    ChipGroup chipGroup;
    String currentStatus = "Pending"; // बाय डिफॉल्ट 'Pending'
    String loggeduser; // लॉगिन असलेल्या सर्विस प्रोव्हायडरचे नाव

    public Manage_Application() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // १. आधी लेआउट इन्फ्लेट करा
        View view = inflater.inflate(R.layout.fragment_manage__application, container, false);

        // २. लॉगिन असलेल्या युझरचे नाव मिळवा (जर तू लॉगिन स्क्रीनवरून पाठवले असेल तर)
        if (getArguments() != null) {
            loggeduser = getArguments().getString("username");
        }

        // ३. व्ह्यूज इनिशियलाइज करा
        rvApplications = view.findViewById(R.id.rvApplications);
        txtNoData = view.findViewById(R.id.txtNoData);
        dbHelper = new DBHelper(getContext());

        // ४. RecyclerView ला लेआउट मॅनेजर द्या
        rvApplications.setLayoutManager(new LinearLayoutManager(getContext()));
        chipGroup = view.findViewById(R.id.chipGroupFilters);

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipPending) {
                currentStatus = "Pending";
            } else if (checkedId == R.id.chipApproved) {
                currentStatus = "Approved";
            } else if (checkedId == R.id.chipRejected) {
                currentStatus = "Rejected";
            }

            // चिप बदलली की पुन्हा डेटा लोड करा
            loadApplications("");
        });

        // ५. डेटाबेस मधून माहिती ओढा
        loadApplications(" ");
        SearchView searchView = view.findViewById(R.id.searchView); // तुझ्या XML मधला ID चेक कर
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        if (searchEditText != null) {
            searchEditText.setTextColor(Color.BLACK);
            searchEditText.setHintTextColor(Color.GRAY);
        }
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {


            @Override
            public boolean onQueryTextSubmit(String query) {
                // जेव्हा युझर कीबोर्डवरचं 'Search' बटन दाबतो
                loadApplications(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // जेव्हा युझर एक-एक अक्षर टाईप करतो (Real-time search)
                loadApplications(newText);
                return true;
            }
        });
        return view;
    }

    private void loadApplications(String searchText) { // searchText पॅरामीटर वाढवला
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor;

            // १. फिल्टर आणि सर्च दोन्ही एकत्र काम करण्यासाठी क्वेरी बदलली
            // आपण 'currentStatus' (जो Chips वरून येईल) आणि 'searchText' वापरणार आहोत
            String query = "SELECT id, service_type, full_name, applied_at, status, rejection_reason " +
                    "FROM certificates " +
                    "WHERE provider_id = ? AND status = ? AND full_name LIKE ?";

            String[] args = {
                    loggeduser,
                    currentStatus,            // 'Pending', 'Approved' किंवा 'Rejected'
                    "%" + searchText + "%"    // सर्चसाठी
            };

            cursor = db.rawQuery(query, args);

            if (cursor != null && cursor.getCount() > 0) {
                ManageApplicationAdapter adapter = new ManageApplicationAdapter(loggeduser, cursor, getContext());
                rvApplications.setAdapter(adapter);

                rvApplications.setVisibility(View.VISIBLE);
                txtNoData.setVisibility(View.GONE);
            } else {
                rvApplications.setVisibility(View.GONE);
                txtNoData.setVisibility(View.VISIBLE);
                // युझरला समजण्यासाठी कोणता फिल्टर रिकामा आहे ते दाखवा
                txtNoData.setText(currentStatus + " मध्ये कोणतेही अर्ज नाहीत.");
            }
        } catch (Exception e) {
            Log.e("DB_ERROR", "Error loading apps: " + e.getMessage());

        }
    }
    @Override
    public void onResume() {
        super.onResume();
        // जेव्हा जेव्हा युझर या स्क्रीनवर येईल, तेव्हा डेटा पुन्हा लोड होईल
        loadApplications("");
    }
    }
