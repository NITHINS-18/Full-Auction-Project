package com.auction.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class DeliveryAddress {
    private String fullName;
    private String mobileNumber;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;

    public DeliveryAddress() {}

    public DeliveryAddress(String fullName, String mobileNumber, String addressLine, String city, String state, String pincode) {
        this.fullName = fullName;
        this.mobileNumber = mobileNumber;
        this.addressLine = addressLine;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    // Getters and setters
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
}
