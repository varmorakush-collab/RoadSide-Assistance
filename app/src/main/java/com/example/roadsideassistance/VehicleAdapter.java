package com.example.roadsideassistance;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.ViewHolder> {

    private final List<VehicleModel> vehicleList;
    private final OnVehicleActionListener listener;

    public interface OnVehicleActionListener {
        void onDeleteVehicle(VehicleModel vehicle, int position);
        void onSetDefaultVehicle(VehicleModel vehicle, int position);
    }

    public VehicleAdapter(List<VehicleModel> vehicleList, OnVehicleActionListener listener) {
        this.vehicleList = vehicleList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VehicleModel vehicle = vehicleList.get(position);
        holder.tvVehicleModel.setText(vehicle.getModel() != null ? vehicle.getModel() : "N/A");
        String numberStr = vehicle.getNumber() != null ? vehicle.getNumber() : "N/A";
        String typeStr = vehicle.getType() != null ? vehicle.getType() : "Car";
        holder.tvVehicleNumber.setText(numberStr + " • " + typeStr);

        if (vehicle.isDefault()) {
            holder.btnSetDefault.setText("DEFAULT ★");
            holder.btnSetDefault.setEnabled(false);
            holder.btnSetDefault.setTextColor(Color.parseColor("#10B981")); // success green
        } else {
            holder.btnSetDefault.setText("Set Default");
            holder.btnSetDefault.setEnabled(true);
            holder.btnSetDefault.setTextColor(Color.parseColor("#FF6B00")); // primary orange
            holder.btnSetDefault.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSetDefaultVehicle(vehicle, holder.getBindingAdapterPosition());
                }
            });
        }

        holder.btnDeleteVehicle.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteVehicle(vehicle, holder.getBindingAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return vehicleList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvVehicleModel, tvVehicleNumber;
        MaterialButton btnSetDefault;
        ImageButton btnDeleteVehicle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVehicleModel = itemView.findViewById(R.id.tvVehicleModel);
            tvVehicleNumber = itemView.findViewById(R.id.tvVehicleNumber);
            btnSetDefault = itemView.findViewById(R.id.btnSetDefault);
            btnDeleteVehicle = itemView.findViewById(R.id.btnDeleteVehicle);
        }
    }
}
