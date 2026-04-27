package com.example.gramswaraj.Developements;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.example.gramswaraj.DBHelper;
import com.example.gramswaraj.Developements.ViewPostAdapter;
import com.example.gramswaraj.R;

public class ViewPost extends Fragment {

    RecyclerView recyclerView;
    DBHelper dbHelper;

    String username;

    LottieAnimationView animation;
    LinearLayout noDATA;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_view_post, container, false);

        if (getArguments() != null) {
            username = getArguments().getString("username");

        }

        recyclerView = view.findViewById(R.id.recyclerViewPosts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        animation=view.findViewById(R.id.lottieAnim);
        noDATA=view.findViewById(R.id.noData);


        dbHelper = new DBHelper(getContext());

        Cursor cursor;

        // 🔥 ROLE BASED QUERY 🔥


            // USER → all posted posts
            cursor = dbHelper.getReadableDatabase().rawQuery(
                    "SELECT p.post_id, p.postby, p.content, p.image, u.Image " +
                            "FROM post p INNER JOIN users u " +
                            "ON p.postby = u.username " +
                            "WHERE p.status='POSTED' " +
                            "ORDER BY Random()",
                    null
            );
            if (cursor.getCount() == 0){
                recyclerView.setVisibility(View.GONE);
                noDATA.setVisibility(View.VISIBLE);
            }

        ViewPostAdapter adapter =
                new ViewPostAdapter(getContext(), cursor, username);

        recyclerView.setAdapter(adapter);

        return view;
    }
}