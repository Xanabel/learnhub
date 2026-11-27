package com.example.learnhub.service;

import com.example.learnhub.entity.Lesson;
import com.example.learnhub.entity.Module;
import com.example.learnhub.repository.LessonRepository;
import com.example.learnhub.repository.ModuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    public LessonService(
            LessonRepository lessonRepository,
            ModuleRepository moduleRepository
    ) {
        this.lessonRepository = lessonRepository;
        this.moduleRepository = moduleRepository;
    }

    @Transactional
    public LessonDto createLesson(
            Long moduleId,
            String title,
            String content,
            String videoUrl,
            Integer orderIndex
    ) {
        Module module = findModule(moduleId);

        checkOrder(moduleId, orderIndex, null);

        Lesson lesson = new Lesson(
                title,
                content,
                videoUrl,
                orderIndex,
                module
        );

        return toDto(lessonRepository.save(lesson));
    }

    @Transactional(readOnly = true)
    public List<LessonDto> getLessonsByModule(Long moduleId) {
        findModule(moduleId);

        return lessonRepository
                .findByModuleIdOrderByOrderIndexAsc(moduleId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public LessonDto getLessonById(Long id) {
        return toDto(findLesson(id));
    }

    @Transactional
    public LessonDto updateLesson(
            Long id,
            String title,
            String content,
            String videoUrl,
            Integer orderIndex
    ) {
        Lesson lesson = findLesson(id);

        checkOrder(
                lesson.getModule().getId(),
                orderIndex,
                id
        );

        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);
        lesson.setOrderIndex(orderIndex);

        return toDto(lessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long id) {
        Lesson lesson = findLesson(id);
        lessonRepository.delete(lesson);
    }

    private Module findModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Модуль не найден: " + id
                ));
    }

    private Lesson findLesson(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Урок не найден: " + id
                ));
    }

    private void checkOrder(
            Long moduleId,
            Integer orderIndex,
            Long currentId
    ) {
        lessonRepository.findByModuleIdAndOrderIndex(
                moduleId,
                orderIndex
        ).filter(existing ->
                !existing.getId().equals(currentId)
        ).ifPresent(existing -> {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Урок с таким номером уже существует"
            );
        });
    }

    private LessonDto toDto(Lesson lesson) {
        return new LessonDto(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getContent(),
                lesson.getVideoUrl(),
                lesson.getOrderIndex(),
                lesson.getModule().getId()
        );
    }

    public record LessonDto(
            Long id,
            String title,
            String content,
            String videoUrl,
            Integer orderIndex,
            Long moduleId
    ) {
    }
}

