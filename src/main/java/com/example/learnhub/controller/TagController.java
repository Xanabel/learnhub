package com.example.learnhub.controller;

import com.example.learnhub.service.TagService;
import com.example.learnhub.service.TagService.TagDto;
import com.example.learnhub.service.TagService.TaggedCourseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagDto createTag(
            @Valid @RequestBody TagRequest request
    ) {
        return tagService.createTag(request.name());
    }

    @GetMapping("/tags")
    public List<TagDto> getAllTags() {
        return tagService.getAllTags();
    }

    @GetMapping("/tags/{id}")
    public TagDto getTagById(
            @PathVariable Long id
    ) {
        return tagService.getTagById(id);
    }

    @PutMapping("/tags/{id}")
    public TagDto updateTag(
            @PathVariable Long id,
            @Valid @RequestBody TagRequest request
    ) {
        return tagService.updateTag(
                id,
                request.name()
        );
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(
            @PathVariable Long id
    ) {
        tagService.deleteTag(id);
    }

    @PostMapping("/courses/{courseId}/tags/{tagId}")
    @ResponseStatus(HttpStatus.CREATED)
    public TagDto addTagToCourse(
            @PathVariable Long courseId,
            @PathVariable Long tagId
    ) {
        return tagService.addTagToCourse(
                courseId,
                tagId
        );
    }

    @DeleteMapping("/courses/{courseId}/tags/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTagFromCourse(
            @PathVariable Long courseId,
            @PathVariable Long tagId
    ) {
        tagService.removeTagFromCourse(
                courseId,
                tagId
        );
    }

    @GetMapping("/courses/{courseId}/tags")
    public List<TagDto> getTagsByCourse(
            @PathVariable Long courseId
    ) {
        return tagService.getTagsByCourse(courseId);
    }

    @GetMapping("/tags/{tagId}/courses")
    public List<TaggedCourseDto> getCoursesByTag(
            @PathVariable Long tagId
    ) {
        return tagService.getCoursesByTag(tagId);
    }

    public record TagRequest(
            @NotBlank
            @Size(max = 60)
            String name
    ) {
    }
}

