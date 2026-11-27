package com.example.learnhub.service;

import com.example.learnhub.entity.Category;
import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.CategoryRepository;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CourseService(
            CourseRepository courseRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository
    ) {
        this.courseRepository = courseRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CourseDto createCourse(
            String title,
            String description,
            Long categoryId,
            Long teacherId
    ) {
        Category category = findCategory(categoryId);
        User teacher = findTeacher(teacherId);

        Course course = new Course(
                title, description, category, teacher
        );

        return toDto(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDto getCourseById(Long id) {
        return toDto(findCourse(id));
    }

    @Transactional
    public CourseDto updateCourse(
            Long id,
            String title,
            String description,
            Long categoryId,
            Long teacherId
    ) {
        Course course = findCourse(id);

        course.setTitle(title);
        course.setDescription(description);
        course.setCategory(findCategory(categoryId));
        course.setTeacher(findTeacher(teacherId));

        return toDto(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourse(id);
        courseRepository.delete(course);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден: " + id
                ));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Категория не найдена: " + id
                ));
    }

    private User findTeacher(Long id) {
        User teacher = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Преподаватель не найден: " + id
                ));

        if (teacher.getRole() != UserRole.TEACHER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Пользователь не является преподавателем"
            );
        }

        return teacher;
    }

    private CourseDto toDto(Course course) {
        return new CourseDto(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory().getId(),
                course.getCategory().getName(),
                course.getTeacher().getId(),
                course.getTeacher().getName()
        );
    }

    public record CourseDto(
            Long id,
            String title,
            String description,
            Long categoryId,
            String categoryName,
            Long teacherId,
            String teacherName
    ) {
    }
}

