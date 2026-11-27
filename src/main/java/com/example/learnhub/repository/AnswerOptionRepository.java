package com.example.learnhub.repository;

import com.example.learnhub.entity.AnswerOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnswerOptionRepository
        extends JpaRepository<AnswerOption, Long> {

    List<AnswerOption> findByQuestionIdOrderByOrderIndexAsc(
            Long questionId
    );

    Optional<AnswerOption> findByQuestionIdAndOrderIndex(
            Long questionId,
            Integer orderIndex
    );

    Optional<AnswerOption> findByQuestionIdAndCorrectTrue(
            Long questionId
    );
}
