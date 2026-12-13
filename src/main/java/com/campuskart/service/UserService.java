package com.campuskart.service;

import com.campuskart.dto.StudentProfileDto;
import com.campuskart.dto.UpdateProfileRequest;
import com.campuskart.entity.Student;
import com.campuskart.exception.ApiException;
import com.campuskart.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final StudentRepository studentRepository;

    public UserService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public Student getCurrentStudent(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        String email = authentication.getName();
        return studentRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authenticated student account not found."));
    }

    @Transactional(readOnly = true)
    public StudentProfileDto getProfile(Authentication authentication) {
        return StudentProfileDto.fromEntity(getCurrentStudent(authentication));
    }

    @Transactional
    public StudentProfileDto updateProfile(Authentication authentication, UpdateProfileRequest request) {
        Student student = getCurrentStudent(authentication);
        String newEmail = request.getEmail().trim().toLowerCase();
        String newStudentId = request.getStudentId().trim().toUpperCase();

        studentRepository.findByEmailIgnoreCase(newEmail).ifPresent(existing -> {
            if (!existing.getId().equals(student.getId())) {
                throw new ApiException(HttpStatus.CONFLICT, "That college email is already used by another account.");
            }
        });

        studentRepository.findByStudentIdIgnoreCase(newStudentId).ifPresent(existing -> {
            if (!existing.getId().equals(student.getId())) {
                throw new ApiException(HttpStatus.CONFLICT, "That student ID is already used by another account.");
            }
        });

        student.setFullName(request.getFullName().trim());
        student.setEmail(newEmail);
        student.setStudentId(newStudentId);
        student.setCollegeName(request.getCollegeName().trim());
        student.setPhoneNumber(request.getPhoneNumber().trim());
        if (request.getDepartment() != null) {
            student.setDepartment(request.getDepartment().trim());
        }
        if (request.getCampusArea() != null) {
            student.setCampusArea(request.getCampusArea().trim());
        }

        Student saved = studentRepository.save(student);
        return StudentProfileDto.fromEntity(saved);
    }
}
