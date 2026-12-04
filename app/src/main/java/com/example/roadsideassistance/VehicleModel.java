package com.example.roadsideassistance;

public class VehicleModel {
    private String vehicleId;
    private String userId;
    private String model;
    private String number;
    private String type;
    private boolean isDefault;

    public VehicleModel() {
        // Default constructor for Firebase
    }

    public VehicleModel(String vehicleId, String userId, String model, String number, String type, boolean isDefault) {
        this.vehicleId = vehicleId;
        this.userId = userId;
        this.model = model;
        this.number = number;
        this.type = type;
        this.isDefault = isDefault;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }
}
