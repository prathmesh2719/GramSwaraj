package com.example.gramswaraj;

import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class user_List extends Fragment {
    RecyclerView recyclerView;
    String[] id = {};
    String[] username = {};
    String[] village = {};
    String[] taluka = {};
    String[] dist = {};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user__list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // --- Bhasha Badlnyacha Logic (Headers sathi) ---
        Admin_Dashboard activity = (Admin_Dashboard) getActivity();
        if (activity != null) {
            ((TextView) view.findViewById(R.id.txt_citizen_title)).setText(activity.t("Citizen List", "नागरिक यादी"));
            ((TextView) view.findViewById(R.id.col_id)).setText(activity.t("ID", "आयडी"));
            ((TextView) view.findViewById(R.id.col_username)).setText(activity.t("Username", "वापरकर्ता"));
            ((TextView) view.findViewById(R.id.col_village)).setText(activity.t("Village", "गाव"));
            ((TextView) view.findViewById(R.id.col_taluka)).setText(activity.t("Taluka", "तालुका"));
            ((TextView) view.findViewById(R.id.col_dist)).setText(activity.t("Dist", "जिल्हा"));

            SearchView searchView = view.findViewById(R.id.search_view);
            searchView.setQueryHint(activity.t("Search by name...", "नावानुसार शोधा..."));
        }

        fetchAndStoreUsers();
        refreshList();

        return view;
    }

    private void fetchAndStoreUsers() {
        DBHelper dbHelper = new DBHelper(getContext());
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT id,username,vill,tal,dist FROM users WHERE role=?", new String[]{"Citizen"}
        );

        if (cursor.moveToFirst()) {
            int count = cursor.getCount();
            id = new String[count];
            username = new String[count];
            taluka = new String[count];
            dist = new String[count];
            village = new String[count];

            int i = 0;
            do {
                id[i] = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                username[i] = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                taluka[i] = cursor.getString(cursor.getColumnIndexOrThrow("tal"));
                dist[i] = cursor.getString(cursor.getColumnIndexOrThrow("dist"));
                village[i] = cursor.getString(cursor.getColumnIndexOrThrow("vill"));
                i++;
            } while (cursor.moveToNext());
        }
        cursor.close();
        dbHelper.close();
    }

    public void refreshList() {
        // Ithe Context pathavtana 'activity' pathva mhanje adapter la t() method vaparta yeil
        UserListAdopter adapter = new UserListAdopter(
                id,
                username,
                village,
                taluka,
                dist,
                (Admin_Dashboard) getActivity()
        );
        recyclerView.setAdapter(adapter);
    }
}