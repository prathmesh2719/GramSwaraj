package com.example.gramswaraj.Developements;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.gramswaraj.CustomInfoMsg;
import com.example.gramswaraj.CustomeDailogBox;
import com.example.gramswaraj.DBHelper;
import com.example.gramswaraj.R;
import com.github.dhaval2404.imagepicker.ImagePicker;

public class create_post extends Fragment {

    Button takeImage, postBtn, draftBtn;
    ImageView image;
    TextView txtContent;
    Uri uri = null; // सुरुवातीला null ठेवूया
    String Logedusername;
    DBHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_create_post, container, false);

        if (getArguments() != null) {
            Logedusername = getArguments().getString("username");
        }

        // IDs तसेच ठेवले आहेत
        takeImage = view.findViewById(R.id.btnAddImage);
        postBtn = view.findViewById(R.id.btnPost);
        draftBtn = view.findViewById(R.id.btnSaveDraft);
        txtContent = view.findViewById(R.id.edtPostContent);
        image = view.findViewById(R.id.imgPost);

        image.setVisibility(View.GONE); // सुरुवातीला इमेज लपवून ठेवली आहे

        dbHelper = new DBHelper(getContext());

        // Image Picker चालू करणे
        takeImage.setOnClickListener(v ->
                ImagePicker.with(this)
                        .crop(10, 10)
                        .maxResultSize(1080, 1080)
                        .start()
        );

        postBtn.setOnClickListener(v -> savePost("POSTED"));
        draftBtn.setOnClickListener(v -> savePost("DRAFT"));

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            // इमेज सिलेक्ट झाल्यावर इथे येते
            uri = data.getData();
            if (uri != null) {
                image.setImageURI(uri); // ImageView मध्ये इमेज दाखवणे
                image.setVisibility(View.VISIBLE); // ImageView दाखवणे
            }
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            CustomeDailogBox.showMessage(getContext(), "Image selection failed");
        } else {
            // युजरने बॅक बटन दाबलं तर
            CustomeDailogBox.showMessage(getContext(), "Selection cancelled");
        }
    }

    private void savePost(String status) {
        String content = txtContent.getText().toString().trim();

        if (content.isEmpty()) {
            CustomeDailogBox.showMessage(getContext(), "Please write something");
            return;
        }

        // डेटाबेसमध्ये पोस्ट सेव्ह करणे
        boolean inserted = dbHelper.insertPost(
                Logedusername,
                content,
                uri, // हा Uri आता वरून सेट झाला आहे
                status
        );

        if (inserted) {
            CustomInfoMsg.showMessage(
                    getContext(),
                    status.equals("POSTED") ? "Post published" : "Saved as draft"
            );

            // फॉर्म रिसेट करणे
            txtContent.setText("");
            uri = null;
            image.setImageResource(0);
            image.setVisibility(View.GONE);

        } else {
            CustomeDailogBox.showMessage(getContext(), "Something went wrong while saving");
        }
    }
}