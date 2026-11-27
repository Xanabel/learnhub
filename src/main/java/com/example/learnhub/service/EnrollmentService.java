package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            CourseRepository courseRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public EnrollmentDto enrollStudent(
            Long studentId,
            Long courseId
    ) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Студент не найден"
                ));

        if (student.getRole() != UserRole.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Пользователь не является студентом"
            );
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден"
                ));

        if (enrollmentRepository.existsByStudentIdAndCourseId(
                studentId, courseId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Студент уже записан на этот курс"
            );
        }

        Enrollment enrollment = new Enrollment(student, course);

        return toDto(enrollmentRepository.saveAndFlush(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getStudentEnrollments(
            Long studentId
    ) {
        if (!userRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Студент не найден"
            );
        }

        return enrollmentRepository
                .findByStudentIdOrderByEnrolledAtDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getCourseEnrollments(
            Long courseId
    ) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Курс не найден"
            );
        }

        return enrollmentRepository
                .findByCourseIdOrderByEnrolledAtDesc(courseId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void unenrollStudent(
            Long studentId,
            Long courseId
    ) {
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Запись на курс не найдена"
                ));

        enrollmentRepository.delete(enrollment);
    }

    private EnrollmentDto toDto(Enrollment enrollment) {
        return new EnrollmentDto(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getEnrolledAt()
        );
    }

    public record EnrollmentDto(
            Long id,
            Long studentId,
            String studentName,
            Long courseId,
            String courseTitle,
            LocalDateTime enrolledAt
    ) {
    }
}

