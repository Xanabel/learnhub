package com.example.learnhub.repository;

import com.example.learnhub.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question> findByQuizIdOrderByOrderIndexAsc(
            Long quizId
    );

    Optional<Question> findByQuizIdAndOrderIndex(
            Long quizId,
            Integer orderIndex
    );
}

