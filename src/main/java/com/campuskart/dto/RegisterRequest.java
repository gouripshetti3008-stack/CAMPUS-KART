package com.campuskart.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters.")
    private String fullName;

    @NotBlank(message = "College email is required.")
    @Email(message = "Please provide a valid college email address.")
    @Size(max = 160, message = "Email cannot exceed 160 characters.")
    private String email;

    @NotBlank(message = "Student ID is required.")
    @Pattern(regexp = "^[a-zA-Z0-9_-]{4,40}$", message = "Student ID must be 4-40 alphanumeric characters.")
    private String studentId;

    @NotBlank(message = "College name is required.")
    @Size(min = 3, max = 180, message = "College name must be between 3 and 180 characters.")
    private String collegeName;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9+\\-\\s]{10,20}$", message = "Please enter a valid 10-digit phone number.")
    private String phoneNumber;

    @NotBlank(message = "Password is required.")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters.")
    private String password;

    private String department;
    private String campusArea;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCampusArea() {
        return campusArea;
    }

    public void setCampusArea(String campusArea) {
        this.campusArea = campusArea;
    }
}
