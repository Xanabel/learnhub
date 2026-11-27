package com.example.learnhub.controller;

import com.example.learnhub.service.AssignmentService;
import com.example.learnhub.service.AssignmentService.AssignmentDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(
            AssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/courses/{courseId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentDto createAssignment(
            @PathVariable Long courseId,
            @Valid @RequestBody AssignmentRequest request
    ) {
        return assignmentService.createAssignment(
                courseId,
                request.title(),
                request.description(),
                request.dueAt(),
                request.maxScore()
        );
    }

    @GetMapping("/courses/{courseId}/assignments")
    public List<AssignmentDto> getAssignmentsByCourse(
            @PathVariable Long courseId
    ) {
        return assignmentService.getAssignmentsByCourse(courseId);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentDto getAssignmentById(
            @PathVariable Long id
    ) {
        return assignmentService.getAssignmentById(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentDto updateAssignment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request
    ) {
        return assignmentService.updateAssignment(
                id,
                request.title(),
                request.description(),
                request.dueAt(),
                request.maxScore()
        );
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssignment(
            @PathVariable Long id
    ) {
        assignmentService.deleteAssignment(id);
    }

    public record AssignmentRequest(
            @NotBlank
            @Size(max = 200)
            String title,

            @NotBlank
            String description,

            @NotNull
            @Future
            LocalDateTime dueAt,

            @NotNull
            @Positive
            Integer maxScore
    ) {
    }
}

