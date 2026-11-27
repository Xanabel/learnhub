package com.example.learnhub.service;

import com.example.learnhub.entity.Assignment;
import com.example.learnhub.entity.Course;
import com.example.learnhub.repository.AssignmentRepository;
import com.example.learnhub.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            CourseRepository courseRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public AssignmentDto createAssignment(
            Long courseId,
            String title,
            String description,
            LocalDateTime dueAt,
            Integer maxScore
    ) {
        Course course = findCourse(courseId);

        Assignment assignment = new Assignment(
                title,
                description,
                dueAt,
                maxScore,
                course
        );

        return toDto(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> getAssignmentsByCourse(
            Long courseId
    ) {
        findCourse(courseId);

        return assignmentRepository
                .findByCourseIdOrderByIdAsc(courseId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssignmentDto getAssignmentById(Long id) {
        return toDto(findAssignment(id));
    }

    @Transactional
    public AssignmentDto updateAssignment(
            Long id,
            String title,
            String description,
            LocalDateTime dueAt,
            Integer maxScore
    ) {
        Assignment assignment = findAssignment(id);

        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setDueAt(dueAt);
        assignment.setMaxScore(maxScore);

        return toDto(assignmentRepository.save(assignment));
    }

    @Transactional
    public void deleteAssignment(Long id) {
        Assignment assignment = findAssignment(id);
        assignmentRepository.delete(assignment);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден: " + id
                ));
    }

    private Assignment findAssignment(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Домашнее задание не найдено: " + id
                ));
    }

    private AssignmentDto toDto(Assignment assignment) {
        return new AssignmentDto(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDueAt(),
                assignment.getMaxScore(),
                assignment.getCourse().getId(),
                assignment.getCourse().getTitle()
        );
    }

    public record AssignmentDto(
            Long id,
            String title,
            String description,
            LocalDateTime dueAt,
            Integer maxScore,
            Long courseId,
            String courseTitle
    ) {
    }
}

