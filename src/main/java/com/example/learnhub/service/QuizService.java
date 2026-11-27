package com.example.learnhub.service;

import com.example.learnhub.entity.Module;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.repository.ModuleRepository;
import com.example.learnhub.repository.QuizRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;

    public QuizService(
            QuizRepository quizRepository,
            ModuleRepository moduleRepository
    ) {
        this.quizRepository = quizRepository;
        this.moduleRepository = moduleRepository;
    }

    @Transactional
    public QuizDto createQuiz(
            Long moduleId,
            String title,
            String description,
            Integer passingScore
    ) {
        Module module = findModule(moduleId);

        Quiz quiz = new Quiz(
                title,
                description,
                passingScore,
                module
        );

        return toDto(quizRepository.save(quiz));
    }

    @Transactional(readOnly = true)
    public List<QuizDto> getQuizzesByModule(Long moduleId) {
        findModule(moduleId);

        return quizRepository
                .findByModuleIdOrderByIdAsc(moduleId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizDto getQuizById(Long id) {
        return toDto(findQuiz(id));
    }

    @Transactional
    public QuizDto updateQuiz(
            Long id,
            String title,
            String description,
            Integer passingScore
    ) {
        Quiz quiz = findQuiz(id);

        quiz.setTitle(title);
        quiz.setDescription(description);
        quiz.setPassingScore(passingScore);

        return toDto(quizRepository.save(quiz));
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = findQuiz(id);
        quizRepository.delete(quiz);
    }

    private Module findModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Модуль не найден: " + id
                ));
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тест не найден: " + id
                ));
    }

    private QuizDto toDto(Quiz quiz) {
        return new QuizDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getPassingScore(),
                quiz.getModule().getId(),
                quiz.getModule().getTitle()
        );
    }

    public record QuizDto(
            Long id,
            String title,
            String description,
            Integer passingScore,
            Long moduleId,
            String moduleTitle
    ) {
    }
}
