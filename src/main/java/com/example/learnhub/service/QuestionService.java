package com.example.learnhub.service;

import com.example.learnhub.entity.Question;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.repository.QuestionRepository;
import com.example.learnhub.repository.QuizRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            QuizRepository quizRepository
    ) {
        this.questionRepository = questionRepository;
        this.quizRepository = quizRepository;
    }

    @Transactional
    public QuestionDto createQuestion(
            Long quizId,
            String questionText,
            Integer orderIndex
    ) {
        Quiz quiz = findQuiz(quizId);

        checkOrder(quizId, orderIndex, null);

        Question question = new Question(
                questionText,
                orderIndex,
                quiz
        );

        return toDto(questionRepository.save(question));
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> getQuestionsByQuiz(Long quizId) {
        findQuiz(quizId);

        return questionRepository
                .findByQuizIdOrderByOrderIndexAsc(quizId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionDto getQuestionById(Long id) {
        return toDto(findQuestion(id));
    }

    @Transactional
    public QuestionDto updateQuestion(
            Long id,
            String questionText,
            Integer orderIndex
    ) {
        Question question = findQuestion(id);

        checkOrder(
                question.getQuiz().getId(),
                orderIndex,
                id
        );

        question.setQuestionText(questionText);
        question.setOrderIndex(orderIndex);

        return toDto(questionRepository.save(question));
    }

    @Transactional
    public void deleteQuestion(Long id) {
        Question question = findQuestion(id);
        questionRepository.delete(question);
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тест не найден: " + id
                ));
    }

    private Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Вопрос не найден: " + id
                ));
    }

    private void checkOrder(
            Long quizId,
            Integer orderIndex,
            Long currentId
    ) {
        questionRepository.findByQuizIdAndOrderIndex(
                quizId,
                orderIndex
        ).filter(existing ->
                !existing.getId().equals(currentId)
        ).ifPresent(existing -> {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Вопрос с таким номером уже существует"
            );
        });
    }

    private QuestionDto toDto(Question question) {
        return new QuestionDto(
                question.getId(),
                question.getQuestionText(),
                question.getOrderIndex(),
                question.getQuiz().getId()
        );
    }

    public record QuestionDto(
            Long id,
            String questionText,
            Integer orderIndex,
            Long quizId
    ) {
    }
}

