package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void shouldEnrollStudentSuccessfully() {
        User student = mock(User.class);
        Course course = mock(Course.class);

        when(student.getRole()).thenReturn(UserRole.STUDENT);
        when(student.getId()).thenReturn(3L);
        when(student.getName()).thenReturn("Petr Sidorov");

        when(course.getId()).thenReturn(1L);
        when(course.getTitle()).thenReturn("Java Fundamentals");

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(enrollmentRepository.saveAndFlush(any(Enrollment.class)))
                .thenAnswer(invocation -> {
                    Enrollment enrollment = invocation.getArgument(0);
                    enrollment.onCreate();
                    return enrollment;
                });

        EnrollmentService.EnrollmentDto result =
                enrollmentService.enrollStudent(3L, 1L);

        assertEquals(3L, result.studentId());
        assertEquals("Petr Sidorov", result.studentName());
        assertEquals(1L, result.courseId());
        assertEquals("Java Fundamentals", result.courseTitle());
        assertNotNull(result.enrolledAt());

        verify(enrollmentRepository)
                .saveAndFlush(any(Enrollment.class));
    }

    @Test
    void shouldReturnNotFoundWhenStudentDoesNotExist() {
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.enrollStudent(99L, 1L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(enrollmentRepository, never())
                .saveAndFlush(any(Enrollment.class));
    }

    @Test
    void shouldRejectTeacherEnrollment() {
        User teacher = mock(User.class);

        when(teacher.getRole()).thenReturn(UserRole.TEACHER);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(teacher));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.enrollStudent(2L, 1L)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldReturnNotFoundWhenCourseDoesNotExist() {
        User student = mock(User.class);

        when(student.getRole()).thenReturn(UserRole.STUDENT);

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.enrollStudent(3L, 99L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectDuplicateEnrollment() {
        User student = mock(User.class);
        Course course = mock(Course.class);

        when(student.getRole()).thenReturn(UserRole.STUDENT);

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(enrollmentRepository.existsByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.enrollStudent(3L, 1L)
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(enrollmentRepository, never())
                .saveAndFlush(any(Enrollment.class));
    }

    @Test
    void shouldUnenrollStudentSuccessfully() {
        Enrollment enrollment = mock(Enrollment.class);

        when(enrollmentRepository.findByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(Optional.of(enrollment));

        enrollmentService.unenrollStudent(3L, 1L);

        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void shouldReturnNotFoundWhenEnrollmentDoesNotExist() {
        when(enrollmentRepository.findByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.unenrollStudent(3L, 1L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(enrollmentRepository, never())
                .delete(any(Enrollment.class));
    }

    @Test
    void shouldReturnNotFoundForUnknownStudentEnrollments() {
        when(userRepository.existsById(99L))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enrollmentService.getStudentEnrollments(99L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }
}
