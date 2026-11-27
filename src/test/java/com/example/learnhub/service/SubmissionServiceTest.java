package com.example.learnhub.service;

import com.example.learnhub.entity.Assignment;
import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Submission;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.AssignmentRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.SubmissionRepository;
import com.example.learnhub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private SubmissionService submissionService;

    @Test
    void shouldSubmitSolutionSuccessfully() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User student = mock(User.class);

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(student.getRole())
                .thenReturn(UserRole.STUDENT);

        when(student.getId()).thenReturn(3L);
        when(student.getName()).thenReturn("Petr Sidorov");

        when(assignment.getCourse()).thenReturn(course);
        when(assignment.getId()).thenReturn(1L);
        when(assignment.getTitle()).thenReturn("Java Homework");

        when(course.getId()).thenReturn(1L);

        when(enrollmentRepository.existsByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(true);

        when(assignment.getDueAt())
                .thenReturn(LocalDateTime.now().plusDays(7));

        when(submissionRepository.saveAndFlush(
                any(Submission.class)
        )).thenAnswer(invocation -> {
            Submission submission = invocation.getArgument(0);
            submission.onCreate();
            return submission;
        });

        SubmissionService.SubmissionDto result =
                submissionService.submitAssignment(
                        1L,
                        3L,
                        "My Java solution"
                );

        assertEquals(1L, result.assignmentId());
        assertEquals(3L, result.studentId());
        assertEquals("Petr Sidorov", result.studentName());
        assertEquals("My Java solution", result.content());
        assertNotNull(result.submittedAt());
        assertNull(result.score());

        verify(submissionRepository)
                .saveAndFlush(any(Submission.class));
    }

    @Test
    void shouldRejectStudentNotEnrolled() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User student = mock(User.class);

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(student.getRole())
                .thenReturn(UserRole.STUDENT);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(1L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.submitAssignment(
                        1L,
                        3L,
                        "Solution"
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );

        verify(submissionRepository, never())
                .saveAndFlush(any(Submission.class));
    }

    @Test
    void shouldRejectDuplicateSubmission() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User student = mock(User.class);

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(student.getRole())
                .thenReturn(UserRole.STUDENT);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(1L);

        when(enrollmentRepository.existsByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(true);

        when(submissionRepository.existsByAssignmentIdAndStudentId(
                1L, 3L
        )).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.submitAssignment(
                        1L,
                        3L,
                        "Second solution"
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectLateSubmission() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User student = mock(User.class);

        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(student.getRole())
                .thenReturn(UserRole.STUDENT);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(1L);

        when(enrollmentRepository.existsByStudentIdAndCourseId(
                3L, 1L
        )).thenReturn(true);

        when(assignment.getDueAt())
                .thenReturn(LocalDateTime.now().minusDays(1));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.submitAssignment(
                        1L,
                        3L,
                        "Late solution"
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldGradeSubmissionSuccessfully() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User student = mock(User.class);
        User teacher = mock(User.class);

        Submission submission = new Submission(
                assignment,
                student,
                "Java solution"
        );

        submission.onCreate();

        when(submissionRepository.findById(1L))
                .thenReturn(Optional.of(submission));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(teacher));

        when(teacher.getRole())
                .thenReturn(UserRole.TEACHER);

        when(teacher.getId()).thenReturn(2L);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getTeacher()).thenReturn(teacher);

        when(assignment.getMaxScore()).thenReturn(100);

        when(submissionRepository.save(submission))
                .thenReturn(submission);

        SubmissionService.SubmissionDto result =
                submissionService.gradeSubmission(
                        1L,
                        2L,
                        95,
                        "Excellent work!"
                );

        assertEquals(95, result.score());
        assertEquals("Excellent work!", result.feedback());
        assertNotNull(result.gradedAt());

        verify(submissionRepository).save(submission);
    }

    @Test
    void shouldRejectScoreAboveMaximum() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User teacher = mock(User.class);

        Submission submission = new Submission(
                assignment,
                mock(User.class),
                "Solution"
        );

        when(submissionRepository.findById(1L))
                .thenReturn(Optional.of(submission));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(teacher));

        when(teacher.getRole())
                .thenReturn(UserRole.TEACHER);

        when(teacher.getId()).thenReturn(2L);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getTeacher()).thenReturn(teacher);

        when(assignment.getMaxScore()).thenReturn(100);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.gradeSubmission(
                        1L,
                        2L,
                        150,
                        "Invalid score"
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(submissionRepository, never())
                .save(any(Submission.class));
    }

    @Test
    void shouldRejectGradeFromNonTeacher() {
        User student = mock(User.class);
        Submission submission = mock(Submission.class);

        when(submissionRepository.findById(1L))
                .thenReturn(Optional.of(submission));

        when(userRepository.findById(3L))
                .thenReturn(Optional.of(student));

        when(student.getRole())
                .thenReturn(UserRole.STUDENT);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.gradeSubmission(
                        1L,
                        3L,
                        90,
                        "Feedback"
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );
    }

    @Test
    void shouldRejectGradeFromOtherTeacher() {
        Assignment assignment = mock(Assignment.class);
        Course course = mock(Course.class);
        User teacher = mock(User.class);
        User courseOwner = mock(User.class);

        Submission submission = new Submission(
                assignment,
                mock(User.class),
                "Solution"
        );

        when(submissionRepository.findById(1L))
                .thenReturn(Optional.of(submission));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(teacher));

        when(teacher.getRole())
                .thenReturn(UserRole.TEACHER);

        when(assignment.getCourse()).thenReturn(course);
        when(course.getTeacher()).thenReturn(courseOwner);
        when(courseOwner.getId()).thenReturn(99L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.gradeSubmission(
                        1L,
                        2L,
                        90,
                        "Feedback"
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatusCode()
        );
    }
}
