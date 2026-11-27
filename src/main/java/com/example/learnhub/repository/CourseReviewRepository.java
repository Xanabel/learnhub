package com.example.learnhub.repository;

import com.example.learnhub.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseReviewRepository
        extends JpaRepository<CourseReview, Long> {

    boolean existsByStudentIdAndCourseId(
            Long studentId,
            Long courseId
    );

    List<CourseReview> findByCourseIdOrderByIdDesc(
            Long courseId
    );

    List<CourseReview> findByStudentIdOrderByIdDesc(
            Long studentId
    );
}

