package com.example.techmanthan;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Events> eventList;

    public EventAdapter(List<Events> eventList) {
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.event_item, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Events event = eventList.get(position);
        holder.bind(event);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    // The ViewHolder class now handles the click to open the details activity
    class EventViewHolder extends RecyclerView.ViewHolder {
        private ImageView eventImageView;
        private TextView eventTitleTextView;
        private TextView eventDateTextView;
        private Chip branchChip;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            eventImageView = itemView.findViewById(R.id.eventImageView);
            eventTitleTextView = itemView.findViewById(R.id.eventTitleTextView);
            eventDateTextView = itemView.findViewById(R.id.eventDateTextView);

            // Set a click listener for the entire card
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                // Ensure the position is valid
                if (position != RecyclerView.NO_POSITION) {
                    Events clickedEvent = eventList.get(position);
                    Context context = itemView.getContext();

                    // Create an Intent to start EventDetailsActivity
                    Intent intent = new Intent(context, EventDetails.class);
                    // Pass the clicked event object to the details activity
                    intent.putExtra(EventDetails.EXTRA_EVENT, clickedEvent);

                    context.startActivity(intent);
                }
            });
        }

        public void bind(Events event) {
            eventTitleTextView.setText(event.getTitle());
            eventDateTextView.setText(event.getDate());
            branchChip.setText(event.getBranch());
            eventImageView.setImageResource(event.getImageResourceId());
        }
    }
}

