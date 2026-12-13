package com.campuskart.security;

import com.campuskart.entity.Student;
import com.campuskart.repository.StudentRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    public StudentUserDetailsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        Student student = studentRepository.findByEmailIgnoreCase(identifier)
            .or(() -> studentRepository.findByStudentIdIgnoreCase(identifier))
            .orElseThrow(() -> new UsernameNotFoundException("Student account not found."));

        return new User(
            student.getEmail(),
            student.getPassword(),
            List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
    }
}
