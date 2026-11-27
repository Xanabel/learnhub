package com.example.learnhub.repository;

import com.example.learnhub.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(
            Long studentId,
            Long courseId
    );

    Optional<Enrollment> findByStudentIdAndCourseId(
            Long studentId,
            Long courseId
    );

    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(
            Long studentId
    );

    List<Enrollment> findByCourseIdOrderByEnrolledAtDesc(
            Long courseId
    );
}

