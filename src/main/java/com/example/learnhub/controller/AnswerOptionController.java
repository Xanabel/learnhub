package com.example.learnhub.controller;

import com.example.learnhub.service.AnswerOptionService;
import com.example.learnhub.service.AnswerOptionService.AnswerOptionDto;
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
public class AnswerOptionController {

    private final AnswerOptionService answerOptionService;

    public AnswerOptionController(
            AnswerOptionService answerOptionService
    ) {
        this.answerOptionService = answerOptionService;
    }

    @PostMapping("/questions/{questionId}/options")
    @ResponseStatus(HttpStatus.CREATED)
    public AnswerOptionDto createAnswerOption(
            @PathVariable Long questionId,
            @Valid @RequestBody AnswerOptionRequest request
    ) {
        return answerOptionService.createAnswerOption(
                questionId,
                request.optionText(),
                request.correct(),
                request.orderIndex()
        );
    }

    @GetMapping("/questions/{questionId}/options")
    public List<AnswerOptionDto> getOptionsByQuestion(
            @PathVariable Long questionId
    ) {
        return answerOptionService.getOptionsByQuestion(
                questionId
        );
    }

    @GetMapping("/answer-options/{id}")
    public AnswerOptionDto getOptionById(
            @PathVariable Long id
    ) {
        return answerOptionService.getOptionById(id);
    }

    @PutMapping("/answer-options/{id}")
    public AnswerOptionDto updateAnswerOption(
            @PathVariable Long id,
            @Valid @RequestBody AnswerOptionRequest request
    ) {
        return answerOptionService.updateAnswerOption(
                id,
                request.optionText(),
                request.correct(),
                request.orderIndex()
        );
    }

    @DeleteMapping("/answer-options/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnswerOption(
            @PathVariable Long id
    ) {
        answerOptionService.deleteAnswerOption(id);
    }

    public record AnswerOptionRequest(
            @NotBlank
            @Size(max = 1000)
            String optionText,

            @NotNull
            Boolean correct,

            @NotNull
            @Positive
            Integer orderIndex
    ) {
    }
}
