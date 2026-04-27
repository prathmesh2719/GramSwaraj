package com.example.gramswaraj;



import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class CustomeDailogBox {

    public static void showMessage(Context context,String message) {

        View dialogView = LayoutInflater.from(context).inflate(R.layout.custome_alert_dailog, null);


        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(dialogView);


        TextView messageText = dialogView.findViewById(R.id.alertmsg);
        Button okButton = dialogView.findViewById(R.id.customDailogBtn);


        messageText.setText(message);


        AlertDialog dialog = builder.create();
        dialog.show();


        okButton.setOnClickListener(v -> dialog.dismiss());
    }
}
