package com.example.gramswaraj.Developements;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.gramswaraj.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DevlopmentDashboard extends AppCompatActivity {
    String Logedusername;

    BottomNavigationView btmNav;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_devlopment_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Logedusername=getIntent().getStringExtra("username");

        btmNav=findViewById(R.id.bottom_navigation);

        replaceFragment(new ViewPost());
        btmNav.setOnNavigationItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();

            if (itemId == R.id.post) {
                replaceFragment(new ViewPost());
            }if (itemId==R.id.create){
                replaceFragment(new create_post());
            }if (itemId==R.id.you_are){
             replaceFragment(new ViewYourPost());
            }if (itemId==R.id.draft){
             replaceFragment(new DraftPostsFragment());
            }
            return true;
        });


    }
    private void replaceFragment(Fragment fragment) {
        Bundle bundle = new Bundle();
        bundle.putString("username",Logedusername);
        bundle.putString("userRole","Citizen");
        fragment.setArguments(bundle);

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.admin_fragment_container, fragment)
                .commit();
    }

}