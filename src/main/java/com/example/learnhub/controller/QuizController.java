package com.example.learnhub.controller;

import com.example.learnhub.service.QuizService;
import com.example.learnhub.service.QuizService.QuizDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/modules/{moduleId}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizDto createQuiz(
            @PathVariable Long moduleId,
            @Valid @RequestBody QuizRequest request
    ) {
        return quizService.createQuiz(
                moduleId,
                request.title(),
                request.description(),
                request.passingScore()
        );
    }

    @GetMapping("/modules/{moduleId}/quizzes")
    public List<QuizDto> getQuizzesByModule(
            @PathVariable Long moduleId
    ) {
        return quizService.getQuizzesByModule(moduleId);
    }

    @GetMapping("/quizzes/{id}")
    public QuizDto getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id);
    }

    @PutMapping("/quizzes/{id}")
    public QuizDto updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizRequest request
    ) {
        return quizService.updateQuiz(
                id,
                request.title(),
                request.description(),
                request.passingScore()
        );
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
    }

    public record QuizRequest(
            @NotBlank
            @Size(max = 200)
            String title,

            @Size(max = 2000)
            String description,

            @NotNull
            @Min(0)
            @Max(100)
            Integer passingScore
    ) {
    }
}
