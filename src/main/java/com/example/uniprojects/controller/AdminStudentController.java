package com.example.uniprojects.controller;

import com.example.uniprojects.dto.StudentAdminResponse;
import com.example.uniprojects.dto.UpdateStudentStatusRequest;
import com.example.uniprojects.entity.User;
import com.example.uniprojects.enums.Role;
import com.example.uniprojects.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStudentController {

    private final UserRepository userRepository;

    // GET ALL STUDENTS WITH SEARCH AND PAGINATION
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<Page<StudentAdminResponse>> getStudents(

            @RequestParam(defaultValue = "") String keyword,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size

    ) {

        if (page < 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "Invalid page number"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "Page size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        String searchKeyword = keyword.trim();

        Page<User> students = userRepository.searchStudents(
                searchKeyword.isBlank() ? null : searchKeyword,
                Role.STUDENT,
                pageable
        );

        return ResponseEntity.ok(
                students.map(this::toResponse)
        );
    }

    // GET STUDENT DETAILS
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<StudentAdminResponse> getStudent(
            @PathVariable Long id
    ) {

        User student = findStudent(id);

        return ResponseEntity.ok(toResponse(student));
    }

    // ACTIVATE OR DEACTIVATE STUDENT
    @PatchMapping("/{id}/status")
    @Transactional
    public ResponseEntity<StudentAdminResponse> updateStudentStatus(

            @PathVariable Long id,

            @RequestBody UpdateStudentStatusRequest request

    ) {

        if (request == null || request.active() == null) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "Active status is required"
            );
        }

        User student = findStudent(id);

        student.setActive(request.active());

        User savedStudent = userRepository.save(student);

        return ResponseEntity.ok(toResponse(savedStudent));
    }

    private User findStudent(Long id) {

        User student = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND, "Student not found"
                        )
                );

        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    BAD_REQUEST, "The requested user is not a student"
            );
        }

        return student;
    }

    private StudentAdminResponse toResponse(User user) {

        return new StudentAdminResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getCollegeName(),
                user.getBranch(),
                user.getReferralCode(),
                user.getRole().name(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}