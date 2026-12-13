package com.campuskart.dto;

public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private StudentProfileDto student;

    public AuthResponse(String token, StudentProfileDto student) {
        this.token = token;
        this.student = student;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public StudentProfileDto getStudent() {
        return student;
    }
}
