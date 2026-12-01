package com.example.roadsideassistance;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GarageAdapter extends RecyclerView.Adapter<GarageAdapter.ViewHolder> {

    private final List<GarageModel> garageList;
    private final OnMechanicActionListener listener;
    private Set<String> favoriteIds = new HashSet<>();

    public interface OnMechanicActionListener {
        void onRequestMechanic(GarageModel mechanic, int position);
        void onCallMechanic(GarageModel mechanic, int position);
        void onMechanicClick(GarageModel mechanic, int position);
        void onToggleFavorite(GarageModel mechanic, int position, boolean isFavorite);
    }

    public GarageAdapter(List<GarageModel> garageList) {
        this(garageList, null);
    }

    public GarageAdapter(List<GarageModel> garageList, OnMechanicActionListener listener) {
        this.garageList = garageList;
        this.listener = listener;
    }

    public void setFavoriteIds(Set<String> favoriteIds) {
        this.favoriteIds = favoriteIds != null ? favoriteIds : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_garage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GarageModel garage = garageList.get(position);
        holder.tvGarageName.setText(garage.getName() != null ? garage.getName() : "N/A");
        holder.tvServiceType.setText(garage.getServiceType() != null ? garage.getServiceType() : "General Mechanical Repairs");
        holder.tvAddress.setText("Address: " + (garage.getAddress() != null ? garage.getAddress() : "N/A"));
        holder.tvDistance.setText("Distance: " + (garage.getDistance() != null ? garage.getDistance() : "N/A"));
        holder.tvRating.setText(garage.getRating() != null ? garage.getRating() + " ★" : "4.9 ★");

        if (holder.tvAvailabilityBadge != null) {
            String status = garage.getAvailabilityStatus();
            holder.tvAvailabilityBadge.setText(status != null && !status.isEmpty() ? status : "AVAILABLE 24/7");
        }

        boolean isFav = garage.getId() != null && favoriteIds.contains(garage.getId());
        if (holder.ibFavorite != null) {
            if (isFav) {
                holder.ibFavorite.setImageResource(R.drawable.ic_heart_filled);
            } else {
                holder.ibFavorite.setImageResource(R.drawable.ic_heart_outline);
            }

            holder.ibFavorite.setOnClickListener(v -> {
                boolean newFavState = !favoriteIds.contains(garage.getId());
                if (newFavState) {
                    favoriteIds.add(garage.getId());
                    holder.ibFavorite.setImageResource(R.drawable.ic_heart_filled);
                } else {
                    favoriteIds.remove(garage.getId());
                    holder.ibFavorite.setImageResource(R.drawable.ic_heart_outline);
                }
                if (listener != null) {
                    listener.onToggleFavorite(garage, holder.getBindingAdapterPosition(), newFavState);
                }
            });
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMechanicClick(garage, holder.getBindingAdapterPosition());
            }
        });

        if (holder.btnRequestMechanic != null) {
            holder.btnRequestMechanic.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRequestMechanic(garage, holder.getBindingAdapterPosition());
                }
            });
        }

        holder.btnCallGarage.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallMechanic(garage, holder.getBindingAdapterPosition());
            } else if (garage.getPhone() != null && !garage.getPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + garage.getPhone()));
                holder.itemView.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return garageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvGarageName, tvServiceType, tvAddress, tvDistance, tvRating, tvAvailabilityBadge;
        MaterialButton btnCallGarage, btnRequestMechanic;
        ImageButton ibFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGarageName = itemView.findViewById(R.id.tvGarageName);
            tvServiceType = itemView.findViewById(R.id.tvServiceType);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvAvailabilityBadge = itemView.findViewById(R.id.tvAvailabilityBadge);
            btnCallGarage = itemView.findViewById(R.id.btnCallGarage);
            btnRequestMechanic = itemView.findViewById(R.id.btnRequestMechanic);
            ibFavorite = itemView.findViewById(R.id.ibFavorite);
        }
    }
}
