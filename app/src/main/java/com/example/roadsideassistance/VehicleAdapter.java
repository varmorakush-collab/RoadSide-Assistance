package com.example.roadsideassistance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.ViewHolder> {

    private final List<VehicleModel> vehicleList;
    private final OnVehicleActionListener listener;

    public interface OnVehicleActionListener {
        void onDeleteVehicle(VehicleModel vehicle, int position);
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
        holder.tvVehicleNumber.setText((vehicle.getNumber() != null ? vehicle.getNumber() : "N/A") + " • " + (vehicle.getType() != null ? vehicle.getType() : "Car"));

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
        ImageButton btnDeleteVehicle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVehicleModel = itemView.findViewById(R.id.tvVehicleModel);
            tvVehicleNumber = itemView.findViewById(R.id.tvVehicleNumber);
            btnDeleteVehicle = itemView.findViewById(R.id.btnDeleteVehicle);
        }
    }
}
