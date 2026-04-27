package com.example.gramswaraj;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

public class UserListAdopter extends RecyclerView.Adapter<UserListAdopter.MyViewHolderAdapter> {

    private final ArrayList<String> idList = new ArrayList<>();
    private final ArrayList<String> usernameList = new ArrayList<>();
    private final ArrayList<String> villageList = new ArrayList<>();
    private final ArrayList<String> talukaList = new ArrayList<>();
    private final ArrayList<String> districtList = new ArrayList<>();

    Context context;
    Admin_Dashboard activity; // Helper method vaparnyasathi

    public UserListAdopter(String[] id, String[] username, String[] village, String[] taluka, String[] dist, Context context) {
        if (id != null) idList.addAll(Arrays.asList(id));
        if (username != null) usernameList.addAll(Arrays.asList(username));
        if (village != null) villageList.addAll(Arrays.asList(village));
        if (taluka != null) talukaList.addAll(Arrays.asList(taluka));
        if (dist != null) districtList.addAll(Arrays.asList(dist));

        this.context = context;
        // Context la Admin_Dashboard madhe cast karne
        if (context instanceof Admin_Dashboard) {
            this.activity = (Admin_Dashboard) context;
        }
    }

    @NonNull
    @Override
    public MyViewHolderAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recyclerview_list_user, parent, false);
        return new MyViewHolderAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolderAdapter holder, int position) {
        holder.id.setText(idList.get(position));
        holder.username.setText(usernameList.get(position));
        holder.village.setText(villageList.get(position));
        holder.taluka.setText(talukaList.get(position));
        holder.district.setText(districtList.get(position));

        holder.itemView.setOnLongClickListener(v -> {
            int currentPos = holder.getAdapterPosition();

            if (currentPos != RecyclerView.NO_POSITION && activity != null) {

                String userToDelete = usernameList.get(currentPos);

                // Dialog texts automatic Marathi/English honyasathi activity.t() vapra
                new androidx.appcompat.app.AlertDialog.Builder(context)
                        .setTitle(activity.t("Delete User", "वापरकर्ता हटवा"))
                        .setMessage(activity.t("Do you want to delete " + userToDelete + "?",
                                "तुम्हाला " + userToDelete + " ला हटवायचे आहे का?"))
                        .setPositiveButton(activity.t("Yes", "हो"), (dialog, which) -> {

                            try {
                                DBHelper db = new DBHelper(context);
                                db.deleteUser(userToDelete);

                                idList.remove(currentPos);
                                usernameList.remove(currentPos);
                                villageList.remove(currentPos);
                                talukaList.remove(currentPos);
                                districtList.remove(currentPos);

                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, getItemCount());

                                Toast.makeText(context, activity.t("User deleted", "वापरकर्ता हटवला"), Toast.LENGTH_SHORT).show();
                            } catch (Exception e) {
                                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }

                        })
                        .setNegativeButton(activity.t("No", "नाही"), null)
                        .show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return idList.size();
    }

    class MyViewHolderAdapter extends RecyclerView.ViewHolder {
        TextView id, username, village, taluka, district;
        public MyViewHolderAdapter(@NonNull View itemView) {
            super(itemView);
            id = itemView.findViewById(R.id.rv_uID);
            username = itemView.findViewById(R.id.rv_username);
            village = itemView.findViewById(R.id.rv_Village);
            taluka = itemView.findViewById(R.id.rv_Taluka);
            district = itemView.findViewById(R.id.rv_Dist);
        }
    }
}