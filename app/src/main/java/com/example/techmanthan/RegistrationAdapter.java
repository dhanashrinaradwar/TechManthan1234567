package com.example.techmanthan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RegistrationAdapter extends RecyclerView.Adapter<RegistrationAdapter.ViewHolder> {

    private List<RegistrationModel> registrationList;

    public RegistrationAdapter(List<RegistrationModel> registrationList) {
        this.registrationList = registrationList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.registration_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RegistrationModel model = registrationList.get(position);
        holder.tvStudentName.setText("Student: " + model.getStudentName());
        holder.tvEventTitle.setText("Event: " + model.getEventTitle());
        holder.tvBranch.setText("Branch: " + model.getBranch());
        holder.tvStatus.setText("Status: " + model.getPaymentStatus());
    }

    @Override
    public int getItemCount() {
        return registrationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvEventTitle, tvBranch, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvRegStudentName);
            tvEventTitle = itemView.findViewById(R.id.tvRegEventTitle);
            tvBranch = itemView.findViewById(R.id.tvRegBranch);
            tvStatus = itemView.findViewById(R.id.tvRegStatus);
        }
    }
}