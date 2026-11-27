package com.example.learnhub;

import com.example.learnhub.entity.Category;
import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.Lesson;
import com.example.learnhub.entity.Module;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.CategoryRepository;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.LessonRepository;
import com.example.learnhub.repository.ModuleRepository;
import com.example.learnhub.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LearnHubCrudIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldUpdateCourseAndReadChangesFromDatabase() {
        Course course = createCourse();
        Long courseId = course.getId();

        entityManager.flush();
        entityManager.clear();

        Course existingCourse = courseRepository
                .findById(courseId)
                .orElseThrow();

        existingCourse.setTitle("Updated Java Course");
        existingCourse.setDescription("Updated course description");

        courseRepository.saveAndFlush(existingCourse);
        entityManager.clear();

        Course updatedCourse = courseRepository
                .findById(courseId)
                .orElseThrow();

        assertEquals(
                "Updated Java Course",
                updatedCourse.getTitle()
        );

        assertEquals(
                "Updated course description",
                updatedCourse.getDescription()
        );
    }

    @Test
    void shouldDeleteEnrollmentWithoutDeletingStudentOrCourse() {
        Course course = createCourse();
        User student = createUser(UserRole.STUDENT);

        Enrollment enrollment = new Enrollment(student, course);
        enrollmentRepository.saveAndFlush(enrollment);

        Long enrollmentId = enrollment.getId();
        Long studentId = student.getId();
        Long courseId = course.getId();

        entityManager.clear();

        enrollmentRepository.deleteById(enrollmentId);
        enrollmentRepository.flush();

        entityManager.clear();

        assertFalse(enrollmentRepository.existsById(enrollmentId));
        assertTrue(userRepository.existsById(studentId));
        assertTrue(courseRepository.existsById(courseId));
    }

    @Test
    void shouldCascadeDeleteModulesAndLessonsWhenCourseDeleted() {
        Course course = createCourseWithLesson(
                "Java Introduction",
                "Hello World"
        );

        Long courseId = course.getId();

        Module module = course.getModules().getFirst();
        Lesson lesson = module.getLessons().getFirst();

        Long moduleId = module.getId();
        Long lessonId = lesson.getId();

        assertNotNull(courseId);
        assertNotNull(moduleId);
        assertNotNull(lessonId);

        entityManager.clear();

        assertTrue(courseRepository.existsById(courseId));
        assertTrue(moduleRepository.existsById(moduleId));
        assertTrue(lessonRepository.existsById(lessonId));

        courseRepository.deleteById(courseId);
        courseRepository.flush();

        entityManager.clear();

        assertFalse(courseRepository.existsById(courseId));
        assertFalse(moduleRepository.existsById(moduleId));
        assertFalse(lessonRepository.existsById(lessonId));
    }

    @Test
    void shouldDeleteLessonWhenRemovedFromModule() {
        Course course = createCourseWithLesson(
                "Spring Basics",
                "First Spring Application"
        );

        Module module = course.getModules().getFirst();
        Lesson lesson = module.getLessons().getFirst();

        Long moduleId = module.getId();
        Long lessonId = lesson.getId();

        assertNotNull(moduleId);
        assertNotNull(lessonId);

        entityManager.clear();

        Module existingModule = moduleRepository
                .findById(moduleId)
                .orElseThrow();

        Lesson existingLesson = existingModule
                .getLessons()
                .getFirst();

        existingModule.removeLesson(existingLesson);

        entityManager.flush();
        entityManager.clear();

        assertFalse(lessonRepository.existsById(lessonId));
        assertTrue(moduleRepository.existsById(moduleId));
    }

    private User createUser(UserRole role) {
        User user = new User(
                "Integration Test User",
                "test-" + UUID.randomUUID() + "@example.com",
                role
        );

        return userRepository.saveAndFlush(user);
    }

    private Category createCategory() {
        Category category = new Category(
                "Category-" + UUID.randomUUID(),
                "Integration test category"
        );

        return categoryRepository.saveAndFlush(category);
    }

    private Course createCourse() {
        User teacher = createUser(UserRole.TEACHER);
        Category category = createCategory();

        Course course = new Course(
                "Integration Test Course",
                "Course description",
                category,
                teacher
        );

        return courseRepository.saveAndFlush(course);
    }

    private Course createCourseWithLesson(
            String moduleTitle,
            String lessonTitle
    ) {
        User teacher = createUser(UserRole.TEACHER);
        Category category = createCategory();

        Course course = new Course(
                "Integration Test Course",
                "Course description",
                category,
                teacher
        );

        Module module = new Module(
                moduleTitle,
                "Integration test module",
                1,
                course
        );

        Lesson lesson = new Lesson(
                lessonTitle,
                "Integration test lesson",
                "https://example.com/video",
                1,
                module
        );

        course.addModule(module);
        module.addLesson(lesson);

        return courseRepository.saveAndFlush(course);
    }
}
