package com.example.learnhub.repository;

import com.example.learnhub.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository
        extends JpaRepository<Submission, Long> {

    boolean existsByAssignmentIdAndStudentId(
            Long assignmentId,
            Long studentId
    );

    List<Submission> findByAssignmentIdOrderBySubmittedAtDesc(
            Long assignmentId
    );

    List<Submission> findByStudentIdOrderBySubmittedAtDesc(
            Long studentId
    );
}

