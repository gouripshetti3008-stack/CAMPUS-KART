package com.campuskart.service;

import com.campuskart.dto.AuthResponse;
import com.campuskart.dto.LoginRequest;
import com.campuskart.dto.RegisterRequest;
import com.campuskart.dto.StudentProfileDto;
import com.campuskart.entity.Student;
import com.campuskart.exception.ApiException;
import com.campuskart.repository.StudentRepository;
import com.campuskart.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        StudentRepository studentRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String cleanEmail = request.getEmail().trim().toLowerCase();
        String cleanStudentId = request.getStudentId().trim().toUpperCase();

        if (studentRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this college email already exists.");
        }
        if (studentRepository.existsByStudentIdIgnoreCase(cleanStudentId)) {
            throw new ApiException(HttpStatus.CONFLICT, "This student ID is already registered.");
        }

        Student student = new Student();
        student.setFullName(request.getFullName().trim());
        student.setEmail(cleanEmail);
        student.setStudentId(cleanStudentId);
        student.setCollegeName(request.getCollegeName().trim());
        student.setPhoneNumber(request.getPhoneNumber().trim());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setDepartment(
            request.getDepartment() != null && !request.getDepartment().isBlank()
                ? request.getDepartment().trim()
                : "Verified Campus Student"
        );
        student.setCampusArea(
            request.getCampusArea() != null && !request.getCampusArea().isBlank()
                ? request.getCampusArea().trim()
                : request.getCollegeName().trim()
        );
        student.setAvatarUrl("images/avatar-student.svg");

        Student saved = studentRepository.save(student);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, StudentProfileDto.fromEntity(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.resolveIdentifier();
        if (identifier.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter your college email or student ID.");
        }

        Student student = studentRepository.findByEmailIgnoreCase(identifier)
            .or(() -> studentRepository.findByStudentIdIgnoreCase(identifier))
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email/student ID or password."));

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email/student ID or password.");
        }

        String token = jwtService.generateToken(student);
        return new AuthResponse(token, StudentProfileDto.fromEntity(student));
    }

    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtService.revokeToken(authHeader.substring(7).trim());
        }
    }
}
