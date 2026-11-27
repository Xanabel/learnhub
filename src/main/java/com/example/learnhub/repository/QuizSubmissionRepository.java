package com.example.learnhub.repository;

import com.example.learnhub.entity.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizSubmissionRepository
        extends JpaRepository<QuizSubmission, Long> {

    boolean existsByQuizIdAndStudentId(
            Long quizId,
            Long studentId
    );

    List<QuizSubmission> findByStudentIdOrderBySubmittedAtDesc(
            Long studentId
    );

    List<QuizSubmission> findByQuizIdOrderBySubmittedAtDesc(
            Long quizId
    );
}

