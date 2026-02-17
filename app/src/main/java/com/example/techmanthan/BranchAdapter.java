package com.example.techmanthan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class BranchAdapter extends RecyclerView.Adapter<BranchAdapter.BranchViewHolder> {

    private List<Branch> branchList;
    private OnBranchClickListener listener;

    public interface OnBranchClickListener {
        void onBranchClick(Branch branch);
    }

    public BranchAdapter(List<Branch> branchList, OnBranchClickListener listener) {
        this.branchList = branchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BranchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.branch_item, parent, false);
        return new BranchViewHolder(view);
    }

    // BranchAdapter.java ki onBindViewHolder method mein ye badlav karein:
    @Override
    public void onBindViewHolder(@NonNull BranchViewHolder holder, int position) {
        Branch branch = branchList.get(position);
        holder.branchName.setText(branch.getName());

        // Ab seedha drawable ID use hogi
        holder.branchIcon.setImageResource(branch.getIcon());

        holder.itemView.setOnClickListener(v -> listener.onBranchClick(branch));
    }

    @Override
    public int getItemCount() {
        return branchList == null ? 0 : branchList.size();
    }

    public static class BranchViewHolder extends RecyclerView.ViewHolder {
        ImageView branchIcon;
        TextView branchName;

        public BranchViewHolder(@NonNull View itemView) {
            super(itemView);
            branchIcon = itemView.findViewById(R.id.branchIcon);
            branchName = itemView.findViewById(R.id.branchName);
        }
    }
}