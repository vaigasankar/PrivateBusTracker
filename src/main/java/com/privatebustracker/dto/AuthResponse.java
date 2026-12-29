package com.privatebustracker.dto;

public class AuthResponse {

    private String token;
    private String username;
    private Long busId;
    private String role;

    public AuthResponse() {
    }

    public AuthResponse(String token, String username,
                        Long busId, String role) {
        this.token = token;
        this.username = username;
        this.busId = busId;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public Long getBusId() {
        return busId;
    }

    public String getRole() {
        return role;
    }
}