package com.auction.dto;

public class DeliveryStatusUpdateDTO {
    private String status; // should match DeliveryStatus enum name
    private String trackingNumber;

    public DeliveryStatusUpdateDTO() {}

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
}
