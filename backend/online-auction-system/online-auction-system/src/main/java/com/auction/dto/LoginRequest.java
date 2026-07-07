package com.auction.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username; // can accept username or email
    private String password;
}
