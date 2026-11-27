package com.example.learnhub.controller;

import com.example.learnhub.service.SubmissionService;
import com.example.learnhub.service.SubmissionService.SubmissionDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(
            SubmissionService submissionService
    ) {
        this.submissionService = submissionService;
    }

    @PostMapping("/assignments/{assignmentId}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionDto submitAssignment(
            @PathVariable Long assignmentId,
            @Valid @RequestBody SubmissionRequest request
    ) {
        return submissionService.submitAssignment(
                assignmentId,
                request.studentId(),
                request.content()
        );
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public List<SubmissionDto> getSubmissionsByAssignment(
            @PathVariable Long assignmentId
    ) {
        return submissionService.getSubmissionsByAssignment(
                assignmentId
        );
    }

    @GetMapping("/students/{studentId}/submissions")
    public List<SubmissionDto> getSubmissionsByStudent(
            @PathVariable Long studentId
    ) {
        return submissionService.getSubmissionsByStudent(
                studentId
        );
    }

    @GetMapping("/submissions/{id}")
    public SubmissionDto getSubmissionById(
            @PathVariable Long id
    ) {
        return submissionService.getSubmissionById(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionDto gradeSubmission(
            @PathVariable Long id,
            @Valid @RequestBody GradeRequest request
    ) {
        return submissionService.gradeSubmission(
                id,
                request.teacherId(),
                request.score(),
                request.feedback()
        );
    }

    public record SubmissionRequest(
            @NotNull
            @Positive
            Long studentId,

            @NotBlank
            String content
    ) {
    }

    public record GradeRequest(
            @NotNull
            @Positive
            Long teacherId,

            @NotNull
            @Min(0)
            Integer score,

            @Size(max = 3000)
            String feedback
    ) {
    }
}

