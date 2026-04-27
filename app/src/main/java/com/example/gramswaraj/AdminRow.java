package com.example.gramswaraj;

import android.content.Context;

public class AdminRow {

    Context context;

    public AdminRow(Context context) {
        this.context = context;
    }

    public void insertAdmin() {
        DBHelper db = new DBHelper(context);
        db.insertuser("admin@1", "admin", "123", "admin@gmail.com", "7900074679","","","");
    }
}
