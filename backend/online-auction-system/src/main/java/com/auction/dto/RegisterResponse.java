package com.auction.dto;

public class RegisterResponse {
    private String message;
    private String qrUrl; // may be null if error

    public RegisterResponse() {}

    public RegisterResponse(String message, String qrUrl) {
        this.message = message;
        this.qrUrl = qrUrl;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getQrUrl() {
        return qrUrl;
    }

    public void setQrUrl(String qrUrl) {
        this.qrUrl = qrUrl;
    }
}
