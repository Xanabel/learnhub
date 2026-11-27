package com.example.learnhub.controller;

import com.example.learnhub.service.QuestionService;
import com.example.learnhub.service.QuestionService.QuestionDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(
            QuestionService questionService
    ) {
        this.questionService = questionService;
    }

    @PostMapping("/quizzes/{quizId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDto createQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuestionRequest request
    ) {
        return questionService.createQuestion(
                quizId,
                request.questionText(),
                request.orderIndex()
        );
    }

    @GetMapping("/quizzes/{quizId}/questions")
    public List<QuestionDto> getQuestionsByQuiz(
            @PathVariable Long quizId
    ) {
        return questionService.getQuestionsByQuiz(quizId);
    }

    @GetMapping("/questions/{id}")
    public QuestionDto getQuestionById(
            @PathVariable Long id
    ) {
        return questionService.getQuestionById(id);
    }

    @PutMapping("/questions/{id}")
    public QuestionDto updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request
    ) {
        return questionService.updateQuestion(
                id,
                request.questionText(),
                request.orderIndex()
        );
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(
            @PathVariable Long id
    ) {
        questionService.deleteQuestion(id);
    }

    public record QuestionRequest(
            @NotBlank
            @Size(max = 2000)
            String questionText,

            @NotNull
            @Positive
            Integer orderIndex
    ) {
    }
}
