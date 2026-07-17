package com.auction.dto;

public class VerifyTOTPRequest {
    private String email;
    private String code; // 6‑digit code from authenticator app

    public VerifyTOTPRequest() {}

    public VerifyTOTPRequest(String email, String code) {
        this.email = email;
        this.code = code;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
