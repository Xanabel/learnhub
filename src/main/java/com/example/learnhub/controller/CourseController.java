package com.example.learnhub.controller;

import com.example.learnhub.service.CourseService;
import com.example.learnhub.service.CourseService.CourseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseDto> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public CourseDto getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDto createCourse(
            @Valid @RequestBody CourseRequest request
    ) {
        return courseService.createCourse(
                request.title(),
                request.description(),
                request.categoryId(),
                request.teacherId()
        );
    }

    @PutMapping("/{id}")
    public CourseDto updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request
    ) {
        return courseService.updateCourse(
                id,
                request.title(),
                request.description(),
                request.categoryId(),
                request.teacherId()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }

    public record CourseRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 3000) String description,
            @NotNull @Positive Long categoryId,
            @NotNull @Positive Long teacherId
    ) {
    }
}

