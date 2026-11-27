package com.example.learnhub.repository;

import com.example.learnhub.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByModuleIdOrderByIdAsc(Long moduleId);
}

