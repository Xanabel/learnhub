package com.example.learnhub.repository;

import com.example.learnhub.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonRepository
        extends JpaRepository<Lesson, Long> {

    List<Lesson> findByModuleIdOrderByOrderIndexAsc(
            Long moduleId
    );

    Optional<Lesson> findByModuleIdAndOrderIndex(
            Long moduleId,
            Integer orderIndex
    );
}

