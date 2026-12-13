package com.campuskart.dto;

import com.campuskart.entity.Student;

import java.time.Instant;

public class StudentProfileDto {

    private Long id;
    private String fullName;
    private String email;
    private String studentId;
    private String collegeName;
    private String phoneNumber;
    private String department;
    private String campusArea;
    private String avatarUrl;
    private Instant createdAt;

    public static StudentProfileDto fromEntity(Student student) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.id = student.getId();
        dto.fullName = student.getFullName();
        dto.email = student.getEmail();
        dto.studentId = student.getStudentId();
        dto.collegeName = student.getCollegeName();
        dto.phoneNumber = student.getPhoneNumber();
        dto.department = student.getDepartment();
        dto.campusArea = student.getCampusArea();
        dto.avatarUrl = student.getAvatarUrl();
        dto.createdAt = student.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getDepartment() {
        return department;
    }

    public String getCampusArea() {
        return campusArea;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
