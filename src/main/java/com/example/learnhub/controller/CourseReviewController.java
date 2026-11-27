package com.example.learnhub.controller;

import com.example.learnhub.service.CourseReviewService;
import com.example.learnhub.service.CourseReviewService.CourseReviewDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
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
public class CourseReviewController {

    private final CourseReviewService reviewService;

    public CourseReviewController(
            CourseReviewService reviewService
    ) {
        this.reviewService = reviewService;
    }

    @PostMapping("/courses/{courseId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseReviewDto createReview(
            @PathVariable Long courseId,
            @Valid @RequestBody ReviewRequest request
    ) {
        return reviewService.createReview(
                courseId,
                request.studentId(),
                request.rating(),
                request.reviewText()
        );
    }

    @GetMapping("/courses/{courseId}/reviews")
    public List<CourseReviewDto> getReviewsByCourse(
            @PathVariable Long courseId
    ) {
        return reviewService.getReviewsByCourse(courseId);
    }

    @GetMapping("/students/{studentId}/reviews")
    public List<CourseReviewDto> getReviewsByStudent(
            @PathVariable Long studentId
    ) {
        return reviewService.getReviewsByStudent(studentId);
    }

    @GetMapping("/reviews/{id}")
    public CourseReviewDto getReviewById(
            @PathVariable Long id
    ) {
        return reviewService.getReviewById(id);
    }

    @PutMapping("/reviews/{id}")
    public CourseReviewDto updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request
    ) {
        return reviewService.updateReview(
                id,
                request.studentId(),
                request.rating(),
                request.reviewText()
        );
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable Long id,
            @RequestParam Long studentId
    ) {
        reviewService.deleteReview(id, studentId);
    }

    public record ReviewRequest(
            @NotNull
            @Positive
            Long studentId,

            @NotNull
            @Min(1)
            @Max(5)
            Integer rating,

            @NotBlank
            @Size(max = 2000)
            String reviewText
    ) {
    }
}

