package com.example.learnhub;

import com.example.learnhub.entity.Category;
import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Module;
import com.example.learnhub.entity.Profile;
import com.example.learnhub.entity.Tag;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;

import com.example.learnhub.repository.CategoryRepository;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.ModuleRepository;
import com.example.learnhub.repository.ProfileRepository;
import com.example.learnhub.repository.TagRepository;
import com.example.learnhub.repository.UserRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LearnHubJpaIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndFindUserByEmail() {
        User student = createUser(UserRole.STUDENT);

        Long userId = student.getId();
        String email = student.getEmail();

        entityManager.flush();
        entityManager.clear();

        User found = userRepository
                .findByEmail(email)
                .orElseThrow();

        assertEquals(userId, found.getId());
        assertEquals(UserRole.STUDENT, found.getRole());
        assertEquals(email, found.getEmail());
    }

    @Test
    void shouldFindCategoryIgnoringCase() {
        Category category = createCategory();

        Long categoryId = category.getId();
        String categoryName = category.getName();

        entityManager.flush();
        entityManager.clear();

        Category found = categoryRepository
                .findByNameIgnoreCase(categoryName.toUpperCase())
                .orElseThrow();

        assertEquals(categoryId, found.getId());
        assertEquals(categoryName, found.getName());
    }

    @Test
    void shouldSaveCourseWithTeacherAndCategory() {
        Course course = createCourse();

        Long courseId = course.getId();
        Long teacherId = course.getTeacher().getId();
        Long categoryId = course.getCategory().getId();

        entityManager.flush();
        entityManager.clear();

        Course found = courseRepository
                .findById(courseId)
                .orElseThrow();

        assertEquals(
                "Integration Test Course",
                found.getTitle()
        );

        assertEquals(
                teacherId,
                found.getTeacher().getId()
        );

        assertEquals(
                categoryId,
                found.getCategory().getId()
        );
    }

    @Test
    void shouldSaveModuleLinkedToCourse() {
        Course course = createCourse();

        Module module = new Module(
                "Introduction",
                "First module",
                1,
                course
        );

        moduleRepository.saveAndFlush(module);

        Long courseId = course.getId();

        entityManager.flush();
        entityManager.clear();

        List<Module> modules = moduleRepository
                .findByCourseIdOrderByOrderIndexAsc(courseId);

        assertEquals(1, modules.size());

        assertEquals(
                "Introduction",
                modules.getFirst().getTitle()
        );

        assertEquals(
                courseId,
                modules.getFirst().getCourse().getId()
        );

        assertEquals(
                1,
                modules.getFirst().getOrderIndex()
        );
    }

    @Test
    void shouldSaveManyToManyCourseTags() {
        Course course = createCourse();

        Tag tag = new Tag(
                "Java-" + UUID.randomUUID()
        );

        tagRepository.saveAndFlush(tag);

        Long courseId = course.getId();
        Long tagId = tag.getId();

        course.addTag(tag);
        courseRepository.saveAndFlush(course);

        entityManager.flush();
        entityManager.clear();

        Course found = courseRepository
                .findById(courseId)
                .orElseThrow();

        assertEquals(1, found.getTags().size());

        assertTrue(
                found.getTags()
                        .stream()
                        .anyMatch(t ->
                                t.getId().equals(tagId)
                        )
        );
    }

    @Test
    void shouldSaveOneToOneUserProfile() {
        User user = createUser(UserRole.TEACHER);

        Profile profile = new Profile(
                user,
                "Java teacher",
                "+1234567890",
                "https://example.com/avatar.png"
        );

        profileRepository.saveAndFlush(profile);

        Long userId = user.getId();

        entityManager.flush();
        entityManager.clear();

        Profile found = profileRepository
                .findByUserId(userId)
                .orElseThrow();

        assertEquals(
                userId,
                found.getUser().getId()
        );

        assertEquals(
                "Java teacher",
                found.getBio()
        );

        assertEquals(
                "+1234567890",
                found.getPhone()
        );
    }

    private User createUser(UserRole role) {
        User user = new User();

        user.setName("Integration Test User");

        user.setEmail(
                "test-" + UUID.randomUUID() + "@example.com"
        );

        user.setRole(role);

        return userRepository.saveAndFlush(user);
    }

    private Category createCategory() {
        Category category = new Category();

        category.setName(
                "Category-" + UUID.randomUUID()
        );

        category.setDescription("Test category");

        return categoryRepository.saveAndFlush(category);
    }

    private Course createCourse() {
        User teacher = createUser(UserRole.TEACHER);

        Category category = createCategory();

        Course course = new Course(
                "Integration Test Course",
                "Course for database testing",
                category,
                teacher
        );

        return courseRepository.saveAndFlush(course);
    }
}
