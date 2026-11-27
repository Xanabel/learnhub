package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Module;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.ModuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    public ModuleService(
            ModuleRepository moduleRepository,
            CourseRepository courseRepository
    ) {
        this.moduleRepository = moduleRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public ModuleDto createModule(
            Long courseId,
            String title,
            String description,
            Integer orderIndex
    ) {
        Course course = findCourse(courseId);

        checkOrder(courseId, orderIndex, null);

        Module module = new Module(
                title, description, orderIndex, course
        );

        return toDto(moduleRepository.save(module));
    }

    @Transactional(readOnly = true)
    public List<ModuleDto> getModulesByCourse(Long courseId) {
        findCourse(courseId);

        return moduleRepository
                .findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ModuleDto getModuleById(Long id) {
        return toDto(findModule(id));
    }

    @Transactional
    public ModuleDto updateModule(
            Long id,
            String title,
            String description,
            Integer orderIndex
    ) {
        Module module = findModule(id);

        checkOrder(module.getCourse().getId(), orderIndex, id);

        module.setTitle(title);
        module.setDescription(description);
        module.setOrderIndex(orderIndex);

        return toDto(moduleRepository.save(module));
    }

    @Transactional
    public void deleteModule(Long id) {
        Module module = findModule(id);
        moduleRepository.delete(module);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден: " + id
                ));
    }

    private Module findModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Модуль не найден: " + id
                ));
    }

    private void checkOrder(
            Long courseId,
            Integer orderIndex,
            Long currentId
    ) {
        moduleRepository.findByCourseIdAndOrderIndex(
                courseId, orderIndex
        ).filter(existing ->
                !existing.getId().equals(currentId)
        ).ifPresent(existing -> {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Модуль с таким порядковым номером уже существует"
            );
        });
    }

    private ModuleDto toDto(Module module) {
        return new ModuleDto(
                module.getId(),
                module.getTitle(),
                module.getDescription(),
                module.getOrderIndex(),
                module.getCourse().getId()
        );
    }

    public record ModuleDto(
            Long id,
            String title,
            String description,
            Integer orderIndex,
            Long courseId
    ) {
    }
}

