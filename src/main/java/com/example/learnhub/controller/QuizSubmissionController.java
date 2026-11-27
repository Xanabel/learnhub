package com.example.learnhub.controller;

import com.example.learnhub.service.QuizSubmissionService;
import com.example.learnhub.service.QuizSubmissionService.AnswerSelection;
import com.example.learnhub.service.QuizSubmissionService.QuizResultDto;
import com.example.learnhub.service.QuizSubmissionService.QuizViewDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    public QuizSubmissionController(
            QuizSubmissionService quizSubmissionService
    ) {
        this.quizSubmissionService = quizSubmissionService;
    }

    @GetMapping("/quizzes/{quizId}/take")
    public QuizViewDto getQuizForStudent(
            @PathVariable Long quizId
    ) {
        return quizSubmissionService.getQuizForStudent(quizId);
    }

    @PostMapping("/quizzes/{quizId}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResultDto submitQuiz(
            @PathVariable Long quizId,
            @Valid @RequestBody SubmitQuizRequest request
    ) {
        return quizSubmissionService.submitQuiz(
                quizId,
                request.studentId(),
                request.answers()
        );
    }

    @GetMapping("/quiz-submissions/{id}")
    public QuizResultDto getSubmissionById(
            @PathVariable Long id
    ) {
        return quizSubmissionService.getSubmissionById(id);
    }

    @GetMapping("/students/{studentId}/quiz-results")
    public List<QuizResultDto> getStudentResults(
            @PathVariable Long studentId
    ) {
        return quizSubmissionService.getStudentResults(studentId);
    }

    @GetMapping("/quizzes/{quizId}/results")
    public List<QuizResultDto> getQuizResults(
            @PathVariable Long quizId
    ) {
        return quizSubmissionService.getQuizResults(quizId);
    }

    public record SubmitQuizRequest(
            @NotNull
            @Positive
            Long studentId,

            @NotEmpty
            List<@Valid AnswerSelection> answers
    ) {
    }
}

