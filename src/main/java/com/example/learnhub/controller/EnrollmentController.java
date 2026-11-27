package com.example.learnhub.controller;

import com.example.learnhub.service.EnrollmentService;
import com.example.learnhub.service.EnrollmentService.EnrollmentDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(
            EnrollmentService enrollmentService
    ) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/courses/{courseId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentDto enrollStudent(
            @PathVariable Long courseId,
            @Valid @RequestBody EnrollmentRequest request
    ) {
        return enrollmentService.enrollStudent(
                request.studentId(),
                courseId
        );
    }

    @GetMapping("/courses/{courseId}/enrollments")
    public List<EnrollmentDto> getCourseEnrollments(
            @PathVariable Long courseId
    ) {
        return enrollmentService.getCourseEnrollments(courseId);
    }

    @GetMapping("/students/{studentId}/enrollments")
    public List<EnrollmentDto> getStudentEnrollments(
            @PathVariable Long studentId
    ) {
        return enrollmentService.getStudentEnrollments(studentId);
    }

    @DeleteMapping(
            "/courses/{courseId}/enrollments/{studentId}"
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenrollStudent(
            @PathVariable Long courseId,
            @PathVariable Long studentId
    ) {
        enrollmentService.unenrollStudent(
                studentId,
                courseId
        );
    }

    public record EnrollmentRequest(
            @NotNull @Positive Long studentId
    ) {
    }
}

