package com.example.learnhub.repository;

import com.example.learnhub.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository
        extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseIdOrderByIdAsc(
            Long courseId
    );
}

