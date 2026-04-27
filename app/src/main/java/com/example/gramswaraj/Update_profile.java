package com.example.gramswaraj;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Update_profile extends Fragment {

    EditText etUser, etEmail, etMobile;
    ImageView imgUpdate, imgPick;
    Button btnSave;
    DBHelper db;
    String loggedUsername, loggedRole;
    Bitmap selectedBitmap = null;
    private static final int PICK_IMAGE = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_update_profile, container, false);

        // UI Initialisation
        etUser = view.findViewById(R.id.update_username);
        etEmail = view.findViewById(R.id.update_email);
        etMobile = view.findViewById(R.id.update_mobile);
        imgUpdate = view.findViewById(R.id.update_image);
        imgPick = view.findViewById(R.id.img_pick_photo);
        btnSave = view.findViewById(R.id.btnSaveUpdate);

        db = new DBHelper(getContext());

        // ProfileFragment कडून डेटा मिळवणे
        if (getArguments() != null) {
            loggedUsername = getArguments().getString("username");
            loggedRole = getArguments().getString("userRole");
        }

        loadCurrentUserData();

        // फोटो निवडण्यासाठी लॉजिक
        View.OnClickListener pickPhoto = v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        };
        imgPick.setOnClickListener(pickPhoto);
        imgUpdate.setOnClickListener(pickPhoto);

        // SAVE BUTTON CLICK
        btnSave.setOnClickListener(v -> {
            String newUser = etUser.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();

            if (newUser.isEmpty() || email.isEmpty() || mobile.isEmpty()) {
                Toast.makeText(getContext(), "सर्व माहिती भरा", Toast.LENGTH_SHORT).show();
                return;
            }

            // १. इमेजला Byte Array मध्ये कन्व्हर्ट करा
            byte[] imageBytes = null;
            if (selectedBitmap != null) {
                imageBytes = bitmapToByteArray(selectedBitmap);
            }

            // २. डेटाबेसमध्ये सर्व माहिती (इमेजसह) एकाच वेळी अपडेट करा
            // टीप: तुमची updateUserData मेथड imageBytes स्वीकारणारी असावी
            boolean isUpdated = db.updateUserData(loggedUsername, newUser, email, mobile, imageBytes);

            if (isUpdated) {
                // ३. मेमरीमध्ये (SharedPreferences) नवीन नाव अपडेट करा
                SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                sp.edit().putString("username", newUser).apply();

                Toast.makeText(getContext(), "प्रोफाईल अपडेट झाली!", Toast.LENGTH_SHORT).show();

                // ४. बॅक जा (ProfileFragment वर)
                getParentFragmentManager().popBackStack();
            } else {
                Toast.makeText(getContext(), "अपडेट अयशस्वी! हे नाव आधीच वापरले असावे.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadCurrentUserData() {
        Cursor cursor = db.getUserProfile(loggedUsername);
        if (cursor != null && cursor.moveToFirst()) {
            etUser.setText(cursor.getString(1));
            etEmail.setText(cursor.getString(4));
            etMobile.setText(cursor.getString(5));

            // इमेज लोड करणे (९ हा इंडेक्स तुमच्या टेबल स्ट्रक्चरनुसार असावा)
            byte[] img = cursor.getBlob(9);
            if (img != null) {
                selectedBitmap = BitmapFactory.decodeByteArray(img, 0, img.length);
                imgUpdate.setImageBitmap(selectedBitmap);
            }
            cursor.close();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), data.getData());
                imgUpdate.setImageBitmap(selectedBitmap);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    // इमेज कॉम्प्रेस करण्यासाठी मेथड
    private byte[] bitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        // ३०-५०% क्वालिटी ठेवा जेणेकरून SQLite मध्ये जागा होईल
        bitmap.compress(Bitmap.CompressFormat.JPEG, 40, stream);
        return stream.toByteArray();
    }
}