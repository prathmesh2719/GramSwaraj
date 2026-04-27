package com.example.gramswaraj;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DocViewAdapter extends RecyclerView.Adapter<DocViewAdapter.ViewHolder> {

    List<DocumentModel> list;
    Context context;

    public DocViewAdapter(List<DocumentModel> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_doc_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DocumentModel model = list.get(position);
        holder.txtDocName.setText(model.getDocName());

        // URI वरून फोटो दाखवणे
        if (model.getFilePath() != null) {
            holder.imgDoc.setImageURI(Uri.parse(model.getFilePath()));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgDoc;
        TextView txtDocName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDoc = itemView.findViewById(R.id.imgDocPreview);
            txtDocName = itemView.findViewById(R.id.txtDocName);
        }
    }
}