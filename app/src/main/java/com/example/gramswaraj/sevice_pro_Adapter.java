package com.example.gramswaraj;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;

public class sevice_pro_Adapter extends RecyclerView.Adapter<sevice_pro_Adapter.MyViewHolderAdapter> implements Filterable {

    public ArrayList<String> usernameList = new ArrayList<>();
    public ArrayList<String> villageList = new ArrayList<>();
    public ArrayList<String> talukaList = new ArrayList<>();
    public ArrayList<String> districtList = new ArrayList<>();

    private ArrayList<String> usernameListFull;
    private ArrayList<String> villageListFull;
    private ArrayList<String> talukaListFull;
    private ArrayList<String> districtListFull;

    Context context;
    Admin_Dashboard activity; // Marathi logic sathi

    public sevice_pro_Adapter(String[] username, String[] village,
                              String[] taluka, String[] dist, Context context) {

        if (username != null) usernameList.addAll(Arrays.asList(username));
        if (village != null) villageList.addAll(Arrays.asList(village));
        if (taluka != null) talukaList.addAll(Arrays.asList(taluka));
        if (dist != null) districtList.addAll(Arrays.asList(dist));

        this.usernameListFull = new ArrayList<>(usernameList);
        this.villageListFull = new ArrayList<>(villageList);
        this.talukaListFull = new ArrayList<>(talukaList);
        this.districtListFull = new ArrayList<>(districtList);

        this.context = context;
        // Context la Admin_Dashboard madhe cast karne
        if (context instanceof Admin_Dashboard) {
            this.activity = (Admin_Dashboard) context;
        }
    }

    @NonNull
    @Override
    public MyViewHolderAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.recyclerview_service_pro_list, parent, false);
        return new MyViewHolderAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolderAdapter holder, int position) {
        holder.username.setText(usernameList.get(position));
        holder.village.setText(villageList.get(position));
        holder.taluka.setText(talukaList.get(position));
        holder.district.setText(districtList.get(position));

        holder.itemView.setOnLongClickListener(v -> {
            // Activity check karne
            if (activity != null) {
                new AlertDialog.Builder(context)
                        .setTitle(activity.t("Delete User", "वापरकर्ता हटवा"))
                        .setMessage(activity.t("Do you want to delete this user?", "तुम्हाला हा वापरकर्ता हटवायचा आहे का?"))
                        .setPositiveButton(activity.t("Yes", "हो"), (dialog, which) -> {

                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION) {
                                String userToDelete = usernameList.get(currentPos);

                                // Database madhun delete
                                DBHelper db = new DBHelper(context);
                                db.deleteUser(userToDelete);

                                // List madhun remove
                                usernameList.remove(currentPos);
                                villageList.remove(currentPos);
                                talukaList.remove(currentPos);
                                districtList.remove(currentPos);

                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, getItemCount());

                                Toast.makeText(context, activity.t("Deleted successfully", "यशस्वीरित्या हटवले"), Toast.LENGTH_SHORT).show();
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
        return usernameList.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                ArrayList<String> filteredUsername = new ArrayList<>();
                ArrayList<String> filteredVillage = new ArrayList<>();
                ArrayList<String> filteredTaluka = new ArrayList<>();
                ArrayList<String> filteredDist = new ArrayList<>();

                if (constraint == null || constraint.length() == 0) {
                    filteredUsername.addAll(usernameListFull);
                    filteredVillage.addAll(villageListFull);
                    filteredTaluka.addAll(talukaListFull);
                    filteredDist.addAll(districtListFull);
                } else {
                    String filterPattern = constraint.toString().toLowerCase().trim();

                    for (int i = 0; i < usernameListFull.size(); i++) {
                        if (usernameListFull.get(i).toLowerCase().contains(filterPattern)) {
                            filteredUsername.add(usernameListFull.get(i));
                            filteredVillage.add(villageListFull.get(i));
                            filteredTaluka.add(talukaListFull.get(i));
                            filteredDist.add(districtListFull.get(i));
                        }
                    }
                }

                FilterResults results = new FilterResults();
                ArrayList<ArrayList<String>> combinedResults = new ArrayList<>();
                combinedResults.add(filteredUsername);
                combinedResults.add(filteredVillage);
                combinedResults.add(filteredTaluka);
                combinedResults.add(filteredDist);

                results.values = combinedResults;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                if (results.values != null) {
                    ArrayList<ArrayList<String>> data = (ArrayList<ArrayList<String>>) results.values;

                    usernameList.clear();
                    usernameList.addAll(data.get(0));

                    villageList.clear();
                    villageList.addAll(data.get(1));

                    talukaList.clear();
                    talukaList.addAll(data.get(2));

                    districtList.clear();
                    districtList.addAll(data.get(3));

                    notifyDataSetChanged();
                }
            }
        };
    }

    public static class MyViewHolderAdapter extends RecyclerView.ViewHolder {
        TextView username, village, taluka, district;
        public MyViewHolderAdapter(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.rv_username);
            village  = itemView.findViewById(R.id.rv_Village);
            taluka   = itemView.findViewById(R.id.rv_Taluka);
            district = itemView.findViewById(R.id.rv_Dist);
        }
    }
}