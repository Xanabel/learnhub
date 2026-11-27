package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Tag;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final CourseRepository courseRepository;

    public TagService(
            TagRepository tagRepository,
            CourseRepository courseRepository
    ) {
        this.tagRepository = tagRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public TagDto createTag(String name) {
        String normalizedName = name.trim();

        checkName(normalizedName, null);

        Tag tag = new Tag(normalizedName);

        return toDto(tagRepository.save(tag));
    }

    @Transactional(readOnly = true)
    public List<TagDto> getAllTags() {
        return tagRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Tag::getName))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagDto getTagById(Long id) {
        return toDto(findTag(id));
    }

    @Transactional
    public TagDto updateTag(Long id, String name) {
        Tag tag = findTag(id);
        String normalizedName = name.trim();

        checkName(normalizedName, id);

        tag.setName(normalizedName);

        return toDto(tagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = findTag(id);

        if (!tag.getCourses().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Сначала удалите тег из связанных курсов"
            );
        }

        tagRepository.delete(tag);
    }

    @Transactional
    public TagDto addTagToCourse(
            Long courseId,
            Long tagId
    ) {
        Course course = findCourse(courseId);
        Tag tag = findTag(tagId);

        if (course.getTags().contains(tag)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Этот тег уже добавлен к курсу"
            );
        }

        course.addTag(tag);

        courseRepository.save(course);

        return toDto(tag);
    }

    @Transactional
    public void removeTagFromCourse(
            Long courseId,
            Long tagId
    ) {
        Course course = findCourse(courseId);
        Tag tag = findTag(tagId);

        if (!course.getTags().contains(tag)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Тег не привязан к этому курсу"
            );
        }

        course.removeTag(tag);

        courseRepository.save(course);
    }

    @Transactional(readOnly = true)
    public List<TagDto> getTagsByCourse(Long courseId) {
        Course course = findCourse(courseId);

        return course.getTags()
                .stream()
                .sorted(Comparator.comparing(Tag::getName))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaggedCourseDto> getCoursesByTag(Long tagId) {
        Tag tag = findTag(tagId);

        return tag.getCourses()
                .stream()
                .sorted(Comparator.comparing(Course::getId))
                .map(course -> new TaggedCourseDto(
                        course.getId(),
                        course.getTitle()
                ))
                .toList();
    }

    private void checkName(
            String name,
            Long currentId
    ) {
        tagRepository.findByNameIgnoreCase(name)
                .filter(existing ->
                        !existing.getId().equals(currentId)
                )
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Тег с таким названием уже существует"
                    );
                });
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден: " + id
                ));
    }

    private Tag findTag(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тег не найден: " + id
                ));
    }

    private TagDto toDto(Tag tag) {
        return new TagDto(
                tag.getId(),
                tag.getName()
        );
    }

    public record TagDto(
            Long id,
            String name
    ) {
    }

    public record TaggedCourseDto(
            Long id,
            String title
    ) {
    }
}
