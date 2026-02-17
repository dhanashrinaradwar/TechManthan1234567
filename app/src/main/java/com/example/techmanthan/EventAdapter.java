package com.example.techmanthan;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<EventModel> eventList;
    private boolean isAdmin;
    private OnEventDeleteListener deleteListener;

    // Interface for Admin actions
    public interface OnEventDeleteListener {
        void onDeleteClick(int position);
    }

    // Student version constructor
    public EventAdapter(List<EventModel> eventList) {
        this.eventList = eventList;
        this.isAdmin = false;
    }

    // Admin version constructor
    public EventAdapter(List<EventModel> eventList, boolean isAdmin, OnEventDeleteListener listener) {
        this.eventList = eventList;
        this.isAdmin = isAdmin;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        EventModel event = eventList.get(position);

        // --- Data Binding with Strict Null Checks ---
        // Agar event.getTitle() null hoga toh "No Title" dikhayega
        String title = (event.getTitle() != null && !event.getTitle().isEmpty()) ? event.getTitle() : "No Title";
        String date = (event.getDate() != null && !event.getDate().isEmpty()) ? event.getDate() : "No Date";
        String price = (event.getPrice() != null && !event.getPrice().isEmpty()) ? event.getPrice() : "0";

        holder.title.setText(title);
        holder.date.setText(date);
        holder.feeTxt.setText("Fee: ₹" + price);

        if (isAdmin) {
            // --- Admin Mode ---
            holder.deleteBtn.setVisibility(View.VISIBLE);
            holder.editBtn.setVisibility(View.VISIBLE);

            holder.deleteBtn.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(holder.getAdapterPosition());
                }
            });

            holder.editBtn.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), AddEventActivity.class);
                intent.putExtra("IS_EDIT", true);
                intent.putExtra("DOC_ID", event.getDocId());
                intent.putExtra("TITLE", title);
                intent.putExtra("DATE", date);
                intent.putExtra("PRICE", price);
                intent.putExtra("DESC", event.getDescription());
                intent.putExtra("BRANCH", event.getBranch());
                v.getContext().startActivity(intent);
            });

        } else {
            // --- Student Mode ---
            holder.deleteBtn.setVisibility(View.GONE);
            holder.editBtn.setVisibility(View.GONE);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), RegistrationActivity.class);
                intent.putExtra("EVENT_NAME", title);
                intent.putExtra("EVENT_FEE", price);
                v.getContext().startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return (eventList != null) ? eventList.size() : 0;
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, feeTxt;
        ImageView deleteBtn, editBtn;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.eventTitle);
            date = itemView.findViewById(R.id.eventDate);
            feeTxt = itemView.findViewById(R.id.eventFee);
            deleteBtn = itemView.findViewById(R.id.deleteEventBtn);
            editBtn = itemView.findViewById(R.id.editEventBtn);
        }
    }
}