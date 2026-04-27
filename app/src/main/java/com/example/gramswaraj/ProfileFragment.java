package com.example.gramswaraj;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    TextView tvUser;
    TextView tvRole;
    TextView tvEmail;
    TextView tvMobile;
    TextView tvLocation;
    ImageView profImage;
    Button btnUpdate, btnSignOut;
    DBHelper db;
    String loggedUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // तुमच्या नवीन XML फाईलचे नाव इथे तपासा (उदा. fragment_profile किंवा activity_profile)
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // UI Initialisation
        tvUser = view.findViewById(R.id.prof_username);
        tvRole = view.findViewById(R.id.prof_role);
        tvEmail = view.findViewById(R.id.prof_email);
        tvMobile = view.findViewById(R.id.prof_mobile);
        tvLocation = view.findViewById(R.id.prof_location);
        profImage = view.findViewById(R.id.prof_image);

        btnUpdate = view.findViewById(R.id.btnUpdateProfile);
        btnSignOut = view.findViewById(R.id.btnSignOut);

        db = new DBHelper(getContext());

        // Get username from Bundle
        if (getArguments() != null) {
            loggedUsername = getArguments().getString("username");
        }

        loadUserData();

        // Update Profile Button Click
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Update_profile updateFrag = new Update_profile();
                Bundle bundle = new Bundle();
                bundle.putString("username", loggedUsername);
                bundle.putString("userRole", tvRole.getText().toString());
                updateFrag.setArguments(bundle);

                getParentFragmentManager().beginTransaction()
                        .replace(R.id.adminLayout, updateFrag) // तुमचा Layout ID तपासा
                        .addToBackStack(null)
                        .commit();
            }
        });

        // Sign Out Button Click
        btnSignOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Login screen कडे परत जाणे
                Intent intent = new Intent(getActivity(), Login_page.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
                Toast.makeText(getContext(), "Signed Out Successfully", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadUserData() {
        Cursor cursor = db.getUserProfile(loggedUsername);
        if (cursor != null && cursor.moveToFirst()) {

            // १. टेक्स्ट डेटा फॅच करणे
            String user = cursor.getString(1);   // username
            String role = cursor.getString(2);   // role
            String email = cursor.getString(4);  // email
            String mobile = cursor.getString(5); // mobile
            String d = cursor.getString(6);      // dist
            String t = cursor.getString(7);      // tal
            String v = cursor.getString(8);      // vill

            // २. इमेज डेटा (Blob) फॅच करणे (Index 9)
            byte[] imgByte = cursor.getBlob(9);

            // ३. टेक्स्ट UI अपडेट करणे
            tvUser.setText(user);
            tvRole.setText(role);
            tvEmail.setText(email);
            tvMobile.setText(mobile);
            tvLocation.setText(v + ", " + t + ", " + d);

            // ४. इमेज UI अपडेट करणे (prof_image)
            if (imgByte != null && imgByte.length > 0) {
                // Byte array ला Bitmap मध्ये बदलणे
                android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(imgByte, 0, imgByte.length);
                profImage.setImageBitmap(bitmap);
            } else {
                // जर फोटो नसेल तर डिफॉल्ट फोटो दाखवा (उदा. my_profile)
                profImage.setImageResource(R.drawable.my_profile);
            }

            cursor.close();
        } else {
            Toast.makeText(getContext(), "User: " + loggedUsername + " not found", Toast.LENGTH_SHORT).show();
        }
    }
    public void onResume() {
        super.onResume();
        android.content.SharedPreferences sp = getActivity().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE);
        String updatedName = sp.getString("username", loggedUsername);
        this.loggedUsername = updatedName;

        loadUserData();
    }
    
}