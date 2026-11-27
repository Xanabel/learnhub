package com.example.learnhub.controller;

import com.example.learnhub.service.LessonService;
import com.example.learnhub.service.LessonService.LessonDto;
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
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonDto createLesson(
            @PathVariable Long moduleId,
            @Valid @RequestBody LessonRequest request
    ) {
        return lessonService.createLesson(
                moduleId,
                request.title(),
                request.content(),
                request.videoUrl(),
                request.orderIndex()
        );
    }

    @GetMapping("/modules/{moduleId}/lessons")
    public List<LessonDto> getLessonsByModule(
            @PathVariable Long moduleId
    ) {
        return lessonService.getLessonsByModule(moduleId);
    }

    @GetMapping("/lessons/{id}")
    public LessonDto getLessonById(@PathVariable Long id) {
        return lessonService.getLessonById(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonDto updateLesson(
            @PathVariable Long id,
            @Valid @RequestBody LessonRequest request
    ) {
        return lessonService.updateLesson(
                id,
                request.title(),
                request.content(),
                request.videoUrl(),
                request.orderIndex()
        );
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
    }

    public record LessonRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank String content,
            @Size(max = 1000) String videoUrl,
            @NotNull @Positive Integer orderIndex
    ) {
    }
}
