package com.example.roadsideassistance;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class SelectMechanicAdapter extends RecyclerView.Adapter<SelectMechanicAdapter.ViewHolder> {

    private final List<GarageModel> mechanicList;
    private final OnMechanicSelectedListener listener;
    private int selectedPosition = 0; // Default select first mechanic

    public interface OnMechanicSelectedListener {
        void onMechanicSelected(GarageModel mechanic);
    }

    public SelectMechanicAdapter(List<GarageModel> mechanicList, OnMechanicSelectedListener listener) {
        this.mechanicList = mechanicList;
        this.listener = listener;
        if (!mechanicList.isEmpty() && listener != null) {
            listener.onMechanicSelected(mechanicList.get(0));
        }
    }

    public GarageModel getSelectedMechanic() {
        if (selectedPosition >= 0 && selectedPosition < mechanicList.size()) {
            return mechanicList.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_mechanic, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GarageModel model = mechanicList.get(position);
        holder.tvMechanicName.setText(model.getName() != null ? model.getName() : "N/A");
        holder.tvMechanicSpecialty.setText(model.getServiceType() != null ? model.getServiceType() : "General Repairs");
        holder.tvMechanicDistance.setText((model.getDistance() != null ? model.getDistance() : "Near you") + " • " + (model.getAddress() != null ? model.getAddress() : ""));
        holder.tvMechanicRating.setText(model.getRating() != null ? model.getRating() + " ★" : "4.9 ★");

        boolean isSelected = (position == selectedPosition);
        holder.rbSelectMechanic.setChecked(isSelected);

        if (isSelected) {
            holder.cardMechanicItem.setStrokeColor(Color.parseColor("#FF6B00")); // Orange focus
            holder.cardMechanicItem.setStrokeWidth(4);
        } else {
            holder.cardMechanicItem.setStrokeColor(Color.parseColor("#CBD5E1"));
            holder.cardMechanicItem.setStrokeWidth(2);
        }

        View.OnClickListener clickListener = v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getBindingAdapterPosition();
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);

            if (listener != null && selectedPosition >= 0 && selectedPosition < mechanicList.size()) {
                listener.onMechanicSelected(mechanicList.get(selectedPosition));
            }
        };

        holder.itemView.setOnClickListener(clickListener);
        holder.rbSelectMechanic.setOnClickListener(clickListener);
    }

    @Override
    public int getItemCount() {
        return mechanicList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardMechanicItem;
        RadioButton rbSelectMechanic;
        TextView tvMechanicName, tvMechanicSpecialty, tvMechanicDistance, tvMechanicRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardMechanicItem = itemView.findViewById(R.id.cardMechanicItem);
            rbSelectMechanic = itemView.findViewById(R.id.rbSelectMechanic);
            tvMechanicName = itemView.findViewById(R.id.tvMechanicName);
            tvMechanicSpecialty = itemView.findViewById(R.id.tvMechanicSpecialty);
            tvMechanicDistance = itemView.findViewById(R.id.tvMechanicDistance);
            tvMechanicRating = itemView.findViewById(R.id.tvMechanicRating);
        }
    }
}
