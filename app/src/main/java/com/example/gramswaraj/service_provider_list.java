package com.example.gramswaraj;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView; // Add kela

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class service_provider_list extends Fragment {

    RecyclerView recyclerView;
    SearchView searchView;
    sevice_pro_Adapter adapter;

    String[] username = {};
    String[] village = {};
    String[] taluka = {};
    String[] dist = {};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_service_provider_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        searchView = view.findViewById(R.id.search_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setHasFixedSize(true);

        // --- MARATHI LOGIC START ---
        Admin_Dashboard activity = (Admin_Dashboard) getActivity();
        if (activity != null) {
            // Title ani Headers Marathi karne
            ((TextView) view.findViewById(R.id.txt_sp_title)).setText(activity.t("Service Provider List", "सेवा प्रदाता यादी"));
            ((TextView) view.findViewById(R.id.col_sp_user)).setText(activity.t("Username", "वापरकर्ता"));
            ((TextView) view.findViewById(R.id.col_sp_village)).setText(activity.t("Village", "गाव"));
            ((TextView) view.findViewById(R.id.col_sp_taluka)).setText(activity.t("Taluka", "तालुका"));
            ((TextView) view.findViewById(R.id.col_sp_dist)).setText(activity.t("Dist", "जिल्हा"));

            searchView.setQueryHint(activity.t("Search by name...", "नावानुसार शोधा..."));
        }
        // --- MARATHI LOGIC END ---

        fetchAndStoreUsers();
        refreshList();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) {
                    adapter.getFilter().filter(newText);
                }
                return true;
            }
        });

        return view;
    }

    private void fetchAndStoreUsers() {
        DBHelper dbHelper = new DBHelper(requireContext());
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT username, vill, tal, dist FROM users WHERE role = ?",
                new String[]{"serviceProvider"}
        );

        if (cursor != null && cursor.moveToFirst()) {
            int count = cursor.getCount();
            username = new String[count];
            village  = new String[count];
            taluka   = new String[count];
            dist     = new String[count];

            int i = 0;
            do {
                username[i] = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                village[i]  = cursor.getString(cursor.getColumnIndexOrThrow("vill"));
                taluka[i]   = cursor.getString(cursor.getColumnIndexOrThrow("tal"));
                dist[i]     = cursor.getString(cursor.getColumnIndexOrThrow("dist"));
                i++;
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        dbHelper.close();
    }

    private void refreshList() {
        // (Admin_Dashboard) getActivity() pathavne mavaiche aahe
        adapter = new sevice_pro_Adapter(
                username,
                village,
                taluka,
                dist,
                (Admin_Dashboard) getActivity()
        );
        recyclerView.setAdapter(adapter);
    }
}