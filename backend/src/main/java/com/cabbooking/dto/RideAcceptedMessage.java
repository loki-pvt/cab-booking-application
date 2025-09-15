// src/main/java/com/cabbooking/dto/RideAcceptedMessage.java
package com.cabbooking.dto;

public class RideAcceptedMessage {
    private Long rideId;
    private Long driverId;
    private String driverName;
    private String vehicleType;
    private double totalFare;

    // ↘ getters & setters
    public Long getRideId()       { return rideId; }
    public void setRideId(Long v) { this.rideId = v; }

    public Long getDriverId()       { return driverId; }
    public void setDriverId(Long v) { this.driverId = v; }

    public String getDriverName()         { return driverName; }
    public void setDriverName(String v)   { this.driverName = v; }

    public String getVehicleType()        { return vehicleType; }
    public void setVehicleType(String v)  { this.vehicleType = v; }

    public double getTotalFare()          { return totalFare; }
    public void setTotalFare(double v)    { this.totalFare = v; }
}
