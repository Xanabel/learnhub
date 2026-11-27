package com.example.learnhub.controller;

import com.example.learnhub.service.ModuleService;
import com.example.learnhub.service.ModuleService.ModuleDto;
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
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleDto createModule(
            @PathVariable Long courseId,
            @Valid @RequestBody ModuleRequest request
    ) {
        return moduleService.createModule(
                courseId,
                request.title(),
                request.description(),
                request.orderIndex()
        );
    }

    @GetMapping("/courses/{courseId}/modules")
    public List<ModuleDto> getModulesByCourse(
            @PathVariable Long courseId
    ) {
        return moduleService.getModulesByCourse(courseId);
    }

    @GetMapping("/modules/{id}")
    public ModuleDto getModuleById(@PathVariable Long id) {
        return moduleService.getModuleById(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleDto updateModule(
            @PathVariable Long id,
            @Valid @RequestBody ModuleRequest request
    ) {
        return moduleService.updateModule(
                id,
                request.title(),
                request.description(),
                request.orderIndex()
        );
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
    }

    public record ModuleRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String description,
            @NotNull @Positive Integer orderIndex
    ) {
    }
}

